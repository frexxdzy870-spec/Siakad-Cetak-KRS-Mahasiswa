package id.ac.unhasy.siakad.repository;

import id.ac.unhasy.siakad.model.MataKuliah;
import java.util.List;

/** Jadwal contoh untuk database yang masih kosong. */
public final class JadwalAwal {
    private JadwalAwal() { }

    public static List<MataKuliah> daftar() {
        return List.of(
                new MataKuliah("Pemrograman Berorientasi Objek", "Senin", "08:00 - 10:30", 3,
                        "Lab Komputer 1", "Dr. H. Ahmad, M.Kom"),
                new MataKuliah("Struktur Data & Algoritma", "Selasa", "10:30 - 13:00", 3,
                        "R. 302", "Siti Aminah, M.T"),
                new MataKuliah("Basis Data Relasional", "Rabu", "08:00 - 10:30", 3,
                        "Lab Komputer 2", "Budi Santoso, M.Cs"),
                new MataKuliah("Jaringan Komputer Dasar", "Kamis", "13:00 - 15:30", 3,
                        "R. 304", "Zainal Arifin, M.Kom"),
                new MataKuliah("Pendidikan Pancasila & Kewarganegaraan", "Jumat", "08:00 - 09:40", 2,
                        "R. 101", "Dr. M. Hasyim, M.Pd"));
    }
}
