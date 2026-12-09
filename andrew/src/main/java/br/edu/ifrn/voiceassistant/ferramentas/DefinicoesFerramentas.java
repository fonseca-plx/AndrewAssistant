package br.edu.ifrn.voiceassistant.ferramentas;

import java.util.List;

/**
 * Definições das 4 ferramentas do estudo de caso (Estudo de Caso v0.4, seções 5 e 7). Valem para
 * qualquer implementação: os stubs da I0 e o adaptador da API real a partir da I1.
 *
 * <p>As descrições são a principal informação que o modelo usa para escolher a ferramenta: dizem o
 * que faz, quando usar, quando não usar e as pré-condições (skill ferramentas-llm).
 */
public final class DefinicoesFerramentas {

    public static final String CONSULTAR_LIVROS = "consultar_livros";
    public static final String CONSULTAR_EMPRESTIMOS = "consultar_emprestimos";
    public static final String REGISTRAR_EMPRESTIMO = "registrar_emprestimo";
    public static final String REGISTRAR_DEVOLUCAO = "registrar_devolucao";

    public static final List<String> SITUACOES = List.of("ATIVOS", "DEVOLVIDOS", "TODOS");

    public static final ToolDefinition CONSULTAR_LIVROS_DEF = new ToolDefinition(
            CONSULTAR_LIVROS,
            """
            Busca livros do acervo da biblioteca por título e/ou autor e informa quantos exemplares \
            de cada título estão disponíveis para empréstimo. \
            Use quando o usuário quiser saber se a biblioteca tem um livro, se ele está disponível \
            ou quais livros há de um autor. Use também quando o usuário pedir para pegar um livro \
            emprestado e o livro_id ainda não for conhecido. \
            Não use para saber os livros que o usuário está com ele; para isso, use consultar_emprestimos. \
            Informe ao menos titulo ou autor, com as palavras ditas pelo usuário. A busca é parcial, \
            ignora maiúsculas e acentos e devolve no máximo 5 livros.""",
            List.of(
                    ToolParameter.texto("titulo",
                            "Título do livro, ou parte dele, como dito pelo usuário. Exemplo: \"Dom Casmurro\". "
                                    + "Opcional se autor for informado.",
                            false),
                    ToolParameter.texto("autor",
                            "Nome do autor, ou parte dele, como dito pelo usuário. Exemplo: \"Machado de Assis\". "
                                    + "Opcional se titulo for informado.",
                            false)),
            SideEffect.READ,
            false);

    public static final ToolDefinition CONSULTAR_EMPRESTIMOS_DEF = new ToolDefinition(
            CONSULTAR_EMPRESTIMOS,
            """
            Lista os empréstimos do usuário desta sessão, com prazos de devolução, atraso, limite de \
            empréstimos e carência. \
            Use quando o usuário perguntar quais livros estão com ele, até quando deve devolver ou se \
            pode pegar mais livros. Use também quando o usuário quiser devolver um livro e o \
            emprestimo_id ainda não for conhecido. \
            Consulta apenas o usuário desta sessão: não é possível consultar empréstimos de outras pessoas. \
            Não use para buscar livros do acervo; para isso, use consultar_livros.""",
            List.of(new ToolParameter("situacao",
                    "Quais empréstimos listar: ATIVOS (ainda não devolvidos), DEVOLVIDOS ou TODOS. "
                            + "Opcional; o padrão é ATIVOS.",
                    false,
                    SITUACOES)),
            SideEffect.READ,
            false);

    public static final ToolDefinition REGISTRAR_EMPRESTIMO_DEF = new ToolDefinition(
            REGISTRAR_EMPRESTIMO,
            """
            Registra o empréstimo de um livro para o usuário desta sessão. \
            Use quando o usuário quiser pegar emprestado um livro já identificado. \
            O livro_id deve vir do resultado de uma chamada anterior a consultar_livros; nunca invente \
            um identificador. Se o usuário disser só o título ou o autor, chame consultar_livros antes. \
            Se a busca trouxer mais de um livro, pergunte ao usuário qual deles antes de chamar esta ferramenta. \
            O sistema pedirá a confirmação do usuário antes de registrar.""",
            List.of(ToolParameter.texto("livro_id",
                    "Identificador interno do livro, obtido de consultar_livros. Exemplo: \"L03\". Obrigatório.",
                    true)),
            SideEffect.WRITE,
            true);

    public static final ToolDefinition REGISTRAR_DEVOLUCAO_DEF = new ToolDefinition(
            REGISTRAR_DEVOLUCAO,
            """
            Registra a devolução de um livro emprestado ao usuário desta sessão. \
            Use quando o usuário disser que quer devolver um livro. \
            O emprestimo_id deve vir do resultado de uma chamada anterior a consultar_emprestimos; nunca \
            invente um identificador. Se o usuário disser só o título, chame consultar_emprestimos antes \
            para localizar o empréstimo ativo desse livro. \
            O sistema pedirá a confirmação do usuário antes de registrar.""",
            List.of(ToolParameter.texto("emprestimo_id",
                    "Identificador interno do empréstimo, obtido de consultar_emprestimos. Exemplo: \"E06\". "
                            + "Obrigatório.",
                    true)),
            SideEffect.WRITE,
            true);

    private DefinicoesFerramentas() {
    }
}
