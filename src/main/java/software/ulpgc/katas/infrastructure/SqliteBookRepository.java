package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Book;
import software.ulpgc.katas.architecture.BookRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SqliteBookRepository implements BookRepository {
    private final Path database;

    public SqliteBookRepository(Path database) {
        this.database = database;
    }

    @Override
    public List<Book> findAll(int minimumPages) {
        if (!Files.isRegularFile(database)) {
            throw new IllegalStateException("No existe la base de datos: " + database);
        }

        String sql = "SELECT id, title, pages FROM books WHERE pages >= ? ORDER BY id";

        try (Connection connection = DriverManager.getConnection(
                "jdbc:sqlite:" + database.toUri() + "?mode=ro");
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, minimumPages);
            List<Book> books = new ArrayList<>();

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    books.add(new Book(
                            rows.getInt("id"),
                            rows.getString("title"),
                            rows.getInt("pages")
                    ));
                }
            }

            return books;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar SQLite: " + e.getMessage(), e);
        }
    }
}