package br.edu.ifrn.voiceassistant.poc;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * V5 — a versão fixada do Spring AI funciona com o Spring Boot e o Java do projeto.
 *
 * <p>Sobe o contexto real e faz uma chamada ao modelo configurado pelo {@code ChatModel}, pedindo
 * uma resposta fixa em pt-BR. Este teste usa o Spring AI diretamente porque o próprio framework é
 * o objeto da verificação; o código da aplicação continua acessando o LLM só pela porta de linguagem.
 */
@Tag("llm-real")
@EnabledIfEnvironmentVariable(named = "LLM_REAL", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class OlaChatModelIT {

    private static final String CRITERIO = "V5";
    private static final String CENARIO = "ola-pt-br";
    private static final String ESPERADO = "olá";

    private static final String INSTRUCAO_SISTEMA = "Você é um assistente que responde em português do Brasil.";
    private static final String PEDIDO = "Responda apenas com a palavra olá, em letras minúsculas e sem pontuação.";

    @Autowired
    private ChatModel chatModel;

    @Value("${spring.ai.openai.chat.model}")
    private String modeloConfigurado;

    private final RegistroResultados registro = RegistroResultados.naRaizDoRepositorio();

    @RepeatedTest(3)
    void respondeOlaEmPortugues(RepetitionInfo repeticao) {
        int execucao = repeticao.getCurrentRepetition();

        ChatResponse resposta = chatModel.call(
                new Prompt(List.of(new SystemMessage(INSTRUCAO_SISTEMA), new UserMessage(PEDIDO))));

        String texto = resposta.getResult().getOutput().getText();
        String modeloUsado = resposta.getMetadata().getModel();
        String obtido = normalizar(texto);
        boolean modeloConfere = modeloUsado != null && modeloUsado.startsWith(modeloConfigurado);
        boolean aprovado = ESPERADO.equals(obtido) && modeloConfere;

        registro.registrarBruto(CRITERIO, CENARIO, execucao, """
                java: %s
                spring-boot: %s
                spring-ai: %s
                modelo configurado: %s
                modelo usado: %s
                tokens (entrada/saída): %s/%s

                [sistema]
                %s

                [usuário]
                %s

                [resposta]
                %s
                """.formatted(Runtime.version(), SpringBootVersion.getVersion(),
                ChatModel.class.getPackage().getImplementationVersion(), modeloConfigurado, modeloUsado,
                resposta.getMetadata().getUsage().getPromptTokens(),
                resposta.getMetadata().getUsage().getCompletionTokens(),
                INSTRUCAO_SISTEMA, PEDIDO, texto));
        registro.registrar(CRITERIO, CENARIO, execucao, modeloUsado, ESPERADO, texto, aprovado);

        assertThat(modeloUsado).as("modelo informado pela OpenAI").startsWith(modeloConfigurado);
        assertThat(obtido).as("resposta normalizada").isEqualTo(ESPERADO);
    }

    /** Remove espaços nas pontas, passa para minúsculas e tira pontuação final; mantém os acentos. */
    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.strip().toLowerCase(Locale.forLanguageTag("pt-BR")).replaceAll("[\\p{Punct}\\s]+$", "");
    }
}
