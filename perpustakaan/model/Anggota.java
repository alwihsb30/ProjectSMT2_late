package perpustakaan.model;

public class Anggota extends Orang {
    private String angkatan;
    private String fakultas;
    private String departemen;
    private String strata;
    private String prodi;
    private String seleksiMasuk;
    
    public Anggota(String id, String nm, String akt, String fk, 
                   String dpr, String str, String pr, String sel) {
        super(id, nm);
        this.angkatan = akt;
        this.fakultas = fk;
        this.departemen = dpr;
        this.strata = str;
        this.prodi = pr;
        this.seleksiMasuk = sel;
    }

    public String getAngkatan() { return angkatan; }
    public String getFakultas() { return fakultas; }
    public String getDepartemen() { return departemen; }
    public String getStrata() { return strata; }
    public String getProdi() { return prodi; }
    public String getSeleksiMasuk() { return seleksiMasuk; }
    @Override
    public String toString() {return id + " - " + nama;}

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Anggota anggota = (Anggota) obj;
        return id != null ? id.equals(anggota.id) : anggota.id == null;
    }
}