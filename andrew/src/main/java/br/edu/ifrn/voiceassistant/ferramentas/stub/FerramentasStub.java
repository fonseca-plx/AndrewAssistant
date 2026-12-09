package br.edu.ifrn.voiceassistant.ferramentas.stub;

import java.util.List;

import br.edu.ifrn.voiceassistant.ferramentas.RegistroFerramentas;

/** Monta o registro com as 4 ferramentas simuladas da I0. */
public final class FerramentasStub {

    private FerramentasStub() {
    }

    public static RegistroFerramentas registro() {
        return new RegistroFerramentas(List.of(
                new ConsultarLivrosStub(),
                new ConsultarEmprestimosStub(),
                new RegistrarEmprestimoStub(),
                new RegistrarDevolucaoStub()));
    }
}
