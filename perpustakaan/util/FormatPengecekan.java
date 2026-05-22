package perpustakaan.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FormatPengecekan {

    // Menjadikan SimpleDateFormat konstanta agar tidak perlu dibuat berulang kali di memori
    private static final String POLA_TANGGAL = "dd-MM-yyyy";

    public static Date parseTanggal(String tgl) {
        if (tgl == null || tgl.trim().isEmpty()) {
            return null;
        }
        
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(POLA_TANGGAL);
            return sdf.parse(tgl);
        } catch (ParseException e) {
            System.err.println("Gagal parse tanggal: " + e.getMessage());
            return null;
        }
    }

    public static String formatTanggal(Date tgl) {
        // PERBAIKAN: Cegah NullPointerException jika tanggal kosong (misal: belum dikembalikan)
        if (tgl == null) {
            return "-"; 
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat(POLA_TANGGAL);
        return sdf.format(tgl);
    }
}