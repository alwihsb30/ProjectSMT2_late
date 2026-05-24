package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import perpustakaan.model.Buku;
import perpustakaan.model.StatusItem;

public class BukuDAO implements BaseDAO<Buku, String> {
    private Connection conn;

    public BukuDAO() {
        // Menggunakan DatabaseConnection yang huruf 'b'-nya kecil (sesuai revisi sebelumnya)
        this.conn = DatabaseConnection.getConnection(); 
    }

    @Override
    public void tambah(Buku item) {
        // PERBAIKAN: Menggunakan INSERT INTO, bukan UPDATE
        String sql = "INSERT INTO buku (kode_eksemplar, judul, pengarang, penerbit, tempat_terbit, status) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.getKodeEksemplar());
            pstmt.setString(2, item.getJudul());
            pstmt.setString(3, item.getPengarang());
            pstmt.setString(4, item.getPenerbit());
            pstmt.setString(5, item.getTempatTerbit()); // Sesuai revisi class Buku
            pstmt.setString(6, item.getStatus().name());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal tambah buku: " + e.getMessage());
        }
    }

    @Override
    public List<Buku> ambilSemua() {
        List<Buku> bukuList = new ArrayList<>();
        String sql = "SELECT * FROM buku";

        // Menggunakan try-with-resources ganda agar ResultSet juga otomatis ditutup
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Buku buku = new Buku.Builder()
                        .kodeEksemplar(rs.getString("kode_eksemplar")) // Sesuai ERD
                        .judul(rs.getString("judul"))
                        .pengarang(rs.getString("pengarang"))
                        .penerbit(rs.getString("penerbit"))
                        .tempatTerbit(rs.getString("tempat_terbit")) // Sesuai ERD
                        .status(StatusItem.valueOf(rs.getString("status")))
                        .build();
                bukuList.add(buku);
            }

        } catch (SQLException e) {
            System.err.println("Gagal ambil semua buku: " + e.getMessage());
        }
        return bukuList;
    }

    @Override
    public Buku ambilBerdasarkanId(String id) {
        // PERBAIKAN: Ini adalah metode cariBuku Anda yang diubah namanya agar sesuai interface
        String sql = "SELECT * FROM buku WHERE kode_eksemplar = ?";
        Buku bukuDitemukan = null;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    bukuDitemukan = new Buku.Builder()
                            .kodeEksemplar(rs.getString("kode_eksemplar"))
                            .judul(rs.getString("judul"))
                            .pengarang(rs.getString("pengarang"))
                            .penerbit(rs.getString("penerbit"))
                            .tempatTerbit(rs.getString("tempat_terbit"))
                            .status(StatusItem.valueOf(rs.getString("status")))
                            .build();
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mencari buku: " + e.getMessage());
            System.err.println("Error Query: " + sql);
            e.printStackTrace();
        }

        return bukuDitemukan; 
    }

    @Override
    public void ubah(Buku item) {
        // PERBAIKAN: Melanjutkan kueri UPDATE Anda yang terputus
        String sql = "UPDATE buku SET judul=?, pengarang=?, penerbit=?, tempat_terbit=?, status=? WHERE kode_eksemplar=?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.getJudul());
            pstmt.setString(2, item.getPengarang());
            pstmt.setString(3, item.getPenerbit());
            pstmt.setString(4, item.getTempatTerbit());
            pstmt.setString(5, item.getStatus().name());
            pstmt.setString(6, item.getKodeEksemplar());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal ubah buku: " + e.getMessage());
        }
    }

    @Override
    public void hapus(String id) {
        // PERBAIKAN: Menggunakan kode_eksemplar sesuai ERD dan menambahkan try-with-resources
        String sql = "DELETE FROM buku WHERE kode_eksemplar=?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
             System.err.println("Gagal hapus buku: " + e.getMessage());
        }
    }

    // Ekstra: Metode ini sangat cerdas! Akan sangat berguna nanti untuk TransaksiBuku
    public void ubahStatus(String kodeEksemplar, StatusItem status) {
        String sql = "UPDATE buku SET status=? WHERE kode_eksemplar=?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            pstmt.setString(2, kodeEksemplar);
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error ubah status buku: " + e.getMessage());
        }
    }
}