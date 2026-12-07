package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDaoImpl implements LoanDao {

    private Loan mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("student_id"));
        Book b = new Book();
        b.setId(rs.getInt("book_id"));
        LocalDate ret = rs.getDate("return_date") == null ? null : rs.getDate("return_date").toLocalDate();
        return new Loan(rs.getInt("id"), s, b,
                rs.getDate("loan_date").toLocalDate(),
                rs.getDate("due_date").toLocalDate(),
                ret, rs.getInt("penalty"));
    }

    @Override
    public Loan save(Loan l) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return save(cnx, l);
        } catch (SQLException e) {
            throw new DaoException("Ajout emprunt impossible", e);
        }
    }

    @Override
    public Loan save(Connection cnx, Loan l) {
        String sql = "INSERT INTO loan(student_id, book_id, loan_date, due_date, return_date, penalty) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, l.getStudent().getId());
            ps.setInt(2, l.getBook().getId());
            ps.setDate(3, Date.valueOf(l.getLoanDate()));
            ps.setDate(4, Date.valueOf(l.getDueDate()));
            ps.setDate(5, l.getReturnDate() == null ? null : Date.valueOf(l.getReturnDate()));
            ps.setInt(6, l.getPenalty());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) l.setId(rs.getInt(1));
            }
            return l;
        } catch (SQLException e) {
            throw new DaoException("Ajout emprunt impossible", e);
        }
    }

    @Override
    public Optional<Loan> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException e) {
            throw new DaoException("Emprunt introuvable", e);
        }
    }

    @Override
    public Optional<Loan> findById(Connection cnx, int id) {
        String sql = "SELECT * FROM loan WHERE id = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Emprunt introuvable", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Loan> findAll() {
        List<Loan> liste = new ArrayList<>();
        String sql = "SELECT * FROM loan ORDER BY id";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DaoException("Liste emprunts impossible", e);
        }
        return liste;
    }

    @Override
    public boolean update(Loan l) {
        String sql = "UPDATE loan SET student_id=?, book_id=?, loan_date=?, due_date=?, return_date=?, penalty=? WHERE id=?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, l.getStudent().getId());
            ps.setInt(2, l.getBook().getId());
            ps.setDate(3, Date.valueOf(l.getLoanDate()));
            ps.setDate(4, Date.valueOf(l.getDueDate()));
            ps.setDate(5, l.getReturnDate() == null ? null : Date.valueOf(l.getReturnDate()));
            ps.setInt(6, l.getPenalty());
            ps.setInt(7, l.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification emprunt impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM loan WHERE id=?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression emprunt impossible", e);
        }
    }

    @Override
    public List<Loan> findOverdue() {
        List<Loan> liste = new ArrayList<>();
        //en retard
        String sql = "SELECT * FROM loan WHERE return_date IS NULL AND due_date < CURRENT_DATE";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DaoException("Liste des retards impossible", e);
        }
        return liste;
    }

    @Override
    public List<Loan> findInProgress() {
        List<Loan> liste = new ArrayList<>();
        String sql = "SELECT * FROM loan WHERE return_date IS NULL";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DaoException("Liste des emprunt en cours impossible", e);        }
        return liste;
    }

    @Override
    public List<Loan> findByStudent(int studentId) {
        List<Loan> liste = new ArrayList<>();
        String sql = "SELECT * FROM loan WHERE student_id = ? ORDER BY loan_date DESC";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Liste des historiques impossible", e);        }
        return liste;
    }

    @Override
    public int countInProgressByStudent(Connection cnx, int studentId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Comptage impossible", e);
        }
        return 0;
    }

    @Override
    public boolean hasOverdue(Connection cnx, int studentId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL AND due_date < CURRENT_DATE";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Verification retard impossible", e);
        }
        return false;
    }

    @Override
    public void updateReturn(Connection cnx, int loanId, LocalDate returnDate, int penalty) {
        String sql = "UPDATE loan SET return_date = ?, penalty = ? WHERE id = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(returnDate));
            ps.setInt(2, penalty);
            ps.setInt(3, loanId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Retour impossible", e);
        }
    }
}