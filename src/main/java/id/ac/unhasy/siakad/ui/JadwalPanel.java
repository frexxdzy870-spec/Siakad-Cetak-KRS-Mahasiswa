package id.ac.unhasy.siakad.ui;

import id.ac.unhasy.siakad.model.MataKuliah;
import id.ac.unhasy.siakad.service.AkademikService;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/** Tab mata kuliah dan jadwal (CRUD). */
class JadwalPanel extends JPanel {
    private final AkademikService service;
    private final Runnable setelahBerubah;
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbHari = new JComboBox<>(MataKuliah.DAFTAR_HARI.toArray(new String[0]));
    private final JTextField txtJam = new JTextField();
    private final JSpinner spnSks = new JSpinner(new SpinnerNumberModel(3, 1, 6, 1));
    private final JTextField txtRuang = new JTextField();
    private final JTextField txtDosen = new JTextField();
    private final DefaultTableModel model = Tema.model("Mata Kuliah", "Hari", "Jam", "SKS", "Ruang", "Dosen");
    private final JTable tabel = Tema.tabel(model);
    private List<MataKuliah> daftar = new ArrayList<>();

    JadwalPanel(AkademikService service, Runnable setelahBerubah) {
        super(new BorderLayout());
        this.service = service;
        this.setelahBerubah = setelahBerubah;

        JPanel form = Tema.form("Mata Kuliah",
                new String[] { "Nama Mata Kuliah", "Hari", "Jam (08:00 - 10:30)", "SKS", "Ruang", "Dosen" },
                new JComponent[] { txtNama, cmbHari, txtJam, spnSks, txtRuang, txtDosen },
                Tema.tombol("Tambah", Tema.UTAMA, this::tambah),
                Tema.tombol("Perbarui", Tema.SUKSES, this::ubah),
                Tema.tombol("Hapus Terpilih", Tema.BAHAYA, this::hapus),
                Tema.tombol("Reset Form", Tema.NETRAL, this::kosongkan));

        tabel.getSelectionModel().addListSelectionListener(e -> isiForm());
        tabel.getColumnModel().getColumn(0).setPreferredWidth(260);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(40);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(150);

        JPanel isi = Tema.panel();
        if (service.sesi().peran() == id.ac.unhasy.siakad.model.Peran.ADMIN) isi.add(form, BorderLayout.WEST);
        isi.add(Tema.gulung(tabel), BorderLayout.CENTER);
        add(isi);
    }

    void muatUlang() {
        daftar = service.semuaMataKuliah();
        model.setRowCount(0);
        for (MataKuliah m : daftar) {
            model.addRow(new Object[] { m.getNama(), m.getHari(), m.getJam(), m.getSks(), m.getRuang(),
                    m.getDosen() });
        }
    }

    private MataKuliah dariForm(String nama) {
        return new MataKuliah(nama, (String) cmbHari.getSelectedItem(), txtJam.getText().trim(),
                (Integer) spnSks.getValue(), txtRuang.getText().trim(), txtDosen.getText().trim());
    }

    private void tambah() {
        service.tambahMataKuliah(dariForm(txtNama.getText().trim()));
        selesai();
        Tema.sukses(this, "Mata kuliah ditambahkan");
    }

    private void ubah() {
        service.ubahMataKuliah(dariForm(terpilih().getNama()));
        selesai();
        Tema.sukses(this, "Jadwal diperbarui");
    }

    private void hapus() {
        MataKuliah m = terpilih();
        if (Tema.konfirmasi(this, "Hapus mata kuliah " + m.getNama() + "?")) {
            service.hapusMataKuliah(m.getNama());
            selesai();
            Tema.sukses(this, "Mata kuliah dihapus");
        }
    }

    private void selesai() {
        kosongkan();
        muatUlang();
        setelahBerubah.run();
    }

    private MataKuliah terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) throw new IllegalArgumentException("Pilih mata kuliah pada tabel.");
        return daftar.get(baris);
    }

    private void isiForm() {
        int baris = tabel.getSelectedRow();
        txtNama.setEditable(baris < 0);
        if (baris < 0) return;
        MataKuliah m = daftar.get(baris);
        txtNama.setText(m.getNama());
        cmbHari.setSelectedItem(m.getHari());
        txtJam.setText(m.getJam());
        spnSks.setValue(m.getSks());
        txtRuang.setText(m.getRuang());
        txtDosen.setText(m.getDosen());
    }

    private void kosongkan() {
        tabel.clearSelection();
        txtNama.setEditable(true);
        txtNama.setText("");
        txtJam.setText("");
        txtRuang.setText("");
        txtDosen.setText("");
        cmbHari.setSelectedIndex(0);
        spnSks.setValue(3);
    }
}
