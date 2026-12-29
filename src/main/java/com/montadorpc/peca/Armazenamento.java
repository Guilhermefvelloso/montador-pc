package com.montadorpc.peca;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ARMAZENAMENTO")
public class Armazenamento extends Peca {

    /** "NVMe" vai no slot M.2 da placa-mãe; "SATA" vai no cabo. */
    private String conexao;

    /** Só existe em NVMe. */
    private Integer pcieGeracao;

    @Column(name = "capacidade_gb")
    private Integer capacidadeGb;

    private Integer leituraMbs;

    protected Armazenamento() {
    }

    public Armazenamento(String codigo, String nome, String marca, BigDecimal preco, String conexao,
                         Integer pcieGeracao, int capacidadeGb, int leituraMbs) {
        super(codigo, nome, marca, preco);
        this.conexao = conexao;
        this.pcieGeracao = pcieGeracao;
        this.capacidadeGb = capacidadeGb;
        this.leituraMbs = leituraMbs;
    }

    public boolean usaSlotM2() {
        return "NVMe".equals(conexao);
    }

    @Override
    public TipoPeca getTipo() {
        return TipoPeca.ARMAZENAMENTO;
    }

    @Override
    public List<Especificacao> especificacoes() {
        List<Especificacao> lista = new ArrayList<>();
        lista.add(new Especificacao("Conexão", conexao));
        if (usaSlotM2()) {
            lista.add(new Especificacao("PCIe", pcieGeracao + ".0"));
        }
        lista.add(new Especificacao("Leitura", leituraMbs + " MB/s"));
        return lista;
    }

    public int getCapacidadeGb() {
        return capacidadeGb;
    }

    public Integer getPcieGeracao() {
        return pcieGeracao;
    }
}
