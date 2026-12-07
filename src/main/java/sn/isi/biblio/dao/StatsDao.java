package sn.isi.biblio.dao;

import sn.isi.biblio.model.Stat;
import java.util.List;

public interface StatsDao {
    List<Stat> topBorrowedBooks(int limit);
    List<Stat> loansByCategory();
    List<Stat> topStudents(int limit);
    double occupancyRate();
}