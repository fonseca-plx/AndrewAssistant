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
 * OP04 com resposta de sucesso calculada da base fixa (como no CT-12), sem alterar a base. Só
 * verifica se o empréstimo existe, é do usuário da sessão (RN08) e está ativo.
 */
public final class RegistrarDevolucaoStub implements Ferramenta {

    @Override
    public ToolDefinition definicao() {
        return DefinicoesFerramentas.REGISTRAR_DEVOLUCAO_DEF;
    }

    @Override
    public ToolResult executar(Map<String, Object> argumentos, Sessao sessao) {
        String emprestimoId = Argumentos.texto(argumentos, "emprestimo_id");
        if (emprestimoId == null) {
            return Erros.validacao("PARAMETRO_INVALIDO", Map.of("campo", "emprestimo_id"));
        }
        Optional<BaseFixa.Emprestimo> encontrado = BaseFixa.emprestimo(emprestimoId)
                .filter(e -> e.usuarioId().equals(sessao.usuarioId()));
        if (encontrado.isEmpty()) {
            // Inexistente ou de outro usuário, sem distinguir os dois casos (OP04).
            return Erros.validacao("EMPRESTIMO_NAO_ENCONTRADO", Map.of());
        }
        BaseFixa.Emprestimo e = encontrado.get();
        if (!e.ativo()) {
            return Erros.recusa("EMPRESTIMO_JA_DEVOLVIDO", Map.of("data_devolucao", e.dataDevolucao().toString()));
        }

        long diasDeAtraso = BaseFixa.diasDeAtraso(e, BaseFixa.HOJE);
        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("emprestimo_id", e.emprestimoId());
        resultado.put("livro_id", e.livroId());
        resultado.put("titulo", BaseFixa.livro(e.livroId()).map(BaseFixa.Livro::titulo).orElseThrow());
        resultado.put("data_devolucao", BaseFixa.HOJE.toString());
        resultado.put("em_atraso", diasDeAtraso > 0);
        resultado.put("dias_de_atraso", diasDeAtraso);
        resultado.put("novo_emprestimo_liberado_em", BaseFixa.HOJE.plusDays(BaseFixa.CARENCIA_DIAS).toString());
        return ToolResult.success(resultado);
    }
}
