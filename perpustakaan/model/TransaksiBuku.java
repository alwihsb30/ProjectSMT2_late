package perpustakaan.model;

import java.util.Date;

public class TransaksiBuku {
    private int idTransaksi;
    private Anggota anggota;
    private Buku buku;
    private Petugas petugas;
    private Date tanggalPinjam;
    private Date tanggalHarusKembali;
    private Date tanggalKembali;
    private StatusTransaksi status;

    public TransaksiBuku(int id, Anggota agt, Buku bk, Petugas ptg, Date tglPjm, Date tglHrsKmb) {
        this.idTransaksi = id;
        this.anggota = agt;
        this.buku = bk;
        this.petugas = ptg;
        this.tanggalPinjam = tglPjm;
        this.tanggalHarusKembali = tglHrsKmb;
        this.status = StatusTransaksi.AKTIF;
    }

    public void selesaikanTransaksi(Date tglKmb) {
        this.tanggalKembali = tglKmb;

        if (tanggalKembali.after(tanggalHarusKembali)) {
            this.status = StatusTransaksi.TERLAMBAT;
        } else {
            this.status = StatusTransaksi.SELESAI;
        }

        this.buku.kembalikan();
    }

    public int getIdTransaksi() { return idTransaksi; }
    public Anggota getAnggota() { return anggota; }
    public Buku getBuku() { return buku; }
    public Petugas getPetugas() { return petugas; }
    public Date getTanggalPinjam() { return tanggalPinjam; }
    public Date getTanggalHarusKembali() { return tanggalHarusKembali; }
    public Date getTanggalKembali() { return tanggalKembali; }
    public StatusTransaksi getStatus() { return status; }
}