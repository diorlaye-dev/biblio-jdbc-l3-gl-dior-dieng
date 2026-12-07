package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Stat;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StatsDaoImpl implements StatsDao {

    private Stat mapRow(ResultSet rs) throws SQLException {
        return new Stat(rs.getString("label"), rs.getLong("total"));
    }

    @Override
    public List<Stat> topBorrowedBooks(int limit) {
        String sql = "SELECT b.title AS label, COUNT(*) AS total FROM book b JOIN loan l ON l.book_id = b.id GROUP BY b.title ORDER BY total DESC, b.title ASC LIMIT ?";
        List<Stat> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur topBorrowedBooks", e);
        }
        return list;
    }

    @Override
    public List<Stat> loansByCategory() {
        String sql = "SELECT c.label AS label, COUNT(l.id) AS total FROM category c LEFT JOIN book b ON b.category_id = c.id LEFT JOIN loan l ON l.book_id = b.id GROUP BY c.label ORDER BY total DESC, c.label ASC";
        List<Stat> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur loansByCategory", e);
        }
        return list;
    }

    @Override
    public List<Stat> topStudents(int limit) {
        String sql = "SELECT CONCAT(s.first_name, ' ', s.last_name) AS label, COUNT(*) AS total FROM student s JOIN loan l ON l.student_id = s.id GROUP BY s.last_name, s.first_name ORDER BY total DESC, s.last_name ASC LIMIT ?";
        List<Stat> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Erreur topStudents", e);
        }
        return list;
    }

    @Override
    public double occupancyRate() {
        String sql = "SELECT COALESCE(100.0 * SUM(total_copies - available_copies) / NULLIF(SUM(total_copies), 0), 0) AS rate FROM book";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("rate");
            }
            return 0;
        } catch (SQLException e) {
            throw new DaoException("Erreur occupancyRate", e);
        }
    }
}