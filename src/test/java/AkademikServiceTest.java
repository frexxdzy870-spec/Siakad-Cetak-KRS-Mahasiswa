import id.ac.unhasy.siakad.model.MataKuliah;
import id.ac.unhasy.siakad.model.Peran;
import id.ac.unhasy.siakad.model.Sesi;
import id.ac.unhasy.siakad.service.AuthService;
import id.ac.unhasy.siakad.repository.JadwalAwal;
import id.ac.unhasy.siakad.service.AkademikService;

/** Uji aturan bisnis tanpa pustaka tambahan. */
public class AkademikServiceTest {
    static int lulus;

    public static void main(String[] args) {
        MemoriRepository repo = new MemoriRepository();
        JadwalAwal.daftar().forEach(repo::tambahMataKuliah);
        Sesi admin = new Sesi("admin", "Administrator", Peran.ADMIN);
        AkademikService s = new AkademikService(repo, admin);
        MataKuliah pbo = JadwalAwal.daftar().get(0);

        s.tambahMahasiswa("123", "Uji", "80");
        cek(s.semuaMahasiswa().get(0).getGrade().equals("B"), "grade B untuk 80");
        tolak(() -> s.tambahMahasiswa("123", "Ganda", "70"), "NIM ganda");
        tolak(() -> s.tambahMahasiswa("124", "X", "101"), "nilai di atas 100");
        tolak(() -> s.tambahMahasiswa("124", "X", "NaN"), "nilai NaN");
        tolak(() -> s.tambahMahasiswa("abc", "X", "70"), "NIM bukan angka");
        s.ubahMahasiswa("123", "Uji Baru", "55,5");
        cek(s.semuaMahasiswa().get(0).getStatus().equals("Tidak Lulus"), "ubah data dan status");

        s.tambahKrs("123", pbo);
        tolak(() -> s.tambahKrs("123", pbo), "mata kuliah ganda");
        MataKuliah bentrok = new MataKuliah("Bentrok", "Senin", "10:00 - 11:00", 2, "R", "D");
        s.tambahMataKuliah(bentrok);
        tolak(() -> s.tambahKrs("123", bentrok), "jadwal bentrok");
        MataKuliah sesudah = new MataKuliah("Sesudah", "Senin", "10:30 - 12:00", 2, "R", "D");
        s.tambahMataKuliah(sesudah);
        s.tambahKrs("123", sesudah);
        cek(AkademikService.totalSks(s.krsMilik("123")) == 5, "jam bersambung tidak bentrok");
        tolak(() -> s.ubahMataKuliah(new MataKuliah("Sesudah", "Senin", "09:00 - 11:00", 2, "R", "D")),
                "ubah jadwal yang membuat bentrok");
        tolak(() -> s.hapusMataKuliah("Sesudah"), "hapus mata kuliah yang dipakai");
        tolak(() -> s.tambahMataKuliah(new MataKuliah("Y", "Senin", "11:00 - 09:00", 2, "R", "D")), "jam terbalik");
        s.gantiKrs("123", "Sesudah", bentrokBebas(s));
        cek(s.krsMilik("123").size() == 2, "ganti mata kuliah");

        for (int i = 0; i < 3; i++) {
            MataKuliah m = new MataKuliah("Besar" + i, "Sabtu", (8 + i * 2 + 10) + ":00 - " + (9 + i * 2 + 10) + ":00",
                    6, "R", "D");
            s.tambahMataKuliah(m);
            s.tambahKrs("123", m);
        }
        MataKuliah lebih = new MataKuliah("Lebih", "Minggu", "08:00 - 09:00", 2, "R", "D");
        s.tambahMataKuliah(lebih);
        tolak(() -> s.tambahKrs("123", lebih), "batas 24 SKS");
        s.hapusMahasiswa("123");
        cek(s.semuaMahasiswa().isEmpty() && s.krsMilik("123").isEmpty(), "hapus mahasiswa dan KRS");
        ujiLogin(repo, admin, s);
        System.out.println(lulus + " pemeriksaan lulus");
    }

    static void ujiLogin(MemoriRepository repo, Sesi admin, AkademikService s) {
        AuthService auth = new AuthService(repo);
        auth.siapkanAdmin();
        Sesi a = auth.login("admin", "admin123");
        cek(a.peran() == Peran.ADMIN && auth.wajibGantiSandi(a), "admin awal wajib ganti sandi");
        tolak(() -> auth.login("admin", "salah"), "sandi salah");
        tolak(() -> auth.login("tidakada", "x"), "pengguna tidak ada");
        cek(!repo.cariAkun("admin").orElseThrow().sandiHash().contains("admin123"), "sandi di-hash");

        s.tambahMahasiswa("111", "Satu", "70");
        s.tambahMahasiswa("222", "Dua", "80");
        Sesi mhs = auth.login("111", "111");
        cek(mhs.peran() == Peran.MAHASISWA && auth.wajibGantiSandi(mhs), "login awal mahasiswa");
        tolak(() -> auth.gantiSandi(mhs, "111", "123"), "sandi terlalu pendek");
        auth.gantiSandi(mhs, "111", "rahasia1");
        tolak(() -> auth.login("111", "111"), "sandi lama tidak berlaku");
        cek(!auth.wajibGantiSandi(auth.login("111", "rahasia1")), "login dengan sandi baru");

        AkademikService milik = new AkademikService(repo, mhs);
        MataKuliah mk = s.semuaMataKuliah().get(1);
        cek(milik.semuaMahasiswa().size() == 1, "mahasiswa hanya melihat diri sendiri");
        milik.tambahKrs("111", mk);
        cek(milik.krsMilik("111").size() == 1, "mahasiswa mengisi KRS sendiri");
        tolak(() -> milik.krsMilik("222"), "melihat KRS orang lain");
        tolak(() -> milik.tambahKrs("222", mk), "mengisi KRS orang lain");
        tolak(() -> milik.ubahNilai("111", "100"), "mahasiswa mengubah nilai");
        tolak(() -> milik.hapusMahasiswa("222"), "mahasiswa menghapus data");
        tolak(() -> auth.tambahDosen(mhs, "dosenx", "X"), "mahasiswa membuat akun");

        auth.tambahDosen(a, "budi", "Budi");
        Sesi dosen = auth.login("budi", "budi");
        AkademikService d = new AkademikService(repo, dosen);
        d.ubahNilai("222", "90");
        cek(d.krsMilik("111").size() == 1, "dosen melihat KRS");
        tolak(() -> d.tambahKrs("222", mk), "dosen mengubah KRS");
        tolak(() -> d.tambahMahasiswa("333", "Tiga", "70"), "dosen menambah mahasiswa");
        tolak(() -> d.hapusMataKuliah(mk.getNama()), "dosen menghapus mata kuliah");

        auth.resetSandiMahasiswa(a, "111");
        cek(auth.login("111", "111").peran() == Peran.MAHASISWA, "reset sandi");
        s.hapusMahasiswa("111");
        tolak(() -> auth.login("111", "111"), "mahasiswa terhapus tidak bisa login");
    }

    static MataKuliah bentrokBebas(AkademikService s) {
        return s.semuaMataKuliah().stream().filter(m -> m.getHari().equals("Selasa")).findFirst().orElseThrow();
    }

    static void cek(boolean benar, String nama) {
        if (!benar) throw new AssertionError(nama);
        lulus++;
    }

    static void tolak(Runnable aksi, String nama) {
        try {
            aksi.run();
        } catch (IllegalArgumentException ex) {
            lulus++;
            return;
        }
        throw new AssertionError("seharusnya ditolak: " + nama);
    }
}
