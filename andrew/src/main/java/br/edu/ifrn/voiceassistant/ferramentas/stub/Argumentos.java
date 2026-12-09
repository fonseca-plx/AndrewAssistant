package br.edu.ifrn.voiceassistant.ferramentas.stub;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;

/** Leitura dos argumentos e normalização de texto para a busca dos stubs. */
final class Argumentos {

    private Argumentos() {
    }

    /** Texto do argumento sem espaços nas pontas, ou null se ausente ou em branco. */
    static String texto(Map<String, Object> argumentos, String nome) {
        Object valor = argumentos == null ? null : argumentos.get(nome);
        if (valor == null) {
            return null;
        }
        String texto = valor.toString().strip();
        return texto.isEmpty() ? null : texto;
    }

    /** Minúsculas e sem acentos, para a correspondência parcial da OP01. */
    static String normalizar(String texto) {
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").strip();
    }
}
