package perpustakaan.service;

import java.util.Date;
import java.util.List;

import perpustakaan.dao.AnggotaDAO;
import perpustakaan.dao.BukuDAO;
import perpustakaan.dao.PetugasDAO;
import perpustakaan.dao.TransaksiDAO;
import perpustakaan.model.Anggota;
import perpustakaan.model.Buku;
import perpustakaan.model.Petugas;
import perpustakaan.model.StatusItem;
import perpustakaan.model.TransaksiBuku;

public class PerpustakaanService {

    private BukuDAO bukuDAO;
    private AnggotaDAO anggotaDAO;
    private PetugasDAO petugasDAO;
    private TransaksiDAO transaksiDAO;

    public PerpustakaanService() {
        this.bukuDAO = new BukuDAO();
        this.anggotaDAO = new AnggotaDAO();
        this.petugasDAO = new PetugasDAO();
        this.transaksiDAO = new TransaksiDAO();
    }

    // ==========================================
    // LOGIKA BISNIS: TRANSAKSI (PEMINJAMAN & PENGEMBALIAN)
    // ==========================================

    public boolean prosesPeminjaman(String idAng, String kdEks, String idPet, Date tglPjm, Date hrsKmb) {
        // PERBAIKAN 1: Menggunakan ambilBerdasarkanId sesuai standar BaseDAO
        Anggota anggota = anggotaDAO.ambilBerdasarkanId(idAng);
        Buku buku = bukuDAO.ambilBerdasarkanId(kdEks);
        Petugas petugas = petugasDAO.ambilBerdasarkanId(idPet);

        System.out.println("=== DEBUG PEMINJAMAN ===");
        System.out.println("Anggota ditemukan: " + (anggota != null ? anggota.getNama() : "NULL!"));
        System.out.println("Buku ditemukan: " + (buku != null ? buku.getJudul() : "NULL!"));
        System.out.println("Petugas ditemukan: " + (petugas != null ? petugas.getNama() : "NULL!"));
        if (buku != null) {
            System.out.println("Status Buku: " + buku.getStatus());
        }

        // Validasi Relasi: Pastikan semua data eksis
        if (anggota == null || buku == null || petugas == null) {
            return false;
        }

        // Validasi Ketersediaan Buku
        if (buku.getStatus() != StatusItem.TERSEDIA) {
            return false;
        }

        TransaksiBuku transaksi = new TransaksiBuku(0, anggota, buku, petugas, tglPjm, hrsKmb);
        
        // Cukup panggil ini. Di TransaksiDAO yang kita buat sebelumnya, 
        // metode tambah() otomatis akan mengubah status fisik buku menjadi DIPINJAM di DB.
        transaksiDAO.tambah(transaksi); 

        return true;
    }

    public boolean prosesPengembalian(int idTrn, Date tglKmb) {
        TransaksiBuku transaksi = transaksiDAO.ambilBerdasarkanId(idTrn);

        if (transaksi != null) {
            transaksi.selesaikanTransaksi(tglKmb); 
            
            // PERBAIKAN: Ubah status fisik buku menjadi TERSEDIA
            transaksi.getBuku().setStatus(StatusItem.TERSEDIA);
            
            // Saat DAO mengeksekusi ini, item.getBuku().getStatus() sudah bernilai TERSEDIA
            transaksiDAO.ubah(transaksi); 
            return true;
        }
        return false;
    }

    public double hitungDendaPeminjaman(int idTrn) {
        // Langsung cari berdasarkan ID (Optimalisasi Performa)
        TransaksiBuku t = transaksiDAO.ambilBerdasarkanId(idTrn);

        if (t != null) {
            Date aktualKembali = t.getTanggalKembali();
            // Jika belum dikembalikan, gunakan tanggal hari ini untuk simulasi denda sementara
            if (aktualKembali == null) {
                aktualKembali = new Date(); 
            }

            long selisih = aktualKembali.getTime() - t.getTanggalHarusKembali().getTime();
            long hari = selisih / (1000 * 60 * 60 * 24);

            if (hari > 0) {
                return hari * 5000; // Denda Rp 5.000 per hari keterlambatan
            }
        }
        return 0;
    }

    // ==========================================
    // DELEGASI CRUD BUKU
    // ==========================================

    public void tambahBuku(Buku buku) {
        if (buku.getJudul().isEmpty()) {
            throw new IllegalArgumentException("Judul tidak boleh kosong"); // Lebih tepat dari Error
        }
        bukuDAO.tambah(buku);
    }

    public void ubahBuku(Buku buku) { bukuDAO.ubah(buku); }
    public void hapusBuku(String kodeEksemplar) { bukuDAO.hapus(kodeEksemplar); }
    public List<Buku> ambilSemuaBuku() { return bukuDAO.ambilSemua(); }
    public Buku cariBuku(String kodeEksemplar) { return bukuDAO.ambilBerdasarkanId(kodeEksemplar); }

    // ==========================================
    // DELEGASI CRUD ANGGOTA
    // ==========================================

    public void tambahAnggota(Anggota anggota) { anggotaDAO.tambah(anggota); }
    public void ubahAnggota(Anggota anggota) { anggotaDAO.ubah(anggota); }
    public void hapusAnggota(String idAnggota) { anggotaDAO.hapus(idAnggota); }
    public List<Anggota> ambilSemuaAnggota() { return anggotaDAO.ambilSemua(); }
    public Anggota cariAnggota(String idAnggota) { return anggotaDAO.ambilBerdasarkanId(idAnggota); }

    // ==========================================
    // DELEGASI CRUD PETUGAS
    // ==========================================

    public boolean loginPetugas(String username, String password) {
        // Asumsi: Di tugas mandiri PetugasDAO, Anda sudah menambahkan validasiLogin()
        // Jika belum, Anda bisa menambahkannya nanti.
        return petugasDAO.validasiLogin(username, password);
    }

    public void tambahPetugas(Petugas petugas) { petugasDAO.tambah(petugas); }
    public void ubahPetugas(Petugas petugas) { petugasDAO.ubah(petugas); }
    public void hapusPetugas(String idPetugas) { petugasDAO.hapus(idPetugas); }
    public List<Petugas> ambilSemuaPetugas() { return petugasDAO.ambilSemua(); }
    public Petugas cariPetugas(String idPetugas) { return petugasDAO.ambilBerdasarkanId(idPetugas); }

    // ==========================================
    // DELEGASI TRANSAKSI READ-ONLY
    // ==========================================

    public List<TransaksiBuku> ambilSemuaTransaksi() { return transaksiDAO.ambilSemua(); }
    public List<TransaksiBuku> ambilRiwayatTransaksiAnggota(String idAnggota) { 
        return transaksiDAO.ambilRiwayat(idAnggota); 
    }
}