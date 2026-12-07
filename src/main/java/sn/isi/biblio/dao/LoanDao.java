package sn.isi.biblio.dao;

import sn.isi.biblio.model.Loan;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanDao extends GenericDao<Loan, Integer> {
    List<Loan> findOverdue(); //enretard
    List<Loan> findInProgress(); //enCours
    List<Loan> findByStudent(int studentId); //TtEtuEmp

    // Pour les transactions - meme Connection que BookDao
    int countInProgressByStudent(Connection cnx, int studentId);
    boolean hasOverdue(Connection cnx, int studentId); //EtuRetard
    Loan save(Connection cnx, Loan loan);
    Optional<Loan> findById(Connection cnx, int id);
    void updateReturn(Connection cnx, int loanId, LocalDate returnDate, int penalty);
}