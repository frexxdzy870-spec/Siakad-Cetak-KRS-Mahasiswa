package id.ac.unhasy.siakad.service;

import id.ac.unhasy.siakad.model.Mahasiswa;
import id.ac.unhasy.siakad.model.MataKuliah;
import id.ac.unhasy.siakad.model.Peran;
import id.ac.unhasy.siakad.model.Sesi;
import id.ac.unhasy.siakad.repository.SiakadRepository;
import java.util.ArrayList;
import java.util.List;

/** Aturan bisnis, validasi, dan hak akses. Semua pelanggaran dilempar sebagai IllegalArgumentException. */
public class AkademikService {
    public static final int MAKS_SKS = 24;

    private final SiakadRepository repo;

    private final Sesi sesi;

    public AkademikService(SiakadRepository repo, Sesi sesi) {
        this.repo = repo;
        this.sesi = sesi;
    }

    public Sesi sesi() { return sesi; }

    /** Mahasiswa hanya melihat datanya sendiri. */
    public List<Mahasiswa> semuaMahasiswa() {
        List<Mahasiswa> daftar = repo.semuaMahasiswa();
        if (sesi.peran() != Peran.MAHASISWA) return daftar;
        return daftar.stream().filter(m -> m.getNim().equals(sesi.username())).toList();
    }

    public List<MataKuliah> semuaMataKuliah() { return repo.semuaMataKuliah(); }

    public List<MataKuliah> krsMilik(String nim) {
        wajib(sesi.peran() != Peran.MAHASISWA || nim.equals(sesi.username()),
                "Anda hanya dapat melihat KRS sendiri.");
        return repo.krsMilik(nim);
    }

    public void tambahMahasiswa(String nim, String nama, String nilai) {
        hanyaAdmin();
        Mahasiswa baru = bentukMahasiswa(nim, nama, nilai, "");
        wajib(cariMahasiswa(baru.getNim()) == null, "NIM tersebut sudah terdaftar.");
        repo.tambahMahasiswa(baru);
    }

    public void ubahMahasiswa(String nim, String nama, String nilai) {
        hanyaAdmin();
        Mahasiswa lama = mahasiswaWajibAda(nim);
        repo.ubahMahasiswa(bentukMahasiswa(nim, nama, nilai, lama.getFoto()));
    }

    /** Dosen hanya boleh mengisi atau mengubah nilai. */
    public void ubahNilai(String nim, String nilai) {
        wajib(sesi.peran() != Peran.MAHASISWA, "Anda tidak berhak mengubah nilai.");
        Mahasiswa m = mahasiswaWajibAda(nim);
        repo.ubahMahasiswa(bentukMahasiswa(m.getNim(), m.getNama(), nilai, m.getFoto()));
    }

    public void ubahFoto(String nim, String lokasi) {
        pemilikAtauAdmin(nim);
        Mahasiswa m = mahasiswaWajibAda(nim);
        repo.ubahMahasiswa(new Mahasiswa(m.getNim(), m.getNama(), m.getNilai(), lokasi));
    }

    public void hapusMahasiswa(String nim) {
        hanyaAdmin();
        mahasiswaWajibAda(nim);
        repo.hapusMahasiswa(nim);
        repo.hapusAkun(nim);
    }

    public void tambahMataKuliah(MataKuliah mk) {
        hanyaAdmin();
        validasiMataKuliah(mk);
        wajib(cariMataKuliah(mk.getNama()) == null, "Mata kuliah tersebut sudah ada.");
        repo.tambahMataKuliah(mk);
    }

    /** Perubahan jadwal ditolak bila membuat KRS yang sudah ada menjadi bentrok atau melebihi SKS. */
    public void ubahMataKuliah(MataKuliah mk) {
        hanyaAdmin();
        validasiMataKuliah(mk);
        wajib(cariMataKuliah(mk.getNama()) != null, "Mata kuliah tidak ditemukan.");
        for (String nim : repo.nimPengambil(mk.getNama())) {
            List<MataKuliah> lainnya = krsTanpa(nim, mk.getNama());
            periksaKrs(lainnya, mk, "KRS mahasiswa " + nim + ": ");
        }
        repo.ubahMataKuliah(mk);
    }

    public void hapusMataKuliah(String nama) {
        hanyaAdmin();
        wajib(repo.nimPengambil(nama).isEmpty(), "Mata kuliah masih diambil mahasiswa, tidak dapat dihapus.");
        repo.hapusMataKuliah(nama);
    }

    public void tambahKrs(String nim, MataKuliah mk) {
        pemilikAtauAdmin(nim);
        mahasiswaWajibAda(nim);
        periksaKrs(repo.krsMilik(nim), mk, "");
        repo.tambahKrs(nim, mk);
    }

    public void gantiKrs(String nim, String namaLama, MataKuliah baru) {
        pemilikAtauAdmin(nim);
        if (namaLama.equals(baru.getNama())) return;
        periksaKrs(krsTanpa(nim, namaLama), baru, "");
        repo.gantiKrs(nim, namaLama, baru);
    }

    public void hapusKrs(String nim, String namaMataKuliah) {
        pemilikAtauAdmin(nim);
        repo.hapusKrs(nim, namaMataKuliah);
    }

    public static int totalSks(List<MataKuliah> daftar) {
        return daftar.stream().mapToInt(MataKuliah::getSks).sum();
    }

    private List<MataKuliah> krsTanpa(String nim, String nama) {
        List<MataKuliah> daftar = new ArrayList<>(repo.krsMilik(nim));
        daftar.removeIf(m -> m.getNama().equals(nama));
        return daftar;
    }

    private void periksaKrs(List<MataKuliah> diambil, MataKuliah baru, String awalan) {
        for (MataKuliah m : diambil) {
            wajib(!m.getNama().equals(baru.getNama()), awalan + "Mata kuliah tersebut sudah ada di KRS.");
            wajib(!m.bentrokDengan(baru), awalan + "Jadwal bentrok dengan " + m.getNama()
                    + " (" + m.getHari() + ", " + m.getJam() + ").");
        }
        wajib(totalSks(diambil) + baru.getSks() <= MAKS_SKS, awalan + "Melebihi batas " + MAKS_SKS + " SKS.");
    }

    private Mahasiswa bentukMahasiswa(String nim, String nama, String teksNilai, String foto) {
        String n = nim.trim();
        String nm = nama.trim();
        wajib(!n.isEmpty() && !nm.isEmpty() && !teksNilai.trim().isEmpty(), "Semua field harus diisi.");
        wajib(n.matches("\\d{1,20}"), "NIM hanya boleh berisi angka (maksimal 20 digit).");
        wajib(nm.length() <= 255, "Nama terlalu panjang.");
        double nilai;
        try {
            nilai = Double.parseDouble(teksNilai.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Nilai harus berupa angka.");
        }
        wajib(nilai >= 0 && nilai <= 100, "Nilai harus berada di rentang 0 - 100.");
        return new Mahasiswa(n, nm, nilai, foto);
    }

    private void validasiMataKuliah(MataKuliah m) {
        wajib(!m.getNama().isBlank() && !m.getRuang().isBlank() && !m.getDosen().isBlank(),
                "Nama mata kuliah, ruang, dan dosen harus diisi.");
        wajib(MataKuliah.DAFTAR_HARI.contains(m.getHari()), "Hari tidak dikenal.");
        wajib(MataKuliah.uraiJam(m.getJam()) != null, "Format jam harus seperti 08:00 - 10:30.");
        wajib(m.getSks() >= 1 && m.getSks() <= 6, "SKS harus 1 sampai 6.");
    }

    private Mahasiswa cariMahasiswa(String nim) {
        return repo.semuaMahasiswa().stream().filter(m -> m.getNim().equals(nim)).findFirst().orElse(null);
    }

    private Mahasiswa mahasiswaWajibAda(String nim) {
        Mahasiswa m = cariMahasiswa(nim);
        wajib(m != null, "Data mahasiswa tidak ditemukan.");
        return m;
    }

    private MataKuliah cariMataKuliah(String nama) {
        return repo.semuaMataKuliah().stream()
                .filter(m -> m.getNama().equalsIgnoreCase(nama)).findFirst().orElse(null);
    }

    private void hanyaAdmin() {
        wajib(sesi.peran() == Peran.ADMIN, "Hanya admin yang dapat melakukan tindakan ini.");
    }

    private void pemilikAtauAdmin(String nim) {
        wajib(sesi.peran() == Peran.ADMIN
                || (sesi.peran() == Peran.MAHASISWA && nim.equals(sesi.username())),
                "Anda tidak berhak mengubah data ini.");
    }

    private static void wajib(boolean syarat, String pesan) {
        if (!syarat) throw new IllegalArgumentException(pesan);
    }
}
