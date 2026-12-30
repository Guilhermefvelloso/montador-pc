package com.montadorpc.web;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.TreeMap;

import com.montadorpc.conta.CampoInvalidoException;
import com.montadorpc.conta.MuitasTentativasException;
import com.montadorpc.conta.SemCorreioException;
import org.apache.catalina.connector.ClientAbortException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.util.UriUtils;

/** Todo erro da API sai daqui, em português e no formato padrão (application/problem+json). */
@RestControllerAdvice
class ErrosDaApi extends ResponseEntityExceptionHandler {

    private static final Map<Integer, String> TITULOS = Map.ofEntries(
            Map.entry(400, "Pedido inválido"),
            Map.entry(401, "Entre na sua conta"),
            Map.entry(403, "Pedido recusado"),
            Map.entry(404, "Não encontrado"),
            Map.entry(405, "Método não aceito"),
            Map.entry(409, "Já existe"),
            Map.entry(410, "O código não vale mais"),
            Map.entry(415, "Formato não aceito"),
            Map.entry(422, "Não deu para usar os dados"),
            Map.entry(429, "Muitas tentativas"),
            Map.entry(500, "Erro no servidor"),
            Map.entry(503, "Indisponível no momento"));

    private final Resource tela;

    ErrosDaApi(@Value("classpath:/static/index.html") Resource tela) {
        this.tela = tela;
    }

    @ExceptionHandler
    ResponseEntity<Object> senhaErrada(BadCredentialsException e, WebRequest pedido) {
        return responder(e, HttpStatus.UNAUTHORIZED, "E-mail ou senha incorretos.", new HttpHeaders(), pedido);
    }

    @ExceptionHandler
    ResponseEntity<Object> semLogin(AuthenticationException e, WebRequest pedido) {
        return responder(e, HttpStatus.UNAUTHORIZED, "Entre na sua conta para continuar.", new HttpHeaders(), pedido);
    }

    /** Na prática é o token CSRF que faltou ou venceu. */
    @ExceptionHandler
    ResponseEntity<Object> recusado(AccessDeniedException e, WebRequest pedido) {
        return responder(e, HttpStatus.FORBIDDEN,
                "Não deu para confirmar que o pedido veio deste site. Recarregue a página e tente de novo.",
                new HttpHeaders(), pedido);
    }

    @ExceptionHandler
    ResponseEntity<Object> muitasTentativas(MuitasTentativasException e, WebRequest pedido) {
        Duration espera = e.getEspera();
        long segundos = Math.max(1, (espera.toMillis() + 999) / 1000);
        long minutos = (segundos + 59) / 60;
        String quanto = segundos < 60 ? segundos + (segundos == 1 ? " segundo" : " segundos")
                : minutos + (minutos == 1 ? " minuto" : " minutos");
        HttpHeaders cabecalhos = new HttpHeaders();
        cabecalhos.set(HttpHeaders.RETRY_AFTER, String.valueOf(segundos));
        return responder(e, HttpStatus.TOO_MANY_REQUESTS,
                "Muitas tentativas seguidas. Espere " + quanto + " e tente de novo.", cabecalhos, pedido);
    }

    @ExceptionHandler
    ResponseEntity<Object> semCorreio(SemCorreioException e, WebRequest pedido) {
        return responder(e, HttpStatus.SERVICE_UNAVAILABLE, e.getMessage(), new HttpHeaders(), pedido);
    }

    @ExceptionHandler
    ResponseEntity<Object> campoInvalido(CampoInvalidoException e, WebRequest pedido) {
        return comCampos(e, Map.of(e.getCampo(), e.getMessage()), new HttpHeaders(), e.getStatus(), pedido);
    }

    /**
     * A pessoa trocou de página antes de a resposta terminar: não é erro, e não há mais para quem responder.
     * Só esta exceção serve de sinal. A mensagem dela ("Broken pipe") também aparece quando é o banco que cai.
     */
    @ExceptionHandler
    void foiEmbora(ClientAbortException e) {
    }

    @ExceptionHandler({Exception.class, AuthenticationServiceException.class})
    ResponseEntity<Object> inesperado(Exception e, WebRequest pedido) {
        logger.error("Erro inesperado em " + pedido.getDescription(false), e);
        return responder(e, HttpStatus.INTERNAL_SERVER_ERROR,
                "Algo deu errado no servidor. Tente de novo daqui a pouco.", new HttpHeaders(), pedido);
    }

    /** Os campos vão também separados, para a tela mostrar cada erro no lugar certo. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
            HttpHeaders cabecalhos, HttpStatusCode status, WebRequest pedido) {
        Map<String, String> campos = new TreeMap<>(); // sempre na mesma ordem
        e.getBindingResult().getFieldErrors().forEach(erro -> campos.putIfAbsent(erro.getField(),
                erro.isBindingFailure() ? "O valor de \"" + erro.getField() + "\" não é válido."
                        : erro.getDefaultMessage()));
        return comCampos(e, campos, cabecalhos, status, pedido);
    }

    private ResponseEntity<Object> comCampos(Exception e, Map<String, String> campos, HttpHeaders cabecalhos,
            HttpStatusCode status, WebRequest pedido) {
        ProblemDetail corpo = ProblemDetail.forStatusAndDetail(status, String.join(" ", campos.values()));
        corpo.setProperty("campos", campos);
        return handleExceptionInternal(e, corpo, cabecalhos, status, pedido);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException e, HttpHeaders cabecalhos,
            HttpStatusCode status, WebRequest pedido) {
        String nome = e instanceof MethodArgumentTypeMismatchException m ? m.getName() : e.getPropertyName();
        return responder(e, status, "\"%s\" não é um valor válido para \"%s\".".formatted(e.getValue(), nome),
                cabecalhos, pedido);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e,
            HttpHeaders cabecalhos, HttpStatusCode status, WebRequest pedido) {
        return responder(e, status, "Não deu para ler os dados enviados. Eles precisam ser um JSON válido.",
                cabecalhos, pedido);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException e,
            HttpHeaders cabecalhos, HttpStatusCode status, WebRequest pedido) {
        return responder(e, status, "Mande os dados em JSON (application/json).", cabecalhos, pedido);
    }

    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException e,
            HttpHeaders cabecalhos, HttpStatusCode status, WebRequest pedido) {
        return responder(e, status, "Este endereço não aceita " + e.getMethod() + ".", cabecalhos, pedido);
    }

    /** Quem digitou um endereço errado no navegador vê a tela "não encontrada" do site, também com 404. */
    @Override
    protected ResponseEntity<Object> handleNoResourceFoundException(NoResourceFoundException e,
            HttpHeaders cabecalhos, HttpStatusCode status, WebRequest pedido) {
        String uri = ((ServletWebRequest) pedido).getRequest().getRequestURI();
        String caminho = UriUtils.decode(uri, StandardCharsets.UTF_8);
        if (Paginas.pediuUmaTela(caminho, pedido) && tela.exists()) {
            naoGuardar(pedido);
            return ResponseEntity.status(status).contentType(MediaType.TEXT_HTML).body(tela);
        }
        return responder(e, status, "O endereço \"" + caminho + "\" não existe.", cabecalhos, pedido);
    }

    private ResponseEntity<Object> responder(Exception e, HttpStatusCode status, String detalhe,
            HttpHeaders cabecalhos, WebRequest pedido) {
        return handleExceptionInternal(e, ProblemDetail.forStatusAndDetail(status, detalhe), cabecalhos, status, pedido);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object corpo, HttpHeaders cabecalhos,
            HttpStatusCode status, WebRequest pedido) {
        naoGuardar(pedido);
        ResponseEntity<Object> resposta = super.handleExceptionInternal(e, corpo, cabecalhos, status, pedido);
        if (resposta != null && resposta.getBody() instanceof ProblemDetail problema) {
            problema.setTitle(TITULOS.getOrDefault(status.value(), "Erro " + status.value()));
        }
        return resposta;
    }

    private static void naoGuardar(WebRequest pedido) {
        if (pedido instanceof ServletWebRequest web && web.getResponse() != null) {
            LeituraPublica.naoGuardar(web.getResponse());
        }
    }
}
