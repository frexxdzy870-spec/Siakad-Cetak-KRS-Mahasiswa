package id.ac.unhasy.siakad.model;

/** Identitas pengguna yang sedang login. Berlaku sampai logout atau aplikasi ditutup. */
public record Sesi(String username, String nama, Peran peran) { }
