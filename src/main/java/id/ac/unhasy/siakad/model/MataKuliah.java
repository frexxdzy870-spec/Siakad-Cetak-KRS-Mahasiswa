package id.ac.unhasy.siakad.model;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Satu mata kuliah beserta jadwalnya. Nama mata kuliah menjadi kunci. */
public class MataKuliah {
    public static final List<String> DAFTAR_HARI =
            List.of("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu");

    private final String nama;
    private final String hari;
    private final String jam;
    private final int sks;
    private final String ruang;
    private final String dosen;

    public MataKuliah(String nama, String hari, String jam, int sks, String ruang, String dosen) {
        this.nama = nama;
        this.hari = hari;
        this.jam = jam;
        this.sks = sks;
        this.ruang = ruang;
        this.dosen = dosen;
    }

    public String getNama() { return nama; }
    public String getHari() { return hari; }
    public String getJam() { return jam; }
    public int getSks() { return sks; }
    public String getRuang() { return ruang; }
    public String getDosen() { return dosen; }

    /** Mengembalikan {mulai, selesai} dari teks "08:00 - 10:30", atau null bila formatnya salah. */
    public static LocalTime[] uraiJam(String jam) {
        String[] bagian = jam.split("-");
        if (bagian.length != 2) return null;
        try {
            LocalTime mulai = LocalTime.parse(bagian[0].trim());
            LocalTime selesai = LocalTime.parse(bagian[1].trim());
            return mulai.isBefore(selesai) ? new LocalTime[] { mulai, selesai } : null;
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    /** Dua jadwal bentrok bila harinya sama dan rentang jamnya beririsan. */
    public boolean bentrokDengan(MataKuliah lain) {
        LocalTime[] a = uraiJam(jam);
        LocalTime[] b = uraiJam(lain.jam);
        return a != null && b != null && hari.equals(lain.hari)
                && a[0].isBefore(b[1]) && b[0].isBefore(a[1]);
    }

    @Override
    public String toString() { return nama + " (" + sks + " SKS)"; }
}
