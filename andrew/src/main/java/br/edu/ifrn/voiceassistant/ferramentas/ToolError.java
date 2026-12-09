package br.edu.ifrn.voiceassistant.ferramentas;

import java.util.Map;
import java.util.Objects;

/**
 * Erro de uma ferramenta (Arquitetura v1.3, seção 4.5). O código segue o catálogo do Estudo de
 * Caso v0.4 (seção 6); os detalhes são dados para explicar o erro, nunca texto de fala.
 */
public record ToolError(String code, ErrorOrigin origin, boolean recoverable, Map<String, Object> details) {

    public ToolError {
        Objects.requireNonNull(code);
        Objects.requireNonNull(origin);
        details = details == null ? Map.of() : details;
    }
}
