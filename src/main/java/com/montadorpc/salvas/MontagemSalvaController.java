package com.montadorpc.salvas;

import java.util.List;

import com.montadorpc.conta.ContaLogada;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Minhas montagens", description = "Precisa entrar na conta. Cada pessoa só alcança as próprias.")
@RestController
@RequestMapping("/api/montagens")
public class MontagemSalvaController {

    private final MontagemSalvaService service;

    MontagemSalvaController(MontagemSalvaService service) {
        this.service = service;
    }

    @Operation(summary = "Lista as montagens salvas")
    @GetMapping
    public List<MontagemSalvaResponse> listar(@AuthenticationPrincipal ContaLogada conta) {
        return service.listar(conta.getId());
    }

    @Operation(summary = "Abre uma montagem salva")
    @GetMapping("/{id}")
    public MontagemSalvaResponse abrir(@AuthenticationPrincipal ContaLogada conta, @PathVariable Long id) {
        return service.abrir(conta.getId(), id);
    }

    @Operation(summary = "Salva uma montagem nova")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MontagemSalvaResponse salvarNova(@AuthenticationPrincipal ContaLogada conta,
                                            @Valid @RequestBody SalvarRequest pedido) {
        return service.salvarNova(conta.getId(), pedido);
    }

    @Operation(summary = "Salva por cima de uma montagem que já existe")
    @PutMapping("/{id}")
    public MontagemSalvaResponse salvarPorCima(@AuthenticationPrincipal ContaLogada conta, @PathVariable Long id,
                                               @Valid @RequestBody SalvarRequest pedido) {
        return service.salvarPorCima(conta.getId(), id, pedido);
    }

    @Operation(summary = "Muda o nome, sem mexer nas peças")
    @PatchMapping("/{id}")
    public MontagemSalvaResponse renomear(@AuthenticationPrincipal ContaLogada conta, @PathVariable Long id,
                                          @Valid @RequestBody RenomearRequest pedido) {
        return service.renomear(conta.getId(), id, pedido);
    }

    @Operation(summary = "Apaga uma montagem")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(@AuthenticationPrincipal ContaLogada conta, @PathVariable Long id) {
        service.apagar(conta.getId(), id);
    }
}
