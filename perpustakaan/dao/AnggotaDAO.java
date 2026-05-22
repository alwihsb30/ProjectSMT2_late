package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Statement;

import perpustakaan.model.Anggota;

public class AnggotaDAO implements BaseDAO<Anggota, String> {
    private Connection conn;

    public AnggotaDAO() {
        this.conn = DatabaseConnection.getConnection();
    }

    @Override
    public void tambah(Anggota item) {
        String sql = "INSERT INTO anggota (id_anggota, nama, angkatan, fakultas, departemen, strata, prodi, seleksi_masuk) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql);) {
            pstmt.setString(1, item.getId());
            pstmt.setString(2, item.getNama());
            pstmt.setString(3, item.getAngkatan());
            pstmt.setString(4, item.getFakultas());
            pstmt.setString(5, item.getDepartemen());
            pstmt.setString(6, item.getStrata());
            pstmt.setString(7, item.getProdi());
            pstmt.setString(8, item.getSeleksiMasuk());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal tambah anggota: " + e.getMessage());
        }
    }

    @Override
    public List<Anggota> ambilSemua() {
        List<Anggota> anggotaList = new ArrayList<>();
        String sql = "SELECT * FROM anggota";

        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                anggotaList.add(new Anggota(
                        rs.getString("id_anggota"),
                        rs.getString("nama"),
                        rs.getString("angkatan"),
                        rs.getString("fakultas"),
                        rs.getString("departemen"),
                        rs.getString("strata"),
                        rs.getString("prodi"),
                        rs.getString("seleksi_masuk")));
            }

        } catch (SQLException e) {
            System.err.println("Gagal ambil semua petugas: " + e.getMessage());
        }
        return anggotaList;
    }

    @Override
    public Anggota ambilBerdasarkanId(String id) {
        String sql = "SELECT * FROM anggota WHERE id_anggota = ?";
        Anggota anggotaDitemukan = null;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if(rs.next()) {
                    anggotaDitemukan = new Anggota(
                        rs.getString("id_anggota"),
                        rs.getString("nama"),
                        rs.getString("angkatan"),
                        rs.getString("fakultas"),
                        rs.getString("departemen"),
                        rs.getString("strata"),
                        rs.getString("prodi"),
                        rs.getString("seleksi_masuk"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mencari anggota: " + e.getMessage());
            System.err.println("Error Query: " + sql);
            e.printStackTrace();
        }
        return anggotaDitemukan;
    }

    @Override
    public void ubah(Anggota item) {
        String sql = "UPDATE anggota  SET nama=?, angkatan=?, fakultas=?, departemen=?, strata=?, prodi=?, seleksi_masuk=? WHERE id_anggota=?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.getNama());
            pstmt.setString(2, item.getAngkatan());
            pstmt.setString(3, item.getFakultas());
            pstmt.setString(4, item.getDepartemen());
            pstmt.setString(5, item.getStrata());
            pstmt.setString(5, item.getProdi());
            pstmt.setString(7, item.getSeleksiMasuk());
            pstmt.setString(8, item.getId());

            pstmt.executeUpdate();
        } catch (Exception e) {
            System.err.println("Gagal ubah Anggota: " + e.getMessage());
        }
    }

    @Override
    public void hapus(String id) {
        String sql = "DELETE FROM anggota WHERE id_anggota=?";

        try {
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error ubah stattus Anggot: " + e.getMessage());
        }
    }
}