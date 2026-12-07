package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.service.AuthorService;
import java.util.List;
import java.util.Scanner;

public class AuthorUI {

    private AuthorService service = new AuthorService();
    private Scanner sc = new Scanner(System.in);

    public void menu() {
        int choix;
        do {
            System.out.println("\n--- GESTION AUTEURS ---");
            System.out.println("1. Ajouter auteur");
            System.out.println("2. Lister auteurs");
            System.out.println("3. Rechercher auteur par nom");
            System.out.println("4. Livres d'un auteur");
            System.out.println("5. Modifier auteur");
            System.out.println("6. Supprimer auteur");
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
                    case 3 -> rechercher();
                    case 4 -> livresAuteur();
                    case 5 -> modifier();
                    case 6 -> supprimer();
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
        System.out.print("Nom : ");
        String last = sc.nextLine();
        System.out.print("Prenom : ");
        String first = sc.nextLine();
        System.out.print("Nationalite : ");
        String nat = sc.nextLine();
        Author a = service.ajouter(last, first, nat);
        System.out.println("Auteur ajoute avec id " + a.getId());
    }

    private void lister() {
        List<Author> liste = service.lister();
        if (liste.isEmpty()) {
            System.out.println("Aucun auteur.");
            return;
        }
        liste.forEach(System.out::println);
    }

    private void rechercher() {
        System.out.print("Nom a rechercher (partiel) : ");
        String kw = sc.nextLine();
        List<Author> liste = service.rechercherParNom(kw);
        if (liste.isEmpty()) System.out.println("Aucun auteur trouve.");
        else liste.forEach(System.out::println);
    }

    private void livresAuteur() {
        System.out.print("Id de l'auteur : ");
        int id = Integer.parseInt(sc.nextLine());
        List<Book> livres = service.livresAuteur(id);
        if (livres.isEmpty()) System.out.println("Aucun livre pour cet auteur.");
        else livres.forEach(System.out::println);
    }

    private void modifier() {
        System.out.print("Id a modifier : ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.print("Nouveau nom : ");
        String last = sc.nextLine();
        System.out.print("Nouveau prenom : ");
        String first = sc.nextLine();
        System.out.print("Nouvelle nationalite : ");
        String nat = sc.nextLine();
        if (service.modifier(id, last, first, nat)) System.out.println("Modifie !");
        else System.out.println("Echec modification.");
    }

    private void supprimer() {
        System.out.print("Id a supprimer : ");
        int id = Integer.parseInt(sc.nextLine());
        if (service.supprimer(id)) System.out.println("Supprime !");
        else System.out.println("Echec suppression.");
    }
}