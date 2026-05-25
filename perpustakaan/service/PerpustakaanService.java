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

    // TODO: lengkapi method dan validasi lanjutan
}
