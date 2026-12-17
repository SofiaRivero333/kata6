package software.ulpgc.katas;

import software.ulpgc.katas.architecture.BookRepository;
import software.ulpgc.katas.architecture.BookSummary;
import software.ulpgc.katas.infrastructure.InMemoryBookRepository;
import software.ulpgc.katas.infrastructure.SqliteBookRepository;

import java.nio.file.Path;

public class Main {
    private static final int DEFAULT_MINIMUM_PAGES = 300;

    public static void main(String[] args) {
        try {
            if (args.length > 3) {
                throw new IllegalArgumentException(
                        "Uso: Main [sqlite|memory] [mínimo de páginas] [ruta de la base]");
            }

            String source = args.length > 0 ? args[0] : "sqlite";

            int minimumPages = args.length > 1
                    ? Integer.parseInt(args[1]) : DEFAULT_MINIMUM_PAGES;

            Path database = Path.of(args.length > 2
                    ? args[2] : "data/books.db");

            BookRepository repository = switch (source) {
                case "sqlite" -> new SqliteBookRepository(database);
                case "memory" -> new InMemoryBookRepository();
                default -> throw new IllegalArgumentException(
                        "El origen debe ser sqlite o memory.");
            };

            System.out.print(new BookSummary(repository).summarize(minimumPages));

        } catch (NumberFormatException e) {
            System.err.println("Error: el mínimo de páginas debe ser un entero.");
            System.exit(1);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}