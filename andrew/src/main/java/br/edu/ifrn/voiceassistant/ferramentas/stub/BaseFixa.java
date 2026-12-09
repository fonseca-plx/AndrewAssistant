package br.edu.ifrn.voiceassistant.ferramentas.stub;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Dados de exemplo do Estudo de Caso v0.4, seção 10, somente leitura. Na I0 os stubs não alteram
 * estado; a base restaurável e as regras de negócio são da I1.
 */
final class BaseFixa {

    /** Data de referência dos testes (Estudo de Caso, seção 10). */
    static final LocalDate HOJE = LocalDate.of(2026, 11, 9);

    /** RN01: prazo de 14 dias corridos. RN04: carência de 14 dias após a devolução. */
    static final int PRAZO_DIAS = 14;
    static final int CARENCIA_DIAS = 14;

    /** RN02: limite de empréstimos ativos por usuário. */
    static final int LIMITE_EMPRESTIMOS = 3;

    record Livro(String livroId, String titulo, String autor, int totalExemplares) {
    }

    record Emprestimo(String emprestimoId, String usuarioId, String livroId, LocalDate dataEmprestimo,
                      LocalDate dataPrevistaDevolucao, LocalDate dataDevolucao) {

        boolean ativo() {
            return dataDevolucao == null;
        }
    }

    static final List<String> USUARIOS = List.of("U01", "U02", "U03", "U04");

    static final List<Livro> LIVROS = List.of(
            new Livro("L01", "Clean Code", "Robert C. Martin", 3),
            new Livro("L02", "Clean Architecture", "Robert C. Martin", 1),
            new Livro("L03", "Dom Casmurro", "Machado de Assis", 3),
            new Livro("L04", "Memórias Póstumas de Brás Cubas", "Machado de Assis", 2),
            new Livro("L05", "O Hobbit", "J. R. R. Tolkien", 2),
            new Livro("L06", "Engenharia de Software", "Ian Sommerville", 2),
            new Livro("L07", "Engenharia de Software Moderna", "Marco Tulio Valente", 1),
            new Livro("L08", "Algoritmos: Teoria e Prática", "Thomas H. Cormen", 2),
            new Livro("L09", "Capitães da Areia", "Jorge Amado", 1));

    static final List<Emprestimo> EMPRESTIMOS = List.of(
            new Emprestimo("E01", "U01", "L01", LocalDate.of(2026, 11, 3), LocalDate.of(2026, 11, 17), null),
            new Emprestimo("E02", "U01", "L03", LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 19), null),
            new Emprestimo("E03", "U01", "L08", LocalDate.of(2026, 11, 6), LocalDate.of(2026, 11, 20), null),
            new Emprestimo("E04", "U02", "L02", LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 16), null),
            new Emprestimo("E05", "U02", "L05", LocalDate.of(2026, 10, 12), LocalDate.of(2026, 10, 26),
                    LocalDate.of(2026, 11, 2)),
            new Emprestimo("E06", "U04", "L01", LocalDate.of(2026, 10, 20), LocalDate.of(2026, 11, 3), null));

    /** Próximo identificador de empréstimo, usado na resposta fixa de registrar_emprestimo. */
    static final String PROXIMO_EMPRESTIMO_ID = "E07";

    private BaseFixa() {
    }

    static Optional<Livro> livro(String livroId) {
        return LIVROS.stream().filter(l -> l.livroId().equals(livroId)).findFirst();
    }

    static Optional<Emprestimo> emprestimo(String emprestimoId) {
        return EMPRESTIMOS.stream().filter(e -> e.emprestimoId().equals(emprestimoId)).findFirst();
    }

    /** Disponibilidade derivada: total menos empréstimos ativos (Estudo de Caso, seção 3.3). */
    static int exemplaresDisponiveis(Livro livro) {
        long ativos = EMPRESTIMOS.stream().filter(e -> e.livroId().equals(livro.livroId()) && e.ativo()).count();
        return livro.totalExemplares() - (int) ativos;
    }

    static long emprestimosAtivos(String usuarioId) {
        return EMPRESTIMOS.stream().filter(e -> e.usuarioId().equals(usuarioId) && e.ativo()).count();
    }

    static boolean emAtraso(Emprestimo e) {
        return e.ativo() && HOJE.isAfter(e.dataPrevistaDevolucao());
    }

    /** Dias de atraso em relação a uma data (hoje, para ativos; a devolução, para devolvidos). */
    static long diasDeAtraso(Emprestimo e, LocalDate referencia) {
        return Math.max(0, ChronoUnit.DAYS.between(e.dataPrevistaDevolucao(), referencia));
    }
}
