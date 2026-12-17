package software.ulpgc.katas;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.katas.architecture.Book;
import software.ulpgc.katas.architecture.BookSummary;
import software.ulpgc.katas.infrastructure.InMemoryBookRepository;
import software.ulpgc.katas.infrastructure.SqliteBookRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookRepositoryTest {
    @TempDir
    Path directory;
    Path database;

    @BeforeEach
    void prepareDatabase() throws Exception {
        database = directory.resolve("datos con espacios/books.db");
        CreateDatabase.create(database);
    }

    @Test
    void readsTheIncludedDataset() {
        assertEquals(List.of(
                new Book(1, "Aprender Java", 180),
                new Book(2, "SQLite básico", 220),
                new Book(3, "Arquitectura de software", 320),
                new Book(4, "Algoritmos", 400)
        ), new SqliteBookRepository(database).findAll(0));
    }

    @Test
    void bothAdaptersProduceTheSameResult() {
        var sqlite = new SqliteBookRepository(database);
        var memory = new InMemoryBookRepository();

        for (int minimum : List.of(0, 200, 300, 1000)) {
            assertEquals(memory.findAll(minimum), sqlite.findAll(minimum));
            assertEquals(new BookSummary(memory).summarize(minimum),
                    new BookSummary(sqlite).summarize(minimum));
        }
    }

    @Test
    void calculatesTheExpectedSummaries() {
        var summary = new BookSummary(new SqliteBookRepository(database));

        assertTrue(summary.summarize(0)
                .endsWith("Total de libros: 4\nMedia de páginas: 280.00\n"));

        assertTrue(summary.summarize(200)
                .endsWith("Total de libros: 3\nMedia de páginas: 313.33\n"));

        assertTrue(summary.summarize(300)
                .endsWith("Total de libros: 2\nMedia de páginas: 360.00\n"));

        assertTrue(summary.summarize(1000)
                .endsWith("Total de libros: 0\nMedia de páginas: 0.00\n"));
    }

    @Test
    void reportsAMissingDatabaseWithoutCreatingIt() {
        Path missing = directory.resolve("missing.db");

        var error = assertThrows(IllegalStateException.class,
                () -> new SqliteBookRepository(missing).findAll(0));

        assertTrue(error.getMessage().contains("No existe la base de datos"));
        assertFalse(Files.exists(missing));
    }

    @Test
    void reportsSqlErrors() throws Exception {
        Path broken = directory.resolve("broken.db");
        Files.writeString(broken, "Esto no es una base SQLite");

        var error = assertThrows(IllegalStateException.class,
                () -> new SqliteBookRepository(broken).findAll(0));

        assertInstanceOf(SQLException.class, error.getCause());
    }

    @Test
    void supportsAnEmptyTable() throws Exception {
        try (var connection = DriverManager.getConnection(
                "jdbc:sqlite:" + database.toUri());
             var statement = connection.createStatement()) {

            statement.executeUpdate("DELETE FROM books");
        }

        assertTrue(new SqliteBookRepository(database).findAll(0).isEmpty());

        assertTrue(new BookSummary(new SqliteBookRepository(database))
                .summarize(0)
                .endsWith("Total de libros: 0\nMedia de páginas: 0.00\n"));
    }

    @Test
    void initializationDoesNotDuplicateRows() throws Exception {
        CreateDatabase.create(database);
        assertEquals(4, new SqliteBookRepository(database).findAll(0).size());
    }

    @Test
    void rejectsNegativePageLimits() {
        assertThrows(IllegalArgumentException.class,
                () -> new BookSummary(new InMemoryBookRepository()).summarize(-1));
    }
}