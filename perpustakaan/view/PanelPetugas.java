package perpustakaan.view;

import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import perpustakaan.model.Petugas;
import perpustakaan.service.PerpustakaanService;

public class PanelPetugas extends AbstractCRUDPanel<Petugas> {
    private JTextField txtNik;
    private JTextField txtNama;
    private JTextField txtNoHp;
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public PanelPetugas(PerpustakaanService service) {
        super(service);
        setupActionListenersPetugas();
        loadData(); // PERBAIKAN: Memanggil data otomatis saat tab dibuat
    }

    @Override
    protected void initFormComponents(JPanel formPanel) {
        formPanel.setLayout(new GridLayout(5, 2, 5, 5));

        txtNik = new JTextField();
        txtNama = new JTextField();
        txtNoHp = new JTextField();
        txtUsername = new JTextField();
        txtPassword = new JPasswordField();

        formPanel.add(new JLabel("NIK"));
        formPanel.add(txtNik);

        formPanel.add(new JLabel("Nama Lengkap"));
        formPanel.add(txtNama);

        formPanel.add(new JLabel("No HP"));
        formPanel.add(txtNoHp);

        formPanel.add(new JLabel("Username"));
        formPanel.add(txtUsername);

        formPanel.add(new JLabel("Password"));
        formPanel.add(txtPassword);
    }

    @Override
    protected void loadData() {
        tableModel.setColumnIdentifiers(new String[] {
                "NIK", "Nama", "No HP", "Username", "Password"
        });

        tableModel.setRowCount(0);

        for (Petugas p : service.ambilSemuaPetugas()) {
            tableModel.addRow(new Object[] {
                    p.getId(),
                    p.getNama(),
                    p.getNoHp(),
                    p.getUsername(),
                    "********" // Menyamarkan password di tabel demi keamanan
            });
        }
    } 

    @Override
    protected void bersihkanForm() {
        txtNik.setText("");
        txtNik.setEditable(true); // Buka kembali kuncian NIK
        txtNama.setText("");
        txtNoHp.setText("");
        txtUsername.setText("");
        txtPassword.setText("");

        tabelData.clearSelection();
    }

    @Override

    // TODO: lengkapi method dan validasi lanjutan
}
