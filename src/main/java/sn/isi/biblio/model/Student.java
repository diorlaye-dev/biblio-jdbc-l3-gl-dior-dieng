package sn.isi.biblio.model;

public class Student {
    private int id;
    public String student_number;
    private String last_name;
    private String  first_name;
    private  String email;
    private String  program;
    private String level;

    public Student(String student_number, String last_name, String first_name, String email, String program, String level) {
        this.student_number = student_number;
        this.last_name = last_name;
        this.first_name = first_name;
        this.email = email;
        this.program = program;
        this.level = level;
    }

    public String getFirst_name() {
        return first_name;
    }

    public void setFirst_name(String first_name) {
        this.first_name = first_name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStudent_number() {
        return student_number;
    }

    public void setStudent_number(String student_number) {
        this.student_number = student_number;
    }

    public String getLast_name() {
        return last_name;
    }

    public void setLast_name(String last_name) {
        this.last_name = last_name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }


}
