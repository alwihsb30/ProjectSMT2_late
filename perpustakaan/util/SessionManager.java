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
        return instance;
    }

    public void setPetugasAktif(Petugas p) {
        this.petugasAktif = p;
    }

    public Petugas getPetugasAktif() {
        return petugasAktif;
    }

    public void clearSession() {
        this.petugasAktif = null;
    }
}