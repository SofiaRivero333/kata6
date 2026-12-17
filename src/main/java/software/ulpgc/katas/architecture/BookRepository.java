package software.ulpgc.katas.architecture;

import java.util.List;

public interface BookRepository {
    List<Book> findAll(int minimumPages);
}