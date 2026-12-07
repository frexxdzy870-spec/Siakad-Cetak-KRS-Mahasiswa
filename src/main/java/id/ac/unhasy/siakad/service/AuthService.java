package id.ac.unhasy.siakad.service;

import id.ac.unhasy.siakad.model.Akun;
import id.ac.unhasy.siakad.model.Mahasiswa;
import id.ac.unhasy.siakad.model.Peran;
import id.ac.unhasy.siakad.model.Sesi;
import id.ac.unhasy.siakad.repository.SiakadRepository;
import java.util.List;

/**
 * Login dan pengelolaan akun.
 * Mahasiswa yang belum punya baris akun memakai NIM sebagai kata sandi awal.
 */
public class AuthService {
    public static final String ADMIN_AWAL = "admin";
    public static final String SANDI_ADMIN_AWAL = "admin123";
    private static final int MIN_SANDI = 6;

    private final SiakadRepository repo;

    public AuthService(SiakadRepository repo) { this.repo = repo; }

    /** Membuat akun admin pertama bila belum ada admin. */
    public void siapkanAdmin() {
        if (repo.semuaAkun().stream().noneMatch(a -> a.peran() == Peran.ADMIN)) {
            repo.simpanAkun(new Akun(ADMIN_AWAL, "Administrator", Peran.ADMIN, KataSandi.hash(SANDI_ADMIN_AWAL)));
        }
    }

    public Sesi login(String username, String sandi) {
        String u = username.trim();
        Akun akun = repo.cariAkun(u).orElse(null);
        if (akun != null) {
            if (KataSandi.cocok(sandi, akun.sandiHash())) {
                // nama mahasiswa diambil dari data terbaru, bukan salinan saat akun dibuat
                Mahasiswa m = akun.peran() == Peran.MAHASISWA ? cariMahasiswa(u) : null;
                return new Sesi(akun.username(), m != null ? m.getNama() : akun.nama(), akun.peran());
            }
        } else {
            Mahasiswa m = cariMahasiswa(u);
            if (m != null && m.getNim().equals(sandi)) {
                return new Sesi(m.getNim(), m.getNama(), Peran.MAHASISWA);
            }
        }
        throw new IllegalArgumentException("Username atau kata sandi salah.");
    }

    /** True bila masih memakai kata sandi bawaan sehingga wajib diganti. */
    public boolean wajibGantiSandi(Sesi sesi) {
        Akun akun = repo.cariAkun(sesi.username()).orElse(null);
        if (akun == null) return true;
        return switch (akun.peran()) {
            case ADMIN -> KataSandi.cocok(SANDI_ADMIN_AWAL, akun.sandiHash());
            case DOSEN, MAHASISWA -> KataSandi.cocok(akun.username(), akun.sandiHash());
        };
    }

    public void gantiSandi(Sesi sesi, String lama, String baru) {
        login(sesi.username(), lama);
        wajib(baru.length() >= MIN_SANDI, "Kata sandi baru minimal " + MIN_SANDI + " karakter.");
        wajib(!baru.equals(lama) && !baru.equals(sesi.username()) && !baru.equals(SANDI_ADMIN_AWAL),
                "Gunakan kata sandi yang berbeda dari bawaan dan kata sandi lama.");
        repo.simpanAkun(new Akun(sesi.username(), sesi.nama(), sesi.peran(), KataSandi.hash(baru)));
    }

    public List<Akun> daftarDosen(Sesi sesi) {
        hanyaAdmin(sesi);
        return repo.semuaAkun().stream().filter(a -> a.peran() == Peran.DOSEN).toList();
    }

    /** Kata sandi awal dosen sama dengan username-nya. */
    public void tambahDosen(Sesi sesi, String username, String nama) {
        hanyaAdmin(sesi);
        String u = username.trim().toLowerCase();
        wajib(u.matches("[a-z][a-z0-9._-]{2,29}"),
                "Username dosen 3-30 karakter, diawali huruf, tanpa spasi.");
        wajib(!nama.isBlank(), "Nama dosen harus diisi.");
        wajib(repo.cariAkun(u).isEmpty(), "Username tersebut sudah dipakai.");
        repo.simpanAkun(new Akun(u, nama.trim(), Peran.DOSEN, KataSandi.hash(u)));
    }

    public void resetSandiDosen(Sesi sesi, String username) {
        Akun a = dosen(sesi, username);
        repo.simpanAkun(new Akun(a.username(), a.nama(), a.peran(), KataSandi.hash(a.username())));
    }

    public void hapusDosen(Sesi sesi, String username) {
        repo.hapusAkun(dosen(sesi, username).username());
    }

    public void resetSandiMahasiswa(Sesi sesi, String nim) {
        hanyaAdmin(sesi);
        wajib(cariMahasiswa(nim) != null, "Data mahasiswa tidak ditemukan.");
        repo.hapusAkun(nim);
    }

    private Akun dosen(Sesi sesi, String username) {
        hanyaAdmin(sesi);
        Akun a = repo.cariAkun(username).orElse(null);
        wajib(a != null && a.peran() == Peran.DOSEN, "Akun dosen tidak ditemukan.");
        return a;
    }

    private Mahasiswa cariMahasiswa(String nim) {
        return repo.semuaMahasiswa().stream().filter(m -> m.getNim().equals(nim)).findFirst().orElse(null);
    }

    private static void hanyaAdmin(Sesi sesi) {
        wajib(sesi.peran() == Peran.ADMIN, "Hanya admin yang dapat mengelola akun.");
    }

    private static void wajib(boolean syarat, String pesan) {
        if (!syarat) throw new IllegalArgumentException(pesan);
    }
}
