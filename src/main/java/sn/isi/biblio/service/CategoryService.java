package sn.isi.biblio.service;

import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Category;
import java.util.List;

public class CategoryService {

    private CategoryDao dao = new CategoryDaoImpl();

    public Category ajouter(String label) {
        if (label == null || label.isBlank())
            throw new BusinessRuleException("Le libelle est obligatoire !");
        return dao.save(new Category(label.trim()));
    }

    public List<Category> lister() {
        return dao.findAll();
    }

    public void listerAvecNbLivres() {
        dao.findAllWithBookCount();
    }

    public Category trouver(int id) {
        return dao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Categorie introuvable avec id " + id));
    }

    public boolean modifier(int id, String label) {
        Category c = trouver(id);
        if (label == null || label.isBlank())
            throw new BusinessRuleException("Le libelle est obligatoire !");
        c.setLabel(label.trim());
        return dao.update(c);
    }

    public boolean supprimer(int id) {
        trouver(id);
        if (dao.countBooks(id) > 0)
            throw new BusinessRuleException("Categorie contient encore des livres, suppression refusee !");
        return dao.deleteById(id);
    }
}