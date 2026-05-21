package perpustakaan.model;

public class Petugas extends Orang {
    private String noHp;
    private String username;
    private String password;

    public Petugas(String id, String nm, String no, String usr, String pw) {
        super(id, nm);
        this.noHp = no;
        this.username = usr;
        this.password = pw;
    }

    public String getNoHp() { return noHp; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
}