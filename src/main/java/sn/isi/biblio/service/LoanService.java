package sn.isi.biblio.service;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class LoanService {

    private LoanDao loanDao = new LoanDaoImpl();
    private BookDao bookDao = new BookDaoImpl();

    public Loan borrowBook(int studentId, int bookId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                checkBusinessRules(cnx, studentId, bookId);
                Student s = new Student();
                s.setId(studentId);
                Book b = new Book();
                b.setId(bookId);
                Loan loan = loanDao.save(cnx, new Loan(s, b));
                bookDao.decrementAvailableCopies(cnx, bookId);
                cnx.commit();
                return loan;
            } catch (Exception ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Emprunt impossible", ex);
        }
    }

    private void checkBusinessRules(Connection cnx, int studentId, int bookId) {
        Book book = bookDao.findById(cnx, bookId);
        if (book == null) throw new BusinessRuleException("Livre introuvable !");
        if (book.getAvailableCopies() <= 0) throw new BusinessRuleException("Aucun exemplaire disponible !");
        if (loanDao.countInProgressByStudent(cnx, studentId) >= 3) throw new BusinessRuleException("Deja 3 emprunts en cours !");
        if (loanDao.hasOverdue(cnx, studentId)) throw new BusinessRuleException("Il y'a un Emprunt en retard, emprunt refuse !");
    }

    public int returnBook(int loanId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                Loan loan = loanDao.findById(cnx, loanId)
                        .orElseThrow(() -> new BusinessRuleException("Emprunt introuvable !"));
                if (loan.getReturnDate() != null) throw new BusinessRuleException("Deja retourne !");
                long jours = ChronoUnit.DAYS.between(loan.getDueDate(), LocalDate.now());
                int penalty = 0;
                if (LocalDate.now().isAfter(loan.getDueDate())) {
                    long joursRetard = jours;
                    penalty = (int) joursRetard * 100;
                }
                loanDao.updateReturn(cnx, loanId, LocalDate.now(), penalty);
                bookDao.incrementAvailableCopies(cnx, loan.getBook().getId());
                cnx.commit();
                return penalty;
            } catch (Exception ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Retour impossible", ex);
        }
    }

    public List<Loan> listerEnCours() {
        return loanDao.findInProgress();
    }

    public List<Loan> listerRetard() {
        return loanDao.findOverdue();
    }

    public List<Loan> parEtudiant(int studentId) {
        return loanDao.findByStudent(studentId);
    }
}