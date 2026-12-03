package sn.isi.biblio.config;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class DatabaseConnection {
    //pour la connexion à la db
    private Connection cnx;
    //pour la preparation des requêtes
    private PreparedStatement pstm;
    //pour le resultat des requêtes de type select
    private ResultSet rs;
    //pour le resultat des requêtes (insert into, update , delete)
    private int ok;
    public void connect(){
        try {

            InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties");
            Properties props = new Properties();
            props.load(input);
            String url = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String password = props.getProperty("db.password");
            //ce que j'ai ajouter pour recuper ce qui est dans db.properties
            Class.forName("org.postgresql.Driver");
            cnx = DriverManager.getConnection(url,user,password);
            System.out.println("Connected to database successfully");
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void initPrepar(String sql)
    {
        try{
            connect();
            pstm = cnx.prepareStatement(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ResultSet executeSelect()
    {
        rs = null;
        try {
            rs = pstm.executeQuery();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return rs;
    }

    public int executeMaj(){
        try {
            ok = pstm.executeUpdate();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return ok;
    }

    public PreparedStatement getPstm() {
        return pstm;
    }

    public void close()
    {
        try {
            if(cnx!=null) cnx.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}