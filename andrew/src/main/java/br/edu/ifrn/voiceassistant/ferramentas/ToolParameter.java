package br.edu.ifrn.voiceassistant.ferramentas;

import java.util.List;
import java.util.Objects;

/**
 * Parâmetro de uma ferramenta. Todos os parâmetros do estudo de caso são texto.
 *
 * @param name          nome visto pelo modelo
 * @param description   tipo, formato com exemplo e obrigatoriedade, em pt-BR
 * @param required      se é obrigatório
 * @param allowedValues valores permitidos (vazio quando livre)
 */
public record ToolParameter(String name, String description, boolean required, List<String> allowedValues) {

    public ToolParameter {
        Objects.requireNonNull(name);
        Objects.requireNonNull(description);
        allowedValues = List.copyOf(allowedValues);
    }

    public static ToolParameter texto(String name, String description, boolean required) {
        return new ToolParameter(name, description, required, List.of());
    }
}
