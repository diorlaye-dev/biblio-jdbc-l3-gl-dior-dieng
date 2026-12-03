package sn.isi.biblio.model;

public class Author {
         private  int id;
        private  String last_name;
        private  String first_name;
        private  String  nationality;

    public Author( String last_name, String first_name, String nationality) {
        this.last_name = last_name;
        this.first_name = first_name;
        this.nationality = nationality;
    }


    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getFirst_name() {
        return first_name;
    }

    public void setFirst_name(String first_name) {
        this.first_name = first_name;
    }

    public String getLast_name() {
        return last_name;
    }

    public void setLast_name(String last_name) {
        this.last_name = last_name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


}
