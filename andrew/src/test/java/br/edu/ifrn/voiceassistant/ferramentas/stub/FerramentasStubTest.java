package br.edu.ifrn.voiceassistant.ferramentas.stub;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import br.edu.ifrn.voiceassistant.contexto.Sessao;
import br.edu.ifrn.voiceassistant.ferramentas.ErrorOrigin;
import br.edu.ifrn.voiceassistant.ferramentas.ToolResult;
import br.edu.ifrn.voiceassistant.ferramentas.ToolStatus;

/** Stubs da I0 contra os casos de teste do Estudo de Caso v0.5 (seção 10.4), sem chamada à OpenAI. */
class FerramentasStubTest {

    private static final Sessao U01 = new Sessao("U01");
    private static final Sessao U02 = new Sessao("U02");
    private static final Sessao U03 = new Sessao("U03");
    private static final Sessao U04 = new Sessao("U04");

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> lista(ToolResult r, String campo) {
        return (List<Map<String, Object>>) r.result().get(campo);
    }

    private static List<Object> ids(ToolResult r, String campoLista, String campoId) {
        return lista(r, campoLista).stream().map(m -> m.get(campoId)).toList();
    }

    @Nested
    class ConsultarLivros {

        private final ConsultarLivrosStub ferramenta = new ConsultarLivrosStub();

        @Test
        void ct01_porTituloEmMinusculas() {
            ToolResult r = ferramenta.executar(Map.of("titulo", "dom casmurro"), U03);

            assertThat(r.status()).isEqualTo(ToolStatus.SUCCESS);
            assertThat(r.result()).containsEntry("total_encontrado", 1).containsEntry("truncado", false);
            assertThat(lista(r, "livros")).containsExactly(Map.of(
                    "livro_id", "L03", "titulo", "Dom Casmurro", "autor", "Machado de Assis",
                    "total_exemplares", 3, "exemplares_disponiveis", 2));
        }

        @Test
        void ct02_porAutor() {
            ToolResult r = ferramenta.executar(Map.of("autor", "Machado de Assis"), U03);

            assertThat(r.status()).isEqualTo(ToolStatus.SUCCESS);
            assertThat(ids(r, "livros", "livro_id")).containsExactly("L03", "L04");
        }

        @Test
        void ct03_tituloAmbiguo() {
            ToolResult r = ferramenta.executar(Map.of("titulo", "engenharia de software"), U03);

            assertThat(ids(r, "livros", "livro_id")).containsExactly("L06", "L07");
        }

        @Test
        void ct04_semResultado() {
            ToolResult r = ferramenta.executar(Map.of("titulo", "Senhor dos Anéis"), U03);

            assertThat(r.status()).isEqualTo(ToolStatus.EMPTY);
            assertThat(r.result()).containsEntry("total_encontrado", 0);
            assertThat(r.error()).isNull();
        }

        @Test
        void ct05_semExemplaresDisponiveis() {
            ToolResult r = ferramenta.executar(Map.of("titulo", "Clean Architecture"), U03);

            assertThat(lista(r, "livros")).singleElement().satisfies(l -> {
                assertThat(l).containsEntry("livro_id", "L02");
                assertThat(l).containsEntry("exemplares_disponiveis", 0);
            });
        }

        @Test
        void ct16_semCriterios() {
            ToolResult r = ferramenta.executar(Map.of(), U03);

            assertThat(r.status()).isEqualTo(ToolStatus.VALIDATION_ERROR);
            assertThat(r.error().code()).isEqualTo("PARAMETROS_INSUFICIENTES");
            assertThat(r.error().origin()).isEqualTo(ErrorOrigin.DOMINIO);
            assertThat(r.error().recoverable()).isTrue();
        }

        @Test
        void criteriosEmBrancoContamComoAusentes() {
            ToolResult r = ferramenta.executar(Map.of("titulo", "  ", "autor", ""), U03);

            assertThat(r.error().code()).isEqualTo("PARAMETROS_INSUFICIENTES");
        }

        @Test
        void ignoraAcentosEMaiusculas() {
            ToolResult r = ferramenta.executar(Map.of("titulo", "MEMORIAS POSTUMAS"), U03);

            assertThat(ids(r, "livros", "livro_id")).containsExactly("L04");
        }

        @Test
        void tituloEAutorJuntosRestringemABusca() {
            ToolResult r = ferramenta.executar(Map.of("titulo", "Dom Casmurro", "autor", "Machado"), U03);

            assertThat(ids(r, "livros", "livro_id")).containsExactly("L03");
        }

        @Test
        void disponibilidadeDerivadaDosEmprestimosAtivos() {
            ToolResult r = ferramenta.executar(Map.of("titulo", "Clean Code"), U03);

            assertThat(lista(r, "livros")).singleElement()
                    .satisfies(l -> assertThat(l).containsEntry("exemplares_disponiveis", 1));
        }
    }

    @Nested
    class ConsultarEmprestimos {

        private final ConsultarEmprestimosStub ferramenta = new ConsultarEmprestimosStub();

        @Test
        void ct06_usuarioNoLimite() {
            ToolResult r = ferramenta.executar(Map.of(), U01);

            assertThat(r.status()).isEqualTo(ToolStatus.SUCCESS);
            assertThat(r.result()).containsEntry("emprestimos_ativos", 3L).containsEntry("limite_emprestimos", 3);
            assertThat(ids(r, "emprestimos", "emprestimo_id")).containsExactly("E01", "E02", "E03");
        }

        @Test
        void cc15_emprestimoEmAtraso() {
            ToolResult r = ferramenta.executar(Map.of(), U04);

            assertThat(lista(r, "emprestimos")).singleElement().satisfies(e -> {
                assertThat(e).containsEntry("emprestimo_id", "E06");
                assertThat(e).containsEntry("titulo", "Clean Code");
                assertThat(e).containsEntry("data_prevista_devolucao", "2026-11-03");
                assertThat(e).containsEntry("situacao", "ATIVO");
                assertThat(e).containsEntry("em_atraso", true);
                assertThat(e).containsEntry("dias_de_atraso", 6L);
            });
        }

        @Test
        void usuarioSemEmprestimos() {
            ToolResult r = ferramenta.executar(Map.of(), U03);

            assertThat(r.status()).isEqualTo(ToolStatus.EMPTY);
            assertThat(r.result()).containsEntry("emprestimos_ativos", 0L);
        }

        @Test
        void devolvidosInformamFimDaCarencia() {
            ToolResult r = ferramenta.executar(Map.of("situacao", "DEVOLVIDOS"), U02);

            assertThat(lista(r, "emprestimos")).singleElement().satisfies(e -> {
                assertThat(e).containsEntry("emprestimo_id", "E05");
                assertThat(e).containsEntry("data_devolucao", "2026-11-02");
                assertThat(e).containsEntry("novo_emprestimo_liberado_em", "2026-11-16");
            });
        }

        @Test
        void todosIncluiAtivosEDevolvidos() {
            ToolResult r = ferramenta.executar(Map.of("situacao", "todos"), U02);

            assertThat(ids(r, "emprestimos", "emprestimo_id")).containsExactly("E04", "E05");
        }

        @Test
        void situacaoInvalida() {
            ToolResult r = ferramenta.executar(Map.of("situacao", "ATRASADOS"), U02);

            assertThat(r.status()).isEqualTo(ToolStatus.VALIDATION_ERROR);
            assertThat(r.error().code()).isEqualTo("PARAMETRO_INVALIDO");
            assertThat(r.error().details()).containsEntry("campo", "situacao");
        }

        @Test
        void rn08_naoRevelaEmprestimosDeOutroUsuario() {
            ToolResult r = ferramenta.executar(Map.of("situacao", "TODOS"), U03);

            assertThat(lista(r, "emprestimos")).isEmpty();
        }
    }

    @Nested
    class RegistrarEmprestimo {

        private final RegistrarEmprestimoStub ferramenta = new RegistrarEmprestimoStub();

        @Test
        void ct07_sucesso() {
            ToolResult r = ferramenta.executar(Map.of("livro_id", "L03"), U03);

            assertThat(r.status()).isEqualTo(ToolStatus.SUCCESS);
            assertThat(r.result())
                    .containsEntry("livro_id", "L03")
                    .containsEntry("titulo", "Dom Casmurro")
                    .containsEntry("data_emprestimo", "2026-11-09")
                    .containsEntry("data_prevista_devolucao", "2026-11-23")
                    .containsEntry("emprestimos_ativos", 1L);
        }

        @Test
        void ct15_livroInexistente() {
            ToolResult r = ferramenta.executar(Map.of("livro_id", "L99"), U03);

            assertThat(r.status()).isEqualTo(ToolStatus.VALIDATION_ERROR);
            assertThat(r.error().code()).isEqualTo("LIVRO_NAO_ENCONTRADO");
        }

        @Test
        void semLivroId() {
            ToolResult r = ferramenta.executar(Map.of(), U03);

            assertThat(r.error().code()).isEqualTo("PARAMETRO_INVALIDO");
            assertThat(r.error().details()).containsEntry("campo", "livro_id");
        }
    }

    @Nested
    class RegistrarDevolucao {

        private final RegistrarDevolucaoStub ferramenta = new RegistrarDevolucaoStub();

        @Test
        void ct12_devolucaoEmAtraso() {
            ToolResult r = ferramenta.executar(Map.of("emprestimo_id", "E06"), U04);

            assertThat(r.status()).isEqualTo(ToolStatus.SUCCESS);
            assertThat(r.result())
                    .containsEntry("emprestimo_id", "E06")
                    .containsEntry("titulo", "Clean Code")
                    .containsEntry("data_devolucao", "2026-11-09")
                    .containsEntry("em_atraso", true)
                    .containsEntry("dias_de_atraso", 6L)
                    .containsEntry("novo_emprestimo_liberado_em", "2026-11-23");
        }

        @Test
        void ct13_emprestimoDeOutroUsuario() {
            ToolResult r = ferramenta.executar(Map.of("emprestimo_id", "E01"), U03);

            assertThat(r.status()).isEqualTo(ToolStatus.VALIDATION_ERROR);
            assertThat(r.error().code()).isEqualTo("EMPRESTIMO_NAO_ENCONTRADO");
        }

        @Test
        void ct14_emprestimoJaDevolvido() {
            ToolResult r = ferramenta.executar(Map.of("emprestimo_id", "E05"), U02);

            assertThat(r.status()).isEqualTo(ToolStatus.REJECTED);
            assertThat(r.error().code()).isEqualTo("EMPRESTIMO_JA_DEVOLVIDO");
            assertThat(r.error().recoverable()).isFalse();
            assertThat(r.error().details()).containsEntry("data_devolucao", "2026-11-02");
        }

        @Test
        void emprestimoInexistente() {
            ToolResult r = ferramenta.executar(Map.of("emprestimo_id", "E99"), U04);

            assertThat(r.error().code()).isEqualTo("EMPRESTIMO_NAO_ENCONTRADO");
        }
    }
}
