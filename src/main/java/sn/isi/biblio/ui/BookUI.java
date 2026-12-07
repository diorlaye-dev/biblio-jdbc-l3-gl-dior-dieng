package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.service.BookService;
import java.util.List;
import java.util.Scanner;

public class BookUI {

    private BookService service = new BookService();
    private Scanner sc = new Scanner(System.in);

    public void menu() {
        int choix;
        do {
            System.out.println("\n--- GESTION LIVRES ---");
            System.out.println("1. Ajouter livre");
            System.out.println("2. Lister livres");
            System.out.println("3. Detail d'un livre");
            System.out.println("4. Rechercher par titre");
            System.out.println("5. Rechercher par ISBN");
            System.out.println("6. Livres par auteur");
            System.out.println("7. Livres par categorie");
            System.out.println("8. Pagination (10 par page)");
            System.out.println("9. Modifier livre");
            System.out.println("10. Supprimer livre");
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
                    case 2 -> service.lister().forEach(System.out::println);
                    case 3 -> detail();
                    case 4 -> rechercherTitre();
                    case 5 -> rechercherIsbn();
                    case 6 -> parAuteur();
                    case 7 -> parCategorie();
                    case 8 -> pagination();
                    case 9 -> modifier();
                    case 10 -> supprimer();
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
        System.out.print("ISBN : ");
        String isbn = sc.nextLine();
        System.out.print("Titre : ");
        String title = sc.nextLine();
        System.out.print("Annee publication : ");
        int year = Integer.parseInt(sc.nextLine());
        System.out.print("Editeur : ");
        String publisher = sc.nextLine();
        System.out.print("Nombre de pages : ");
        int pages = Integer.parseInt(sc.nextLine());
        System.out.print("Total exemplaires : ");
        int total = Integer.parseInt(sc.nextLine());
        System.out.print("Id categorie : ");
        int catId = Integer.parseInt(sc.nextLine());
        System.out.print("Id auteur : ");
        int autId = Integer.parseInt(sc.nextLine());
        Book b = service.ajouter(isbn, title, year, publisher, pages, total, catId, autId);
        System.out.println("Livre ajoute avec id " + b.getId());
    }

    private void detail() {
        System.out.print("Id livre : ");
        int id = Integer.parseInt(sc.nextLine());
        Book b = service.detail(id);
        System.out.println("--- DETAIL ---");
        System.out.println("Titre : " + b.getTitle());
        System.out.println("ISBN : " + b.getIsbn());
        System.out.println("Auteur : " + b.getAuthor().getFirstName() + " " + b.getAuthor().getLastName());
        System.out.println("Categorie : " + b.getCategory().getLabel());
        System.out.println("Annee : " + b.getPublicationYear() + " | Editeur : " + b.getPublisher() + " | Pages : " + b.getPageCount());
        System.out.println("Disponibles : " + b.getAvailableCopies() + " / " + b.getTotalCopies());
    }

    private void rechercherTitre() {
        System.out.print("Titre (partiel) : ");
        List<Book> l = service.rechercherTitre(sc.nextLine());
        if (l.isEmpty()) System.out.println("Aucun livre trouve.");
        else l.forEach(System.out::println);
    }

    private void rechercherIsbn() {
        System.out.print("ISBN : ");
        service.rechercherIsbn(sc.nextLine()).ifPresentOrElse(System.out::println, () -> System.out.println("Aucun livre trouve."));
    }

    private void parAuteur() {
        System.out.print("Id auteur : ");
        List<Book> l = service.parAuteur(Integer.parseInt(sc.nextLine()));
        if (l.isEmpty()) System.out.println("Aucun livre.");
        else l.forEach(System.out::println);
    }

    private void parCategorie() {
        System.out.print("Id categorie : ");
        List<Book> l = service.parCategorie(Integer.parseInt(sc.nextLine()));
        if (l.isEmpty()) System.out.println("Aucun livre.");
        else l.forEach(System.out::println);
    }

    private void pagination() {
        System.out.print("Numero de page (1,2,3...) : ");
        int p = Integer.parseInt(sc.nextLine());
        List<Book> l = service.page(p);
        if (l.isEmpty()) System.out.println("Aucun livre sur cette page.");
        else l.forEach(System.out::println);
    }

    private void modifier() {
        System.out.print("Id a modifier : ");
        int id = Integer.parseInt(sc.nextLine());
        Book b = service.detail(id);
        System.out.print("Nouveau titre [" + b.getTitle() + "] : ");
        String t = sc.nextLine();
        if (!t.isBlank())
            b.setTitle(t);
        System.out.print("Nouveau total exemplaires [" + b.getTotalCopies() + "] : ");
        String tot = sc.nextLine();
        if (!tot.isBlank()) {
            b.setTotalCopies(Integer.parseInt(tot));
            b.setAvailableCopies(Integer.parseInt(tot));
        }
        if (service.modifier(b))
            System.out.println("Modifie !");
        else System.out.println("Echec modification.");
    }

    private void supprimer() {
        System.out.print("Id a supprimer : ");
        int id = Integer.parseInt(sc.nextLine());
        if (service.supprimer(id)) System.out.println("Supprime !");
        else System.out.println("Echec suppression.");
    }
}