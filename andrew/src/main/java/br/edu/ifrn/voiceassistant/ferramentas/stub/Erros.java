package br.edu.ifrn.voiceassistant.ferramentas.stub;

import java.util.Map;

import br.edu.ifrn.voiceassistant.ferramentas.ErrorOrigin;
import br.edu.ifrn.voiceassistant.ferramentas.ToolError;
import br.edu.ifrn.voiceassistant.ferramentas.ToolResult;
import br.edu.ifrn.voiceassistant.ferramentas.ToolStatus;

/** Erros do catálogo (Estudo de Caso, seção 6) com o status da Arquitetura (seção 4.6). */
final class Erros {

    private Erros() {
    }

    /** Validação ou não encontrado: recuperável com nova informação do usuário. */
    static ToolResult validacao(String codigo, Map<String, Object> detalhes) {
        return ToolResult.error(ToolStatus.VALIDATION_ERROR,
                new ToolError(codigo, ErrorOrigin.DOMINIO, true, detalhes));
    }

    /** Recusa por regra de negócio: a mesma solicitação não pode ser atendida. */
    static ToolResult recusa(String codigo, Map<String, Object> detalhes) {
        return ToolResult.error(ToolStatus.REJECTED, new ToolError(codigo, ErrorOrigin.DOMINIO, false, detalhes));
    }
}
