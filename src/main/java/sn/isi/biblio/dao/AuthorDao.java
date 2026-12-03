package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.model.Author;

import javax.xml.transform.Result;
import java.sql.ResultSet;

public class AuthorDao {
    private DatabaseConnection db = new DatabaseConnection();
    private ResultSet rs;
    private  int ok;

    public  int create(Author author){
        String sql = "INSERT INTO author(last_name, first_name, nationality) VALUES (?,?,?)";
        try {
            db.initPrepar(sql);
            db.getPstm().setString(1, author.getLast_name());
            db.getPstm().setString(2, author.getFirst_name());
            db.getPstm().setString(3, author.getNationality());
            ok = db.executeMaj();
            db.close();
        }catch (Exception e){
            e.printStackTrace();
        }
        return ok;
    }
}
