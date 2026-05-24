package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import perpustakaan.model.Petugas;

public class PetugasDAO implements BaseDAO<Petugas, String> {
    private Connection conn;

    public PetugasDAO() {
        this.conn = DatabaseConnection.getConnection();
    }

    @Override
    public void tambah(Petugas item) {
       String sql = "INSERT INTO petugas (nik, nama, no_hp, username, password) VALUES (?, ?, ?, ?, ?)";

        try(PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, item.getId());
            pstmt.setString(2, item.getNama());
            pstmt.setString(3, item.getNoHp());
            pstmt.setString(4, item.getUsername());
            pstmt.setString(5, item.getPassword());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal menambah petugas: " + e.getMessage());
        }
    }
    
    @Override
    public List<Petugas> ambilSemua() {
                List<Petugas> petugasList = new ArrayList<>();
        String sql = "SELECT * FROM petugas";

        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                petugasList.add(new Petugas(
                    rs.getString("nik"),
                    rs.getString("nama"),
                    rs.getString("no_hp"),
                    rs.getString("username"),
                    rs.getString("password")                    
                ));
            }

        } catch (SQLException e) {
            System.err.println("Gagal mengambil semua petugas: " + e.getMessage());
        }
        return petugasList;
    }

    @Override
    public Petugas ambilBerdasarkanId(String id) {
        String sql = "SELECT * FROM petugas WHERE nik = ?";
        Petugas petugasDitemukan = null;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if(rs.next()) {
                    petugasDitemukan = new Petugas(
                        rs.getString("nik"),
                        rs.getString("nama"),
                        rs.getString("no_hp"),
                        rs.getString("username"),
                        rs.getString("password"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mencari anggota: " + e.getMessage());
        }

        return petugasDitemukan;
    }

    @Override
    public void ubah(Petugas item) {
        String sql = "UPDATE petugas SET nama=?, no_hp=?, username=?, password=? WHERE nik=?";
        try(PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.getNama());
            pstmt.setString(2, item.getNoHp());
            pstmt.setString(3, item.getUsername());
            pstmt.setString(4, item.getPassword());
            pstmt.setString(5, item.getId());
            

            pstmt.executeUpdate();
        } catch(SQLException e) {
            System.err.println("Gagal ubah petugas: " + e.getMessage());
        }
    }

    @Override
    public void hapus(String id) {
        String sql = "DELETE FROM petugas WHERE nik=?";
        try (PreparedStatement p = conn.prepareStatement(sql)) {
            
            p.setString(1, id);
            p.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal hapus petugas: " + e.getMessage());
        }
    }

    public boolean validasiLogin(String usrnm, String pass) {
        // Mencegah SQL Injection dengan PreparedStatement
        String sql = "SELECT * FROM petugas WHERE username = ? AND password = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, usrnm);
            pstmt.setString(2, pass);

            try (ResultSet rs = pstmt.executeQuery()) {
                
                // Jika rs.next() bernilai true, berarti username dan password cocok!
                if (rs.next()) {
                    
                    // 1. Rakit objek Petugas dari data database
                    Petugas petugasAktif = new Petugas(
                            rs.getString("nik"),
                            rs.getString("nama"),
                            rs.getString("no_hp"),
                            rs.getString("username"),
                            rs.getString("password")
                    );
                    
                    // 2. Simpan identitasnya ke dalam SessionManager global
                    perpustakaan.util.SessionManager.getInstance().setPetugasAktif(petugasAktif);
                    
                    return true; // Login Sukses
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal validasi login: " + e.getMessage());
            System.err.println("Error Query: " + sql);
            e.printStackTrace();
        }
        
        // Jika kueri kosong atau terjadi error, kembalikan false
        return false; 
    }
}