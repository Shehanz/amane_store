package model;

public class Akun {

    private final Long idPengguna;
    private final String nama;
    private final String role;

    public Akun(Long idPengguna, String nama, String role) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.role = role;
    }

    public Long getIdPengguna() {
        return idPengguna;
    }

    public String getNama() {
        return nama;
    }

    public String getRole() {
        return role;
    }

    public boolean memilikiPeran(String peran) {

        return role != null
                && peran != null
                && role.trim().equalsIgnoreCase(peran.trim());
    }

    public boolean isAdmin() {
        return memilikiPeran("ADMIN");
    }

    public boolean isCustomer() {
        return memilikiPeran("CUSTOMER");
    }

    public boolean isKasir() {
        return memilikiPeran("KASIR");
    }
}
