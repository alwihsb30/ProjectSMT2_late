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
        private String pengarang;
        private String penerbit;
        private String tempatTerbit;
        private StatusItem status = StatusItem.TERSEDIA;

        public Builder kodeEksemplar(String k) { this.kodeEksemplar = k; return this; }
        public Builder judul(String j) { this.judul = j; return this; }
        public Builder pengarang(String p) { this.pengarang = p; return this; }
        public Builder penerbit(String p) { this.penerbit = p; return this; }
        public Builder tempatTerbit(String t) { this.tempatTerbit = t; return this; }
        public Builder status(StatusItem s) { this.status = s; return this; }

        public Buku build() { return new Buku(this); } 
    }

    @Override
    public String toString() {
        return this.kodeEksemplar + " - " + this.judul; 
        // Sesuaikan dengan nama atribut kode eksemplar dan judul di kelas Buku Anda
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Buku buku = (Buku) obj;
        return kodeEksemplar != null ? kodeEksemplar.equals(buku.kodeEksemplar) : buku.kodeEksemplar == null;
    }

    public void setStatus(StatusItem tersedia) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setStatus'");
    }
}