package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import java.util.List;

public class AuthorService {

    private AuthorDao dao = new AuthorDaoImpl();
    private BookDao bookDao = new BookDaoImpl();

    public Author ajouter(String lastName, String firstName, String nationality) {
        if (lastName == null || lastName.isBlank())
            throw new BusinessRuleException("Le nom de l'auteur est obligatoire !");
        if (firstName == null || firstName.isBlank())
            throw new BusinessRuleException("Le prénom de l'auteur est obligatoire !");
        Author a = new Author(lastName.trim(), firstName.trim(), nationality);
        return dao.save(a);
    }

    public List<Author> lister() {
        return dao.findAll();
    }

    public List<Author> rechercherParNom(String keyword) {
        if (keyword == null || keyword.isBlank())
            throw new BusinessRuleException("Tape un nom à rechercher !");
        return dao.findByName(keyword);
    }

    public List<Book> livresAuteur(int authorId) {
        trouver(authorId);
        return bookDao.findByAuthor(authorId);
    }

    public Author trouver(int id) {
        return dao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Auteur introuvable avec id " + id));
    }

    public boolean modifier(int id, String lastName, String firstName, String nationality) {
        Author a = trouver(id);
        a.setLastName(lastName);
        a.setFirstName(firstName);
        a.setNationality(nationality);
        return dao.update(a);
    }

    public boolean supprimer(int id) {
        trouver(id);
        return dao.deleteById(id);
    }
}