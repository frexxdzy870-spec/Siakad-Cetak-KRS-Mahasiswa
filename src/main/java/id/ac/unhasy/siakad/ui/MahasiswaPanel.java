package id.ac.unhasy.siakad.ui;

import id.ac.unhasy.siakad.model.Mahasiswa;
import id.ac.unhasy.siakad.model.Peran;
import id.ac.unhasy.siakad.service.AkademikService;
import java.awt.BorderLayout;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/** Tab data dan nilai mahasiswa. Admin mengelola penuh, dosen hanya mengisi nilai. */
class MahasiswaPanel extends JPanel {
    private final AkademikService service;
    private final java.util.function.Consumer<String> resetSandiMahasiswa;
    private final Runnable setelahBerubah;
    private final JTextField txtNim = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtNilai = new JTextField();
    private final JTextField txtCari = new Tema.Isian("Cari NIM atau nama...");
    private final DefaultTableModel model = Tema.model("NIM", "Nama Mahasiswa", "Nilai", "Grade", "Status");
    private final JTable tabel = Tema.tabel(model);
    private final TableRowSorter<DefaultTableModel> penyaring = new TableRowSorter<>(model);

    MahasiswaPanel(AkademikService service, java.util.function.Consumer<String> resetSandiMahasiswa,
            Runnable setelahBerubah) {
        super(new BorderLayout());
        this.service = service;
        this.resetSandiMahasiswa = resetSandiMahasiswa;
        this.setelahBerubah = setelahBerubah;

        boolean admin = service.sesi().peran() == Peran.ADMIN;
        txtNama.setEditable(admin);
        JButton[] aksi = admin
                ? new JButton[] {
                    Tema.tombol("Simpan Data Baru", Tema.UTAMA, this::tambah),
                    Tema.tombol("Perbarui", Tema.SUKSES, this::ubah),
                    Tema.tombol("Hapus", Tema.BAHAYA, this::hapus),
                    Tema.tombol("Reset Sandi", Tema.NETRAL, this::resetSandi),
                    Tema.tombol("Reset Form", Tema.NETRAL, this::kosongkan) }
                : new JButton[] {
                    Tema.tombol("Simpan Nilai", Tema.SUKSES, this::simpanNilai),
                    Tema.tombol("Reset Form", Tema.NETRAL, this::kosongkan) };
        JPanel form = Tema.form(admin ? "Data Mahasiswa" : "Input Nilai",
                new String[] { "NIM", "Nama Lengkap", "Nilai (0 - 100)" },
                new JComponent[] { txtNim, txtNama, txtNilai }, aksi);
        txtNim.setEditable(admin);

        tabel.setRowSorter(penyaring);
        tabel.getSelectionModel().addListSelectionListener(e -> isiForm());
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { cari(); }
            @Override public void removeUpdate(DocumentEvent e) { cari(); }
            @Override public void changedUpdate(DocumentEvent e) { cari(); }
        });

        JPanel pencarian = new JPanel(new BorderLayout());
        pencarian.setOpaque(false);
        pencarian.add(Tema.hias(txtCari), BorderLayout.CENTER);

        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        tengah.setOpaque(false);
        tengah.add(pencarian, BorderLayout.NORTH);
        tengah.add(Tema.gulung(tabel), BorderLayout.CENTER);

        JPanel isi = Tema.panel();
        isi.add(form, BorderLayout.WEST);
        isi.add(tengah, BorderLayout.CENTER);
        add(isi);
    }

    void muatUlang() {
        List<Mahasiswa> daftar = service.semuaMahasiswa();
        tabel.clearSelection();
        tabel.getSelectionModel().setAnchorSelectionIndex(-1);
        tabel.getSelectionModel().setLeadSelectionIndex(-1);
        model.setRowCount(0);
        for (Mahasiswa m : daftar) {
            model.addRow(new Object[] { m.getNim(), m.getNama(), String.format("%.2f", m.getNilai()),
                    m.getGrade(), m.getStatus() });
        }
    }

    private void tambah() {
        service.tambahMahasiswa(txtNim.getText(), txtNama.getText(), txtNilai.getText());
        selesai();
        Tema.sukses(this, "Data mahasiswa ditambahkan");
    }

    private void ubah() {
        service.ubahMahasiswa(nimTerpilih(), txtNama.getText(), txtNilai.getText());
        selesai();
        Tema.sukses(this, "Data diperbarui");
    }

    private void simpanNilai() {
        service.ubahNilai(nimTerpilih(), txtNilai.getText());
        selesai();
        Tema.sukses(this, "Nilai disimpan");
    }

    private void resetSandi() {
        String nim = nimTerpilih();
        resetSandiMahasiswa.accept(nim);
        JOptionPane.showMessageDialog(this, "Kata sandi " + nim + " dikembalikan menjadi sama dengan NIM.");
    }

    private void hapus() {
        String nim = nimTerpilih();
        if (Tema.konfirmasi(this, "Hapus mahasiswa " + nim + " beserta KRS-nya?")) {
            service.hapusMahasiswa(nim);
            selesai();
            Tema.sukses(this, "Data dihapus");
        }
    }

    private void selesai() {
        kosongkan();
        muatUlang();
        setelahBerubah.run();
    }

    private String nimTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) throw new IllegalArgumentException("Pilih data mahasiswa pada tabel.");
        return (String) model.getValueAt(tabel.convertRowIndexToModel(baris), 0);
    }

    private void isiForm() {
        int baris = tabel.getSelectedRow();
        boolean adaPilihan = baris >= 0 && baris < tabel.getRowCount();
        txtNim.setEditable(!adaPilihan && service.sesi().peran() == Peran.ADMIN);
        if (!adaPilihan) return;
        int i = tabel.convertRowIndexToModel(baris);
        txtNim.setText((String) model.getValueAt(i, 0));
        txtNama.setText((String) model.getValueAt(i, 1));
        txtNilai.setText((String) model.getValueAt(i, 2));
    }

    private void kosongkan() {
        tabel.clearSelection();
        txtNim.setEditable(service.sesi().peran() == Peran.ADMIN);
        txtNim.setText("");
        txtNama.setText("");
        txtNilai.setText("");
        txtNim.requestFocusInWindow();
    }

    private void cari() {
        String kata = txtCari.getText().trim();
        penyaring.setRowFilter(kata.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(kata), 0, 1));
    }
}
