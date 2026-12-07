package id.ac.unhasy.siakad.repository;

import id.ac.unhasy.siakad.model.Akun;
import id.ac.unhasy.siakad.model.Mahasiswa;
import id.ac.unhasy.siakad.model.MataKuliah;
import id.ac.unhasy.siakad.model.Peran;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

/** Implementasi penyimpanan MySQL (JDBC). */
public class MysqlRepository implements SiakadRepository {
    private static final String URL_BAWAAN = "jdbc:mysql://localhost:3306/siakad_db"
            + "?createDatabaseIfNotExist=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8";
    private static final String KOLOM_MK = "j.mata_kuliah, j.hari, j.jam, j.sks, j.ruang, j.dosen";

    private final String url;
    private final String user;
    private final String password;

    private interface Pemetaan<T> {
        T baca(ResultSet hasil) throws SQLException;
    }

    public MysqlRepository() {
        Properties konfigurasi = bacaKonfigurasi(Path.of("db.properties"));
        url = nilai(konfigurasi, "db.url", "MYSQL_URL", URL_BAWAAN);
        user = nilai(konfigurasi, "db.user", "MYSQL_USER", "root");
        password = nilai(konfigurasi, "db.password", "MYSQL_PASSWORD", "");
    }

    /** Membuat tabel bila belum ada dan mengisi jadwal awal pada database kosong. */
    public void inisialisasi() {
        jalankan("""
                CREATE TABLE IF NOT EXISTS mahasiswa (
                    nim VARCHAR(100) NOT NULL PRIMARY KEY,
                    nama VARCHAR(255) NOT NULL,
                    nilai DECIMAL(5,2) NOT NULL,
                    foto TEXT NOT NULL
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4""");
        jalankan("""
                CREATE TABLE IF NOT EXISTS jadwal_kuliah (
                    mata_kuliah VARCHAR(255) NOT NULL PRIMARY KEY,
                    hari VARCHAR(20) NOT NULL,
                    jam VARCHAR(50) NOT NULL,
                    sks INT NOT NULL,
                    ruang VARCHAR(100) NOT NULL,
                    dosen VARCHAR(255) NOT NULL
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4""");
        jalankan("""
                CREATE TABLE IF NOT EXISTS krs (
                    nim VARCHAR(100) NOT NULL,
                    mata_kuliah VARCHAR(255) NOT NULL,
                    sks INT NOT NULL,
                    PRIMARY KEY (nim, mata_kuliah),
                    CONSTRAINT fk_krs_mahasiswa FOREIGN KEY (nim)
                        REFERENCES mahasiswa(nim) ON DELETE CASCADE,
                    CONSTRAINT fk_krs_jadwal FOREIGN KEY (mata_kuliah)
                        REFERENCES jadwal_kuliah(mata_kuliah)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4""");
        jalankan("""
                CREATE TABLE IF NOT EXISTS akun (
                    username VARCHAR(100) NOT NULL PRIMARY KEY,
                    nama VARCHAR(255) NOT NULL,
                    peran VARCHAR(20) NOT NULL,
                    sandi_hash VARCHAR(255) NOT NULL
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4""");
        if (semuaMataKuliah().isEmpty()) {
            JadwalAwal.daftar().forEach(this::tambahMataKuliah);
        }
    }

    @Override
    public Optional<Akun> cariAkun(String username) {
        return ambil("SELECT username, nama, peran, sandi_hash FROM akun WHERE username = ?",
                MysqlRepository::bacaAkun, username).stream().findFirst();
    }

    @Override
    public List<Akun> semuaAkun() {
        return ambil("SELECT username, nama, peran, sandi_hash FROM akun ORDER BY username",
                MysqlRepository::bacaAkun);
    }

    @Override
    public void simpanAkun(Akun a) {
        jalankan("INSERT INTO akun (username, nama, peran, sandi_hash) VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE nama = VALUES(nama), peran = VALUES(peran), "
                + "sandi_hash = VALUES(sandi_hash)",
                a.username(), a.nama(), a.peran().name(), a.sandiHash());
    }

    @Override
    public void hapusAkun(String username) {
        jalankan("DELETE FROM akun WHERE username = ?", username);
    }

    private static Akun bacaAkun(ResultSet r) throws SQLException {
        return new Akun(r.getString("username"), r.getString("nama"), Peran.valueOf(r.getString("peran")),
                r.getString("sandi_hash"));
    }

    @Override
    public List<Mahasiswa> semuaMahasiswa() {
        return ambil("SELECT nim, nama, nilai, foto FROM mahasiswa ORDER BY nama",
                r -> new Mahasiswa(r.getString("nim"), r.getString("nama"), r.getDouble("nilai"),
                        r.getString("foto")));
    }

    @Override
    public void tambahMahasiswa(Mahasiswa m) {
        jalankan("INSERT INTO mahasiswa (nim, nama, nilai, foto) VALUES (?, ?, ?, ?)",
                m.getNim(), m.getNama(), m.getNilai(), m.getFoto());
    }

    @Override
    public void ubahMahasiswa(Mahasiswa m) {
        jalankan("UPDATE mahasiswa SET nama = ?, nilai = ?, foto = ? WHERE nim = ?",
                m.getNama(), m.getNilai(), m.getFoto(), m.getNim());
    }

    @Override
    public void hapusMahasiswa(String nim) {
        jalankan("DELETE FROM mahasiswa WHERE nim = ?", nim);
    }

    @Override
    public List<MataKuliah> semuaMataKuliah() {
        return urutkan(ambil("SELECT " + KOLOM_MK + " FROM jadwal_kuliah j", MysqlRepository::bacaMataKuliah));
    }

    @Override
    public void tambahMataKuliah(MataKuliah m) {
        jalankan("INSERT INTO jadwal_kuliah (mata_kuliah, hari, jam, sks, ruang, dosen) VALUES (?, ?, ?, ?, ?, ?)",
                m.getNama(), m.getHari(), m.getJam(), m.getSks(), m.getRuang(), m.getDosen());
    }

    @Override
    public void ubahMataKuliah(MataKuliah m) {
        jalankan("UPDATE jadwal_kuliah SET hari = ?, jam = ?, sks = ?, ruang = ?, dosen = ? WHERE mata_kuliah = ?",
                m.getHari(), m.getJam(), m.getSks(), m.getRuang(), m.getDosen(), m.getNama());
        jalankan("UPDATE krs SET sks = ? WHERE mata_kuliah = ?", m.getSks(), m.getNama());
    }

    @Override
    public void hapusMataKuliah(String nama) {
        jalankan("DELETE FROM jadwal_kuliah WHERE mata_kuliah = ?", nama);
    }

    @Override
    public List<MataKuliah> krsMilik(String nim) {
        return urutkan(ambil("SELECT " + KOLOM_MK + " FROM krs k "
                + "JOIN jadwal_kuliah j ON j.mata_kuliah = k.mata_kuliah WHERE k.nim = ?",
                MysqlRepository::bacaMataKuliah, nim));
    }

    @Override
    public List<String> nimPengambil(String namaMataKuliah) {
        return ambil("SELECT nim FROM krs WHERE mata_kuliah = ?", r -> r.getString("nim"), namaMataKuliah);
    }

    @Override
    public void tambahKrs(String nim, MataKuliah m) {
        jalankan("INSERT INTO krs (nim, mata_kuliah, sks) VALUES (?, ?, ?)", nim, m.getNama(), m.getSks());
    }

    @Override
    public void gantiKrs(String nim, String namaLama, MataKuliah baru) {
        jalankan("UPDATE krs SET mata_kuliah = ?, sks = ? WHERE nim = ? AND mata_kuliah = ?",
                baru.getNama(), baru.getSks(), nim, namaLama);
    }

    @Override
    public void hapusKrs(String nim, String namaMataKuliah) {
        jalankan("DELETE FROM krs WHERE nim = ? AND mata_kuliah = ?", nim, namaMataKuliah);
    }

    private void jalankan(String sql, Object... parameter) {
        try (Connection koneksi = buka(); PreparedStatement perintah = siapkan(koneksi, sql, parameter)) {
            perintah.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getSQLState() != null && ex.getSQLState().startsWith("23")) {
                throw new DataException("Data sudah ada atau masih dipakai oleh data lain", ex);
            }
            throw new DataException("Operasi database gagal", ex);
        }
    }

    private <T> List<T> ambil(String sql, Pemetaan<T> pemetaan, Object... parameter) {
        try (Connection koneksi = buka();
                PreparedStatement perintah = siapkan(koneksi, sql, parameter);
                ResultSet hasil = perintah.executeQuery()) {
            List<T> daftar = new ArrayList<>();
            while (hasil.next()) daftar.add(pemetaan.baca(hasil));
            return daftar;
        } catch (SQLException ex) {
            throw new DataException("Data gagal dimuat", ex);
        }
    }

    private Connection buka() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static PreparedStatement siapkan(Connection koneksi, String sql, Object[] parameter)
            throws SQLException {
        PreparedStatement perintah = koneksi.prepareStatement(sql);
        for (int i = 0; i < parameter.length; i++) perintah.setObject(i + 1, parameter[i]);
        return perintah;
    }

    private static MataKuliah bacaMataKuliah(ResultSet r) throws SQLException {
        return new MataKuliah(r.getString("mata_kuliah"), r.getString("hari"), r.getString("jam"),
                r.getInt("sks"), r.getString("ruang"), r.getString("dosen"));
    }

    private static List<MataKuliah> urutkan(List<MataKuliah> daftar) {
        daftar.sort(Comparator.comparingInt((MataKuliah m) -> MataKuliah.DAFTAR_HARI.indexOf(m.getHari()))
                .thenComparing(MataKuliah::getJam));
        return daftar;
    }

    private static Properties bacaKonfigurasi(Path berkas) {
        Properties properti = new Properties();
        if (Files.exists(berkas)) {
            try (Reader pembaca = Files.newBufferedReader(berkas, StandardCharsets.UTF_8)) {
                properti.load(pembaca);
            } catch (IOException ex) {
                throw new DataException("db.properties tidak dapat dibaca", ex);
            }
        }
        return properti;
    }

    private static String nilai(Properties p, String kunci, String lingkungan, String bawaan) {
        String hasil = p.getProperty(kunci, System.getenv(lingkungan));
        return hasil == null || hasil.isBlank() ? bawaan : hasil;
    }
}
