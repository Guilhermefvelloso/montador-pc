package com.montadorpc.conta;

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

@Tag(name = "Conta")
@RestController
@RequestMapping("/api")
public class ContaController {

    private final ContaService contas;
    private final LimiteDeCadastros limite;
    private final Sessao sessao;

    ContaController(ContaService contas, LimiteDeCadastros limite, Sessao sessao) {
        this.contas = contas;
        this.limite = limite;
        this.sessao = sessao;
    }

    @Operation(summary = "Diz quem está logado e entrega o cookie do token CSRF")
    @GetMapping("/sessao")
    public SessaoResponse atual(@AuthenticationPrincipal ContaLogada conta) {
        return new SessaoResponse(contas.atual(conta).map(ContaResponse::de).orElse(null));
    }

    @Operation(summary = "Entra na conta")
    @PostMapping("/sessao")
    public SessaoResponse entrar(@Valid @RequestBody EntradaRequest pedido, HttpServletRequest req,
                                 HttpServletResponse res) {
        return abrir(contas.entrar(pedido), req, res);
    }

    @Operation(summary = "Sai da conta")
    @DeleteMapping("/sessao")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sair(HttpServletRequest req, HttpServletResponse res) {
        sessao.fechar(req, res);
    }

    @Operation(summary = "Cria a conta e já entra nela")
    @PostMapping("/conta")
    @ResponseStatus(HttpStatus.CREATED)
    public SessaoResponse criar(@Valid @RequestBody CadastroRequest pedido, HttpServletRequest req,
                                HttpServletResponse res) {
        limite.contar(req.getRemoteAddr());
        return abrir(contas.criar(pedido), req, res);
    }

    @Operation(summary = "Apaga a conta e as montagens dela, confirmando a senha")
    @PostMapping("/conta/exclusao")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(@AuthenticationPrincipal ContaLogada conta, @Valid @RequestBody ExclusaoRequest pedido,
                       HttpServletRequest req, HttpServletResponse res) {
        contas.apagar(conta, pedido);
        sessao.fecharTodas(conta, req, res);
    }

    private SessaoResponse abrir(Authentication pessoa, HttpServletRequest req, HttpServletResponse res) {
        sessao.abrir(pessoa, req, res);
        return new SessaoResponse(ContaResponse.de((ContaLogada) pessoa.getPrincipal()));
    }
}
