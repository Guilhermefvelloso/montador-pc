package com.montadorpc.conta;

/** Um e-mail pronto. O texto puro vai junto do HTML, para quem não vê o formatado. */
record Carta(String para, String assunto, String texto, String html) {
}
