package com.montadorpc.montagem;

/**
 * As montagens da página inicial. São seleções comuns do catálogo, e o
 * MontagensProntasTest garante que as três estão completas e sem nenhum aviso.
 */
enum MontagemPronta {

    ENTRADA("Entrada", "Estudo, trabalho e jogos leves, com o vídeo do próprio processador.",
            new Selecao("ryzen-5-5600g", "gigabyte-b550-ud-ac", "crucial-ballistix-ddr4-8gb", 2,
                    null, "corsair-mp400-1tb", "corsair-vs650", "fractal-focus-g", null)),

    INTERMEDIARIA("Intermediária", "Jogos e edição de vídeo, com placa de vídeo dedicada.",
            new Selecao("ryzen-7-5700x", "msi-mag-b550-tomahawk", "hyperx-fury-rgb-ddr4-32gb", 1,
                    "pny-rtx-5060-ti", "samsung-980-pro-1tb", "cooler-master-mpe-gold-650",
                    "kolink-observatory-rgb", null)),

    AVANCADA("Avançada", "Jogos pesados e projetos grandes, com espaço para crescer.",
            new Selecao("ryzen-7-7800x3d", "asus-tuf-b650-plus", "vengeance-rgb-ddr5-32gb", 1,
                    "sapphire-rx-9070-xt", "crucial-p3-plus-2tb", "be-quiet-straight-power-12",
                    "lian-li-o11-dynamic-xl", "corsair-ll120-rgb"));

    private final String nome;
    private final String para;
    private final Selecao selecao;

    MontagemPronta(String nome, String para, Selecao selecao) {
        this.nome = nome;
        this.para = para;
        this.selecao = selecao;
    }

    String nome() {
        return nome;
    }

    /** Para quem ela serve, em uma frase. */
    String para() {
        return para;
    }

    Selecao selecao() {
        return selecao;
    }
}
