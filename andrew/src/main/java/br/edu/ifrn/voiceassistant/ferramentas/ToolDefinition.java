package br.edu.ifrn.voiceassistant.ferramentas;

import java.util.List;
import java.util.Objects;

/**
 * Definição de uma ferramenta (Arquitetura v1.3, seção 4.1). Na I0 ficam de fora result_schema,
 * error_catalog e timeout. A identidade do usuário nunca é parâmetro: vem da sessão.
 */
public record ToolDefinition(String id, String description, List<ToolParameter> parameters,
                             SideEffect sideEffect, boolean requiresConfirmation) {

    public ToolDefinition {
        Objects.requireNonNull(id);
        Objects.requireNonNull(description);
        Objects.requireNonNull(sideEffect);
        parameters = List.copyOf(parameters);
    }
}
