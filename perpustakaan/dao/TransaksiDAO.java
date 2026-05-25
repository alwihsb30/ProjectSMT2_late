package perpustakaan.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import perpustakaan.model.Anggota;
import perpustakaan.model.Buku;
import perpustakaan.model.Petugas;
import perpustakaan.model.StatusItem;
import perpustakaan.model.TransaksiBuku;

public class TransaksiDAO implements BaseDAO<TransaksiBuku, Integer> {
    private Connection conn;
    
    // DAO spesifik untuk relasi objek (Menghindari JOIN yang bertabrakan kolom)
    private AnggotaDAO anggotaDAO;
    private BukuDAO bukuDAO;
    private PetugasDAO petugasDAO;

    public TransaksiDAO() {
        this.conn = DatabaseConnection.getConnection(); // Huruf 'b' kecil
        this.anggotaDAO = new AnggotaDAO();
        this.bukuDAO = new BukuDAO();
        this.petugasDAO = new PetugasDAO();
    }

    @Override
    public void tambah(TransaksiBuku item) {
        String sql = "INSERT INTO transaksi_buku (id_anggota, kode_eksemplar, nik, tanggal_pinjam, tgl_harus_kembali, status) VALUES (?, ?, ?, ?, ?, ?)";

        try {
            // 1. Matikan auto-commit untuk memulai transaksi
            conn.setAutoCommit(false); 

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, item.getAnggota().getId());
                pstmt.setString(2, item.getBuku().getKodeEksemplar());
                pstmt.setString(3, item.getPetugas().getId());
                pstmt.setDate(4, new Date(item.getTanggalPinjam().getTime()));
                pstmt.setDate(5, new Date(item.getTanggalHarusKembali().getTime()));
                pstmt.setString(6, item.getStatus().name());

                pstmt.executeUpdate();
                
                // CATATAN PENTING: bukuDAO harus memiliki metode untuk menerima Connection dari luar
                // Contoh: bukuDAO.ubahStatus(conn, kodeEksemplar, status);
                // Jika tidak, Anda bisa menulis ulang eksekusi UPDATE buku langsung di sini 
                // menggunakan PreparedStatement baru dengan 'conn' yang sama.
                updateStatusBukuInternal(item.getBuku().getKodeEksemplar(), StatusItem.DIPINJAM);

                // 2. Commit jika kedua operasi di atas berhasil
                conn.commit(); 

            } catch (SQLException e) {
                // 3. Rollback semua perubahan jika terjadi error
                conn.rollback(); 
                System.err.println("Transaksi di-rollback karena error: " + e.getMessage());
                throw e; // Lemparkan kembali agar Service tahu transaksi gagal
            } finally {
                // 4. Kembalikan state koneksi ke awal
                conn.setAutoCommit(true); 
            }
        } catch (SQLException e) {
            System.err.println("Gagal tambah transaksi sistem: " + e.getMessage());
        }
    }

    // Metode helper khusus dalam TransaksiDAO agar menggunakan Connection (conn) yang sama
    private void updateStatusBukuInternal(String kodeEksemplar, StatusItem status) throws SQLException {
        String sql = "UPDATE buku SET status = ? WHERE kode_eksemplar = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            pstmt.setString(2, kodeEksemplar);
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<TransaksiBuku> ambilSemua() {
        List<TransaksiBuku> transaksiList = new ArrayList<>();
        // PERBAIKAN: Tidak perlu JOIN, cukup ambil data ID
        String sql = "SELECT * FROM transaksi_buku";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                transaksiList.add(rakitObjekTransaksi(rs));
            }
        } catch (SQLException e) {
            System.err.println("Gagal ambil semua transaksi: " + e.getMessage());
        }
        return transaksiList;
    }

    @Override
    public TransaksiBuku ambilBerdasarkanId(Integer id) {
        String sql = "SELECT * FROM transaksi_buku WHERE id_transaksi = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rakitObjekTransaksi(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal cari transaksi: " + e.getMessage());
        }
        return null;

    // TODO: lengkapi method dan validasi lanjutan
}
