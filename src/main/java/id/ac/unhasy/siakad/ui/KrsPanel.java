package id.ac.unhasy.siakad.ui;

import id.ac.unhasy.siakad.model.Mahasiswa;
import id.ac.unhasy.siakad.model.MataKuliah;
import id.ac.unhasy.siakad.model.Peran;
import id.ac.unhasy.siakad.service.AkademikService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/** Tab penyusunan dan pencetakan KRS. */
class KrsPanel extends JPanel {
    private final AkademikService service;
    private final JComboBox<Mahasiswa> cmbMahasiswa = new JComboBox<>();
    private final JComboBox<MataKuliah> cmbMataKuliah = new JComboBox<>();
    private final DefaultTableModel model = Tema.model("Mata Kuliah", "Hari", "Jam", "SKS", "Dosen");
    private final JTable tabel = Tema.tabel(model);
    private final JLabel lblTotal = new JLabel();
    private List<MataKuliah> krs = new ArrayList<>();

    KrsPanel(AkademikService service) {
        super(new BorderLayout());
        this.service = service;

        boolean bolehUbah = service.sesi().peran() != Peran.DOSEN;
        JButton preview = Tema.tombol("Cetak KRS", Tema.UNGU, this::preview);
        JPanel form = bolehUbah
                ? Tema.form("Kartu Rencana Studi",
                        new String[] { "Mahasiswa", "Mata Kuliah" },
                        new JComponent[] { cmbMahasiswa, cmbMataKuliah },
                        Tema.tombol("Tambah ke KRS", Tema.SUKSES, this::tambah),
                        Tema.tombol("Ganti Terpilih", Tema.UTAMA, this::ganti),
                        Tema.tombol("Hapus Terpilih", Tema.BAHAYA, this::hapus),
                        Tema.tombol("Pilih Foto", Tema.NETRAL, this::pilihFoto),
                        preview)
                : Tema.form("KRS Mahasiswa", new String[] { "Mahasiswa" },
                        new JComponent[] { cmbMahasiswa }, preview);
        cmbMahasiswa.addActionListener(e -> Tema.jalankanAman(this, this::tampilkan));
        tabel.getColumnModel().getColumn(0).setPreferredWidth(240);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(160);

        lblTotal.setFont(Tema.huruf(Font.BOLD, 14));
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.setOpaque(false);
        bawah.add(lblTotal);
        bawah.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 12));

        JPanel isi = Tema.panel();
        isi.add(form, BorderLayout.WEST);
        isi.add(Tema.gulung(tabel), BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        add(isi);
    }

    void muatUlang() {
        Mahasiswa sebelumnya = (Mahasiswa) cmbMahasiswa.getSelectedItem();
        List<Mahasiswa> daftar = service.semuaMahasiswa();
        cmbMahasiswa.removeAllItems();
        for (Mahasiswa m : daftar) {
            cmbMahasiswa.addItem(m);
            if (sebelumnya != null && m.getNim().equals(sebelumnya.getNim())) cmbMahasiswa.setSelectedItem(m);
        }
        cmbMataKuliah.removeAllItems();
        service.semuaMataKuliah().forEach(cmbMataKuliah::addItem);
        tampilkan();
    }

    private void tampilkan() {
        Mahasiswa m = (Mahasiswa) cmbMahasiswa.getSelectedItem();
        krs = m == null ? new ArrayList<>() : service.krsMilik(m.getNim());
        model.setRowCount(0);
        for (MataKuliah k : krs) {
            model.addRow(new Object[] { k.getNama(), k.getHari(), k.getJam(), k.getSks(), k.getDosen() });
        }
        String info = "Total SKS: " + AkademikService.totalSks(krs) + " / " + AkademikService.MAKS_SKS;
        if (m != null && service.sesi().peran() == Peran.MAHASISWA) {
            info = String.format("Nilai: %.2f (%s, %s)     ", m.getNilai(), m.getGrade(), m.getStatus()) + info;
        }
        lblTotal.setText(info);
    }

    private Mahasiswa mahasiswa() {
        Mahasiswa m = (Mahasiswa) cmbMahasiswa.getSelectedItem();
        if (m == null) throw new IllegalArgumentException("Belum ada data mahasiswa.");
        return m;
    }

    private MataKuliah pilihan() {
        MataKuliah m = (MataKuliah) cmbMataKuliah.getSelectedItem();
        if (m == null) throw new IllegalArgumentException("Belum ada mata kuliah.");
        return m;
    }

    private String barisTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) throw new IllegalArgumentException("Pilih mata kuliah pada tabel KRS.");
        return krs.get(baris).getNama();
    }

    private void tambah() {
        service.tambahKrs(mahasiswa().getNim(), pilihan());
        tampilkan();
        Tema.sukses(this, "Ditambahkan ke KRS");
    }

    private void ganti() {
        service.gantiKrs(mahasiswa().getNim(), barisTerpilih(), pilihan());
        tampilkan();
        Tema.sukses(this, "Mata kuliah diganti");
    }

    private void hapus() {
        String nama = barisTerpilih();
        if (Tema.konfirmasi(this, "Hapus " + nama + " dari KRS?")) {
            service.hapusKrs(mahasiswa().getNim(), nama);
            tampilkan();
        }
    }

    /** Foto disalin ke folder pengguna agar tetap ada walau berkas asal dipindahkan. */
    private void pilihFoto() {
        Mahasiswa m = mahasiswa();
        JFileChooser pemilih = new JFileChooser();
        pemilih.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, PNG)", "jpg", "jpeg", "png"));
        if (pemilih.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File asal = pemilih.getSelectedFile();
        try {
            if (ImageIO.read(asal) == null) throw new IllegalArgumentException("Berkas bukan gambar JPG/PNG.");
            Path folder = Path.of(System.getProperty("user.home"), ".siakad", "foto");
            Files.createDirectories(folder);
            String ekstensi = asal.getName().substring(asal.getName().lastIndexOf('.') + 1).toLowerCase();
            Path tujuan = folder.resolve(m.getNim().replaceAll("\\W", "_") + "." + ekstensi);
            if (!asal.toPath().toAbsolutePath().equals(tujuan.toAbsolutePath())) {
                Files.copy(asal.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
            }
            service.ubahFoto(m.getNim(), tujuan.toString());
        } catch (IOException ex) {
            throw new IllegalStateException("Foto gagal disimpan: " + ex.getMessage(), ex);
        }
        muatUlang();
        Tema.sukses(this, "Foto berhasil disimpan");
    }

    private void preview() {
        Mahasiswa m = mahasiswa();
        if (krs.isEmpty()) throw new IllegalArgumentException("KRS masih kosong.");
        KrsDokumen.tampilkanPreview(this, m, krs);
    }
}
