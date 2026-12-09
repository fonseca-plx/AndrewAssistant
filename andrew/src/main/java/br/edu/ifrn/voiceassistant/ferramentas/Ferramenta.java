package br.edu.ifrn.voiceassistant.ferramentas;

import java.util.Map;

import br.edu.ifrn.voiceassistant.contexto.Sessao;

/** Interface uniforme de execução de uma ferramenta, chamada só pelo Orquestrador. */
public interface Ferramenta {

    ToolDefinition definicao();

    /**
     * Executa a ferramenta.
     *
     * @param argumentos argumentos propostos pelo modelo, já convertidos de JSON
     * @param sessao     sessão do usuário; a identidade vem daqui, nunca dos argumentos
     */
    ToolResult executar(Map<String, Object> argumentos, Sessao sessao);

    default String id() {
        return definicao().id();
    }
}
