package perpustakaan.view;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import perpustakaan.model.Anggota;
import perpustakaan.service.PerpustakaanService;
import java.awt.GridLayout;
import javax.swing.JLabel;

public class PanelAnggota extends AbstractCRUDPanel<Anggota> {
    private JTextField txtIdAnggota;
    private JTextField txtNama;
    private JTextField txtAngkatan;
    private JTextField txtFakultas;
    private JTextField txtDepartmen;
    private JTextField txtProdi;
    private JTextField txtSeleksiMasuk;
    private JComboBox<String> cbStrata;

    public PanelAnggota(PerpustakaanService service) {
        super(service);
        setupActionListenersAnggota();
    }

    @Override
    protected void initFormComponents(JPanel formPanel) {
        formPanel.setLayout(new GridLayout(8, 2, 5, 5));

        txtIdAnggota = new JTextField();
        txtNama = new JTextField();
        txtAngkatan = new JTextField();
        txtFakultas = new JTextField();
        txtDepartmen = new JTextField();
        txtProdi = new JTextField();
        txtSeleksiMasuk = new JTextField();

        cbStrata = new JComboBox<>(new String[] { "D3", "S1", "S2", "S3" });

        formPanel.add(new JLabel("ID Anggota (NIM)"));
        formPanel.add(txtIdAnggota);

        formPanel.add(new JLabel("Nama Lengkap"));
        formPanel.add(txtNama);

        formPanel.add(new JLabel("Angkatan"));
        formPanel.add(txtAngkatan);

        formPanel.add(new JLabel("Fakultas"));
        formPanel.add(txtFakultas);

        formPanel.add(new JLabel("Departemen"));
        formPanel.add(txtDepartmen);

        formPanel.add(new JLabel("Strata"));
        formPanel.add(cbStrata);

        formPanel.add(new JLabel("Prodi"));
        formPanel.add(txtProdi);

        formPanel.add(new JLabel("Seleksi Masuk"));
        formPanel.add(txtSeleksiMasuk);
    }

    @Override
    protected void loadData() {
        tableModel.setColumnIdentifiers(new String[] {
                "ID", "Nama", "Angkatan", "Fakultas", "Departemen", "Strata", "Prodi", "Seleksi Masuk"
        });

        tableModel.setRowCount(0);

        for (Anggota a : service.ambilSemuaAnggota()) {
            tableModel.addRow(new Object[] {
                    a.getId(),
                    a.getNama(),
                    a.getAngkatan(),
                    a.getFakultas(),
                    a.getDepartemen(),
                    a.getStrata(),
                    a.getProdi(),
                    a.getSeleksiMasuk()
            });
        }
    }

    @Override
    protected void bersihkanForm() {
        txtIdAnggota.setText("");

    // TODO: lengkapi method dan validasi lanjutan
}
