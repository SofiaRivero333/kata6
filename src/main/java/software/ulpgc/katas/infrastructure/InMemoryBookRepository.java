package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Book;
import software.ulpgc.katas.architecture.BookRepository;

import java.util.List;

public class InMemoryBookRepository implements BookRepository {
    private final List<Book> books = List.of(
            new Book(1, "Aprender Java", 180),
            new Book(2, "SQLite básico", 220),
            new Book(3, "Arquitectura de software", 320),
            new Book(4, "Algoritmos", 400)
    );

    @Override
    public List<Book> findAll(int minimumPages) {
        return books.stream()
                .filter(book -> book.pages() >= minimumPages)
                .toList();
    }
}