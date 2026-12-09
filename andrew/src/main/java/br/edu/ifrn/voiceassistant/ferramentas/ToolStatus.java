package br.edu.ifrn.voiceassistant.ferramentas;

/** Status do resultado de uma ferramenta (Arquitetura v1.3, seções 4.5 e 4.6). */
public enum ToolStatus {
    SUCCESS,
    EMPTY,
    VALIDATION_ERROR,
    REJECTED,
    EXECUTION_ERROR,
    INCONCLUSIVE
}
