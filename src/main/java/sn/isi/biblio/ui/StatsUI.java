package sn.isi.biblio.ui;

import sn.isi.biblio.dao.StatsDao;
import sn.isi.biblio.dao.StatsDaoImpl;
import sn.isi.biblio.model.Stat;

public class StatsUI {

    private final StatsDao statsDao = new StatsDaoImpl();

    public void showStatistics() {
        System.out.println("\n--- 6 - STATISTIQUES ---");

        System.out.println("\n-- Les 5 livres les plus empruntés --");
        for (Stat s : statsDao.topBorrowedBooks(5)) {
            System.out.println(s.getLabel() + " : " + s.getTotal());
        }

        System.out.println("\n-- Emprunts par catégorie --");
        for (Stat s : statsDao.loansByCategory()) {
            System.out.println(s.getLabel() + " : " + s.getTotal());
        }

        System.out.println("\n-- Les 5 étudiants les plus actifs --");
        for (Stat s : statsDao.topStudents(5)) {
            System.out.println(s.getLabel() + " : " + s.getTotal());
        }

        System.out.println("\n-- Taux d'occupation --");
        System.out.printf("Taux : %.1f %% %n", statsDao.occupancyRate());
    }
}