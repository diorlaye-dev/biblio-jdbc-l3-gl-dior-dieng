package sn.isi.biblio.model;

public class Book {
    private int id;
    private String isbn;
    private  String title;
    private  int publication_year;
    private String publisher;
    private int page_count;
    private  int total_copies;
    private int available_copies;
    private  int category_id;
    private int author_id;

    public Book(String isbn, String title, int publication_year, String publisher,
               int page_count, int total_copies, int available_copies,
               int category_id, int author_id) {
        this.isbn = isbn;
        this.title = title;
        this.publication_year = publication_year;
        this.publisher = publisher;
        this.page_count = page_count;
        this.total_copies = total_copies;
        this.available_copies = available_copies;
        this.category_id = category_id;
        this.author_id = author_id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getPublication_year() {
        return publication_year;
    }

    public void setPublication_year(int publication_year) {
        this.publication_year = publication_year;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public int getPage_count() {
        return page_count;
    }

    public void setPage_count(int page_count) {
        this.page_count = page_count;
    }

    public int getTotal_copies() {
        return total_copies;
    }

    public void setTotal_copies(int total_copies) {
        this.total_copies = total_copies;
    }

    public int getAvailable_copies() {
        return available_copies;
    }

    public void setAvailable_copies(int available_copies) {
        this.available_copies = available_copies;
    }

    public int getCategory_id() {
        return category_id;
    }

    public void setCategory_id(int category_id) {
        this.category_id = category_id;
    }

    public int getAuthor_id() {
        return author_id;
    }

    public void setAuthor_id(int author_id) {
        this.author_id = author_id;
    }
}
