package sn.isi.biblio;

import sn.isi.biblio.ui.AuthorUI;
import sn.isi.biblio.ui.BookUI;
import sn.isi.biblio.ui.CategoryUI;
import sn.isi.biblio.ui.LoanUI;
import sn.isi.biblio.ui.StudentUI;
import sn.isi.biblio.ui.StatsUI;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int choix;
        do {
            System.out.println("\n BIBLIO JDBC L3 ");
            System.out.println("1. Categories");
            System.out.println("2. Auteurs");
            System.out.println("3. Livres");
            System.out.println("4. Etudiants");
            System.out.println("5. Emprunts");
            System.out.println("6. Statistiques");
            System.out.println("0. Quitter");
            System.out.print("Choix : ");
            try {
                choix = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                choix = -1;
            }
            switch (choix) {
                case 1 -> new CategoryUI().menu();
                case 2 -> new AuthorUI().menu();
                case 3 -> new BookUI().menu();
                case 4 -> new StudentUI().menu();
                case 5 -> new LoanUI().menu();
                case 6 -> new StatsUI().showStatistics();
                case 0 -> System.out.println("Au revoir !");
                default -> System.out.println("Choix invalide !");
            }
        } while (choix != 0);
    }
}