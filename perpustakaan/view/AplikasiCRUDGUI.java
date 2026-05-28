package perpustakaan.view;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

import perpustakaan.service.PerpustakaanService;

public class AplikasiCRUDGUI extends JPanel {
    private PerpustakaanService service;
    private JTabbedPane tabbedPane;
    private PanelBuku panelBuku;
    private PanelAnggota panelAnggota;
    private PanelPetugas panelPetugas;
    private PanelTransaksi panelTransaksi;

    public AplikasiCRUDGUI() {
        this.service = new PerpustakaanService();
        initFrame();
        setupTabSync();
    }

    private void initFrame() {
        setLayout(new BorderLayout());

        tabbedPane = new JTabbedPane();

        panelBuku = new PanelBuku(service);
        panelAnggota = new PanelAnggota(service);
        panelPetugas = new PanelPetugas(service); // Mengasumsikan kelas ini telah Anda selesaikan
        panelTransaksi = new PanelTransaksi(service);

        tabbedPane.addTab("Buku", panelBuku);
        tabbedPane.addTab("Anggota", panelAnggota);
        tabbedPane.addTab("Petugas", panelPetugas);
        tabbedPane.addTab("Transaksi", panelTransaksi);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private void setupTabSync() {
        // Memicu pembaruan data secara otomatis saat pengguna berpindah tab
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            java.awt.Component selectedPanel = tabbedPane.getComponentAt(selectedIndex);
            
            if (selectedPanel instanceof AbstractCRUDPanel) {
                // Mensimulasikan klik tombol refresh pada panel yang sedang aktif
                ((AbstractCRUDPanel<?>) selectedPanel).btnRefresh.doClick();
            }
        });
    }
}