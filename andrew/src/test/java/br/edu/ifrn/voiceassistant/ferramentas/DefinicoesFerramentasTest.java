package br.edu.ifrn.voiceassistant.ferramentas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import br.edu.ifrn.voiceassistant.contexto.Sessao;
import br.edu.ifrn.voiceassistant.ferramentas.stub.ConsultarLivrosStub;
import br.edu.ifrn.voiceassistant.ferramentas.stub.FerramentasStub;

/** Checklist da skill ferramentas-llm aplicado às definições, sem chamada à OpenAI. */
class DefinicoesFerramentasTest {

    private final RegistroFerramentas registro = FerramentasStub.registro();

    @Test
    void nomesEParametrosIguaisAoEstudoDeCaso() {
        Map<String, List<String>> esperado = Map.of(
                "consultar_livros", List.of("titulo", "autor"),
                "consultar_emprestimos", List.of("situacao"),
                "registrar_emprestimo", List.of("livro_id"),
                "registrar_devolucao", List.of("emprestimo_id"));

        assertThat(registro.definicoes()).extracting(ToolDefinition::id)
                .containsExactly("consultar_livros", "consultar_emprestimos", "registrar_emprestimo",
                        "registrar_devolucao");
        for (ToolDefinition d : registro.definicoes()) {
            assertThat(d.parameters()).extracting(ToolParameter::name).as(d.id())
                    .containsExactlyElementsOf(esperado.get(d.id()));
        }
    }

    @Test
    void escritasExigemConfirmacaoELeiturasNao() {
        for (ToolDefinition d : registro.definicoes()) {
            assertThat(d.requiresConfirmation()).as(d.id()).isEqualTo(d.sideEffect() == SideEffect.WRITE);
        }
        assertThat(registro.definicoes()).filteredOn(d -> d.sideEffect() == SideEffect.WRITE)
                .extracting(ToolDefinition::id)
                .containsExactly("registrar_emprestimo", "registrar_devolucao");
    }

    @Test
    void nenhumParametroDeIdentidadeDoUsuario() {
        assertThat(registro.definicoes())
                .flatExtracting(ToolDefinition::parameters)
                .extracting(ToolParameter::name)
                .noneMatch(nome -> nome.contains("usuario") || nome.contains("user"));
    }

    @Test
    void descricoesDizemQuandoUsarEQuandoNaoUsar() {
        for (ToolDefinition d : registro.definicoes()) {
            assertThat(d.description()).as(d.id()).contains("Use quando");
        }
        assertThat(DefinicoesFerramentas.CONSULTAR_LIVROS_DEF.description()).contains("Não use");
        assertThat(DefinicoesFerramentas.CONSULTAR_EMPRESTIMOS_DEF.description()).contains("Não use");
    }

    @Test
    void escritasProibemInventarIdentificadores() {
        assertThat(DefinicoesFerramentas.REGISTRAR_EMPRESTIMO_DEF.description())
                .contains("consultar_livros").contains("nunca invente");
        assertThat(DefinicoesFerramentas.REGISTRAR_DEVOLUCAO_DEF.description())
                .contains("consultar_emprestimos").contains("nunca invente");
    }

    @Test
    void parametrosTemExemploOuValoresPermitidos() {
        for (ToolDefinition d : registro.definicoes()) {
            for (ToolParameter p : d.parameters()) {
                assertThat(p.description().contains("Exemplo") || !p.allowedValues().isEmpty())
                        .as(d.id() + "." + p.name()).isTrue();
            }
        }
    }

    @Test
    void todoResultadoTemStatus() {
        Sessao sessao = new Sessao("U03");
        registro.definicoes().forEach(d -> {
            Ferramenta f = registro.buscar(d.id()).orElseThrow();
            assertThat(f.executar(Map.of(), sessao).status()).as(d.id()).isNotNull();
        });
    }

    @Test
    void registroFechado() {
        assertThat(registro.buscar("renovar_emprestimo")).isEmpty();
        assertThatThrownBy(() -> new RegistroFerramentas(List.of(new ConsultarLivrosStub(), new ConsultarLivrosStub())))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
