package perpustakaan.model;

public abstract class Orang {
    protected String id;
    protected String nama;

    public Orang(String id, String nm) {
        this.id = id;
        this.nama = nm;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
}