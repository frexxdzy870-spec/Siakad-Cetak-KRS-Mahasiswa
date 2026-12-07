import id.ac.unhasy.siakad.model.Akun;
import id.ac.unhasy.siakad.model.Mahasiswa;
import id.ac.unhasy.siakad.model.MataKuliah;
import id.ac.unhasy.siakad.repository.SiakadRepository;
import java.util.*;

/** Penyimpanan di memori, khusus pengujian tanpa MySQL. */
class MemoriRepository implements SiakadRepository {
    private final Map<String, Mahasiswa> mahasiswa = new LinkedHashMap<>();
    private final Map<String, MataKuliah> matkul = new LinkedHashMap<>();
    private final Map<String, Set<String>> krs = new HashMap<>();

    private final Map<String, Akun> akun = new LinkedHashMap<>();

    public Optional<Akun> cariAkun(String u) { return Optional.ofNullable(akun.get(u)); }
    public List<Akun> semuaAkun() { return new ArrayList<>(akun.values()); }
    public void simpanAkun(Akun a) { akun.put(a.username(), a); }
    public void hapusAkun(String u) { akun.remove(u); }
    public List<Mahasiswa> semuaMahasiswa() { return new ArrayList<>(mahasiswa.values()); }
    public void tambahMahasiswa(Mahasiswa m) { mahasiswa.put(m.getNim(), m); }
    public void ubahMahasiswa(Mahasiswa m) { mahasiswa.put(m.getNim(), m); }
    public void hapusMahasiswa(String nim) { mahasiswa.remove(nim); krs.remove(nim); }
    public List<MataKuliah> semuaMataKuliah() { return new ArrayList<>(matkul.values()); }
    public void tambahMataKuliah(MataKuliah m) { matkul.put(m.getNama(), m); }
    public void ubahMataKuliah(MataKuliah m) { matkul.put(m.getNama(), m); }
    public void hapusMataKuliah(String nama) { matkul.remove(nama); }
    public List<MataKuliah> krsMilik(String nim) {
        return new ArrayList<>(krs.getOrDefault(nim, Set.of()).stream().map(matkul::get).toList());
    }
    public List<String> nimPengambil(String nama) {
        return krs.entrySet().stream().filter(e -> e.getValue().contains(nama)).map(Map.Entry::getKey).toList();
    }
    public void tambahKrs(String nim, MataKuliah m) {
        krs.computeIfAbsent(nim, k -> new LinkedHashSet<>()).add(m.getNama());
    }
    public void gantiKrs(String nim, String lama, MataKuliah baru) { hapusKrs(nim, lama); tambahKrs(nim, baru); }
    public void hapusKrs(String nim, String nama) { krs.getOrDefault(nim, new HashSet<>()).remove(nama); }
}
