package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.service.CategoryService;
import java.util.List;
import java.util.Scanner;

public class CategoryUI {

    private CategoryService service = new CategoryService();
    private Scanner sc = new Scanner(System.in);

    public void menu() {
        int choix;
        do {
            System.out.println("\n--- GESTION CATEGORIES ---");
            System.out.println("1. Ajouter categorie");
            System.out.println("2. Lister categories");
            System.out.println("3. Lister categories avec nombre de livres");
            System.out.println("4. Modifier categorie");
            System.out.println("5. Supprimer categorie");
            System.out.println("0. Retour");
            System.out.print("Choix : ");
            try {
                choix = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                choix = -1;
            }
            try {
                switch (choix) {
                    case 1 -> ajouter();
                    case 2 -> lister();
                    case 3 -> service.listerAvecNbLivres();
                    case 4 -> modifier();
                    case 5 -> supprimer();
                    case 0 -> System.out.println("Retour...");
                    default -> System.out.println("Choix invalide !");
                }
            } catch (BusinessRuleException e) {
                System.out.println("Erreur : " + e.getMessage());
            } catch (DaoException e) {
                System.out.println("Erreur base de donnees : " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Saisie invalide !");
            }
        } while (choix != 0);
    }

    private void ajouter() {
        System.out.print("Libelle : ");
        String label = sc.nextLine();
        Category c = service.ajouter(label);
        System.out.println("Categorie ajoutee avec id " + c.getId());
    }

    private void lister() {
        List<Category> liste = service.lister();
        if (liste.isEmpty()) {
            System.out.println("Aucune categorie.");
            return;
        }
        liste.forEach(System.out::println);
    }

    private void modifier() {
        System.out.print("Id a modifier : ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.print("Nouveau libelle : ");
        String label = sc.nextLine();
        if (service.modifier(id, label)) System.out.println("Modifiee !");
        else System.out.println("Echec modification.");
    }

    private void supprimer() {
        System.out.print("Id a supprimer : ");
        int id = Integer.parseInt(sc.nextLine());
        if (service.supprimer(id)) System.out.println("Supprimee !");
        else System.out.println("Echec suppression.");
    }
}