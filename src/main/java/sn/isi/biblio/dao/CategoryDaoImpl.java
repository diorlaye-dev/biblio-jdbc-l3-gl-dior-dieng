package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryDaoImpl implements CategoryDao {

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(rs.getInt("id"), rs.getString("label"));
    }

    @Override
    public Category save(Category category) {
        String sql = "INSERT INTO category(label) VALUES(?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getLabel());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) category.setId(rs.getInt(1));
            }
            return category;
        } catch (SQLException e) {
            throw new DaoException("Ajout categorie impossible", e);
        }
    }

    @Override
    public Optional<Category> findById(Integer id) {
        String sql = "SELECT * FROM category WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Categorie introuvable", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Category> findAll() {
        List<Category> liste = new ArrayList<>();
        String sql = "SELECT * FROM category ORDER BY label";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DaoException("Liste categories impossible", e);
        }
        return liste;
    }

    @Override
    public boolean update(Category category) {
        String sql = "UPDATE category SET label = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, category.getLabel());
            ps.setInt(2, category.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification categorie impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM category WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression categorie impossible", e);
        }
    }

    @Override
    public List<Category> findAllWithBookCount() {
        List<Category> liste = new ArrayList<>();
        String sql = "SELECT c.id, c.label, COUNT(b.id) AS nb FROM category c LEFT JOIN book b ON b.category_id = c.id GROUP BY c.id, c.label ORDER BY c.label";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category c = mapRow(rs);
                System.out.println(c.getId() + " - " + c.getLabel() + " : " + rs.getInt("nb") + " livre(s)");
                liste.add(c);
            }
        } catch (SQLException e) {
            throw new DaoException("Liste categories avec livres impossible", e);
        }
        return liste;
    }

    @Override
    public int countBooks(int categoryId) {
        String sql = "SELECT COUNT(*) FROM book WHERE category_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Comptage livres categorie impossible", e);
        }
        return 0;
    }
}