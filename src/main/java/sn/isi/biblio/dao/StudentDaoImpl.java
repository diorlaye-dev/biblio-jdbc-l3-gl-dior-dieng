package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Student;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("student_number"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("email"),
                rs.getString("program"),
                rs.getString("level")
        );
    }

    @Override
    public Student save(Student s) {
        String sql = "INSERT INTO student(student_number, last_name, first_name, email, program, level) VALUES(?,?,?,?,?,?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getStudentNumber());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getFirstName());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getProgram());
            ps.setString(6, s.getLevel());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) s.setId(rs.getInt(1));
            }
            return s;
        } catch (SQLException e) {
            throw new DaoException("Ajout etudiant impossible", e);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        String sql = "SELECT * FROM student WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Etudiant introuvable", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Student> findAll() {
        List<Student> liste = new ArrayList<>();
        String sql = "SELECT * FROM student ORDER BY last_name, first_name";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DaoException("Liste etudiants impossible", e);
        }
        return liste;
    }

    @Override
    public boolean update(Student s) {
        String sql = "UPDATE student SET student_number=?, last_name=?, first_name=?, email=?, program=?, level=? WHERE id=?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, s.getStudentNumber());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getFirstName());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getProgram());
            ps.setString(6, s.getLevel());
            ps.setInt(7, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification etudiant impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM student WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression etudiant impossible", e);
        }
    }

    @Override
    public Optional<Student> findByStudentNumber(String studentNumber) {
        String sql = "SELECT * FROM student WHERE student_number = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Recherche matricule impossible", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Student> findByLastName(String keyword) {
        List<Student> liste = new ArrayList<>();
        String sql = "SELECT * FROM student WHERE LOWER(last_name) LIKE ? ORDER BY last_name";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DaoException("Recherche nom impossible", e);
        }
        return liste;
    }
}