package id.ac.unhasy.siakad;

import id.ac.unhasy.siakad.model.Sesi;
import id.ac.unhasy.siakad.repository.MysqlRepository;
import id.ac.unhasy.siakad.repository.SiakadRepository;
import id.ac.unhasy.siakad.service.AkademikService;
import id.ac.unhasy.siakad.service.AuthService;
import id.ac.unhasy.siakad.ui.LoginDialog;
import id.ac.unhasy.siakad.ui.MainFrame;
import id.ac.unhasy.siakad.ui.Tema;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Titik awal aplikasi. */
public final class App {
    private App() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.pasang();
            try {
                MysqlRepository repo = new MysqlRepository();
                repo.inisialisasi();
                AuthService auth = new AuthService(repo);
                auth.siapkanAdmin();
                mulaiSesi(repo, auth);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(null,
                        "Aplikasi tidak dapat terhubung ke database.\n"
                                + "Pastikan MySQL sudah berjalan dan periksa db.properties.\n\n" + ex.getMessage(),
                        "SIAKAD", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }

    /**
     * Menampilkan login, lalu jendela utama sesuai peran. Logout kembali ke sini.
     */
    private static void mulaiSesi(SiakadRepository repo, AuthService auth) {
        Sesi sesi = LoginDialog.tampilkan(auth);
        if (sesi == null)
            System.exit(0);
        new MainFrame(new AkademikService(repo, sesi), auth,
                () -> SwingUtilities.invokeLater(() -> mulaiSesi(repo, auth))).setVisible(true);
    }
}
