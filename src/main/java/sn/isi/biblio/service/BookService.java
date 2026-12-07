package sn.isi.biblio.service;

import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import java.util.List;
import java.util.Optional;

public class BookService {

    private BookDao dao = new BookDaoImpl();

    public Book ajouter(String isbn, String title, int year, String publisher, int pages, int total, int categoryId, int authorId) {
        if (isbn == null || isbn.isBlank())
            throw new BusinessRuleException("ISBN obligatoire !");
        if (title == null || title.isBlank())
            throw new BusinessRuleException("Titre obligatoire !");
        if (total < 0)
            throw new BusinessRuleException("Total copies doit etre >= 0 !");
        if (pages <= 0)
            throw new BusinessRuleException("Nombre de pages doit etre > 0 !");
        Category c = new Category(); c.setId(categoryId);
        Author a = new Author(); a.setId(authorId);
        return dao.save(new Book(isbn.trim(), title.trim(), year, publisher, pages, total, total, c, a));
    }

    public List<Book> lister() {
        return dao.findAll();
    }

    public Book detail(int id) {
        return dao.findDetailById(id)
                .orElseThrow(() -> new BusinessRuleException("Livre introuvable avec id " + id));
    }

    public List<Book> rechercherTitre(String keyword) {
        return dao.findByTitle(keyword);
    }

    public Optional<Book> rechercherIsbn(String isbn) {
        return dao.findByIsbn(isbn);
    }

    public List<Book> parAuteur(int authorId) {
        return dao.findByAuthor(authorId);
    }

    public List<Book> parCategorie(int categoryId) {
        return dao.findByCategory(categoryId);
    }

    public List<Book> page(int numeroPage) {
        if (numeroPage < 1) numeroPage = 1;
        return dao.findPage(10, (numeroPage - 1) * 10);
    }

    public boolean modifier(Book b) {
        detail(b.getId());
        return dao.update(b);
    }

    public boolean supprimer(int id) {
        detail(id);
        if (dao.hasActiveLoan(id))
            throw new BusinessRuleException("Livre a un emprunt en cours, suppression refusee !");
        return dao.deleteById(id);
    }
}