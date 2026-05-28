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

    // TODO: lengkapi method dan validasi lanjutan
}
