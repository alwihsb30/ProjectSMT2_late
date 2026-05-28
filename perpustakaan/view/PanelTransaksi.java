package perpustakaan.view;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JLabel;
import com.toedter.calendar.JDateChooser;
import perpustakaan.model.Anggota;
import perpustakaan.model.Buku;
import perpustakaan.model.TransaksiBuku;
import perpustakaan.service.PerpustakaanService;
import perpustakaan.util.FormatPengecekan;
import perpustakaan.util.SessionManager;
import java.awt.GridLayout;

public class PanelTransaksi extends AbstractCRUDPanel<TransaksiBuku> {
    private JComboBox<Anggota> cbAnggota;
    private JComboBox<Buku> cbBuku;
    private JDateChooser dateTanggalPinjam;
    private JDateChooser dateTanggalHarusKembali;
    private JDateChooser dateTanggalKembali;

    public PanelTransaksi(PerpustakaanService service) {
        super(service); 
        loadDataComboBox(); 
        loadData();         
        setupActionListenersTransaksi(); 
    }

    @Override
    protected void initFormComponents(JPanel formPanel) {
        formPanel.setLayout(new GridLayout(0, 2, 10, 10)); 
        cbAnggota = new JComboBox<>();
        cbBuku = new JComboBox<>();
        dateTanggalPinjam = new JDateChooser();
        dateTanggalPinjam.setDateFormatString("dd-MM-yyyy"); 
        dateTanggalHarusKembali = new JDateChooser();
        dateTanggalHarusKembali.setDateFormatString("dd-MM-yyyy");
        dateTanggalKembali = new JDateChooser();
        dateTanggalKembali.setDateFormatString("dd-MM-yyyy");

        formPanel.add(new JLabel("Anggota")); formPanel.add(cbAnggota);
        formPanel.add(new JLabel("Buku")); formPanel.add(cbBuku);
        formPanel.add(new JLabel("Tanggal Pinjam")); formPanel.add(dateTanggalPinjam);
        formPanel.add(new JLabel("Tanggal Harus Kembali")); formPanel.add(dateTanggalHarusKembali);
        formPanel.add(new JLabel("Tanggal Kembali (Proses Selesai)")); formPanel.add(dateTanggalKembali);
    }

    @Override
    protected void loadData() {
        tableModel.setColumnIdentifiers(new String[] {"ID", "Anggota", "Buku", "Petugas", "Tanggal Pinjam", "Harus Kembali", "Kembali", "Status"});
        tableModel.setRowCount(0); 
        for (TransaksiBuku t : service.ambilSemuaTransaksi()) {
            tableModel.addRow(new Object[] {
                t.getIdTransaksi(), t.getAnggota().getNama(), t.getBuku().getJudul(), t.getPetugas().getNama(),
                FormatPengecekan.formatTanggal(t.getTanggalPinjam()), FormatPengecekan.formatTanggal(t.getTanggalHarusKembali()), 
                FormatPengecekan.formatTanggal(t.getTanggalKembali()), t.getStatus()
            });
        }
    }

    @Override
    protected void bersihkanForm() {
        if (cbAnggota.getItemCount() > 0) cbAnggota.setSelectedIndex(0);
        if (cbBuku.getItemCount() > 0) cbBuku.setSelectedIndex(0);
        dateTanggalPinjam.setDate(null);
        dateTanggalHarusKembali.setDate(null);
        dateTanggalKembali.setDate(null);
        cbAnggota.setEnabled(true); cbBuku.setEnabled(true);
        dateTanggalPinjam.setEnabled(true); dateTanggalHarusKembali.setEnabled(true);
        tabelData.clearSelection();
    }

    @Override
    protected void isiFormDariTabel(int row) {
        int idTransaksi = (Integer) tableModel.getValueAt(row, 0);
        TransaksiBuku tr = null;
        for (TransaksiBuku t : service.ambilSemuaTransaksi()) {
            if (t.getIdTransaksi() == idTransaksi) { tr = t; break; }
        }
        if (tr != null) {
            dateTanggalPinjam.setDate(tr.getTanggalPinjam());
            dateTanggalHarusKembali.setDate(tr.getTanggalHarusKembali());
            dateTanggalKembali.setDate(tr.getTanggalKembali());
            cbAnggota.setSelectedItem(tr.getAnggota());
            cbBuku.setSelectedItem(tr.getBuku());
        }
        cbAnggota.setEnabled(false); cbBuku.setEnabled(false);
        dateTanggalPinjam.setEnabled(false); dateTanggalHarusKembali.setEnabled(false);
    }

    private void loadDataComboBox() {
        cbAnggota.removeAllItems(); 
        cbBuku.removeAllItems();
        
        for (Anggota a : service.ambilSemuaAnggota()) {
            cbAnggota.addItem(a);        
        }
        for (Buku b : service.ambilSemuaBuku()) {
            // PERBAIKAN: Hanya tampilkan buku yang bisa dipinjam
            if (b.getStatus() == perpustakaan.model.StatusItem.TERSEDIA) {
                cbBuku.addItem(b);
            }
        }
    }

    private void setupActionListenersTransaksi() {
        btnTambah.addActionListener(e -> {
            Anggota a = (Anggota) cbAnggota.getSelectedItem();
            Buku b = (Buku) cbBuku.getSelectedItem();
            var pet = SessionManager.getInstance().getPetugasAktif();

            // PERBAIKAN: Jangan pakai Dummy jika DB tidak punya data ini. 
            // Solusi aman sementara untuk testing: pastikan ambil petugas pertama dari DB
            if (pet == null) {
                var daftarPetugas = service.ambilSemuaPetugas();
                if(daftarPetugas.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Data Petugas di Database kosong! Tambahkan petugas dulu.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                pet = daftarPetugas.get(0); // Ambil petugas asli dari DB
                SessionManager.getInstance().setPetugasAktif(pet);
            }

            if (a == null || b == null || dateTanggalPinjam.getDate() == null || dateTanggalHarusKembali.getDate() == null) {
                JOptionPane.showMessageDialog(this, "Kelengkapan data input belum terpenuhi!", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean sukses = service.prosesPeminjaman(a.getId(), b.getKodeEksemplar(), pet.getId(), dateTanggalPinjam.getDate(), dateTanggalHarusKembali.getDate());
            if (sukses) {
                JOptionPane.showMessageDialog(this, "Peminjaman berhasil disimpan!");
                loadData(); 
                bersihkanForm();
                loadDataComboBox(); // PERBAIKAN: Refresh combobox agar buku yang baru dipinjam hilang dari daftar
            } else {
                // Ubah pesan error menjadi lebih umum karena gagal bisa dari ID Anggota/Petugas/Buku
                JOptionPane.showMessageDialog(this, "Transaksi Gagal! Pastikan data Anggota, Buku, dan Petugas valid di Database.", "Error Peminjaman", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}