package br.edu.ifrn.voiceassistant.poc;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Grava os resultados da prova de conceito em {@code poc/resultados/}, na raiz do repositório.
 *
 * <p>Cada execução gera uma linha em {@code <criterio>-<data>.csv} e um arquivo bruto em
 * {@code brutos/}. Os arquivos só recebem linhas novas: nada é apagado ou reescrito.
 */
public final class RegistroResultados {

    private static final List<String> CABECALHO = List.of(
            "data_hora", "criterio", "cenario", "execucao", "modelo", "esperado", "obtido", "aprovado");

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final DateTimeFormatter CARIMBO = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final Path pasta;

    private RegistroResultados(Path pasta) {
        this.pasta = pasta;
    }

    /** Localiza a raiz do repositório (a pasta que contém {@code docs/}) a partir do diretório atual. */
    public static RegistroResultados naRaizDoRepositorio() {
        Path atual = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        while (atual != null && !Files.isDirectory(atual.resolve("docs"))) {
            atual = atual.getParent();
        }
        if (atual == null) {
            throw new IllegalStateException("Raiz do repositório (pasta com docs/) não encontrada.");
        }
        return new RegistroResultados(atual.resolve("poc").resolve("resultados"));
    }

    /** Acrescenta uma linha ao CSV do critério e devolve o caminho do arquivo. */
    public Path registrar(String criterio, String cenario, int execucao, String modelo,
                          String esperado, String obtido, boolean aprovado) {
        LocalDateTime agora = LocalDateTime.now();
        Path csv = pasta.resolve(criterio.toLowerCase() + "-" + LocalDate.now() + ".csv");
        List<String> campos = List.of(agora.format(DATA_HORA), criterio, cenario, String.valueOf(execucao),
                modelo, esperado, obtido, aprovado ? "sim" : "nao");
        try {
            Files.createDirectories(pasta);
            if (Files.notExists(csv)) {
                Files.writeString(csv, linha(CABECALHO), StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            }
            Files.writeString(csv, linha(campos), StandardCharsets.UTF_8, StandardOpenOption.APPEND);
            return csv;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Grava a requisição e a resposta brutas de uma execução. Nunca inclua cabeçalhos de autenticação. */
    public Path registrarBruto(String criterio, String cenario, int execucao, String conteudo) {
        Path brutos = pasta.resolve("brutos");
        String nome = "%s-%s-exec%d-%s.txt".formatted(
                criterio.toLowerCase(), cenario, execucao, LocalDateTime.now().format(CARIMBO));
        try {
            Files.createDirectories(brutos);
            return Files.writeString(brutos.resolve(nome), conteudo, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String linha(List<String> campos) {
        return campos.stream().map(RegistroResultados::csv).collect(Collectors.joining(",")) + "\n";
    }

    private static String csv(String valor) {
        String v = valor == null ? "" : valor;
        if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }
}
