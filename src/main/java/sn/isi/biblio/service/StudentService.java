package sn.isi.biblio.service;

import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;
import java.util.List;
import java.util.Optional;

public class StudentService {

    private StudentDao dao = new StudentDaoImpl();
    private LoanDao loanDao = new LoanDaoImpl();

    public Student ajouter(String studentNumber, String lastName, String firstName, String email, String program, String level) {
        if (studentNumber == null || studentNumber.isBlank())
            throw new BusinessRuleException("Matricule obligatoire !");
        if (lastName == null || lastName.isBlank())
            throw new BusinessRuleException("Nom obligatoire !");
        if (email == null || !email.contains("@"))
            throw new BusinessRuleException("Email invalide !");
        if (!List.of("L1", "L2", "L3", "M1", "M2").contains(level))
            throw new BusinessRuleException("Niveau doit etre L1, L2, L3, M1 ou M2 !");
        Student s = new Student(studentNumber.trim(), lastName.trim(), firstName.trim(), email.trim(), program, level);
        return dao.save(s);
    }

    public List<Student> lister() {
        return dao.findAll();
    }

    public Student trouver(int id) {
        return dao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Etudiant introuvable avec id " + id));
    }

    public Student trouverParMatricule(String studentNumber) {
        return dao.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new BusinessRuleException("Etudiant introuvable avec matricule " + studentNumber));
    }

    public List<Student> rechercherParNom(String keyword) {
        if (keyword == null || keyword.isBlank())
            throw new BusinessRuleException("Tape un nom a rechercher !");
        return dao.findByLastName(keyword);
    }

    public List<Loan> historique(int studentId) {
        trouver(studentId);
        return loanDao.findByStudent(studentId);
    }

    public boolean modifier(Student s) {
        trouver(s.getId());
        return dao.update(s);
    }

    public boolean supprimer(int id) {
        trouver(id);
        return dao.deleteById(id);
    }
}