<h1 align="center">Montador de PC</h1>

<p align="center">
  Escolha as peças e veja na hora se o computador funciona.
</p>

<p align="center">
  <b>Site no ar:</b> <a href="https://montador-pc-taupe.vercel.app">montador-pc-taupe.vercel.app</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java_21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB" alt="React"/>
  <img src="https://img.shields.io/badge/Three.js-000000?style=for-the-badge&logo=threedotjs&logoColor=white" alt="Three.js"/>
  <img src="https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL"/>
  <img src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker"/>
</p>

<p align="center">
  <a href="https://github.com/Guilhermefvelloso/montador-pc/actions/workflows/testes.yml"><img src="https://github.com/Guilhermefvelloso/montador-pc/actions/workflows/testes.yml/badge.svg" alt="Situação dos testes"/></a>
</p>

<p align="center">
  <img src="docs/montador.webp" alt="O montador com um PC completo e aceso no meio e as peças escolhidas em volta, com foto e preço" width="900"/>
</p>

## O projeto

Comprar peça que não encaixa é um erro caro. O montador confere cada escolha, explica o que não combina e mostra quais peças do catálogo resolvem.

**Principais funcionalidades:**

- **PC montado em foto real:** o PC começa desligado, e cada parte acende quando a peça é escolhida. Na última, ele liga inteiro, na ordem em que a energia passa pelas peças. Cada peça fica ao lado do lugar dela, e clicar em uma parte do PC leva à peça.
- **Três montagens prontas:** entrada, intermediária e avançada, completas e já conferidas. Abrem no montador para trocar o que quiser.
- **PC por orçamento:** você diz quanto quer gastar e para quê, e o site sugere um PC completo que cabe no valor, com o motivo das escolhas e para onde foi o dinheiro. Se o valor não dá, ele diz a partir de quanto dá.
- **Vitrine para comparar:** fotos reais, o que decide a compra em colunas, filtro por marca, ordem por preço e o aviso de compatibilidade antes da escolha.
- **Motivo explicado:** em vez de só bloquear, o sistema diz o porquê, como "O processador usa soquete AM5 e a placa-mãe é AM4", e leva para as peças que resolvem.
- **Cálculo da fonte:** estima o consumo e recomenda a potência com folga, sem ficar abaixo do que a fabricante da placa de vídeo pede.
- **Link da montagem:** a seleção fica no endereço da página, então dá para recarregar ou mandar para alguém.
- **Minhas montagens:** com uma conta, dá para salvar, abrir, renomear e apagar montagens. O total usa sempre o preço atual e, se uma peça sair do catálogo, o site avisa qual falta. Montar e ver peças continua aberto, sem login.
- **Configurações:** a engrenagem do topo leva à aparência do site (tema claro, escuro ou do sistema, e animações) e, com uma conta, a nome, e-mail, senha, outros aparelhos e apagar a conta.
- **PC em 3D (opcional):** em "Ver em 3D", dá para girar o gabinete e ver cada peça entrar no lugar. Quando tudo encaixa, o PC liga: as ventoinhas giram e o RGB acende na cor que a pessoa escolher.
- **Tudo dentro do projeto:** fotos, letras e peças não dependem de outro site. No seu computador, funciona até sem internet.

## Telas

<table>
  <tr>
    <td width="50%"><img src="docs/inicio.webp" alt="Página inicial, com o título Monte seu PC sem comprar peça errada, um PC aceso e, embaixo, as peças de uma montagem com o total e o aviso de que tudo encaixa"/><br/><b>Página inicial</b><br/>As peças entram uma a uma e o PC acende. Dali se vai ao montador, ao orçamento ou a uma montagem pronta.</td>
    <td width="50%"><img src="docs/orcamento.webp" alt="Pedido de um PC de 5 mil reais para jogos pesados e a montagem sugerida, com o motivo e a parte de cada peça no preço"/><br/><b>Por orçamento</b><br/>Um PC completo que cabe no valor, por que essas peças e para onde vai o dinheiro.</td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/vitrine.webp" alt="Vitrine de placas de vídeo, com foto, memória, consumo, comprimento e preço em colunas, e o PC de perto no lugar da peça"/><br/><b>Vitrine</b><br/>O que decide a compra em colunas, e se cada peça encaixa no que já foi escolhido.</td>
    <td width="50%"><img src="docs/peca.webp" alt="Página de uma placa de vídeo, com foto grande, preço, medidas, se ela encaixa na montagem e a miniatura das outras placas"/><br/><b>Página da peça</b><br/>Foto grande, a ficha, se ela encaixa e as outras do mesmo tipo a um clique.</td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/problema.webp" alt="Montador com peças que não funcionam juntas e o motivo de cada problema"/><br/><b>Quando não encaixa</b><br/>O motivo aparece junto do PC, com o link para trocar a peça.</td>
    <td width="50%"><img src="docs/minhas-montagens.webp" alt="Lista de montagens salvas, cada uma com o PC aceso no que já tem, as peças, o total e a situação"/><br/><b>Minhas montagens</b><br/>O PC de cada uma, as peças, o total de hoje e o que falta.</td>
  </tr>
</table>

<p align="center">
  <img src="docs/celular.webp" alt="Página inicial, montador, vitrine e montagem por orçamento no celular" width="900"/>
</p>

O porquê de cada cor, letra e tela está em [`docs/visual.md`](docs/visual.md).

## Como o site monta por orçamento

1. Procura o PC mais barato que atende o mínimo do uso escolhido. Esse é o valor mínimo que aparece quando o dinheiro não dá.
2. Gasta o que sobra em uma melhoria por vez, na ordem que faz diferença naquele uso. Em jogos pesados, a placa de vídeo vem primeiro; em estudo e trabalho, o SSD e o processador.
3. Cada tentativa passa pelo mesmo `Verificador` do montador. O que é incompatível, incompleto ou acima do valor nem entra na conta, e aviso só passa quando não há opção sem ele.

A força de processadores e placas de vídeo vem de médias públicas do PassMark, e só serve para pôr as peças em ordem: o site não promete FPS. Os números e os links estão em [`docs/fontes.md`](docs/fontes.md).

## Regras de compatibilidade

| Regra | O que confere | Resultado |
|---|---|---|
| Soquete | Processador e placa-mãe usam o mesmo encaixe | Erro |
| BIOS | O chipset é mais antigo que o processador | Aviso |
| Tipo de memória | DDR4 ou DDR5, conforme a placa-mãe | Erro |
| Slots | A quantidade de pentes cabe na placa-mãe | Erro |
| Capacidade | O total de memória respeita o limite da placa-mãe | Erro |
| Fonte | A potência cobre o consumo com folga e o mínimo que a placa de vídeo pede. Com o consumo acima de 90% da fonte, já é erro | Erro ou aviso |
| Velocidade do SSD | O slot M.2 acompanha a geração PCIe do SSD | Aviso |
| Tamanho da placa-mãe | O formato (ATX, Micro-ATX) cabe no gabinete | Erro |
| Comprimento do vídeo | A placa de vídeo cabe no gabinete | Erro |
| Ventilação | O gabinete tem ventoinha, dele ou de um kit | Aviso |
| Lugar para ventoinhas | O kit cabe no gabinete, junto com as que já vêm nele | Aviso |

Cada regra é uma classe que implementa `RegraDeCompatibilidade`. O Spring entrega todas ao `Verificador`, então criar uma regra nova não exige mexer nas que já existem.

> O consumo é uma estimativa: máximo do processador + placa de vídeo + 75 W para o resto. A fonte recomendada soma 40% de folga e nunca fica abaixo do mínimo que a fabricante pede para a placa de vídeo. Os preços do catálogo são ilustrativos.

O tamanho e o consumo das placas de vídeo, e o espaço e os lugares para ventoinha dos gabinetes, foram conferidos nos sites das fabricantes. Os links estão em [`docs/fontes.md`](docs/fontes.md).

## Como rodar

Precisa do **JDK 21**, do **Node.js 22.22** (ou mais novos) e do **Docker**, que roda o banco PostgreSQL e o [Mailpit](https://mailpit.axllent.org), um correio de teste.

**No Windows:** com o Docker Desktop aberto, dê dois cliques em `iniciar.bat`. Ele liga o banco, prepara a tela e abre <http://localhost:8080>.

**Em qualquer sistema:**

```bash
docker compose up -d --wait
cd frontend && npm ci && npm run build && cd ..
./mvnw spring-boot:run "-Dspring-boot.run.profiles=postgres"
```

Os e-mails com código não saem do computador: o Mailpit guarda e mostra todos em <http://localhost:8025>.

Para mexer nas telas com atualização automática, use `desenvolver.bat`, que abre em <http://localhost:5173>.

Os dados ficam guardados no Docker mesmo com o projeto desligado. `docker compose stop` desliga o banco e o correio.

Sem Docker, `./mvnw spring-boot:run` usa um banco em memória (H2), que se apaga ao fechar. É o mesmo dos testes. Criar conta precisa do Mailpit; o resto funciona sem ele.

## Como publicar

O [`Dockerfile`](Dockerfile) põe a tela e a API em uma imagem só, sem o banco e sem usuário root. Ela roda com 1 GB de memória e acorda em poucos segundos.

```bash
docker build -t montador-pc .
docker run -p 8080:8080 -e DATABASE_URL=postgresql://usuario:senha@servidor/banco montador-pc
```

Sem as três variáveis do e-mail, criar conta e recuperar a senha ficam indisponíveis, e o resto do site funciona.

O site foi feito para rodar na [Vercel](https://vercel.com/docs/functions/runtimes/container) com o banco no [Neon](https://neon.com), que desligam quando ninguém usa e podem ter várias cópias no ar ao mesmo tempo:

- **Nada importante fica na memória:** o login e os limites de tentativas ficam no PostgreSQL. Quem entrou continua dentro depois de um reinício e em qualquer cópia.
- **A página abre antes de o Java acordar:** telas, fotos e catálogo são iguais para todo mundo, então a CDN guarda uma cópia. Só o que é de cada pessoa espera o servidor.
- **As tabelas se atualizam sozinhas:** o Flyway aplica as migrações novas na partida.

Para publicar o seu:

1. No Neon, crie um projeto, abra **Connect** e copie o endereço do banco.
2. Na Vercel, importe o repositório. Antes do **Deploy**, cole o endereço em `DATABASE_URL` e acrescente `PORT=8080`, `COOKIE_SEGURO=true` e `CABECALHOS_DO_PROXY=native`.
3. No Google, com a verificação em duas etapas ligada, crie uma [senha de app](https://support.google.com/accounts/answer/185833). Na Vercel, crie `EMAIL_USUARIO`, `EMAIL_SENHA` e `CODIGO_SEGREDO`.

Depois disso, cada envio para a `main` publica de novo. As outras branches ficam de fora, porque usariam o mesmo banco.

Tudo o que muda de um lugar para outro vem de variáveis de ambiente:

| Variável | Para que serve | Padrão |
|---|---|---|
| `PORT` | Porta do site | `8080` |
| `DATABASE_URL` | Endereço do PostgreSQL, como o Neon mostra (`postgresql://usuario:senha@servidor/banco`) ou em jdbc | o do Docker, no próprio computador |
| `DATABASE_USER`, `DATABASE_PASSWORD` | Só se o usuário e a senha não estiverem no endereço | os do Docker |
| `DATABASE_CONEXOES` | Máximo de conexões que cada cópia do site abre com o banco | `5` |
| `EMAIL_USUARIO`, `EMAIL_SENHA` | Endereço do Gmail que manda os códigos e a senha de app dele | nenhum: sem elas, não há cadastro |
| `CODIGO_SEGREDO` | Chave que protege os códigos no banco. Um texto sorteado, com 32 letras ou mais | nenhum: sem ela, não há cadastro |
| `COOKIE_SEGURO` | Com `true`, os cookies só andam por https. Ligue no site publicado | `false` |
| `CABECALHOS_DO_PROXY` | Com `native`, o endereço de quem acessa vem do proxy. Ligue só se houver um na frente do site, como na Vercel | `none` |

## API

A documentação interativa fica em <http://localhost:8080/swagger-ui.html>.

| Método | Endereço | O que faz |
|---|---|---|
| GET | `/api/pecas?tipo=PROCESSADOR` | Lista as peças, todas ou de um tipo |
| GET | `/api/pecas/{codigo}` | Mostra uma peça |
| GET | `/api/montagem?processador=...&placaMae=...` | Confere a montagem |
| GET | `/api/montagem/opcoes/{tipo}?...` | Diz quais peças de um tipo servem na montagem |
| GET | `/api/montagem/prontas` | Mostra as três montagens prontas, com o preço atual |
| GET | `/api/montagem/sugestao?orcamento=5000&uso=JOGOS_PESADOS` | Sugere uma montagem completa que cabe no valor |
| POST | `/api/conta` | Começa uma conta e manda o código por e-mail |
| POST | `/api/conta/confirmacao` | Com o código certo, cria a conta e entra nela |
| POST, DELETE | `/api/codigo` | Manda outro código ou desiste dele |
| POST | `/api/senha/codigo` | Manda o código de quem esqueceu a senha |
| POST | `/api/senha` | Com o código certo, troca a senha |
| PATCH | `/api/conta` | Troca o nome |
| POST | `/api/conta/email` e `/api/conta/email/confirmacao` | Confere a senha, manda o código ao e-mail novo e faz a troca |
| PUT | `/api/conta/senha` | Confere a senha atual e troca pela nova |
| GET, DELETE | `/api/conta/outras-sessoes` | Diz quantos outros aparelhos estão na conta e sai deles |
| POST | `/api/conta/exclusao` | Apaga a conta e as montagens dela, confirmando a senha |
| GET, POST, DELETE | `/api/sessao` | Diz quem está logado, entra e sai |
| GET, POST | `/api/montagens` | Lista as montagens salvas e salva uma nova |
| GET, PUT, PATCH, DELETE | `/api/montagens/{id}` | Abre, salva por cima, renomeia e apaga |
| GET | `/api/saude` | Diz se o site e o banco respondem. Sem o banco, responde 503 |

Os erros saem em português, no formato `application/problem+json`.

## Conta e segurança

- A conta só nasce depois de a pessoa digitar o código de 6 números que chega no e-mail dela. Ele vale por 10 minutos, uma vez só e no navegador que pediu, e 5 erros o invalidam. O banco guarda só um resumo com chave secreta (HMAC).
- Quem tenta usar o e-mail de outra pessoa não descobre se ele tem conta: a tela responde igual, e quem recebe a explicação é o dono do e-mail. Vale também para "Esqueci minha senha".
- Senha nova tem 12 caracteres ou mais, não pode ser o nome nem o e-mail e não pode ter aparecido em vazamentos. Para conferir isso, só as 5 primeiras letras do resumo dela vão ao [Have I Been Pwned](https://haveibeenpwned.com/Passwords). Símbolo e maiúscula não são obrigatórios, como recomenda o [OWASP](https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html).
- Contas de antes dos códigos continuam com as montagens e confirmam o e-mail no próximo login.
- A senha é guardada só como hash BCrypt, e o login usa sessão com cookie `HttpOnly` e `SameSite`. A sessão fica no banco, sem a senha nem o hash.
- O que muda dados exige um token CSRF: a API manda no cookie `MONTADOR_XSRF` e espera de volta no cabeçalho `X-XSRF-TOKEN`.
- Depois de 5 senhas erradas seguidas, o e-mail fica travado por 10 minutos. Cada e-mail recebe um código por minuto e 5 por hora, cada endereço de internet pede 20 por hora, e o site inteiro para antes do limite diário do Gmail. O banco guarda só um resumo (SHA-256) do e-mail e do endereço para fazer essas contas.
- Cada pessoa só acessa as próprias montagens. A de outra responde 404.
- Trocar a senha ou o e-mail pede a senha atual, tira a conta dos outros aparelhos e manda um aviso por e-mail. O da troca de e-mail vai para o endereço antigo.
- Apagar a conta apaga também as montagens e fecha o login em todos os navegadores.

## Organização

```
montador-pc/
├── src/main/java/com/montadorpc/
│   ├── peca/          catálogo: um tipo de peça por classe
│   ├── montagem/      verificação, com uma classe por regra em regras/, e montagens prontas
│   ├── sugestao/      montagem por orçamento
│   ├── conta/         cadastro, códigos por e-mail, login, sessão e limites
│   ├── salvas/        montagens guardadas na conta
│   └── web/           segurança, endereços das telas, o que a CDN pode guardar e formato dos erros
├── src/main/resources/db/migration/   tabelas e catálogo inicial (Flyway)
├── frontend/          telas em React, compiladas para dentro do Java
│   ├── src/paginas/         página inicial, por orçamento, login, "Minhas montagens", configurações e créditos
│   ├── src/inicio/          as partes da página inicial: abertura, montagens prontas e conferências
│   ├── src/montador/        o montador, a vitrine e a página da peça
│   │   └── cena/            o PC em 3D (Three.js)
│   ├── src/orcamento/       o formulário de quanto gastar e para quê, e o recibo da sugestão
│   ├── src/conta/           quem está logado e os formulários da conta
│   ├── src/configuracoes/   cada parte da página de configurações
│   ├── src/componentes/     o que várias telas usam: topo, foto, crédito, janela
│   ├── src/estilos/         cores, letras e o desenho de cada tela
│   └── src/fotos/           fotos das peças e o crédito de cada uma
├── docs/              decisões do visual, fontes dos dados e prints
├── .github/workflows/ testes, lint e build a cada envio
├── Dockerfile         o site inteiro em uma imagem
└── iniciar.bat
```

Tela nova precisa entrar em dois lugares: `App.jsx`, no React, e `Paginas.java`, para o endereço também abrir direto pelo Java.

Testes: `./mvnw test`. A cada envio, o GitHub roda os testes duas vezes, com o H2 e com o PostgreSQL, e confere a tela com lint e build.

## Fotos

As fotos vêm do [Wikimedia Commons](https://commons.wikimedia.org), com licenças livres, e ficam guardadas no projeto. Nas das peças, o fundo foi removido, e cada uma continua com a licença da original. O autor e a licença aparecem na página da peça e em "Créditos das fotos", no rodapé, e estão em [`creditos.json`](frontend/src/fotos/creditos.json). Valem também para as fotos que aparecem nos prints acima.

Quando a foto não é exatamente do modelo do catálogo, ou mostra algo que não vem com a peça, a legenda avisa. As poucas peças sem foto livre mostram uma imagem feita do modelo 3D, marcada como ilustrativa. Para usar uma foto sua, veja o [guia da pasta de fotos](frontend/src/fotos/LEIA-ME.md).

## Próximos passos

- [ ] Importar peças de uma planilha com um script em Python
- [ ] Carrinho e pedidos
- [ ] Painel para gerenciar produtos e estoque

## Autor

Guilherme Velloso, estudante de Engenharia de Software na Universidade de Vassouras.

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/guilhermefrvelloso/)
[![Portfólio](https://img.shields.io/badge/Portfólio-2563EB?style=for-the-badge&logo=vercel&logoColor=white)](https://portfolio-guilhermefevelloso.vercel.app/)
