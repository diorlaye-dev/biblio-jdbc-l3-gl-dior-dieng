package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {

    private Book mapRow(ResultSet rs) throws SQLException {
        Category cat = new Category(rs.getInt("category_id"), rs.getString("category_label"));
        Author aut = new Author(rs.getInt("author_id"), rs.getString("author_last"), rs.getString("author_first"), rs.getString("author_nat"));
        return new Book(rs.getInt("id"), rs.getString("isbn"), rs.getString("title"),
                rs.getInt("publication_year"), rs.getString("publisher"), rs.getInt("page_count"),
                rs.getInt("total_copies"), rs.getInt("available_copies"), cat, aut);
    }

    private Book mapRowSimple(ResultSet rs) throws SQLException {
        Category cat = new Category();
        cat.setId(rs.getInt("category_id"));
        Author aut = new Author();
        aut.setId(rs.getInt("author_id"));
        return new Book(rs.getInt("id"), rs.getString("isbn"), rs.getString("title"),
                rs.getInt("publication_year"), rs.getString("publisher"), rs.getInt("page_count"),
                rs.getInt("total_copies"), rs.getInt("available_copies"), cat, aut);
    }

    private void fill(PreparedStatement ps, Book b) throws SQLException {
        ps.setString(1, b.getIsbn());
        ps.setString(2, b.getTitle());
        ps.setInt(3, b.getPublicationYear());
        ps.setString(4, b.getPublisher());
        ps.setInt(5, b.getPageCount());
        ps.setInt(6, b.getTotalCopies());
        ps.setInt(7, b.getAvailableCopies());
        ps.setInt(8, b.getCategory().getId());
        ps.setInt(9, b.getAuthor().getId());
    }

    @Override
    public Book save(Book b) {
        String sql = "INSERT INTO book(isbn,title,publication_year,publisher,page_count,total_copies,available_copies,category_id,author_id) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, b);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) b.setId(rs.getInt(1));
            }
            return b;
        } catch (SQLException e) {
            throw new DaoException("Ajout livre impossible", e);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        return findDetailById(id);
    }

    @Override
    public List<Book> findAll() {
        return findPage(1000, 0);
    }

    @Override
    public boolean update(Book b) {
        String sql = "UPDATE book SET isbn=?, title=?, publication_year=?, publisher=?, page_count=?, total_copies=?, available_copies=?, category_id=?, author_id=? WHERE id=?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            fill(ps, b);
            ps.setInt(10, b.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification livre impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM book WHERE id=?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression livre impossible", e);
        }
    }

    @Override
    public List<Book> findByTitle(String keyword) {
        List<Book> liste = new ArrayList<>();
        String sql = "SELECT b.*, c.label AS category_label, a.last_name AS author_last, a.first_name AS author_first, a.nationality AS author_nat FROM book b JOIN category c ON c.id = b.category_id JOIN author a ON a.id = b.author_id WHERE LOWER(b.title) LIKE ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Recherche titre impossible", e);
        }
        return liste;
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        String sql = "SELECT * FROM book WHERE isbn = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRowSimple(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Recherche ISBN impossible", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Book> findByAuthor(int authorId) {
        List<Book> liste = new ArrayList<>();
        String sql = "SELECT * FROM book WHERE author_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapRowSimple(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Livres auteur impossible", e);
        }
        return liste;
    }

    @Override
    public List<Book> findByCategory(int categoryId) {
        List<Book> liste = new ArrayList<>();
        String sql = "SELECT * FROM book WHERE category_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapRowSimple(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Livres categorie impossible", e);
        }
        return liste;
    }

    @Override
    public Optional<Book> findDetailById(int id) {
        String sql = "SELECT b.*, c.label AS category_label, a.last_name AS author_last, a.first_name AS author_first, a.nationality AS author_nat FROM book b JOIN category c ON c.id = b.category_id JOIN author a ON a.id = b.author_id WHERE b.id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Detail livre impossible", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Book> findPage(int limit, int offset) {
        List<Book> liste = new ArrayList<>();
        String sql = "SELECT * FROM book ORDER BY id LIMIT ? OFFSET ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapRowSimple(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Pagination impossible", e);
        }
        return liste;
    }

    @Override
    public boolean hasActiveLoan(int bookId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE book_id = ? AND return_date IS NULL";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Verification emprunt impossible", e);
        }
        return false;
    }

    @Override
    public Book findById(Connection cnx, int id) {
        String sql = "SELECT * FROM book WHERE id = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowSimple(rs);
            }
        } catch (SQLException e) {
            throw new DaoException("Livre introuvable", e);
        }
        return null;
    }

    @Override
    public void decrementAvailableCopies(Connection cnx, int bookId) {
        String sql = "UPDATE book SET available_copies = available_copies - 1 WHERE id = ? AND available_copies > 0";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Decrementation impossible", e);
        }
    }

    @Override
    public void incrementAvailableCopies(Connection cnx, int bookId) {
        String sql = "UPDATE book SET available_copies = available_copies + 1 WHERE id = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Incrementation impossible", e);
        }
    }
}