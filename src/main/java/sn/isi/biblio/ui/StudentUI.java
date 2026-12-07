package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;
import sn.isi.biblio.service.StudentService;
import java.util.List;
import java.util.Scanner;

public class StudentUI {

    private StudentService service = new StudentService();
    private Scanner sc = new Scanner(System.in);

    public void menu() {
        int choix;
        do {
            System.out.println("\n--- GESTION ETUDIANTS ---");
            System.out.println("1. Ajouter etudiant");
            System.out.println("2. Lister etudiants");
            System.out.println("3. Rechercher par matricule");
            System.out.println("4. Rechercher par nom");
            System.out.println("5. Historique des emprunts");
            System.out.println("6. Modifier etudiant");
            System.out.println("7. Supprimer etudiant");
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
                    case 3 -> rechercherMatricule();
                    case 4 -> rechercherNom();
                    case 5 -> historique();
                    case 6 -> modifier();
                    case 7 -> supprimer();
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
        System.out.print("Matricule : ");
        String num = sc.nextLine();
        System.out.print("Nom : ");
        String last = sc.nextLine();
        System.out.print("Prenom : ");
        String first = sc.nextLine();
        System.out.print("Email : ");
        String email = sc.nextLine();
        System.out.print("Filiere : "); String prog = sc.nextLine();
        System.out.print("Niveau (L1,L2,L3,M1,M2) : ");
        String level = sc.nextLine();
        Student s = service.ajouter(num, last, first, email, prog, level);
        System.out.println("Etudiant ajoute avec id " + s.getId());
    }

    private void lister() {
        List<Student> liste = service.lister();
        if (liste.isEmpty()) System.out.println("Aucun etudiant.");
        else liste.forEach(System.out::println);
    }

    private void rechercherMatricule() {
        System.out.print("Matricule : ");
        System.out.println(service.trouverParMatricule(sc.nextLine()));
    }

    private void rechercherNom() {
        System.out.print("Nom (partiel) : ");
        List<Student> liste = service.rechercherParNom(sc.nextLine());
        if (liste.isEmpty()) System.out.println("Aucun etudiant trouve.");
        else liste.forEach(System.out::println);
    }

    private void historique() {
        System.out.print("Id etudiant : ");
        int id = Integer.parseInt(sc.nextLine());
        List<Loan> liste = service.historique(id);
        if (liste.isEmpty()) System.out.println("Aucun emprunt pour cet etudiant.");
        else liste.forEach(System.out::println);
    }

    private void modifier() {
        System.out.print("Id a modifier : ");
        int id = Integer.parseInt(sc.nextLine());
        Student s = service.trouver(id);
        System.out.print("Nouveau matricule [" + s.getStudentNumber() + "] : ");
        String num = sc.nextLine();
        if (!num.isBlank())
            s.setStudentNumber(num);
        System.out.print("Nouveau nom [" + s.getLastName() + "] : ");
        String last = sc.nextLine();
        if (!last.isBlank())
            s.setLastName(last);
        System.out.print("Nouveau prenom [" + s.getFirstName() + "] : ");
        String first = sc.nextLine();
        if (!first.isBlank())
            s.setFirstName(first);
        System.out.print("Nouvel email [" + s.getEmail() + "] : ");
        String email = sc.nextLine();
        if (!email.isBlank())
            s.setEmail(email);
        System.out.print("Nouvelle filiere [" + s.getProgram() + "] : ");
        String prog = sc.nextLine();
        if (!prog.isBlank())
            s.setProgram(prog);
        System.out.print("Nouveau niveau [" + s.getLevel() + "] : ");
        String level = sc.nextLine();
        if (!level.isBlank())
            s.setLevel(level);
        if (service.modifier(s)) System.out.println("Modifie !");
        else System.out.println("Echec modification.");
    }

    private void supprimer() {
        System.out.print("Id a supprimer : ");
        int id = Integer.parseInt(sc.nextLine());
        if (service.supprimer(id)) System.out.println("Supprime !");
        else System.out.println("Echec suppression.");
    }
}