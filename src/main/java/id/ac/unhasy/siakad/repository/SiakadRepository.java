package id.ac.unhasy.siakad.repository;

import id.ac.unhasy.siakad.model.Akun;
import id.ac.unhasy.siakad.model.Mahasiswa;
import id.ac.unhasy.siakad.model.MataKuliah;
import java.util.List;
import java.util.Optional;

/** Kontrak penyimpanan data. UI dan service tidak bergantung pada jenis database. */
public interface SiakadRepository {
    Optional<Akun> cariAkun(String username);
    List<Akun> semuaAkun();
    /** Menambah akun baru atau menimpa akun dengan username yang sama. */
    void simpanAkun(Akun akun);
    void hapusAkun(String username);

    List<Mahasiswa> semuaMahasiswa();
    void tambahMahasiswa(Mahasiswa mahasiswa);
    void ubahMahasiswa(Mahasiswa mahasiswa);
    void hapusMahasiswa(String nim);

    List<MataKuliah> semuaMataKuliah();
    void tambahMataKuliah(MataKuliah mataKuliah);
    void ubahMataKuliah(MataKuliah mataKuliah);
    void hapusMataKuliah(String nama);

    List<MataKuliah> krsMilik(String nim);
    List<String> nimPengambil(String namaMataKuliah);
    void tambahKrs(String nim, MataKuliah mataKuliah);
    void gantiKrs(String nim, String namaLama, MataKuliah baru);
    void hapusKrs(String nim, String namaMataKuliah);
}
