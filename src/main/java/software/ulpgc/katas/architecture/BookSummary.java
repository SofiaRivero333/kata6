package software.ulpgc.katas.architecture;

import java.util.List;
import java.util.Locale;

public class BookSummary {
    private final BookRepository repository;

    public BookSummary(BookRepository repository) {
        this.repository = repository;
    }

    public String summarize(int minimumPages) {
        if (minimumPages < 0) {
            throw new IllegalArgumentException("El mínimo de páginas no puede ser negativo.");
        }

        List<Book> books = repository.findAll(minimumPages);
        StringBuilder text = new StringBuilder();
        text.append("Libros con al menos ").append(minimumPages).append(" páginas:\n");

        for (Book book : books) {
            text.append(book.id()).append(". ").append(book.title())
                    .append(" — ").append(book.pages()).append(" páginas\n");
        }

        double average = books.stream().mapToInt(Book::pages).average().orElse(0.0);
        text.append("Total de libros: ").append(books.size()).append('\n');
        text.append("Media de páginas: ")
                .append(String.format(Locale.ROOT, "%.2f", average)).append('\n');
        return text.toString();
    }
}