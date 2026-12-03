package sn.isi.biblio;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.model.Author;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {

//        DatabaseConnection abc = new DatabaseConnection();
//        abc.connect(); pour tester la connexion a la base
        AuthorDao a = new AuthorDao();
        Author auteur = new Author("Sow", "Fatou", "Senegalaise");
        int ok = a.create(auteur);
        if(ok == 1) System.out.println("Auteur cree avec succes");
        else System.out.println("Echec de la creation de l'auteur");


    }
}
