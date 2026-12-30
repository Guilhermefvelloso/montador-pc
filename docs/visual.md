# Visual do Montador de PC

Este documento decide como o site se parece e por quê. Tela nova segue o que está aqui; se algo precisar mudar, muda aqui primeiro.

## A ideia

**Uma bancada clara com as peças em volta e, no meio, um PC de verdade que liga conforme você escolhe.**

Quem monta o primeiro PC tem dois medos: comprar peça que não encaixa e não saber onde cada coisa vai. O desenho responde aos dois. Cada peça fica ao lado do lugar dela no PC, ligada por uma linha, como no manual de uma placa-mãe. Quando a peça entra, aquela parte da foto acende.

Quatro regras seguram o resto:

1. **Só o PC fica no preto.** Peça é quase sempre preta; no fundo escuro ela some. No tema claro as peças ficam direto na bancada. No escuro, em cima da manta cinza.
2. **Luz é resposta.** O PC começa desligado. Só acende o que a pessoa escolheu ou está apontando, e as luzes só mudam de cor com o PC completo e ligado. Nada mais no site brilha.
3. **Cada peça aparece em um lugar só.** Não existe lista repetindo o que o PC já mostra.
4. **O verde significa "encaixa".** É a cor da máscara das placas de circuito e a única cor da marca. Se está verde, está certo ou é o próximo passo. Vermelho e âmbar só aparecem quando algo não encaixa ou pede atenção.

## Cores

São dois temas com os mesmos nomes. O padrão é o do sistema, e a pessoa pode trocar em Configurações. O preto do PC é igual nos dois.

| Nome | Claro | Escuro | Onde |
|---|---|---|---|
| Bancada | `#E6E9E8` | `#141817` | Fundo das peças e das áreas de escolha |
| Folha | `#FFFFFF` | `#1F2523` | Barras, perguntas, texto corrido, janelas e a peça já escolhida na vitrine |
| Tinta | `#101312` | `#EFF3F1` | Texto, contorno dos botões secundários e as barras do recibo |
| Grafite | `#56605D` | `#A7B1AD` | Texto de apoio |
| Linha | `#CBD2CF` | `#3A4340` | Separa itens de uma lista |
| Contorno | `#7C8784` | `#84908C` | Borda dos campos |
| Manta | não aparece | `#9AA5A1` | Atrás da foto de cada peça |
| Preto | `#000000` | `#000000` | O palco do PC e a abertura da página inicial, mais nada |
| Verde de placa | `#007045` | `#35C98B` | Ação principal, peça na montagem, "encaixa" |

Apoio: erro `#B3261E` no claro e `#FF8A80` no escuro; aviso `#855000` e `#F2B544`. O que fica por cima do preto usa sempre as cores do escuro. A lista inteira está no começo de `base.css`, e nenhuma cor que depende do tema fica solta em outro arquivo.

**O escuro não é o claro ao contrário.** São três camadas: a bancada é a mais funda, a folha fica um degrau acima e a linha, mais um. O verde, o vermelho e o âmbar clareiam para continuar legíveis, e o texto em cima deles passa a ser preto.

**A manta** é a que se usa para não dar choque nas placas. As peças pretas têm muito cinza, então o fundo escuro e o cinza médio apagam o contorno delas. O tom foi escolhido medindo a borda das 49 fotos: neste, 4 ficam com menos de 60% do contorno visível; na bancada escura seriam 13. No montador e na vitrine ela desce como uma faixa só, e nunca leva texto em cima. A vaga, na manta, é um recorte mais escuro.

O campo que o navegador preenche sozinho fica em um verde bem apagado, no lugar do azul do Chrome.

Todo texto tem contraste mínimo de 4,5:1 com o fundo dele. Cor nunca é o único sinal: o estado também vem escrito.

## Letra

Uma família só, **Archivo**, em duas larguras.

- **Expandida (125%, peso 800):** marca, títulos e preços. Lembra a letra gravada na lateral das placas de vídeo.
- **Normal (100%, pesos 400 a 700):** todo o resto.

Escala, em pixels: 13, 15, 16, 18, 21, 27, 36, 48. Texto corrido em 16 com entrelinha 1,5 e no máximo 80 caracteres por linha. Título com entrelinha 1,04 e letras um pouco mais juntas. Números alinhados em coluna usam algarismos de mesma largura.

Três textos saem da escala e crescem com a janela, porque são o assunto da parte deles: o título da abertura (até 116), o valor em "Quanto você quer gastar?" (até 176) e os soquetes do exemplo que não encaixa (até 68).

Títulos em frase normal, com maiúscula só no começo. Sem etiqueta em caixa-alta em cima de título.

## Espaço, linha e canto

- Passos de espaço: 4, 8, 12, 16, 24, 32, 48, 64, 96.
- Margem lateral: 48 no computador, 20 no celular. Topo, conteúdo e rodapé começam na mesma linha em todas as páginas. Acima de 1920 px o conteúdo para em 1824 e fica no centro.
- O montador é a exceção: usa a janela de ponta a ponta.
- O que se compara fica alinhado. Na vitrine, no recibo e nas montagens prontas, a mesma informação cai sempre na mesma coluna ou na mesma altura.
- Linha fina só separa itens de uma mesma lista. Traço de 2 px marca o começo de uma tabela. Nada de caixa em volta de tudo.
- Canto de 4 px em botão, campo e janela. Foto e áreas grandes têm canto reto.
- Sombra só no que está solto: a das peças, que já vem na foto, e a de janela, recado e menu do celular.

## A marca

Um quadrado com um triângulo no canto. É o triângulo dourado que todo processador traz para mostrar o lado certo de encaixar (o "pino 1"). O mesmo triângulo marca, ao lado do nome do tipo, a peça que já está na montagem: verde quando encaixa, vermelho ou âmbar quando não. O ícone da aba é o próprio símbolo.

## Fotos

**O PC.** São duas versões da mesma foto: `pc-montado`, com as luzes, e `pc-desligado`, com elas apagadas por edição. O site mostra a desligada e, por cima, a acesa recortada no lugar de cada peça, com a borda macia. Os recortes estão em `montador/lugares.js`. Com o PC ligado no montador, a bancada recebe um pouco da cor dele: é `pc-reflexo`, a própria foto espelhada e fora de foco.

**As peças.**

- 1200 x 900, fundo transparente, a mesma margem, a mesma sombra e a luz vindo de cima. O fundo é a cor Bancada no claro e a Manta no escuro.
- Processadores, SSDs, memórias e placas-mãe de frente, com a perspectiva corrigida. Todas as placas-mãe em pé, com as portas à esquerda.
- Sem foto livre: imagem do modelo 3D com o aviso "Imagem ilustrativa".

**A vaga.** A peça que falta aparece como um recorte na bancada, com o contorno dela, como na espuma de uma caixa de ferramentas. A do próximo passo é verde. Cada vaga tem o tamanho e o lugar da foto que vai entrar.

**Crédito.** Autor, licença e o que foi mudado, sempre junto da foto do PC, na página da peça e em Créditos das fotos.

## Movimento

O PC é a única coisa viva. O resto só se mexe para mostrar o que mudou.

**O PC**

- **Peça escolhida:** a foto vai da lista até o lugar dela no PC. Quando chega, aquela parte pisca e firma em meio segundo, como uma lâmpada que pega.
- **Última peça:** tudo apaga e a energia sai da fonte, passa por placa-mãe, processador, memória, SSD, placa de vídeo e ventoinhas, e a luz toma o gabinete e bate na bancada. Dura três segundos, e trocar de tela não repete a cena.
- **Ligado, ele respira:** cada luz da foto passa por três cores em 14 segundos, uma atrás da outra em volta do gabinete, e o brilho sobe e desce de leve. Vale na página inicial e no montador.
- **Profundidade:** na página inicial, ele se inclina até 1,7 grau para o lado do mouse.
- **Em 3D:** as ventoinhas pegam velocidade aos poucos.

**A resposta**

- **Preço, consumo e barras** andam até o valor novo em 0,45 segundo.
- **Não encaixa:** as duas peças do conflito tentam ir para o lugar, juntas, e voltam. A borda delas e a parte do PC ficam vermelhas uma vez.
- **Troca de tela:** 0,2 segundo, e o PC vai do meio para o lado. Escolher uma peça não é troca de tela e muda na hora.
- **Conta:** a marca entra no lugar quando a senha cumpre o que falta, e as seis casas ficam verdes em sequência com o código certo.

**A página inicial.** Cada parte se mexe do jeito do que ela diz, uma vez, quando a pessoa chega nela. Não existe um efeito de entrada igual para tudo.

- **Abertura:** as peças de uma montagem de verdade pousam na bancada, uma a cada 0,4 segundo. Cada uma acende o lugar dela, o total soma e, no fim, o PC liga. Passa uma vez por visita, e os botões funcionam desde o começo.
- **Quanto gastar:** o traço embaixo do valor se estica, como uma régua.
- **Montagens prontas:** as peças pousam tortas e se alinham em esquadro.
- **O que o site confere:** o processador e a placa-mãe se aproximam, batem, voltam, e o X marca a batida.

**Os limites**

- Só transform e opacity. O vermelho e o verde que piscam são camadas por cima, com a opacidade mudando.
- As luzes mudam 20 vezes por segundo, e não a cada quadro do monitor. Ninguém vê a diferença em uma troca de 5 segundos, e a placa de vídeo trabalha bem menos com a página parada.
- Fora da tela ou com a aba escondida, tudo para. Se o computador não acompanha, as luzes ficam paradas e o 3D perde sombras, brilho e, por último, o giro.
- Nada pisca rápido, segura o clique ou empurra a página.
- Com "reduzir movimento" no sistema ou em Configurações, tudo muda na hora.

## Espera

Publicado, o site dorme quando ninguém usa, e a primeira resposta do servidor pode levar alguns segundos. A tela não fica vazia nesse tempo:

- **O que o endereço já diz aparece na hora.** O link de uma montagem mostra as fotos das peças, e a página da peça mostra a foto dela. O PC continua apagado até a resposta chegar, porque luz é resposta.
- **O que falta tem o lugar guardado,** quase do tamanho que vai ocupar, para a tela não pular.
- **O aviso escrito espera 0,4 segundo.** Com o servidor acordado, ninguém chega a ver "Abrindo a montagem...".
- **Quem já entrou neste navegador não vê o formulário de login** enquanto o site confere a conta.

## Telas

### Página inicial, `/`

```
┌──────────────────────────────────────────────────────────────┐
│ ◣ Montador de PC  Montador  Por orçamento ...  Entrar [Criar]│  preto
│                                    ┌─────────────────────────┤
│ Monte seu PC                       │                         │
│ sem comprar                        │  o PC, que acende       │
│ peça errada.                       │  peça por peça          │
│ Escolha as peças e veja na hora... │                         │
│ [Montar meu PC]  Ver montagens     │                         │
├────────────────────────────────────┴─────────────────────────┤
│ CPU   placa   memória   vídeo   SSD   fonte     R$ 7.679,30  │  bancada
│ nome  nome    nome      nome    nome  nome      Tudo encaixa │
├──────────────────────────────────────────────────────────────┤
│ Quanto você quer gastar?                   (•) uso           │  folha
│ R$ 5.000                                   ( ) uso           │
│ ━━━━━━━━━━━━━━━━━━━━━━━━━━                [Sugerir montagem]│
├──────────────────────────────────────────────────────────────┤
│ Três montagens para começar                                  │  bancada
│ Entrada           Intermediária       Avançada               │
│ R$ ━━━━━━━━       R$                  R$                     │
│   todas as peças da escolhida, arrumadas em esquadro         │
│ as 4 peças principais, em linhas alinhadas entre as três     │
│ [Abrir ...]       [Abrir ...]         [Abrir ...]            │
├──────────────────────────────────────────────────────────────┤
│ O que o site confere                                         │  folha
│ foto LGA1700         ✗         foto AM4                      │
│ o aviso real que o site mostra, e a lista do que ele confere │
├──────────────────────────────────────────────────────────────┤
│ rodapé                                                       │
└──────────────────────────────────────────────────────────────┘
```

A abertura explica o site sem texto de explicação: as peças entram, o preço soma, "Tudo encaixa" aparece e o PC liga. A montagem é a intermediária, e tudo nela vem da API. Passar o mouse em uma peça da fileira mostra onde ela fica no PC.

A página traz três jeitos de começar, na ordem de quanto a pessoa decide sozinha: escolher tudo, dizer só o valor ou abrir uma pronta. O valor é o próprio título: dá para escrever em cima do número.

As montagens prontas não são cartões. São três colunas para comparar e uma bancada só, grande, com as peças da escolhida. As posições em `arranjo.css` foram medidas para essas peças. Se uma peça mudar em `MontagemPronta.java`, confira lá.

O exemplo que não encaixa usa a mesma API do montador, e o soquete de cada peça é a maior coisa da tela, porque é ele que não bate.

### Por orçamento, `/por-orcamento`

```
┌──────────────────────────────────────────────────────────────┐
│ ◣ Montador de PC  Montador  Por orçamento  Montagens prontas │
├───────────────────┬──────────────────────────────────────────┤
│ Quanto você       │ Um PC para jogos pesados                 │
│ quer gastar?      │ Por que estas peças, em uma frase        │
│ [R$ 5.000       ] │                       Para onde vai o... │
│ Para que vai usar │  ┌ a peça que mais ┐  foto nome       R$ │
│ ( ) Jogos leves   │  │ conta para esse │  ━━━━━━━━━━━━━  46% │
│ (•) Jogos pesados │  │ uso, bem grande │  foto nome       R$ │
│ ( ) Estudo e ...  │  └                 ┘  ━━━━ ────────  15% │
│ [Sugerir montagem]│  nome e fatos         Sobra           R$ │
├───────────────────┴──────────────────────────────────────────┤
│ R$ total   Sobram R$ 10,80                [Abrir no montador]│
└──────────────────────────────────────────────────────────────┘
```

Pergunta na folha, resposta na bancada, tudo na mesma tela no computador. O tamanho da foto diz o que pesou na escolha: a placa de vídeo nos jogos, o processador no estudo e trabalho.

As peças vêm como um recibo, da mais cara para a mais barata. A linha embaixo de cada uma também é a escala: o traço grosso mostra o peso dela no preço, medido pela mais cara, e a porcentagem é do valor pedido. O que sobrou fecha a conta.

Antes da resposta, o lado direito é o palco com o PC desligado, e marcar um uso acende as partes que mais pesam nele. Quando o dinheiro não dá, a tela diz o valor mínimo e o botão já refaz a conta com ele. A barra de baixo é a do montador e só aparece com uma montagem.

### Montador, `/montador`

```
┌──────────────────────────────────────────────────────────────┐
│ ◣ Montador de PC  Montador ...  Copiar link  Recomeçar Entrar│ 64
├───────────────┬──────────────────────────────┬───────────────┤
│ [foto] CPU    │                              │ Memória [foto]│
│        R$     ├───────╲                      │               │
├───────────────┤        ╲   o PC, que acende  ├───────────────┤
│ [foto] Placa  ├──────   ╲  por partes        │ Ventoinhas    │
├───────────────┤                              ├───────────────┤
│ [vaga] SSD    │                              │ Gabinete      │
├───────────────┤   o problema, se houver,     ├───────────────┤
│ [foto] Vídeo  │   aparece aqui, sobre o preto│ Fonte         │
├───────────────┴──────────────────────────────┴───────────────┤
│ R$ total   consumo ━━━━──┃ fonte   [Salvar] [Escolher o SSD] │ 84
└──────────────────────────────────────────────────────────────┘
```

O PC ocupa toda a altura entre as duas barras e nada rola no computador. A linha liga a vaga ao lugar da peça enquanto ela falta; depois de escolhida, a luz faz esse papel e a linha só volta ao passar o mouse. Só o próximo passo tem a vaga, a linha e o botão em verde.

A barra de baixo está sempre visível, com total, situação, "Salvar montagem" e o próximo passo. O consumo aparece em uma régua: a barra escura é o que o PC gasta, a clara é o que a fonte entrega e o risco verde é o recomendado. Quando a pessoa já está na tela do próximo passo, ele vira texto, porque o botão não levaria a lugar nenhum.

### Vitrine, `/montador/placa-de-video`

```
├──────────────────┬───────────────────────────────────────────┤
│ ‹ Ver o PC       │ Placa de vídeo        Desenha a imagem... │
│   inteiro        │ Todas ASUS MSI ...     Ordem Menor preço  │
│ foto aproximada  │            Memória  Consumo  Compr. Preço │
│ do lugar da peça │ ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ │
│                  │ Encaixam na sua montagem                  │
│ ◣ Processador    │ foto  nome    8 GB    220 W  305 mm  R$   │
│ ◣ Placa-mãe      │                                [Escolher] │
│ ◣ Memória        │ foto  nome   12 GB    170 W  232 mm  R$   │
│ ▸ Placa de vídeo │                                [Escolher] │
│ ◣ ...            │ Não encaixam: o motivo embaixo do nome    │
├──────────────────┴───────────────────────────────────────────┤
│ barra de resumo, igual à do montador                         │
```

A vitrine é uma tabela com fotos: o que decide a compra fica em colunas, para comparar descendo os olhos. Cada tipo de peça tem as colunas dele.

A coluna do nome fica com a sobra da largura, e a frase do "não encaixa" atravessa as colunas sem mexer nelas. A lista sobre o palco leva a qualquer tipo de peça. A marca é uma fileira de botões, porque são poucas e assim todas aparecem. Peça que não encaixa vai para o fim, com o motivo escrito e a foto apagada, e pode ser escondida. A peça escolhida fica sobre uma folha branca, com "Na sua montagem".

### Peça, `/montador/placa-de-video/gigabyte-rtx-4070-aero`

Palco igual ao da vitrine. Em cima da foto, uma fila com a miniatura de todas as peças do tipo, para ir de uma a outra sem voltar. Na bancada, a foto bem grande com o crédito embaixo; ao lado, nome, preço, se encaixa na montagem, botão e a ficha em linhas. Se já existe uma peça desse tipo na montagem, a ficha vira comparação, com as duas lado a lado.

### Entrar e criar conta, `/entrar` e `/criar-conta`

Metade PC, metade formulário na folha branca. Quem deixou uma montagem aberta vê o próprio PC, aceso no que já tem, e "Sua montagem continua aqui". Dentro do montador, o mesmo formulário abre em janela, para não perder as peças.

O caminho é um passo por vez, sempre no mesmo lugar: formulário, código do e-mail e pronto. O título diz o passo, e recarregar a página não perde ele.

- **Senha nova:** o que ela precisa ter fica embaixo do campo e recebe uma marca verde enquanto a pessoa digita. A régua de força tem quatro partes e o nome escrito ao lado. Ela conta palavras e pedaços, não tipos de caractere, e se diz estimada.
- **Código:** um campo só, com seis casas desenhadas atrás. A casa da vez tem o contorno verde do foco. Embaixo, a contagem para pedir outro à esquerda e a saída ("Trocar e-mail") à direita.
- **Resposta igual:** a tela nunca diz se um e-mail tem conta. Quem conta isso é o e-mail.
- **E-mails:** folha branca sobre a bancada, o código grande sobre a cor Bancada com a barra verde ao lado, sem link e sem imagem.

### Minhas montagens, `/minhas-montagens`

Uma linha larga por montagem. Primeiro o PC dela, aceso no que já tem: dá para ver de longe o que falta. Depois nome, data, total, situação e ações e, ao lado, as peças, com a vaga das que faltam. Vazia, a tela mostra o PC desligado e leva para o montador.

### Configurações, `/configuracoes`

A engrenagem fica na ponta do topo, também no celular, fora do menu. A página é uma lista só: o nome de cada parte à esquerda, o que dá para mudar à direita e uma linha fina entre elas. Quem não entrou vê só a aparência. E-mail e senha mostram um botão, e o formulário abre no mesmo lugar. Apagar a conta é a última parte e a única em vermelho.

Escolha entre duas ou três opções fica toda à vista, em uma caixa dividida, com a escolhida em Tinta.

### Janelas, erros, carregamento e vazio

- Janela: folha, canto de 4 px, título expandido, fundo preto a 70%.
- Erro: diz o que houve e traz o botão que resolve, junto do lugar em que aconteceu. Se o montador inteiro não abre, a tela mostra o PC desligado, "Tentar de novo" e "Começar uma montagem nova".
- Recado curto, como "Link copiado": uma folha no pé da tela, acima do resumo, com "Desfazer" quando dá. Some ao trocar de tela.
- Carregando: o espaço da peça já aparece com a altura certa, para a tela não pular.
- Vazio e página que não existe: o PC desligado e a próxima ação.

## Texto

Frase curta, voz ativa e nome igual do começo ao fim: quem clica em "Salvar montagem" lê "Montagem salva". O site diz "encaixa" e "não encaixa", e sempre explica o porquê. Não existe avaliação, desconto, estoque nem promessa de desempenho. O aviso "Preços ilustrativos" acompanha o total.

## Celular

O celular não é a versão espremida. O PC abre a tela, o polegar alcança a ação principal no pé dela e cada parte muda de forma:

- **Página inicial:** o PC acende no alto, as peças pousam logo embaixo dele e o título vem depois. As montagens prontas aparecem uma por vez, com os três nomes em cima.
- **Montador:** o PC em cima e as peças em lista, na ordem de montar, com nome à esquerda e valor à direita, como em uma nota. O consumo fica embaixo do PC, e as partes do PC viram pontos de toque.
- **Vitrine:** os tipos viram uma fila que corre para o lado e a marca vira uma caixa de escolha. Os fatos continuam em colunas, embaixo da foto.
- **Peça:** a anterior e a próxima ficam dos dois lados da foto.
- **Minhas montagens:** o PC e os dados lado a lado, e as peças só em foto.

Onde o desenho muda, pela largura da janela:

| Até | O que muda |
|---|---|
| 1240 px | O topo vira menu, a barra de resumo encurta os textos e a página da peça fica em uma coluna |
| 1100 px | O palco vai para cima, as peças viram lista e o resumo ocupa duas linhas |
| 960 px | A página inicial fica em uma coluna |
| 820 px | Login e telas vazias ficam em uma coluna |
| 760 px | Montagens prontas uma por vez, e setas na página da peça |
| 700 px | O consumo sai da barra de resumo e vai para baixo do PC |
| 620 px | O recibo do orçamento vai para baixo da peça principal |
| 360 px | As fotos da lista do montador diminuem |

A tabela da vitrine olha para a largura dela, e não para a da janela, porque divide a tela com o palco: até 940 px os fatos descem para baixo do nome, e até 600 px, para baixo da foto.

## Acessibilidade

- Nada rola para o lado, de 320 a 2560 px.
- Área de toque mínima de 44 px.
- Foco sempre visível: contorno de 3 px, verde na área clara e branco no palco. A barra de baixo nunca cobre o que está com o foco.
- Tudo o que se faz clicando no PC também se faz pelas peças em volta dele, que funcionam pelo teclado.
- O 3D é opção, carrega só quando pedido, e as cores do RGB ficam dentro dele.
