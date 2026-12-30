package com.montadorpc.conta;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.web.util.HtmlUtils;

/** O texto de cada e-mail. Nenhum tem link: quem recebe digita o código no site que já está aberto. */
final class Cartas {

    /**
     * O nome vem de quem preencheu o cadastro, que pode não ser quem recebe. Só o primeiro entra,
     * e só se for um nome: um endereço de site ali seria propaganda mandada por nós.
     */
    private static final Pattern PRIMEIRO_NOME = Pattern.compile("^([\\p{L}'’-]{1,30})(\\s|$)");

    private static final String IGNORE = "Se não foi você, ignore este e-mail. Sem o código, nada acontece.";

    private Cartas() {
    }

    static Carta comCodigo(ParaQue para, String email, String nome, String codigo) {
        return switch (para) {
            case CADASTRO -> codigo(email, nome, "Seu código para criar a conta", codigo,
                    "Digite este código no Montador de PC para criar a sua conta.");
            case LOGIN -> codigo(email, nome, "Seu código para entrar", codigo,
                    "Digite este código no Montador de PC para confirmar o seu e-mail e entrar.");
            case SENHA -> codigo(email, nome, "Seu código para trocar a senha", codigo,
                    "Digite este código no Montador de PC para escolher uma senha nova.");
            case EMAIL -> codigo(email, nome, "Seu código para trocar o e-mail", codigo,
                    "Digite este código no Montador de PC para usar este e-mail na sua conta.");
        };
    }

    /** Vai no lugar do código quando alguém tenta usar um e-mail que já é de uma conta. */
    static Carta jaTemConta(String email) {
        return montar(email, "Você já tem uma conta", null, null, List.of(
                "Alguém tentou usar este e-mail em uma conta nova do Montador de PC, mas ele já tem uma.",
                "Se foi você, entre com a senha dela. Não lembra? Na tela de entrar, use \"Esqueci minha senha\".",
                "Se não foi você, ignore este e-mail. Nada mudou na sua conta."));
    }

    static Carta semConta(String email) {
        return montar(email, "Este e-mail não tem conta", null, null, List.of(
                "Alguém pediu para trocar a senha deste e-mail no Montador de PC, mas ele não tem uma conta.",
                "Se foi você, veja se usou outro e-mail ou crie uma conta.",
                "Se não foi você, ignore este e-mail."));
    }

    static Carta senhaTrocada(String email, String nome) {
        return montar(email, "Sua senha foi trocada", nome, null, List.of(
                "A senha da sua conta no Montador de PC acabou de ser trocada, e os outros aparelhos saíram da conta.",
                "Se não foi você, use \"Esqueci minha senha\" na tela de entrar agora mesmo."));
    }

    static Carta emailTrocado(String antigo, String nome, String novo) {
        return montar(antigo, "O e-mail da sua conta mudou", nome, null, List.of(
                "Sua conta no Montador de PC passou a usar " + Codigos.mascarar(novo)
                        + ". Este endereço não entra mais nela.",
                "Se não foi você, alguém tem a sua senha. Troque-a em todos os sites em que usa a mesma."));
    }

    private static Carta codigo(String email, String nome, String assunto, String codigo, String pedido) {
        return montar(email, assunto, nome, codigo, List.of(pedido,
                "Ele vale por " + Codigos.VALIDADE.toMinutes() + " minutos e uma vez só. "
                        + "Ninguém do site vai pedir este código a você.", IGNORE));
    }

    private static Carta montar(String para, String assunto, String nome, String codigo, List<String> frases) {
        String ola = primeiroNome(nome) == null ? "Olá!" : "Olá, " + primeiroNome(nome) + "!";
        StringBuilder texto = new StringBuilder(ola).append("\n\n");
        StringBuilder corpo = new StringBuilder(paragrafo(ola));
        for (int i = 0; i < frases.size(); i++) {
            texto.append(frases.get(i)).append("\n\n");
            corpo.append(paragrafo(frases.get(i)));
            if (i == 0 && codigo != null) {
                texto.append("    ").append(codigo).append("\n\n");
                corpo.append("""
                        <p style="margin:28px 0;padding:22px 12px;background:#e6e9e8;border-left:6px solid #007045;\
                        font:700 38px/1.1 Consolas,Menlo,monospace;letter-spacing:.22em;text-align:center;color:#101312">%s</p>
                        """.formatted(codigo));
            }
        }
        texto.append("Montador de PC\n");
        return new Carta(para, assunto + " - Montador de PC", texto.toString(), """
                <!doctype html>
                <html lang="pt-BR">
                <head><meta charset="utf-8"><meta name="color-scheme" content="light"><title>%s</title></head>
                <body style="margin:0;padding:0;background:#e6e9e8">
                <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="background:#e6e9e8">
                <tr><td align="center" style="padding:32px 16px">
                <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="max-width:520px;background:#ffffff">
                <tr><td style="padding:36px 32px;font:400 17px/1.5 Arial,Helvetica,sans-serif;color:#101312">
                <p style="margin:0 0 24px;font-weight:700;font-size:16px;color:#007045">Montador de PC</p>
                <h1 style="margin:0 0 20px;font-size:26px;line-height:1.15">%s</h1>
                %s</td></tr></table>
                </td></tr></table>
                </body>
                </html>
                """.formatted(HtmlUtils.htmlEscape(assunto), HtmlUtils.htmlEscape(assunto), corpo));
    }

    private static String paragrafo(String frase) {
        return "<p style=\"margin:0 0 16px\">" + HtmlUtils.htmlEscape(frase, "UTF-8") + "</p>\n";
    }

    private static String primeiroNome(String nome) {
        var achado = PRIMEIRO_NOME.matcher(nome == null ? "" : nome);
        return achado.find() ? achado.group(1) : null;
    }
}
