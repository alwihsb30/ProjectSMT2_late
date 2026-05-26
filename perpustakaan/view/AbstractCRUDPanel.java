package perpustakaan.view;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JScrollPane;

import perpustakaan.service.PerpustakaanService;

public abstract class AbstractCRUDPanel<T> extends JPanel {
    protected PerpustakaanService service;
    protected DefaultTableModel tableModel;
    protected JTable tabelData;
    protected JButton btnTambah;
    protected JButton btnUbah;
    protected JButton btnHapus;
    protected JButton btnRefresh;
    protected JButton btnCari;
    protected JTextField txtCari;
    protected JPanel panelFormUtama;

    public AbstractCRUDPanel(PerpustakaanService service) {
        this.service = service;
        initBaseComponents();
        setupBaseActionListeners();
    }

    private void initBaseComponents() {
        setLayout(new BorderLayout());

        // Panel Atas: Tempat form input spesifik (Buku, Anggota, dll) akan diletakkan
        panelFormUtama = new JPanel();
        add(panelFormUtama, BorderLayout.NORTH);

        // Memanggil cetakan abstract agar diisi oleh kelas turunan
        initFormComponents(panelFormUtama);

        // Panel Tengah: Tabel Data
        tableModel = new DefaultTableModel();
        tabelData = new JTable(tableModel);
        add(new JScrollPane(tabelData), BorderLayout.CENTER);

        // Panel Bawah: Tombol Aksi dan Pencarian
        JPanel panelBawah = new JPanel(new FlowLayout());

        btnTambah = new JButton("Tambah");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnRefresh = new JButton("Refresh");

        txtCari = new JTextField(15);
        btnCari = new JButton("Cari");

        panelBawah.add(btnTambah);
        panelBawah.add(btnUbah);
        panelBawah.add(btnHapus);
        panelBawah.add(btnRefresh);
        panelBawah.add(txtCari);
        panelBawah.add(btnCari);

        add(panelBawah, BorderLayout.SOUTH);
    }

    protected void setupBaseActionListeners() {
        btnRefresh.addActionListener(e -> {
            loadData();
            bersihkanForm();
        });

        // Fitur Pencarian Cerdas langsung di dalam JTable
        btnCari.addActionListener(e -> {
            String keyword = txtCari.getText().trim().toLowerCase();
            for (int i = 0; i < tabelData.getRowCount(); i++) {
                boolean ditemukan = false;
                for (int j = 0; j < tabelData.getColumnCount(); j++) {
                    Object value = tabelData.getValueAt(i, j);
                    if (value != null && value.toString().toLowerCase().contains(keyword)) {
                        ditemukan = true;
                        break;
                    }
                }
                if (ditemukan) {
                    tabelData.setRowSelectionInterval(i, i);
                    tabelData.scrollRectToVisible(tabelData.getCellRect(i, 0, true));
                    break;
                }
            }
        });

        // Fitur Pemilihan Baris Otomatis
        tabelData.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tabelData.getSelectedRow();
                if (row >= 0) {
                    isiFormDariTabel(row);
                }
            }
        });
    }

    // =========================================================
    // TEMPLATE METHOD: Wajib diimplementasikan oleh kelas turunan
    // =========================================================
    protected abstract void initFormComponents(JPanel formPanel);
    protected abstract void loadData();
    protected abstract void bersihkanForm();
    protected abstract void isiFormDariTabel(int row);
}