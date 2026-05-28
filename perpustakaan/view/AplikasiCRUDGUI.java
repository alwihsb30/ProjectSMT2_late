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

    // TODO: lengkapi method dan validasi lanjutan
}
