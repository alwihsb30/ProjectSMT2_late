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
        txtKodeEksemplar.setText("");
        txtKodeEksemplar.setEditable(true); // Buka kembali kuncian ID
        txtJudul.setText("");
        txtPengarang.setText("");
        txtPenerbit.setText("");
        txtTempatTerbit.setText("");
        cbStatus.setSelectedIndex(0);

        tabelData.clearSelection();
    }

    @Override
    protected void isiFormDariTabel(int row) {
        txtKodeEksemplar.setText(tableModel.getValueAt(row, 0).toString());
        txtKodeEksemplar.setEditable(false); // KUNCI Kode Eksemplar agar tidak diubah saat Update

        txtJudul.setText(tableModel.getValueAt(row, 1).toString());
        txtPengarang.setText(tableModel.getValueAt(row, 2).toString());
        txtPenerbit.setText(tableModel.getValueAt(row, 3).toString());
        txtTempatTerbit.setText(tableModel.getValueAt(row, 4).toString());
        cbStatus.setSelectedItem(tableModel.getValueAt(row, 5).toString());
    }

    private void setupActionListenersBuku() {
        btnTambah.addActionListener(e -> {
            if (txtKodeEksemplar.getText().trim().isEmpty() || txtJudul.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Kode Eksemplar dan Judul tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Buku b = new Buku.Builder()
                    .kodeEksemplar(txtKodeEksemplar.getText())
                    .judul(txtJudul.getText())
                    .pengarang(txtPengarang.getText())
                    .penerbit(txtPenerbit.getText())
                    .tempatTerbit(txtTempatTerbit.getText())
                    .status(StatusItem.valueOf((String) cbStatus.getSelectedItem()))
                    .build();

            service.tambahBuku(b);
            loadData();
            bersihkanForm();
        });

        btnUbah.addActionListener(e -> {
            if (tabelData.getSelectedRow() == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data buku yang ingin diubah terlebih dahulu!");
                return;
            }

            Buku b = new Buku.Builder()
                    .kodeEksemplar(txtKodeEksemplar.getText()) // Menggunakan ID lama yang sedang dikunci
                    .judul(txtJudul.getText())
                    .pengarang(txtPengarang.getText())
                    .penerbit(txtPenerbit.getText())
                    .tempatTerbit(txtTempatTerbit.getText())
                    .status(StatusItem.valueOf((String) cbStatus.getSelectedItem()))
                    .build();

            service.ubahBuku(b);
            loadData();
            bersihkanForm();
        });

        btnHapus.addActionListener(e -> {
            if (tabelData.getSelectedRow() == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data buku yang ingin dihapus terlebih dahulu!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus Buku ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String kode = txtKodeEksemplar.getText();
                service.hapusBuku(kode);
                loadData();
                bersihkanForm();
            }
        });
    }
}