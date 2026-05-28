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
    protected void isiFormDariTabel(int row) {
        txtNik.setText(tableModel.getValueAt(row, 0).toString());
        txtNik.setEditable(false); // KUNCI NIK agar tidak diubah saat Update
        
        txtNama.setText(tableModel.getValueAt(row, 1).toString());
        txtNoHp.setText(tableModel.getValueAt(row, 2).toString());
        txtUsername.setText(tableModel.getValueAt(row, 3).toString());
        
        // Kosongkan form password agar user mengetik ulang jika ingin meng-update
        txtPassword.setText(""); 
    }

    private void setupActionListenersPetugas() {
        btnTambah.addActionListener(e -> {
            if (txtNik.getText().trim().isEmpty() || txtUsername.getText().trim().isEmpty() || txtPassword.getPassword().length == 0) {
                JOptionPane.showMessageDialog(this, "NIK, Username, dan Password wajib diisi!", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Petugas p = new Petugas(
                    txtNik.getText().trim(),
                    txtNama.getText().trim(),
                    txtNoHp.getText().trim(),
                    txtUsername.getText().trim(),
                    new String(txtPassword.getPassword())
            );

            service.tambahPetugas(p);
            loadData();
            bersihkanForm();
        });

        btnUbah.addActionListener(e -> {
            if (tabelData.getSelectedRow() == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data petugas yang ingin diubah terlebih dahulu!");
                return;
            }
            
            if (txtPassword.getPassword().length == 0) {
                 JOptionPane.showMessageDialog(this, "Silakan masukkan password (baru/lama) untuk memvalidasi perubahan.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                 return;
            }

            Petugas p = new Petugas(
                    txtNik.getText().trim(), // Menggunakan NIK lama yang dikunci
                    txtNama.getText().trim(),
                    txtNoHp.getText().trim(),
                    txtUsername.getText().trim(),
                    new String(txtPassword.getPassword())
            );

            service.ubahPetugas(p);
            loadData();
            bersihkanForm();
        });

        btnHapus.addActionListener(e -> {
            if (tabelData.getSelectedRow() == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data petugas yang ingin dihapus terlebih dahulu!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus Petugas ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String nik = txtNik.getText().trim();
                service.hapusPetugas(nik);
                loadData();
                bersihkanForm();
            }
        });
    }
}