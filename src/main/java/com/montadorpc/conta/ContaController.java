package com.montadorpc.conta;

import com.montadorpc.conta.Codigos.Pedido;
import com.montadorpc.conta.ContaService.Entrada;
import com.montadorpc.conta.ContaService.Navegador;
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
    private final Sessao sessao;

    ContaController(ContaService contas, Sessao sessao) {
        this.contas = contas;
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
        Entrada entrada = contas.entrar(pedido, navegador(req));
        return entrada.pessoa() == null ? esperar(entrada.codigo(), req) : abrir(entrada.pessoa(), req, res);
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
    public SessaoResponse criar(@Valid @RequestBody CadastroRequest pedido, HttpServletRequest req) {
        return esperar(contas.pedirCadastro(pedido, navegador(req)), req);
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
    public SessaoResponse esqueci(@Valid @RequestBody RecuperacaoRequest pedido, HttpServletRequest req) {
        return esperar(contas.pedirSenhaNova(pedido, navegador(req)), req);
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
    public SessaoResponse reenviar(HttpServletRequest req) {
        return esperar(contas.reenviar(navegador(req)), req);
    }

    @Operation(summary = "Desiste do código em andamento")
    @DeleteMapping("/codigo")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desistir(HttpServletRequest req) {
        contas.desistir(sessao.codigo(req));
        sessao.esquecerCodigo(req);
    }

    @Operation(summary = "Apaga a conta e as montagens dela, confirmando a senha")
    @PostMapping("/conta/exclusao")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(@AuthenticationPrincipal ContaLogada conta, @Valid @RequestBody ExclusaoRequest pedido,
                       HttpServletRequest req, HttpServletResponse res) {
        contas.apagar(conta, pedido);
        sessao.fecharTodas(conta.getUsername(), req, res);
    }

    private Navegador navegador(HttpServletRequest req) {
        return new Navegador(req.getRemoteAddr(), sessao.codigo(req));
    }

    private SessaoResponse esperar(Pedido codigo, HttpServletRequest req) {
        sessao.guardarCodigo(codigo.id(), req);
        return new SessaoResponse(null, contas.mostrar(codigo), true);
    }

    private SessaoResponse abrir(Authentication pessoa, HttpServletRequest req, HttpServletResponse res) {
        sessao.abrir(pessoa, req, res);
        return new SessaoResponse(contas.atual((ContaLogada) pessoa.getPrincipal()).map(ContaResponse::de).orElse(null),
                null, contas.cadastroAberto());
    }
}
