package br.edu.ifrn.voiceassistant.ferramentas.stub;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

import br.edu.ifrn.voiceassistant.contexto.Sessao;
import br.edu.ifrn.voiceassistant.ferramentas.DefinicoesFerramentas;
import br.edu.ifrn.voiceassistant.ferramentas.Ferramenta;
import br.edu.ifrn.voiceassistant.ferramentas.ToolDefinition;
import br.edu.ifrn.voiceassistant.ferramentas.ToolResult;

/** OP02 sobre a base fixa: empréstimos do usuário da sessão (RN08). */
public final class ConsultarEmprestimosStub implements Ferramenta {

    @Override
    public ToolDefinition definicao() {
        return DefinicoesFerramentas.CONSULTAR_EMPRESTIMOS_DEF;
    }

    @Override
    public ToolResult executar(Map<String, Object> argumentos, Sessao sessao) {
        String situacao = Argumentos.texto(argumentos, "situacao");
        situacao = situacao == null ? "ATIVOS" : situacao.toUpperCase(Locale.ROOT);
        if (!DefinicoesFerramentas.SITUACOES.contains(situacao)) {
            return Erros.validacao("PARAMETRO_INVALIDO", Map.of("campo", "situacao"));
        }

        Predicate<BaseFixa.Emprestimo> filtro = switch (situacao) {
            case "ATIVOS" -> BaseFixa.Emprestimo::ativo;
            case "DEVOLVIDOS" -> e -> !e.ativo();
            default -> e -> true;
        };
        List<Map<String, Object>> emprestimos = BaseFixa.EMPRESTIMOS.stream()
                .filter(e -> e.usuarioId().equals(sessao.usuarioId()))
                .filter(filtro)
                .map(ConsultarEmprestimosStub::compacto)
                .toList();

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("emprestimos_ativos", BaseFixa.emprestimosAtivos(sessao.usuarioId()));
        resultado.put("limite_emprestimos", BaseFixa.LIMITE_EMPRESTIMOS);
        resultado.put("emprestimos", emprestimos);
        return emprestimos.isEmpty() ? ToolResult.empty(resultado) : ToolResult.success(resultado);
    }

    private static Map<String, Object> compacto(BaseFixa.Emprestimo e) {
        String titulo = BaseFixa.livro(e.livroId()).map(BaseFixa.Livro::titulo).orElseThrow();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("emprestimo_id", e.emprestimoId());
        m.put("livro_id", e.livroId());
        m.put("titulo", titulo);
        m.put("data_emprestimo", e.dataEmprestimo().toString());
        m.put("data_prevista_devolucao", e.dataPrevistaDevolucao().toString());
        if (e.ativo()) {
            m.put("situacao", "ATIVO");
            m.put("em_atraso", BaseFixa.emAtraso(e));
            // Fora da saída da OP02 no Estudo de Caso v0.4: evita que o modelo calcule o atraso (CC-15).
            m.put("dias_de_atraso", BaseFixa.diasDeAtraso(e, BaseFixa.HOJE));
        } else {
            m.put("data_devolucao", e.dataDevolucao().toString());
            m.put("situacao", "DEVOLVIDO");
            m.put("em_atraso", false);
            m.put("novo_emprestimo_liberado_em", e.dataDevolucao().plusDays(BaseFixa.CARENCIA_DIAS).toString());
        }
        return m;
    }
}
