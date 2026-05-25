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
    }

    @Override
    public void ubah(TransaksiBuku item) {
        // PERBAIKAN: Masukkan kolom tanggal_pinjam dan tgl_harus_kembali ke dalam UPDATE kueri
        String sql = "UPDATE transaksi_buku SET id_anggota = ?, kode_eksemplar = ?, nik = ?, tanggal_pinjam = ?, tgl_harus_kembali = ?, tanggal_kembali = ?, status = ? WHERE id_transaksi = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.getAnggota().getId());
            pstmt.setString(2, item.getBuku().getKodeEksemplar());
            pstmt.setString(3, item.getPetugas().getId());
            pstmt.setDate(4, new java.sql.Date(item.getTanggalPinjam().getTime()));
            pstmt.setDate(5, new java.sql.Date(item.getTanggalHarusKembali().getTime()));
            
            if (item.getTanggalKembali() != null) {
                pstmt.setDate(6, new java.sql.Date(item.getTanggalKembali().getTime()));
            } else {
                pstmt.setNull(6, java.sql.Types.DATE);
            }
            
            pstmt.setString(7, item.getStatus().name());
            pstmt.setInt(8, item.getIdTransaksi());

            pstmt.executeUpdate();
            
            // Sinkronisasi status fisik buku di database
            bukuDAO.ubahStatus(item.getBuku().getKodeEksemplar(), item.getBuku().getStatus());

        } catch (SQLException e) {
            System.err.println("Gagal ubah transaksi: " + e.getMessage());
        }
    }

    @Override
    public void hapus(Integer id) {
        String sql = "DELETE FROM transaksi_buku WHERE id_transaksi=?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal hapus transaksi: " + e.getMessage());
        }
    }

    // --- METODE PENCARIAN SPESIFIK & HELPER ---

    public List<TransaksiBuku> ambilRiwayat(String idAgt) {
        // PERBAIKAN: Menggunakan Kueri SQL jauh lebih cepat daripada melooping semua data
        List<TransaksiBuku> riwayat = new ArrayList<>();
        String sql = "SELECT * FROM transaksi_buku WHERE id_anggota = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idAgt);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    riwayat.add(rakitObjekTransaksi(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal ambil riwayat: " + e.getMessage());
        }
        return riwayat;
    }

    public TransaksiBuku cariTransaksiAktif(String idAgt, String kodeEks) {
        // PERBAIKAN: Optimalisasi performa menggunakan Kueri spesifik di database
        String sql = "SELECT * FROM transaksi_buku WHERE id_anggota = ? AND kode_eksemplar = ? AND status = 'AKTIF'";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, idAgt);
            pstmt.setString(2, kodeEks);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rakitObjekTransaksi(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal cari transaksi aktif: " + e.getMessage());
        }
        return null;
    }
    
    // Helper Method (Memusatkan logika perakitan relasi objek agar kode tidak diulang-ulang)
    private TransaksiBuku rakitObjekTransaksi(ResultSet rs) throws SQLException {
        Anggota anggota = anggotaDAO.ambilBerdasarkanId(rs.getString("id_anggota"));
        Buku buku = bukuDAO.ambilBerdasarkanId(rs.getString("kode_eksemplar"));
        Petugas petugas = petugasDAO.ambilBerdasarkanId(rs.getString("nik")); // atau id_petugas sesuai perbaikan sebelumnya

        TransaksiBuku tb = new TransaksiBuku(
            rs.getInt("id_transaksi"), anggota, buku, petugas,
            rs.getDate("tanggal_pinjam"), rs.getDate("tgl_harus_kembali")
        );

        // PERBAIKAN 1: Ambil tanggal kembali secara aman
        java.sql.Date tglKembaliDb = rs.getDate("tanggal_kembali");
        if (tglKembaliDb != null) {
            // Gunakan reflection atau buat setter jika status perlu dipaksa, 
            // atau gunakan metode selesaikanTransaksi secara hati-hati hanya jika data valid
            tb.selesaikanTransaksi(new java.util.Date(tglKembaliDb.getTime()));
        }

        // PERBAIKAN 2: TIMPA status objek dengan STATUS ASLI yang ada di kolom database!
        String statusDb = rs.getString("status");
        if (statusDb != null) {
            try {
                // Kita bypass status otomatisnya dengan status riil dari database
                java.lang.reflect.Field fieldStatus = TransaksiBuku.class.getDeclaredField("status");
                fieldStatus.setAccessible(true);
                fieldStatus.set(tb, perpustakaan.model.StatusTransaksi.valueOf(statusDb));
            } catch (Exception e) {
                System.err.println("Gagal memetakan status dari DB: " + e.getMessage());
            }
        }

        return tb;
    }
}