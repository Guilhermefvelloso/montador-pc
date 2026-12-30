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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Configurações", description = "Precisa entrar na conta.")
@RestController
@RequestMapping("/api/conta")
public class ConfiguracoesController {

    private final ConfiguracoesService configuracoes;
    private final ContaController contas;
    private final Sessao sessao;

    ConfiguracoesController(ConfiguracoesService configuracoes, ContaController contas, Sessao sessao) {
        this.configuracoes = configuracoes;
        this.contas = contas;
        this.sessao = sessao;
    }

    @Operation(summary = "Troca o nome")
    @PatchMapping
    public SessaoResponse trocarNome(@AuthenticationPrincipal ContaLogada conta, @Valid @RequestBody NomeRequest pedido,
                                     HttpServletRequest req) {
        configuracoes.trocarNome(conta, pedido.nome());
        return contas.atual(conta, req);
    }

    @Operation(summary = "Confere a senha e manda um código ao e-mail novo")
    @PostMapping("/email")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SessaoResponse pedirEmailNovo(@AuthenticationPrincipal ContaLogada conta,
                                         @Valid @RequestBody EmailNovoRequest pedido, HttpServletRequest req) {
        sessao.guardarCodigo(configuracoes.pedirEmailNovo(conta, pedido, sessao.navegador(req)).id(), req);
        return contas.atual(conta, req);
    }

    @Operation(summary = "Com o código certo, troca o e-mail, avisa o antigo e sai dos outros aparelhos")
    @PostMapping("/email/confirmacao")
    public SessaoResponse confirmarEmailNovo(@AuthenticationPrincipal ContaLogada conta,
                                             @Valid @RequestBody ConfirmacaoRequest pedido, HttpServletRequest req,
                                             HttpServletResponse res) {
        return reabrir(conta, configuracoes.confirmarEmailNovo(conta, sessao.codigo(req), pedido.codigo()), req, res);
    }

    @Operation(summary = "Confere a senha atual, troca pela nova e sai dos outros aparelhos")
    @PutMapping("/senha")
    public SessaoResponse trocarSenha(@AuthenticationPrincipal ContaLogada conta,
                                      @Valid @RequestBody TrocaDeSenhaRequest pedido, HttpServletRequest req,
                                      HttpServletResponse res) {
        return reabrir(conta, configuracoes.trocarSenha(conta, pedido), req, res);
    }

    @Operation(summary = "Diz quantos outros aparelhos estão na conta")
    @GetMapping("/outras-sessoes")
    public OutrasSessoesResponse outrasSessoes(@AuthenticationPrincipal ContaLogada conta, HttpServletRequest req) {
        return new OutrasSessoesResponse(sessao.outras(conta.getUsername(), req));
    }

    @Operation(summary = "Sai da conta nos outros aparelhos e diz em quantos")
    @DeleteMapping("/outras-sessoes")
    public OutrasSessoesResponse fecharOutras(@AuthenticationPrincipal ContaLogada conta, HttpServletRequest req) {
        return new OutrasSessoesResponse(sessao.fecharOutras(conta.getUsername(), req));
    }

    @Operation(summary = "Apaga a conta e as montagens dela, confirmando a senha")
    @PostMapping("/exclusao")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(@AuthenticationPrincipal ContaLogada conta, @Valid @RequestBody ExclusaoRequest pedido,
                       HttpServletRequest req, HttpServletResponse res) {
        configuracoes.apagar(conta, pedido);
        sessao.fecharTodas(conta.getUsername(), req, res);
    }

    /** Fecha os outros navegadores e troca o id deste. */
    private SessaoResponse reabrir(ContaLogada antes, Authentication depois, HttpServletRequest req,
                                   HttpServletResponse res) {
        sessao.fecharOutras(antes.getUsername(), req);
        return contas.abrir(depois, req, res);
    }
}
