package com.montadorpc.conta;

import com.montadorpc.conta.Codigos.Pedido;
import com.montadorpc.conta.ContaService.Entrada;
import com.montadorpc.conta.Correspondencia.Navegador;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Conta", description = "O código vai por e-mail e só vale no navegador que pediu.")
@RestController
@RequestMapping("/api")
public class ContaController {

    private final ContaService contas;
    private final Correspondencia correspondencia;
    private final Sessao sessao;

    ContaController(ContaService contas, Correspondencia correspondencia, Sessao sessao) {
        this.contas = contas;
        this.correspondencia = correspondencia;
        this.sessao = sessao;
    }

    @Operation(summary = "Diz quem está logado, se há um código em andamento e entrega o cookie do token CSRF")
    @GetMapping("/sessao")
    public SessaoResponse atual(@AuthenticationPrincipal ContaLogada conta, HttpServletRequest req) {
        return new SessaoResponse(contas.atual(conta).map(ContaResponse::de).orElse(null),
                contas.emAndamento(sessao.codigo(req)).map(contas::mostrar).orElse(null), contas.cadastroAberto());
    }

    @Operation(summary = "Entra na conta. Se o e-mail ainda não foi confirmado, manda um código e responde sem conta")
    @PostMapping("/sessao")
    public SessaoResponse entrar(@Valid @RequestBody EntradaRequest pedido, HttpServletRequest req,
                                 HttpServletResponse res) {
        Entrada entrada = contas.entrar(pedido, sessao.navegador(req));
        return entrada.pessoa() == null ? esperar(entrada.codigo(), null, req) : abrir(entrada.pessoa(), req, res);
    }

    @Operation(summary = "Sai da conta")
    @DeleteMapping("/sessao")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sair(HttpServletRequest req, HttpServletResponse res) {
        sessao.fechar(req, res);
    }

    @Operation(summary = "Começa uma conta: manda o código por e-mail. A resposta é a mesma se o e-mail já tiver conta")
    @PostMapping("/conta")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SessaoResponse criar(@AuthenticationPrincipal ContaLogada conta, @Valid @RequestBody CadastroRequest pedido,
                                HttpServletRequest req) {
        return esperar(contas.pedirCadastro(pedido, sessao.navegador(req)), conta, req);
    }

    @Operation(summary = "Com o código certo, cria a conta (ou confirma a antiga) e entra nela")
    @PostMapping("/conta/confirmacao")
    public SessaoResponse confirmar(@Valid @RequestBody ConfirmacaoRequest pedido, HttpServletRequest req,
                                    HttpServletResponse res) {
        return abrir(contas.confirmar(sessao.codigo(req), pedido.codigo()), req, res);
    }

    @Operation(summary = "Manda um código para trocar a senha esquecida. A resposta é a mesma se não houver conta")
    @PostMapping("/senha/codigo")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SessaoResponse esqueci(@AuthenticationPrincipal ContaLogada conta,
                                  @Valid @RequestBody RecuperacaoRequest pedido, HttpServletRequest req) {
        return esperar(contas.pedirSenhaNova(pedido, sessao.navegador(req)), conta, req);
    }

    @Operation(summary = "Com o código certo, troca a senha e fecha a conta em todos os navegadores")
    @PostMapping("/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void trocarSenhaEsquecida(@Valid @RequestBody SenhaNovaRequest pedido, HttpServletRequest req,
                                     HttpServletResponse res) {
        Usuario usuario = contas.trocarSenhaEsquecida(sessao.codigo(req), pedido);
        sessao.fecharTodas(usuario.getEmail(), req, res);
    }

    @Operation(summary = "Manda outro código; o anterior deixa de valer")
    @PostMapping("/codigo")
    public SessaoResponse reenviar(@AuthenticationPrincipal ContaLogada conta, HttpServletRequest req) {
        return esperar(correspondencia.reenviar(sessao.navegador(req)), conta, req);
    }

    @Operation(summary = "Desiste do código em andamento")
    @DeleteMapping("/codigo")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desistir(HttpServletRequest req) {
        contas.desistir(sessao.codigo(req));
        sessao.esquecerCodigo(req);
    }

    private SessaoResponse esperar(Pedido codigo, ContaLogada conta, HttpServletRequest req) {
        sessao.guardarCodigo(codigo.id(), req);
        return atual(conta, req);
    }

    SessaoResponse abrir(Authentication pessoa, HttpServletRequest req, HttpServletResponse res) {
        sessao.abrir(pessoa, req, res);
        return new SessaoResponse(contas.atual((ContaLogada) pessoa.getPrincipal()).map(ContaResponse::de).orElse(null),
                null, contas.cadastroAberto());
    }
}
