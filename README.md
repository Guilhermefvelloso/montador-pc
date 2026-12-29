<h1 align="center">Montador de PC</h1>

<p align="center">
  Escolha as peças e veja na hora se o computador funciona.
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
  <img src="docs/montador.png" alt="O PC montado em 3D, ligado, e a lista das peças escolhidas" width="900"/>
</p>

## O projeto

Comprar peça que não encaixa é um erro caro. O montador confere cada escolha, explica o que não combina e mostra quais peças do catálogo resolvem.

**Principais funcionalidades:**

- **PC montado em foto real:** a foto começa apagada, e cada parte acende quando a peça é escolhida. Ao lado, ficam as fotos das peças, com uma cor que mostra se combinam.
- **PC em 3D (opcional):** em "Ver a montagem em 3D", dá para girar o gabinete e ver cada peça entrar no lugar. Quando tudo combina, o PC liga: as ventoinhas giram e o RGB acende na cor que a pessoa escolher.
- **Vitrine com fotos reais:** cada peça tem foto grande, detalhes e o crédito de quem fotografou.
- **Compatibilidade em tempo real:** cada peça tem um LED que mostra se está tudo certo, se pede atenção ou se não combina.
- **Motivo explicado:** em vez de só bloquear, o sistema diz o porquê, como "O processador usa soquete AM5 e a placa-mãe é AM4".
- **Lista inteligente:** as peças que não servem aparecem marcadas antes da escolha e podem ser escondidas.
- **Cálculo da fonte:** estima o consumo e recomenda a potência com folga.
- **Link da montagem:** a seleção fica no endereço da página, então dá para recarregar ou mandar para alguém.
- **Minhas montagens:** com uma conta, dá para salvar, abrir, renomear e apagar montagens. O total usa sempre o preço atual e, se uma peça sair do catálogo, o site avisa qual falta. Montar e ver peças continua aberto, sem login.

## Regras de compatibilidade

| Regra | O que confere | Resultado |
|---|---|---|
| Soquete | Processador e placa-mãe usam o mesmo encaixe | Erro |
| BIOS | O chipset é mais antigo que o processador | Aviso |
| Tipo de memória | DDR4 ou DDR5, conforme a placa-mãe | Erro |
| Slots | A quantidade de pentes cabe na placa-mãe | Erro |
| Capacidade | O total de memória respeita o limite da placa-mãe | Erro |
| Fonte | A potência cobre o consumo, com folga | Erro ou aviso |
| Velocidade do SSD | O slot M.2 acompanha a geração PCIe do SSD | Aviso |
| Tamanho da placa-mãe | O formato (ATX, Micro-ATX) cabe no gabinete | Erro |
| Comprimento do vídeo | A placa de vídeo cabe no gabinete | Erro |
| Ventilação | O gabinete tem ventoinha, dele ou de um kit | Aviso |

Cada regra é uma classe que implementa `RegraDeCompatibilidade`. O Spring entrega todas ao `Verificador`, então criar uma regra nova não exige mexer nas que já existem.

> O consumo é uma estimativa: máximo do processador + placa de vídeo + 75 W para o resto. A fonte recomendada soma 40% de folga. Os preços do catálogo são ilustrativos.

## Como rodar

Precisa do **JDK 21**, do **Node.js 22** (ou mais novos) e do **Docker**, que roda o banco PostgreSQL.

**No Windows:** com o Docker Desktop aberto, dê dois cliques em `iniciar.bat`. Ele liga o banco, prepara a tela e abre <http://localhost:8080>.

**Em qualquer sistema:**

```bash
docker compose up -d --wait
cd frontend && npm ci && npm run build && cd ..
./mvnw spring-boot:run "-Dspring-boot.run.profiles=postgres"
```

Para mexer nas telas com atualização automática, use `desenvolver.bat`, que abre em <http://localhost:5173>.

Os dados ficam guardados no Docker mesmo com o projeto desligado. `docker compose stop` desliga o banco.

Sem Docker, `./mvnw spring-boot:run` usa um banco em memória (H2), que se apaga ao fechar. É o mesmo dos testes.

## API

A documentação interativa fica em <http://localhost:8080/swagger-ui.html>.

| Método | Endereço | O que faz |
|---|---|---|
| GET | `/api/pecas?tipo=PROCESSADOR` | Lista as peças, todas ou de um tipo |
| GET | `/api/pecas/{codigo}` | Mostra uma peça |
| GET | `/api/montagem?processador=...&placaMae=...` | Confere a montagem |
| GET | `/api/montagem/opcoes/{tipo}?...` | Diz quais peças de um tipo servem na montagem |
| POST | `/api/conta` | Cria a conta e já entra nela |
| POST | `/api/conta/exclusao` | Apaga a conta e as montagens dela, confirmando a senha |
| GET, POST, DELETE | `/api/sessao` | Diz quem está logado, entra e sai |
| GET, POST | `/api/montagens` | Lista as montagens salvas e salva uma nova |
| GET, PUT, PATCH, DELETE | `/api/montagens/{id}` | Abre, salva por cima, renomeia e apaga |

Os erros saem em português, no formato `application/problem+json`.

## Conta e segurança

- A senha é guardada só como hash BCrypt, e o login usa sessão com cookie `HttpOnly` e `SameSite`.
- O que muda dados exige um token CSRF: a API manda no cookie `MONTADOR_XSRF` e espera de volta no cabeçalho `X-XSRF-TOKEN`.
- Depois de 5 senhas erradas seguidas, o e-mail fica travado por 10 minutos.
- Cada pessoa só acessa as próprias montagens. A de outra responde 404.

| Variável | Para que serve | Padrão |
|---|---|---|
| `PORT` | Porta do site | `8080` |
| `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD` | Banco PostgreSQL | o do Docker |
| `COOKIE_SEGURO` | Com `true`, os cookies só andam por https. Ligue quando publicar o site | `false` |

## Organização

```
montador-pc/
├── src/main/java/com/montadorpc/
│   ├── peca/          catálogo: um tipo de peça por classe
│   ├── montagem/      verificação, com uma classe por regra em regras/
│   ├── conta/         cadastro, login e sessão
│   ├── salvas/        montagens guardadas na conta
│   └── web/           segurança e formato dos erros
├── src/main/resources/db/migration/   tabelas e catálogo inicial (Flyway)
├── frontend/          telas em React, compiladas para dentro do Java
│   ├── src/conta/           login, cadastro e "Minhas montagens"
│   ├── src/montador/cena/   o PC em 3D (Three.js)
│   └── src/fotos/           endereço e crédito das fotos
└── iniciar.bat
```

Testes: `./mvnw test`

## Fotos

As fotos vêm do [Wikimedia Commons](https://commons.wikimedia.org), com licenças livres. O autor e a licença de cada uma aparecem no detalhe da peça e em "Créditos das fotos", no fim da lista, e estão em [`creditos.json`](frontend/src/fotos/creditos.json). As poucas peças sem foto mostram uma imagem feita do modelo 3D, marcada como ilustrativa.

## Próximos passos

- [ ] Importar peças de uma planilha com um script em Python
- [ ] Carrinho e pedidos
- [ ] Painel para gerenciar produtos e estoque

## Autor

Guilherme Velloso, estudante de Engenharia de Software na Universidade de Vassouras.

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/guilhermefrvelloso/)
[![Portfólio](https://img.shields.io/badge/Portfólio-2563EB?style=for-the-badge&logo=vercel&logoColor=white)](https://portfolio-guilhermefevelloso.vercel.app/)
