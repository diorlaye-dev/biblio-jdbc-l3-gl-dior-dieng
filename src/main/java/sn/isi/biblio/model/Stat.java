package sn.isi.biblio.model;

public class Stat {
    private String label;
    private long total;

    public Stat(String label, long total) {
        this.label = label;
        this.total = total;
    }
    public String getLabel() { return label; }
    public long getTotal() { return total; }

    @Override
    public String toString() {
        return label + " : " + total;
    }
}