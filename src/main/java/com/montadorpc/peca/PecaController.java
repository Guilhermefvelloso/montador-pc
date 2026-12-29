package com.montadorpc.peca;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Peças")
@RestController
@RequestMapping("/api/pecas")
public class PecaController {

    private final Catalogo catalogo;

    public PecaController(Catalogo catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping
    public List<PecaResponse> listar(@RequestParam(required = false) TipoPeca tipo) {
        return catalogo.listar(tipo).stream().map(PecaResponse::de).toList();
    }

    @GetMapping("/{codigo}")
    public PecaResponse buscar(@PathVariable String codigo) {
        return PecaResponse.de(catalogo.buscar(codigo));
    }
}
