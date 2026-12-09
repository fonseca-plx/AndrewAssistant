package br.edu.ifrn.voiceassistant.ferramentas;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Registro fechado de ferramentas: só as registradas existem para o assistente (Arquitetura, seção 6). */
public final class RegistroFerramentas {

    private final Map<String, Ferramenta> ferramentas = new LinkedHashMap<>();

    public RegistroFerramentas(List<? extends Ferramenta> ferramentas) {
        for (Ferramenta f : ferramentas) {
            if (this.ferramentas.putIfAbsent(f.id(), f) != null) {
                throw new IllegalArgumentException("Ferramenta registrada duas vezes: " + f.id());
            }
        }
    }

    public Optional<Ferramenta> buscar(String id) {
        return Optional.ofNullable(ferramentas.get(id));
    }

    public List<ToolDefinition> definicoes() {
        return ferramentas.values().stream().map(Ferramenta::definicao).toList();
    }
}
