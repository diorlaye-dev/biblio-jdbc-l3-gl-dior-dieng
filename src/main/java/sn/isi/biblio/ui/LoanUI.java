package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.service.LoanService;

import java.util.List;
import java.util.Scanner;

public class LoanUI {

    private LoanService service = new LoanService();
    private Scanner sc = new Scanner(System.in);

    public void menu() {
        int choix;
        do {
            System.out.println("\n--- GESTION EMPRUNTS ---");
            System.out.println("1. Emprunter un livre");
            System.out.println("2. Retourner un livre");
            System.out.println("3. Emprunts en cours");
            System.out.println("4. Emprunts en retard");
            System.out.println("5. Emprunts par etudiant");
            System.out.println("0. Retour");
            System.out.print("Choix : ");
            try { choix = Integer.parseInt(sc.nextLine()); }
            catch (Exception e) {
                choix = -1;
            }
            try {
                switch (choix) {
                    case 1 -> emprunter();
                    case 2 -> retourner();
                    case 3 -> service.listerEnCours().forEach(System.out::println);
                    case 4 -> retard();
                    case 5 -> parEtudiant();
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

    private void emprunter() {
        System.out.print("Id etudiant : ");
        int studentId = Integer.parseInt(sc.nextLine());
        System.out.print("Id livre : ");
        int bookId = Integer.parseInt(sc.nextLine());
        Loan l = service.borrowBook(studentId, bookId);
        System.out.println("Emprunt " + l.getId() + " enregistre, retour prevu le " + l.getDueDate());
    }

    private void retourner() {
        System.out.print("Id emprunt : ");
        int loanId = Integer.parseInt(sc.nextLine());
        int penalty = service.returnBook(loanId);
        if (penalty > 0) System.out.println("Retour OK, penalite " + penalty + " FCFA");
        else System.out.println("Retour OK, pas de penalite");
    }

    private void retard() {
        List<Loan> liste = service.listerRetard();
        if (liste.isEmpty()) System.out.println("Aucun retard.");
        else liste.forEach(l -> System.out.println(l + " | jours retard : " + l.getDaysLate()));
    }

    private void parEtudiant() {
        System.out.print("Id etudiant : ");
        int id = Integer.parseInt(sc.nextLine());
        List<Loan> liste = service.parEtudiant(id);
        if (liste.isEmpty()) System.out.println("Aucun emprunt.");
        else liste.forEach(System.out::println);
    }
}