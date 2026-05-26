package perpustakaan.view;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import perpustakaan.model.Buku;
import perpustakaan.model.StatusItem;
import perpustakaan.service.PerpustakaanService;
import java.awt.GridLayout;
import javax.swing.JLabel;

public class PanelBuku extends AbstractCRUDPanel<Buku> {
    private JTextField txtKodeEksemplar;
    private JTextField txtJudul;
    private JTextField txtPengarang;
    private JTextField txtPenerbit;
    private JTextField txtTempatTerbit;
    private JComboBox<String> cbStatus;

    public PanelBuku(PerpustakaanService service) {
        super(service);
        setupActionListenersBuku();
        loadData(); // PERBAIKAN: Memanggil data otomatis saat tab dibuat
    }

    @Override
    protected void initFormComponents(JPanel formPanel) {
        formPanel.setLayout(new GridLayout(6, 2, 5, 5));

        txtKodeEksemplar = new JTextField();
        txtJudul = new JTextField();
        txtPengarang = new JTextField();
        txtPenerbit = new JTextField();
        txtTempatTerbit = new JTextField();

        cbStatus = new JComboBox<>(new String[] { "TERSEDIA", "DIPINJAM", "HILANG", "RUSAK" });

        formPanel.add(new JLabel("Kode Eksemplar"));
        formPanel.add(txtKodeEksemplar);

        formPanel.add(new JLabel("Judul"));
        formPanel.add(txtJudul);

        formPanel.add(new JLabel("Pengarang"));
        formPanel.add(txtPengarang);

        formPanel.add(new JLabel("Penerbit"));
        formPanel.add(txtPenerbit);

        formPanel.add(new JLabel("Tempat Terbit"));
        formPanel.add(txtTempatTerbit);

        formPanel.add(new JLabel("Status"));
        formPanel.add(cbStatus);
    }

    @Override
    protected void loadData() {
        tableModel.setColumnIdentifiers(new String[] {
                "Kode", "Judul", "Pengarang", "Penerbit", "Tempat Terbit", "Status"
        });

        tableModel.setRowCount(0);

        for (Buku b : service.ambilSemuaBuku()) {
            tableModel.addRow(new Object[] {
                    b.getKodeEksemplar(),
                    b.getJudul(),
                    b.getPengarang(),
                    b.getPenerbit(),
                    b.getTempatTerbit(),
                    b.getStatus().name()
            });
        }
    }

    @Override
    protected void bersihkanForm() {

    // TODO: lengkapi method dan validasi lanjutan
}
