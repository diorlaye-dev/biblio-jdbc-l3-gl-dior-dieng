package sn.isi.biblio.dao;

import sn.isi.biblio.model.Category;
import java.util.List;

public interface CategoryDao extends GenericDao<Category, Integer> {
    List<Category> findAllWithBookCount();
    int countBooks(int categoryId);
}