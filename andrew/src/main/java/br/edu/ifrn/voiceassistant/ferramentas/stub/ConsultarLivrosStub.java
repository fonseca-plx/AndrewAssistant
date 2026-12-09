package br.edu.ifrn.voiceassistant.ferramentas.stub;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import br.edu.ifrn.voiceassistant.contexto.Sessao;
import br.edu.ifrn.voiceassistant.ferramentas.DefinicoesFerramentas;
import br.edu.ifrn.voiceassistant.ferramentas.Ferramenta;
import br.edu.ifrn.voiceassistant.ferramentas.ToolDefinition;
import br.edu.ifrn.voiceassistant.ferramentas.ToolResult;

/** OP01 sobre a base fixa: busca parcial por título e/ou autor, sem maiúsculas e acentos. */
public final class ConsultarLivrosStub implements Ferramenta {

    static final int MAXIMO_RESULTADOS = 5;

    @Override
    public ToolDefinition definicao() {
        return DefinicoesFerramentas.CONSULTAR_LIVROS_DEF;
    }

    @Override
    public ToolResult executar(Map<String, Object> argumentos, Sessao sessao) {
        String titulo = Argumentos.texto(argumentos, "titulo");
        String autor = Argumentos.texto(argumentos, "autor");
        if (titulo == null && autor == null) {
            return Erros.validacao("PARAMETROS_INSUFICIENTES", Map.of());
        }

        List<BaseFixa.Livro> encontrados = BaseFixa.LIVROS.stream()
                .filter(l -> titulo == null || contem(l.titulo(), titulo))
                .filter(l -> autor == null || contem(l.autor(), autor))
                .toList();

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("total_encontrado", encontrados.size());
        if (encontrados.isEmpty()) {
            return ToolResult.empty(resultado);
        }
        resultado.put("livros", encontrados.stream().limit(MAXIMO_RESULTADOS).map(ConsultarLivrosStub::compacto).toList());
        resultado.put("truncado", encontrados.size() > MAXIMO_RESULTADOS);
        return ToolResult.success(resultado);
    }

    private static boolean contem(String valor, String busca) {
        return Argumentos.normalizar(valor).contains(Argumentos.normalizar(busca));
    }

    private static Map<String, Object> compacto(BaseFixa.Livro livro) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("livro_id", livro.livroId());
        m.put("titulo", livro.titulo());
        m.put("autor", livro.autor());
        m.put("total_exemplares", livro.totalExemplares());
        m.put("exemplares_disponiveis", BaseFixa.exemplaresDisponiveis(livro));
        return m;
    }
}
