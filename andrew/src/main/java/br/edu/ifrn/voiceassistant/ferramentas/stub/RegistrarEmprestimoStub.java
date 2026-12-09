package br.edu.ifrn.voiceassistant.ferramentas.stub;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import br.edu.ifrn.voiceassistant.contexto.Sessao;
import br.edu.ifrn.voiceassistant.ferramentas.DefinicoesFerramentas;
import br.edu.ifrn.voiceassistant.ferramentas.Ferramenta;
import br.edu.ifrn.voiceassistant.ferramentas.ToolDefinition;
import br.edu.ifrn.voiceassistant.ferramentas.ToolResult;

/**
 * OP03 com resposta fixa de sucesso (como no CT-07), sem alterar a base. Só verifica se o livro
 * existe, para nunca confirmar o empréstimo de um identificador inventado. As regras RN02 a RN05
 * são da I1.
 */
public final class RegistrarEmprestimoStub implements Ferramenta {

    @Override
    public ToolDefinition definicao() {
        return DefinicoesFerramentas.REGISTRAR_EMPRESTIMO_DEF;
    }

    @Override
    public ToolResult executar(Map<String, Object> argumentos, Sessao sessao) {
        String livroId = Argumentos.texto(argumentos, "livro_id");
        if (livroId == null) {
            return Erros.validacao("PARAMETRO_INVALIDO", Map.of("campo", "livro_id"));
        }
        Optional<BaseFixa.Livro> livro = BaseFixa.livro(livroId);
        if (livro.isEmpty()) {
            return Erros.validacao("LIVRO_NAO_ENCONTRADO", Map.of());
        }

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("emprestimo_id", BaseFixa.PROXIMO_EMPRESTIMO_ID);
        resultado.put("livro_id", livroId);
        resultado.put("titulo", livro.get().titulo());
        resultado.put("data_emprestimo", BaseFixa.HOJE.toString());
        resultado.put("data_prevista_devolucao", BaseFixa.HOJE.plusDays(BaseFixa.PRAZO_DIAS).toString());
        resultado.put("emprestimos_ativos", BaseFixa.emprestimosAtivos(sessao.usuarioId()) + 1);
        return ToolResult.success(resultado);
    }
}
