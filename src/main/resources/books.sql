CREATE TABLE IF NOT EXISTS books (
                                     id INTEGER PRIMARY KEY,
                                     title TEXT NOT NULL,
                                     pages INTEGER NOT NULL CHECK (pages > 0)
    );

INSERT INTO books (id, title, pages) VALUES
                                         (1, 'Aprender Java', 180),
                                         (2, 'SQLite básico', 220),
                                         (3, 'Arquitectura de software', 320),
                                         (4, 'Algoritmos', 400)
    ON CONFLICT(id) DO NOTHING;