package com.montadorpc.conta;

import static com.montadorpc.Navegador.SENHA;
import static com.montadorpc.Navegador.emailNovo;
import static com.montadorpc.conta.CarteiroDeMentira.cartasPara;
import static com.montadorpc.conta.CarteiroDeMentira.codigoPara;
import static com.montadorpc.conta.CarteiroDeMentira.ultimaPara;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.montadorpc.Navegador;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** O código do e-mail: criar conta, confirmar conta antiga e recuperar a senha. */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class CodigoNoEmailTest {

    private static final String OUTRA_SENHA = "outra-senha-456";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate banco;

    @Autowired
    private Codigos codigos;

    private Navegador ana;
    private String email;

    @BeforeEach
    void abrirNavegador() {
        banco.update("delete from limites");
        ana = new Navegador(mvc);
        email = emailNovo();
    }

    @AfterEach
    void religarOCorreio() {
        banco.update("delete from limites");
        CarteiroDeMentira.semVariaveis = false;
        CarteiroDeMentira.foraDoAr = false;
    }

    // ---------- criar conta

    @Test
    void aContaSoNasceDepoisDoCodigoCerto() throws Exception {
        ana.pedirConta("Ana Lima", email, SENHA)
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.conta").value(nullValue()))
                .andExpect(jsonPath("$.codigo.para").value("CADASTRO"))
                .andExpect(jsonPath("$.codigo.email").value("p***@teste.com"))
                .andExpect(jsonPath("$.codigo.reenviarEm").value(60));
        assertThat(contas()).isZero();
        ana.get("/api/montagens").andExpect(status().isUnauthorized());
        new Navegador(mvc).entrar(email, SENHA).andExpect(status().isUnauthorized());
        // recarregar a página não perde a tela do código
        ana.get("/api/sessao").andExpect(jsonPath("$.codigo.para").value("CADASTRO"));

        ana.confirmar(codigoPara(email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conta.email").value(email))
                .andExpect(jsonPath("$.codigo").value(nullValue()));

        assertThat(contas()).isEqualTo(1);
        ana.get("/api/montagens").andExpect(status().isOk());
        new Navegador(mvc).entrar(email, SENHA).andExpect(jsonPath("$.conta.email").value(email));
        assertThat(banco.queryForObject("select count(*) from codigos where email = ?", Integer.class, email)).isZero();
    }

    @Test
    void oBancoNaoGuardaOCodigoNemASenha() throws Exception {
        ana.pedirConta("Ana", email, SENHA);

        Map<String, Object> linha = banco.queryForMap("select * from codigos where email = ?", email);

        assertThat(linha.get("resumo").toString()).matches("[0-9a-f]{64}");
        assertThat(linha.get("senha_hash").toString()).startsWith("$2a$");
        assertThat(linha.toString()).doesNotContain(codigoPara(email), SENHA);
    }

    @Test
    void codigoErradoDizQuantasTentativasRestam() throws Exception {
        ana.pedirConta("Ana", email, SENHA);

        ana.confirmar(errado()).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.campos.codigo").value("Código errado. Você ainda tem 4 tentativas."));
        for (String formato : new String[] {"", "12345", "1234567", "12a456"}) { // nem gasta tentativa
            ana.confirmar(formato).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.codigo").value("Digite os 6 números do código."));
        }
        ana.confirmar(errado()).andExpect(jsonPath("$.campos.codigo", containsString("3 tentativas")));

        ana.confirmar(codigoPara(email)).andExpect(status().isOk());
    }

    @Test
    void cincoErrosInvalidamOCodigo() throws Exception {
        ana.pedirConta("Ana", email, SENHA);
        for (int i = 1; i < Codigos.ERROS; i++) {
            ana.confirmar(errado()).andExpect(status().isUnprocessableContent());
        }
        ana.confirmar(errado()).andExpect(status().isGone())
                .andExpect(jsonPath("$.detail", containsString("parou de valer")));

        ana.confirmar(codigoPara(email)).andExpect(status().isGone());
        assertThat(contas()).isZero();
    }

    @Test
    void errosAoMesmoTempoNaoFuramOLimite() throws Exception {
        ana.pedirConta("Ana", email, SENHA);
        String certo = codigoPara(email);
        String errado = errado();

        List<Integer> respostas = aoMesmoTempo(20, () -> ana.confirmar(errado).andReturn().getResponse().getStatus());

        // só 5 chegam a ser comparadas; das 5, quem lê a contagem depois das outras já ouve que ele parou de valer
        assertThat(respostas).allMatch(s -> s == 422 || s == 410);
        assertThat(respostas.stream().filter(s -> s == 422)).hasSizeLessThan(Codigos.ERROS);
        assertThat(banco.queryForObject("select erros from codigos where email = ?", Integer.class, email))
                .isEqualTo(Codigos.ERROS);
        ana.confirmar(certo).andExpect(status().isGone());
    }

    @Test
    void oCodigoCertoValeUmaVezSoMesmoAoMesmoTempo() throws Exception {
        ana.pedirConta("Ana", email, SENHA);
        String certo = codigoPara(email);
        String sessao = ana.idDaSessao();

        List<Integer> respostas = aoMesmoTempo(4, () -> {
            Navegador aba = new Navegador(mvc);
            aba.usarSessao(sessao);
            return aba.confirmar(certo).andReturn().getResponse().getStatus();
        });

        assertThat(respostas.stream().filter(s -> s == 200)).hasSize(1);
        assertThat(contas()).isEqualTo(1);

        Navegador depois = new Navegador(mvc);
        depois.confirmar(certo).andExpect(status().isNotFound());
    }

    @Test
    void codigoVencidoNaoPassaMasDaParaPedirOutro() throws Exception {
        ana.pedirConta("Ana", email, SENHA);
        String vencido = codigoPara(email);
        passar(Codigos.VALIDADE);

        ana.confirmar(vencido).andExpect(status().isGone())
                .andExpect(jsonPath("$.title").value("O código não vale mais"))
                .andExpect(jsonPath("$.detail").value("Esse código não vale mais. Peça outro."));

        ana.post("/api/codigo", null).andExpect(status().isOk());
        ana.confirmar(codigoPara(email)).andExpect(status().isOk());
    }

    @Test
    void outroNavegadorNaoUsaOCodigo() throws Exception {
        ana.pedirConta("Ana", email, SENHA);
        String certo = codigoPara(email);
        Navegador outro = new Navegador(mvc);

        outro.confirmar(certo).andExpect(status().isNotFound());
        outro.pedirConta("Outra", emailNovo(), SENHA);
        outro.confirmar(certo).andExpect(status().isUnprocessableContent());

        ana.confirmar(certo).andExpect(status().isOk());
    }

    @Test
    void reenviarEspera60SegundosEInvalidaOAnterior() throws Exception {
        ana.pedirConta("Ana", email, SENHA);
        String primeiro = codigoPara(email);

        ana.post("/api/codigo", null).andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.detail", containsString("Espere")));
        assertThat(cartasPara(email)).hasSize(1);

        passar(LimiteDeEnvios.ESPERA);
        ana.confirmar(errado());
        ana.post("/api/codigo", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo.reenviarEm").value(60));
        String segundo = codigoPara(email);

        if (!segundo.equals(primeiro)) { // uma vez em um milhão são iguais
            ana.confirmar(primeiro).andExpect(jsonPath("$.campos.codigo", containsString("4 tentativas")));
        }
        ana.confirmar(segundo).andExpect(status().isOk());
    }

    @Test
    void corrigirASenhaLogoDepoisNaoMandaOutroEmail() throws Exception {
        ana.pedirConta("Ana", email, SENHA);
        ana.pedirConta("Ana Lima", email, OUTRA_SENHA).andExpect(status().isAccepted());
        assertThat(cartasPara(email)).hasSize(1);

        ana.confirmar(codigoPara(email)).andExpect(jsonPath("$.conta.nome").value("Ana Lima"));
        new Navegador(mvc).entrar(email, OUTRA_SENHA).andExpect(jsonPath("$.conta.email").value(email));
    }

    @Test
    void trocarOEmailDesisteDoCodigoAnterior() throws Exception {
        ana.pedirConta("Ana", email, SENHA);
        ana.delete("/api/codigo").andExpect(status().isNoContent());

        ana.get("/api/sessao").andExpect(jsonPath("$.codigo").value(nullValue()));
        ana.confirmar(codigoPara(email)).andExpect(status().isNotFound());
        assertThat(banco.queryForObject("select count(*) from codigos where email = ?", Integer.class, email)).isZero();
    }

    /** Quem manda o endereço não descobre nada; quem é dono da caixa fica sabendo. */
    @Test
    void emailQueJaTemContaRespondeIgual() throws Exception {
        String repetido = new Navegador(mvc).comConta();
        passar(LimiteDeEnvios.ESPERA);

        String comConta = ana.pedirConta("Ana", repetido.toUpperCase(), SENHA).andExpect(status().isAccepted())
                .andReturn().getResponse().getContentAsString();
        String semConta = new Navegador(mvc).pedirConta("Ana", email, SENHA).andExpect(status().isAccepted())
                .andReturn().getResponse().getContentAsString();

        assertThat(comConta).isEqualTo(semConta);
        assertThat(ultimaPara(repetido).texto()).contains("já tem uma", "Esqueci minha senha");
        assertThat(codigoPara(repetido)).isNull();
        // e os erros também são iguais, até o fim
        for (int i = 1; i < Codigos.ERROS; i++) {
            ana.confirmar("000000").andExpect(status().isUnprocessableContent());
        }
        ana.confirmar("000000").andExpect(status().isGone());
        passar(LimiteDeEnvios.ESPERA);
        ana.post("/api/codigo", null).andExpect(status().isOk());
        assertThat(codigoPara(repetido)).isNull();
    }

    @Test
    void doisCadastrosDoMesmoEmailSoCriamUmaConta() throws Exception {
        ana.pedirConta("Ana", email, SENHA);
        String daAna = codigoPara(email);
        Navegador outro = new Navegador(mvc);
        outro.pedirConta("Outra", email, OUTRA_SENHA).andExpect(status().isTooManyRequests());
        passar(LimiteDeEnvios.ESPERA);
        outro.pedirConta("Outra", email, OUTRA_SENHA).andExpect(status().isAccepted());
        String doOutro = codigoPara(email);

        ana.confirmar(daAna).andExpect(status().isOk());
        outro.confirmar(doOutro).andExpect(status().isConflict());

        assertThat(contas()).isEqualTo(1);
        new Navegador(mvc).entrar(email, SENHA).andExpect(jsonPath("$.conta.nome").value("Ana"));
    }

    @Test
    void cadaEmailRecebeNoMaximo5PorHora() throws Exception {
        ana.pedirConta("Ana", email, SENHA);
        for (int i = 1; i < LimiteDeEnvios.POR_EMAIL; i++) {
            passar(LimiteDeEnvios.ESPERA);
            ana.post("/api/codigo", null).andExpect(status().isOk());
        }
        passar(LimiteDeEnvios.ESPERA);
        ana.post("/api/codigo", null).andExpect(status().isTooManyRequests());
        assertThat(cartasPara(email)).hasSize(LimiteDeEnvios.POR_EMAIL);
    }

    @Test
    void oSiteInteiroParaAntesDoLimiteDoGmail() throws Exception {
        assertThat(2 * (LimiteDeEnvios.CODIGOS_POR_DIA + LimiteDeEnvios.AVISOS_POR_DIA)).isLessThan(500);
        ana.pedirConta("Ana", email, SENHA);
        banco.update("update limites set vezes = ? where vezes = 1 and ate > ?", LimiteDeEnvios.CODIGOS_POR_DIA,
                OffsetDateTime.now().plusHours(23)); // só o do site inteiro dura um dia

        new Navegador(mvc).pedirConta("Bia", emailNovo(), SENHA)
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail", containsString("amanhã")));
    }

    @Test
    void pedidosEsquecidosSaemDoBanco() throws Exception {
        ana.pedirConta("Ana", email, SENHA);
        passar(Codigos.GUARDADO);
        codigos.apagarVencidos();

        assertThat(banco.queryForObject("select count(*) from codigos where email = ?", Integer.class, email)).isZero();
        ana.get("/api/sessao").andExpect(jsonPath("$.codigo").value(nullValue()));
    }

    // ---------- quando o e-mail não sai

    @Test
    void semAsVariaveisOCadastroFechaEORestoFunciona() throws Exception {
        String comConta = new Navegador(mvc).comConta();
        CarteiroDeMentira.semVariaveis = true;

        ana.get("/api/sessao").andExpect(jsonPath("$.cadastro").value(false));
        ana.pedirConta("Ana", email, SENHA).andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value("Indisponível no momento"))
                .andExpect(jsonPath("$.detail", containsString("Criar conta está indisponível")));
        ana.post("/api/senha/codigo", "{\"email\": \"%s\"}".formatted(comConta))
                .andExpect(status().isServiceUnavailable());
        assertThat(contas()).isZero();

        ana.entrar(comConta, SENHA).andExpect(jsonPath("$.conta.email").value(comConta));
        ana.get("/api/montagens").andExpect(status().isOk());
        ana.get("/api/pecas").andExpect(status().isOk());
    }

    @Test
    void seOEmailNaoSaiNadaFicaGuardadoEDaParaTentarNaHora() throws Exception {
        CarteiroDeMentira.foraDoAr = true;
        ana.pedirConta("Ana", email, SENHA).andExpect(status().isServiceUnavailable());
        assertThat(banco.queryForObject("select count(*) from codigos where email = ?", Integer.class, email)).isZero();

        CarteiroDeMentira.foraDoAr = false;
        ana.pedirConta("Ana", email, SENHA).andExpect(status().isAccepted());
        ana.confirmar(codigoPara(email)).andExpect(status().isOk());
    }

    // ---------- contas de antes dos códigos

    @Test
    void contaAntigaEntraComASenhaDe8EConfirmaOEmail() throws Exception {
        contaAntiga("12345678");

        ana.entrar(email, "12345678").andExpect(status().isOk())
                .andExpect(jsonPath("$.conta").value(nullValue()))
                .andExpect(jsonPath("$.codigo.para").value("LOGIN"));
        ana.get("/api/montagens").andExpect(status().isUnauthorized());
        new Navegador(mvc).entrar(email, "errada-1").andExpect(status().isUnauthorized());

        ana.confirmar(codigoPara(email)).andExpect(jsonPath("$.conta.nome").value("Antiga"));
        ana.get("/api/montagens").andExpect(jsonPath("$[0].nome").value("PC antigo"));

        // da segunda vez entra direto
        new Navegador(mvc).entrar(email, "12345678").andExpect(jsonPath("$.conta.email").value(email));
        assertThat(cartasPara(email)).hasSize(1);
    }

    // ---------- esqueci minha senha

    @Test
    void trocarASenhaEsquecidaFechaTodasAsSessoesEAvisa() throws Exception {
        email = ana.comConta();
        Navegador outro = new Navegador(mvc);
        outro.entrar(email, SENHA);
        Navegador esqueceu = new Navegador(mvc);

        esquecer(esqueceu, email).andExpect(jsonPath("$.codigo.para").value("SENHA"));
        senhaNova(esqueceu, errado(), OUTRA_SENHA).andExpect(status().isUnprocessableContent());
        String certo = codigoPara(email);
        // senha recusada não gasta o código
        senhaNova(esqueceu, certo, VazadasDeMentira.VAZADA).andExpect(status().isBadRequest());
        senhaNova(esqueceu, certo, "curta").andExpect(jsonPath("$.campos.senha", containsString("12 caracteres")));
        senhaNova(esqueceu, certo, OUTRA_SENHA).andExpect(status().isNoContent());

        for (Navegador antigo : List.of(ana, outro, esqueceu)) {
            antigo.get("/api/sessao").andExpect(jsonPath("$.conta").value(nullValue()));
        }
        assertThat(ultimaPara(email).assunto()).contains("Sua senha foi trocada");
        senhaNova(esqueceu, certo, "mais-uma-senha-789").andExpect(status().isNotFound());
        new Navegador(mvc).entrar(email, SENHA).andExpect(status().isUnauthorized());
        new Navegador(mvc).entrar(email, OUTRA_SENHA).andExpect(jsonPath("$.conta.email").value(email));
    }

    @Test
    void recuperarRespondeIgualSemConta() throws Exception {
        String comConta = new Navegador(mvc).comConta();

        String respostaCom = esquecer(ana, comConta).andReturn().getResponse().getContentAsString();
        Navegador bia = new Navegador(mvc);
        String respostaSem = esquecer(bia, email).andReturn().getResponse().getContentAsString();

        assertThat(respostaSem).isEqualTo(respostaCom);
        assertThat(codigoPara(email)).isNull();
        assertThat(ultimaPara(email).texto()).contains("não tem uma conta");
        String erroCom = senhaNova(ana, errado(comConta), OUTRA_SENHA).andReturn().getResponse().getContentAsString();
        String erroSem = senhaNova(bia, "123456", OUTRA_SENHA).andReturn().getResponse().getContentAsString();
        assertThat(erroSem).isEqualTo(erroCom);
    }

    @Test
    void aTravaDeSenhasErradasNaoImpedeRecuperar() throws Exception {
        email = ana.comConta();
        Navegador outro = new Navegador(mvc);
        for (int i = 0; i <= LimiteDeTentativas.MAXIMO; i++) {
            outro.entrar(email, "errada-" + i);
        }
        outro.entrar(email, SENHA).andExpect(status().isTooManyRequests());

        esquecer(outro, email);
        senhaNova(outro, codigoPara(email), OUTRA_SENHA).andExpect(status().isNoContent());
        outro.entrar(email, OUTRA_SENHA).andExpect(jsonPath("$.conta.email").value(email));
    }

    /** Alguém criou a conta antiga com o e-mail de outra pessoa: quem prova que é dono fica com ela só para si. */
    @Test
    void recuperarContaAntigaConfirmaOEmailEDerrubaOQueEstavaEmAndamento() throws Exception {
        contaAntiga("12345678");
        ana.entrar(email, "12345678");
        String codigoDeLogin = codigoPara(email);

        Navegador dono = new Navegador(mvc);
        esquecer(dono, email);
        senhaNova(dono, codigoPara(email), OUTRA_SENHA).andExpect(status().isNoContent());

        ana.confirmar(codigoDeLogin).andExpect(status().isNotFound());
        dono.entrar(email, OUTRA_SENHA).andExpect(jsonPath("$.conta.email").value(email));
    }

    @Test
    void umCodigoNaoServeParaOutraCoisa() throws Exception {
        email = ana.comConta();
        Navegador outro = new Navegador(mvc);
        esquecer(outro, email);
        outro.confirmar(codigoPara(email)).andExpect(status().isNotFound());

        String novo = emailNovo();
        outro.pedirConta("Bia", novo, SENHA);
        senhaNova(outro, codigoPara(novo), OUTRA_SENHA).andExpect(status().isNotFound());
    }

    // ---------- o que sai para fora

    @Test
    void oRegistroDoServidorNaoTemEmailCodigoNemSenha(CapturedOutput saida) throws Exception {
        ana.pedirConta("Ana", email, SENHA);
        String codigo = codigoPara(email);
        ana.confirmar(errado());
        ana.pedirConta("Ana", "invalido-" + email.replace("@", " "), SENHA);
        ana.confirmar(codigo);
        new Navegador(mvc).pedirConta("Ana", email, SENHA);
        esquecer(ana, email);
        String deSenha = codigoPara(email);
        CarteiroDeMentira.foraDoAr = true; // o aviso não sai, e isso é registrado
        senhaNova(ana, deSenha, OUTRA_SENHA).andExpect(status().isNoContent());

        assertThat(saida.getAll()).contains("p***@teste.com")
                .doesNotContain(email, email.split("@")[0], codigo, deSenha, SENHA, OUTRA_SENHA, "$2a$");
    }

    private static ResultActions esquecer(Navegador navegador, String deQuem) throws Exception {
        return navegador.post("/api/senha/codigo", "{\"email\": \"%s\"}".formatted(deQuem))
                .andExpect(status().isAccepted());
    }

    private static ResultActions senhaNova(Navegador navegador, String codigo, String senha) throws Exception {
        return navegador.post("/api/senha", "{\"codigo\": \"%s\", \"senha\": \"%s\"}".formatted(codigo, senha));
    }

    private void contaAntiga(String senha) {
        banco.update("insert into usuarios (nome, email, senha_hash, criado_em) values (?, ?, ?, ?)", "Antiga", email,
                new BCryptPasswordEncoder().encode(senha), OffsetDateTime.now());
        banco.update("""
                insert into montagens_salvas (usuario_id, nome, kits, processador, criada_em, atualizada_em)
                select id, 'PC antigo', 1, 'ryzen-5-7600', criado_em, criado_em from usuarios where email = ?""", email);
    }

    /** Em vez de esperar, empurra para trás o que o banco guardou. */
    private void passar(Duration pedido) {
        Duration tempo = pedido.plusSeconds(1); // o relógio do Windows anda aos saltos
        for (Map<String, Object> linha : banco.queryForList("select id, enviado_em from codigos")) {
            banco.update("update codigos set enviado_em = ? where id = ?",
                    data(linha.get("enviado_em")).minus(tempo), linha.get("id"));
        }
        for (Map<String, Object> linha : banco.queryForList("select chave, ate from limites")) {
            banco.update("update limites set ate = ? where chave = ?", data(linha.get("ate")).minus(tempo),
                    linha.get("chave"));
        }
    }

    private static OffsetDateTime data(Object valor) {
        return valor instanceof OffsetDateTime d ? d
                : ((Timestamp) valor).toInstant().atOffset(ZoneOffset.UTC);
    }

    private Integer contas() {
        return banco.queryForObject("select count(*) from usuarios where email = ?", Integer.class, email);
    }

    private String errado() {
        return errado(email);
    }

    private static String errado(String deQuem) {
        return "111111".equals(codigoPara(deQuem)) ? "222222" : "111111";
    }

    private static <T> List<T> aoMesmoTempo(int quantos, Callable<T> pedido) throws Exception {
        try (ExecutorService robos = Executors.newFixedThreadPool(quantos)) {
            List<T> respostas = new ArrayList<>();
            for (Future<T> resposta : robos.invokeAll(Collections.nCopies(quantos, pedido))) {
                respostas.add(resposta.get());
            }
            return respostas;
        }
    }
}
