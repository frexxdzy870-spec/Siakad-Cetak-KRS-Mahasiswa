package id.ac.unhasy.siakad.model;

/** Data mahasiswa beserta aturan penilaiannya. */
public class Mahasiswa {
    public static final double BATAS_LULUS = 60;

    private final String nim;
    private final String nama;
    private final double nilai;
    private final String foto;

    public Mahasiswa(String nim, String nama, double nilai, String foto) {
        this.nim = nim;
        this.nama = nama;
        this.nilai = nilai;
        this.foto = foto == null ? "" : foto;
    }

    public String getNim() { return nim; }
    public String getNama() { return nama; }
    public double getNilai() { return nilai; }
    public String getFoto() { return foto; }

    public String getGrade() {
        if (nilai >= 85) return "A";
        if (nilai >= 75) return "B";
        if (nilai >= 65) return "C";
        if (nilai >= 50) return "D";
        return "E";
    }

    public boolean isLulus() { return nilai >= BATAS_LULUS; }
    public String getStatus() { return isLulus() ? "Lulus" : "Tidak Lulus"; }

    @Override
    public String toString() { return nim + " - " + nama; }
}
