package com.montadorpc.montagem;

import java.util.List;

import com.montadorpc.peca.TipoPeca;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Montagem")
@RestController
@RequestMapping("/api/montagem")
public class MontagemController {

    private final MontagemService service;

    public MontagemController(MontagemService service) {
        this.service = service;
    }

    @Operation(summary = "Confere se as peças escolhidas combinam")
    @GetMapping
    public MontagemResponse verificar(@Valid @ParameterObject Selecao selecao) {
        return service.verificar(selecao);
    }

    @Operation(summary = "Lista as peças de um tipo e diz quais servem na montagem atual")
    @GetMapping("/opcoes/{tipo}")
    public List<OpcaoResponse> opcoes(@PathVariable TipoPeca tipo,
                                      @Valid @ParameterObject Selecao selecao) {
        return service.opcoes(tipo, selecao);
    }

    @Operation(summary = "Montagens prontas da página inicial, da mais simples para a mais completa")
    @GetMapping("/prontas")
    public List<MontagemProntaResponse> prontas() {
        return service.prontas();
    }
}
