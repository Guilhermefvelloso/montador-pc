package com.montadorpc.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Para conferir de fora se o site está no ar. */
@Tag(name = "Saúde")
@RestController
class SaudeController {

    private static final Logger LOG = LoggerFactory.getLogger(SaudeController.class);

    private final JdbcClient banco;

    SaudeController(JdbcClient banco) {
        this.banco = banco;
    }

    @Operation(summary = "Diz se o site e o banco respondem; sem o banco, a resposta é 503")
    @GetMapping("/api/saude")
    ResponseEntity<Saude> saude() {
        try {
            banco.sql("select 1").query(Integer.class).single();
            return ResponseEntity.ok(new Saude("ok", "ok"));
        } catch (DataAccessException e) {
            LOG.warn("O banco não respondeu: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new Saude("ok", "sem resposta"));
        }
    }

    record Saude(String site, String banco) {
    }
}
