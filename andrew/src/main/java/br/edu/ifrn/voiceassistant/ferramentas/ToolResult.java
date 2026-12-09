package br.edu.ifrn.voiceassistant.ferramentas;

import java.util.Map;
import java.util.Objects;

/**
 * Resultado estruturado de uma ferramenta (Arquitetura v1.3, seção 4.5). Na I0 ficam de fora
 * request_id e metadata, que entram com o Registro de Eventos.
 *
 * @param result dados compactos, na ordem em que devem ser lidos (vazio quando não há)
 * @param error  presente só nos status de erro
 */
public record ToolResult(ToolStatus status, Map<String, Object> result, ToolError error) {

    public ToolResult {
        Objects.requireNonNull(status);
        result = result == null ? Map.of() : result;
    }

    public static ToolResult success(Map<String, Object> result) {
        return new ToolResult(ToolStatus.SUCCESS, result, null);
    }

    public static ToolResult empty(Map<String, Object> result) {
        return new ToolResult(ToolStatus.EMPTY, result, null);
    }

    public static ToolResult error(ToolStatus status, ToolError error) {
        return new ToolResult(status, Map.of(), Objects.requireNonNull(error));
    }
}
