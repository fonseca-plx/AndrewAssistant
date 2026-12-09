package br.edu.ifrn.voiceassistant.contexto;

import java.util.Objects;

/**
 * Sessão da conversa. A identidade do usuário é simulada (Estudo de Caso, P03) e nunca vem da
 * fala nem do modelo.
 */
public record Sessao(String usuarioId) {

    public Sessao {
        Objects.requireNonNull(usuarioId);
    }
}
