package perpustakaan.util;

import perpustakaan.model.Petugas;

public class SessionManager {
    private static SessionManager instance;
    private Petugas petugasAktif;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }

    // TODO: lengkapi method dan validasi lanjutan
}
