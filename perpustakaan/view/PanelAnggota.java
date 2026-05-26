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
        txtIdAnggota.setEditable(true); // Buka kembali kuncian ID Anggota
        txtNama.setText("");
        txtAngkatan.setText("");
        txtFakultas.setText("");
        txtDepartmen.setText("");
        txtProdi.setText("");
        txtSeleksiMasuk.setText("");
        cbStrata.setSelectedIndex(0);
        
        tabelData.clearSelection();
    }

    @Override
    protected void isiFormDariTabel(int row) {
        txtIdAnggota.setText(tableModel.getValueAt(row, 0).toString());
        txtIdAnggota.setEditable(false); // KUNCI ID Anggota agar tidak diubah saat Update
        
        txtNama.setText(tableModel.getValueAt(row, 1).toString());
        txtAngkatan.setText(tableModel.getValueAt(row, 2).toString());
        txtFakultas.setText(tableModel.getValueAt(row, 3).toString());
        txtDepartmen.setText(tableModel.getValueAt(row, 4).toString());
        cbStrata.setSelectedItem(tableModel.getValueAt(row, 5).toString());
        txtProdi.setText(tableModel.getValueAt(row, 6).toString());
        txtSeleksiMasuk.setText(tableModel.getValueAt(row, 7).toString());
    }

    private void setupActionListenersAnggota() {
        // Aksi Tambah
        btnTambah.addActionListener(e -> {
            // Validasi sederhana
            if(txtIdAnggota.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "ID Anggota tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            Anggota a = new Anggota(
                    txtIdAnggota.getText(), txtNama.getText(), txtAngkatan.getText(),
                    txtFakultas.getText(), txtDepartmen.getText(),
                    ((String) cbStrata.getSelectedItem()),
                    txtProdi.getText(), txtSeleksiMasuk.getText()
            );

            service.tambahAnggota(a);
            loadData();
            bersihkanForm();
        });

        // Aksi Ubah (Update)
        btnUbah.addActionListener(e -> {
            if (tabelData.getSelectedRow() == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data yang ingin diubah terlebih dahulu!");
                return;
            }

            Anggota a = new Anggota(
                    txtIdAnggota.getText(), // Menggunakan ID lama yang sedang dikunci
                    txtNama.getText(), txtAngkatan.getText(),
                    txtFakultas.getText(), txtDepartmen.getText(),
                    ((String) cbStrata.getSelectedItem()),
                    txtProdi.getText(), txtSeleksiMasuk.getText()
            );

            service.ubahAnggota(a);
            loadData();
            bersihkanForm();
        });

        // Aksi Hapus (Delete)
        btnHapus.addActionListener(e -> {
            if (tabelData.getSelectedRow() == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus terlebih dahulu!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus Anggota ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String idAnggota = txtIdAnggota.getText();
                service.hapusAnggota(idAnggota);
                loadData();
                bersihkanForm();
            }
        });
    }
}