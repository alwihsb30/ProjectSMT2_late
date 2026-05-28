package perpustakaan.main;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import perpustakaan.view.AplikasiCRUDGUI;

public class Main {

    public static void main(String[] args) {
        
        // Menjalankan GUI di dalam Event Dispatch Thread agar aman dan responsif
        SwingUtilities.invokeLater(() -> {
            try {
                // Mengubah desain antarmuka agar mengikuti tema bawaan OS (Windows/Mac/Linux)
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Gagal mengatur tema UI: " + e.getMessage());
            }

            // 1. Membuat Jendela Utama (Frame)
            JFrame frame = new JFrame("Sistem Informasi Perpustakaan - Aplikasi CRUD");
            
            // 2. Memastikan program berhenti sepenuhnya ketika tombol 'X' ditekan
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            
            // 3. Mengatur ukuran awal jendela (1024x768 adalah standar yang nyaman)
            frame.setSize(1024, 768);
            
            // 4. Memastikan jendela muncul tepat di tengah-tengah layar komputer
            frame.setLocationRelativeTo(null);

            // 5. Memanggil rakitan antarmuka yang sudah kita selesaikan
            AplikasiCRUDGUI aplikasi = new AplikasiCRUDGUI();
            frame.add(aplikasi); // Memasukkan panel ke dalam frame utama

            // 6. Tampilkan aplikasi ke layar!
            frame.setVisible(true);
        });
    }
}