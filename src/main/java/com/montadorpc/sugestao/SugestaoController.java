package com.montadorpc.sugestao;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Montagem")
@RestController
public class SugestaoController {

    private final SugestaoService service;

    public SugestaoController(SugestaoService service) {
        this.service = service;
    }

    @Operation(summary = "Sugere uma montagem completa para um orçamento e um uso")
    @GetMapping("/api/montagem/sugestao")
    public SugestaoResponse sugerir(@Valid @ParameterObject SugestaoRequest pedido) {
        return service.sugerir(pedido.uso(), pedido.orcamento());
    }
}
