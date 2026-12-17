package software.ulpgc.katas;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class CreateDatabase {
    public static void main(String[] args) {
        try {
            Path database = Path.of(args.length > 0 ? args[0] : "data/books.db");
            create(database);
            System.out.println("Base de datos preparada: " + database);
        } catch (IOException | SQLException | RuntimeException e) {
            System.err.println("Error al crear la base de datos: " + e.getMessage());
            System.exit(1);
        }
    }

    public static void create(Path database) throws IOException, SQLException {
        Files.createDirectories(database.toAbsolutePath().getParent());

        try (InputStream input = CreateDatabase.class.getResourceAsStream("/books.sql")) {
            if (input == null) {
                throw new IllegalStateException("No se encontró el recurso books.sql.");
            }

            String script = new String(input.readAllBytes(), StandardCharsets.UTF_8);

            try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.toUri());
                 Statement statement = connection.createStatement()) {
                connection.setAutoCommit(false);

                try {
                    for (String query : script.split(";")) {
                        if (!query.isBlank()) statement.execute(query);
                    }
                    connection.commit();
                } catch (SQLException e) {
                    connection.rollback();
                    throw e;
                }
            }
        }
    }
}