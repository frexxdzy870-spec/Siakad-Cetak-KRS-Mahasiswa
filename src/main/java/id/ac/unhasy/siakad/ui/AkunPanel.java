package id.ac.unhasy.siakad.ui;

import id.ac.unhasy.siakad.model.Akun;
import id.ac.unhasy.siakad.model.Sesi;
import id.ac.unhasy.siakad.service.AuthService;
import java.awt.BorderLayout;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Tab khusus admin untuk mengelola akun dosen. */
class AkunPanel extends JPanel {
    private final AuthService auth;
    private final Sesi sesi;
    private final JTextField txtUser = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final DefaultTableModel model = Tema.model("Username", "Nama Dosen");
    private final JTable tabel = Tema.tabel(model);

    AkunPanel(AuthService auth, Sesi sesi) {
        super(new BorderLayout());
        this.auth = auth;
        this.sesi = sesi;
        JPanel form = Tema.form("Akun Dosen",
                new String[] { "Username", "Nama Dosen" },
                new JComponent[] { txtUser, txtNama },
                Tema.tombol("Tambah Dosen", Tema.UTAMA, this::tambah),
                Tema.tombol("Reset Sandi", Tema.SUKSES, this::reset),
                Tema.tombol("Hapus", Tema.BAHAYA, this::hapus));
        JPanel isi = Tema.panel();
        isi.add(form, BorderLayout.WEST);
        isi.add(Tema.gulung(tabel), BorderLayout.CENTER);
        add(isi);
    }

    void muatUlang() {
        model.setRowCount(0);
        for (Akun a : auth.daftarDosen(sesi)) model.addRow(new Object[] { a.username(), a.nama() });
    }

    private void tambah() {
        auth.tambahDosen(sesi, txtUser.getText(), txtNama.getText());
        txtUser.setText("");
        txtNama.setText("");
        muatUlang();
        JOptionPane.showMessageDialog(this, "Akun dibuat. Kata sandi awal sama dengan username.");
    }

    private void reset() {
        auth.resetSandiDosen(sesi, terpilih());
        JOptionPane.showMessageDialog(this, "Kata sandi dikembalikan menjadi sama dengan username.");
    }

    private void hapus() {
        String u = terpilih();
        if (Tema.konfirmasi(this, "Hapus akun dosen " + u + "?")) {
            auth.hapusDosen(sesi, u);
            muatUlang();
        }
    }

    private String terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) throw new IllegalArgumentException("Pilih akun dosen pada tabel.");
        return (String) model.getValueAt(baris, 0);
    }
}
