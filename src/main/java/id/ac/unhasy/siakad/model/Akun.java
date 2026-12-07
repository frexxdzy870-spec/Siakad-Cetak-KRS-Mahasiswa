package id.ac.unhasy.siakad.model;

/** Akun login. Kata sandi hanya disimpan sebagai hash. username mahasiswa = NIM. */
public record Akun(String username, String nama, Peran peran, String sandiHash) {
    @Override
    public String toString() { return username + " - " + nama; }
}
