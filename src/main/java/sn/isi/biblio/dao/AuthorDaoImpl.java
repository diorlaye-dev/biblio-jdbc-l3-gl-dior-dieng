package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorDaoImpl implements AuthorDao {

    private Author mapRow(ResultSet rs) throws SQLException {
        return new Author(
                rs.getInt("id"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("nationality")
        );
    }

    @Override
    public Author save(Author author) {
        String sql = "INSERT INTO author(last_name, first_name, nationality) VALUES(?,?,?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, author.getLastName());
            ps.setString(2, author.getFirstName());
            ps.setString(3, author.getNationality());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) author.setId(rs.getInt(1));
            }
            return author;
        } catch (SQLException e) {
            throw new DaoException("Ajout auteur impossible", e);
        }
    }

    @Override
    public Optional<Author> findById(Integer id) {
        String sql = "SELECT * FROM author WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Auteur introuvable", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Author> findAll() {
        List<Author> liste = new ArrayList<>();
        String sql = "SELECT * FROM author ORDER BY last_name, first_name";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DaoException("Liste auteurs impossible", e);
        }
        return liste;
    }

    @Override
    public boolean update(Author author) {
        String sql = "UPDATE author SET last_name = ?, first_name = ?, nationality = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, author.getLastName());
            ps.setString(2, author.getFirstName());
            ps.setString(3, author.getNationality());
            ps.setInt(4, author.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification auteur impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM author WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression auteur impossible", e);
        }
    }


    @Override
    public List<Author> findByName(String keyword) {
        List<Author> liste = new ArrayList<>();
        String sql = "SELECT * FROM author WHERE LOWER(last_name) LIKE ? ORDER BY last_name";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Author(
                            rs.getInt("id"),
                            rs.getString("last_name"),
                            rs.getString("first_name"),
                            rs.getString("nationality")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Recherche auteur impossible", e);
        }
        return liste;
    }
}
