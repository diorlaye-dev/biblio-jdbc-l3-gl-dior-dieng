package sn.isi.biblio.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan {
    private int id;
    private Student student;
    private Book book;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private int penalty;

    public Loan() {}

    // Pour un nouvel emprunt : aujourd'hui + 14 jours, comme le PDF demande
    public Loan(Student student, Book book) {
        this.student = student;
        this.book = book;
        this.loanDate = LocalDate.now();
        this.dueDate = LocalDate.now().plusDays(14);
    }

    public Loan(int id, Student student, Book book, LocalDate loanDate, LocalDate dueDate, LocalDate returnDate, int penalty) {
        this.id = id;
        this.student = student;
        this.book = book;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.penalty = penalty;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }

    public LocalDate getLoanDate() { return loanDate; }
    public void setLoanDate(LocalDate loanDate) { this.loanDate = loanDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public int getPenalty() { return penalty; }
    public void setPenalty(int penalty) { this.penalty = penalty; }

    public long getDaysLate() {
        //  Déjà rendu
        if (returnDate != null || dueDate == null) return 0;
       // On n'a pas encore dépassé la date limite
        if (LocalDate.now().isBefore(dueDate) || LocalDate.now().isEqual(dueDate)) {
            return 0;
        }
        // on est en retard
        return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }

    @Override
    public String toString() {
        return id + " - Etud:" + student.getId() + " Livre:" + book.getId()
                + " du " + loanDate + " au " + dueDate
                + " retour:" + (returnDate == null ? "en cours" : returnDate)
                + " penalite:" + penalty;
    }
}
