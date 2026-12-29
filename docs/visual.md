# Visual do Montador de PC

Este documento decide como o site se parece e por quê. Tela nova segue o que está aqui; se algo precisar mudar, muda aqui primeiro.

## A ideia

**Uma bancada clara com as peças em volta e, no meio, um PC de verdade que liga conforme você escolhe.**

Quem monta o primeiro PC tem dois medos: comprar peça que não encaixa e não saber onde cada coisa vai. O desenho responde aos dois. Cada peça fica ao lado do lugar dela no PC, ligada por uma linha, como no manual de uma placa-mãe. Quando a peça entra, aquela parte da foto acende.

Três regras seguram o resto:

1. **Só o PC fica no preto.** Peça é quase sempre preta; no fundo escuro ela some. As peças ficam na bancada clara, todas na mesma luz.
2. **Cada peça aparece em um lugar só.** Não existe lista repetindo o que o PC já mostra.
3. **O verde significa "encaixa".** É a cor da máscara das placas de circuito e a única cor da marca. Se está verde, está certo ou é o próximo passo. Vermelho e âmbar só aparecem quando algo não encaixa ou pede atenção.

## Cores

| Nome | Valor | Onde |
|---|---|---|
| Bancada | `#E6E9E8` | Fundo das peças e das áreas de escolha |
| Folha | `#FFFFFF` | Barras, texto corrido, janelas e a peça já escolhida na vitrine |
| Tinta | `#101312` | Texto e contorno dos botões secundários |
| Grafite | `#56605D` | Texto de apoio |
| Preto | `#000000` | O palco do PC e a foto da capa, mais nada |
| Verde de placa | `#007045` | Destaque: ação principal, peça na montagem, "encaixa" |

Apoio: linha `#CBD2CF`; verde sobre preto `#35C98B`; erro `#B3261E` (sobre preto, `#FF8A80`); aviso `#855000` (sobre preto, `#F2B544`).

Todo texto tem contraste mínimo de 4,5:1 com o fundo dele. Cor nunca é o único sinal: o estado também vem escrito.

## Letra

Uma família só, **Archivo**, em duas larguras.

- **Expandida (125%, peso 800):** marca, títulos e preços. Lembra a letra gravada na lateral das placas de vídeo.
- **Normal (100%, pesos 400 a 700):** todo o resto.

Escala, em pixels: 13, 15, 16, 18, 21, 27, 36, 48, 88. Texto corrido em 16 com entrelinha 1,5 e no máximo 80 caracteres por linha. Título com entrelinha 1,04 e letras um pouco mais juntas. Números alinhados em coluna usam algarismos de mesma largura.

Títulos em frase normal, com maiúscula só no começo. Sem etiqueta em caixa-alta em cima de título.

## Espaço, linha e canto

- Passos de espaço: 4, 8, 12, 16, 24, 32, 48, 64, 96.
- Margem lateral: 48 no computador, 20 no celular. Topo, conteúdo e rodapé começam na mesma linha em todas as páginas. Acima de 1920 px o conteúdo para em 1824 e fica no centro.
- O montador é a exceção: usa a janela de ponta a ponta.
- Linha fina só separa itens de uma mesma lista. Nada de caixa em volta de tudo.
- Canto de 4 px em botão, campo e janela. Foto e áreas grandes têm canto reto.
- Sombra só no que está solto: a das peças, que já vem na foto, e a de janela, recado e menu do celular.

## A marca

Um quadrado com um triângulo no canto. É o triângulo dourado que todo processador traz para mostrar o lado certo de encaixar (o "pino 1"). O mesmo triângulo marca, ao lado do nome do tipo, a peça que já está na montagem: verde quando encaixa, vermelho ou âmbar quando não. O ícone da aba é o próprio símbolo.

## Fotos

- Peças: 1200 x 900, fundo transparente, a mesma margem, a mesma sombra e a luz vindo de cima. O fundo é a cor Bancada.
- Processadores, SSDs, memórias e placas-mãe de frente, com a perspectiva corrigida. Todas as placas-mãe em pé, com as portas à esquerda.
- Sem foto livre: imagem do modelo 3D com o aviso "Imagem ilustrativa".
- Crédito com autor, licença e "fundo removido" sempre na página da peça e em Créditos das fotos.
- O PC montado, a capa e a foto do login são inteiras, sem recorte.

## Movimento

Um momento só: **o PC ligando**. A parte escolhida acende em meio segundo e, na montagem completa, a luz sobe no PC inteiro. Na vitrine, a foto se aproxima do lugar da peça. O resto é resposta curta a clique e foco. Com "reduzir movimento" ligado, tudo muda na hora, sem animação.

## Telas

### Página inicial, `/`

```
┌──────────────────────────────────────────────────────────────┐
│ ◣ Montador de PC  Montador  Montagens prontas  Entrar [Criar]│  sobre a foto
│                                                              │
│ Monte seu PC                                                 │
│ sem comprar             foto real, grande,                   │
│ peça errada.            entrando pela direita                │
│ Escolha as peças e veja na hora se elas encaixam...          │
│ [Montar meu PC]  Ver montagens prontas        Foto: autor    │
├──────────────────────────────────────────────────────────────┤
│ Quanto você quer gastar?    R$ [      ]  (•) uso ( ) ( ) [Sugerir]│  folha
├──────────────────────────────────────────────────────────────┤
│ Três montagens para começar                                  │  bancada
│ ┌ as peças da   ┐ ┌ as peças da   ┐ ┌ as peças da   ┐        │
│ │ montagem em   │ │ montagem em   │ │ montagem em   │        │
│ └ esquadro      ┘ └ esquadro      ┘ └ esquadro      ┘        │
│ Entrada           Intermediária     Avançada                 │
│ 4 peças principais em linhas alinhadas, para comparar        │
│ R$ [Abrir ...]    R$ [Abrir ...]    R$ [Abrir ...]           │
├──────────────────────────────────────────────────────────────┤
│ O que o site confere     │ duas peças que não encaixam, com  │  folha
│ lista das conferências   │ o aviso real que o site mostra    │
├──────────────────────────────────────────────────────────────┤
│ rodapé                                                       │
└──────────────────────────────────────────────────────────────┘
```

A página mostra três jeitos de começar, na ordem de quanto a pessoa decide sozinha: escolher tudo, dizer só o valor ou abrir uma pronta.

As três montagens não são cartões: são três bancadas com todas as peças arrumadas em esquadro, como em foto de oficina, e as linhas de texto alinhadas entre elas. As posições em `inicio.css` foram medidas para essas peças. Se uma peça mudar em `MontagemPronta.java`, confira lá.

### Por orçamento, `/por-orcamento`

```
┌──────────────────────────────────────────────────────────────┐
│ ◣ Montador de PC  Montador  Por orçamento  Montagens prontas │
├───────────────────┬──────────────────────────────────────────┤
│ Quanto você       │ Um PC para jogos pesados                 │
│ quer gastar?      │ Por que estas peças, em uma frase        │
│ [R$ 5.000       ] │                                          │
│ Para que vai usar │  ┌ a peça que mais ┐  foto  nome      R$ │
│ ( ) Jogos leves   │  │ conta para esse │  foto  nome      R$ │
│ (•) Jogos pesados │  │ uso, bem grande │  foto  nome      R$ │
│ ( ) Estudo e ...  │  └                 ┘  foto  nome      R$ │
│ [Sugerir montagem]│  nome, fatos e R$     foto  nome      R$ │
├───────────────────┴──────────────────────────────────────────┤
│ R$ total   Sobram R$ 10,80                [Abrir no montador]│
└──────────────────────────────────────────────────────────────┘
```

Pergunta na folha, resposta na bancada, tudo na mesma tela no computador. O tamanho da foto diz o que pesou na escolha: a placa de vídeo nos jogos, o processador no estudo e trabalho. As outras peças vêm em lista, porque o que importa nelas é o preço e a ordem.

Enquanto não há resposta, ou quando o dinheiro não dá, o lado direito é o palco preto com o PC apagado. Quando não dá, a tela diz o valor mínimo e o botão já refaz a conta com ele. A barra de baixo é a do montador e só aparece com uma montagem.

### Montador, `/montador`

```
┌──────────────────────────────────────────────────────────────┐
│ ◣ Montador de PC  Montador ...   Copiar link  Recomeçar Entrar│ 64
├───────────────┬──────────────────────────────┬───────────────┤
│ [foto] CPU    │                              │ Memória [foto]│
│        R$     ├───────╲                      │               │
├───────────────┤        ╲   PC montado        ├───────────────┤
│ [foto] Placa  ├──────   ╲  apagado, acende   │ Ventoinhas    │
├───────────────┤             por partes       ├───────────────┤
│ [foto] SSD    │                              │ Gabinete      │
├───────────────┤   o problema, se houver,     ├───────────────┤
│ [foto] Vídeo  │   aparece aqui, sobre o preto│ Fonte         │
├───────────────┴──────────────────────────────┴───────────────┤
│ R$ total   340 W   fonte 500 W   [Salvar] [Escolher a fonte] │ 84
└──────────────────────────────────────────────────────────────┘
```

O PC ocupa toda a altura entre as duas barras e nada rola no computador. A linha liga o quadro ao lugar da peça enquanto ela falta; depois de escolhida, a luz faz esse papel e a linha só volta ao passar o mouse. Só o próximo passo tem o quadro contornado e o botão em verde cheio.

A barra de baixo está sempre visível, com total, consumo, fonte recomendada, situação, "Salvar montagem" e o próximo passo. Quando a pessoa já está na tela do próximo passo, ele vira texto, porque o botão não levaria a lugar nenhum.

### Vitrine, `/montador/placa-de-video`

```
├──────────────────┬───────────────────────────────────────────┤
│ ‹ Ver o PC       │ Placa de vídeo        Desenha a imagem... │
│   inteiro        │ Todas ASUS MSI ...     Ordem Menor preço  │
│ foto aproximada  │ ───────────────────────────────────────── │
│ do lugar da peça │     foto                 foto             │
│                  │     grande               grande           │
│ ◣ Processador    │ nome                  nome                │
│ ◣ Placa-mãe      │ o que importa         o que importa       │
│ ◣ Memória        │ ✓ Encaixa             ✗ motivo            │
│ ▸ Placa de vídeo │ R$        [Escolher]  R$        [Escolher]│
│ ◣ ...            │                                           │
├──────────────────┴───────────────────────────────────────────┤
│ barra de resumo, igual à do montador                         │
```

A lista sobre o palco leva a qualquer tipo de peça. A marca é uma fileira de botões, porque são poucas e assim todas aparecem. Peça que não encaixa vai para o fim, com o motivo escrito e a foto apagada, e pode ser escondida. A peça escolhida fica sobre uma folha branca, com "Na sua montagem".

### Peça, `/montador/placa-de-video/gigabyte-rtx-4070-aero`

Palco igual ao da vitrine. Na bancada, a foto bem grande com o crédito embaixo; ao lado, nome, preço, se encaixa na montagem, botão e a ficha completa em linhas.

### Entrar e criar conta, `/entrar` e `/criar-conta`

Metade foto, metade formulário na folha branca. Dentro do montador, o mesmo formulário abre em janela, para não perder as peças.

### Minhas montagens, `/minhas-montagens`

Uma linha larga por montagem: nome, data, total, situação e ações à esquerda, e as peças lado a lado na bancada. Vazia, a tela mostra o PC apagado e leva para o montador.

### Janelas, erros, carregamento e vazio

- Janela: folha branca, canto de 4 px, título expandido, fundo preto a 70%.
- Erro: diz o que houve e traz o botão que resolve, junto do lugar em que aconteceu. Se o montador inteiro não abre, a tela mostra o PC apagado, "Tentar de novo" e "Começar uma montagem nova".
- Recado curto, como "Link copiado": folha branca no pé da tela, acima do resumo, com "Desfazer" quando dá.
- Carregando: o espaço da peça já aparece com a altura certa, para a tela não pular.
- Vazio e página que não existe: o PC apagado e a próxima ação.

## Texto

Frase curta, voz ativa e nome igual do começo ao fim: quem clica em "Salvar montagem" lê "Montagem salva". O site diz "encaixa" e "não encaixa", e sempre explica o porquê. Não existe avaliação, desconto, estoque nem promessa de desempenho. O aviso "Preços ilustrativos" acompanha o total.

## Celular e acessibilidade

- 1240 px para baixo: o topo vira menu e a barra de resumo encurta os textos.
- 1100 px para baixo: o palco vai para cima, as peças viram lista na ordem de montagem e o resumo ocupa duas linhas.
- 620 px para baixo: uma coluna, e consumo e fonte recomendada ficam em uma linha própria do resumo.
- Nada rola para o lado, de 320 a 2560 px.
- Área de toque mínima de 44 px.
- Foco sempre visível: contorno de 3 px, verde na área clara e branco no palco.
- O PC em foto também funciona pelo teclado: cada parte tem um botão com o nome da peça.
- O 3D é opção, carrega só quando pedido, e as cores do RGB ficam dentro dele.
