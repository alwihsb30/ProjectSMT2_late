package perpustakaan.model;

public class Buku implements DapatDipinjam {
    private String kodeEksemplar;
    private String judul;
    private String pengarang;
    private String penerbit;
    private String tempatTerbit;
    private StatusItem status;

    private Buku(Builder b) {
        this.kodeEksemplar = b.kodeEksemplar;
        this.judul = b.judul;
        this.pengarang = b.pengarang;
        this.penerbit = b.penerbit;
        this.tempatTerbit = b.tempatTerbit;
        this.status = b.status;
    }

    @Override
    public void pinjam() { this.status = StatusItem.DIPINJAM; }

    @Override
    public void kembalikan() { this.status = StatusItem.TERSEDIA; }

    public String getKodeEksemplar() { return kodeEksemplar; }
    public String getJudul() { return judul; }
    public String getPengarang() { return pengarang; }
    public String getPenerbit() { return penerbit; }
    public String getTempatTerbit() { return tempatTerbit; }
    public StatusItem getStatus() { return status; }

    public static class Builder {
        private String kodeEksemplar;
        private String judul;

    // TODO: lengkapi method dan validasi lanjutan
}
