package id.ac.unhasy.siakad.ui;

import id.ac.unhasy.siakad.model.Sesi;
import id.ac.unhasy.siakad.service.AuthService;
import java.awt.Component;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

/** Form ganti kata sandi. */
final class SandiDialog {
    private SandiDialog() { }

    /** @param sandiLama diisi bila baru saja login, null bila pengguna harus mengetiknya. */
    static boolean tampilkan(Component induk, AuthService auth, Sesi sesi, String sandiLama) {
        JPasswordField lama = new JPasswordField(18);
        JPasswordField baru = new JPasswordField(18);
        JPasswordField ulang = new JPasswordField(18);
        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 0, 4));
        if (sandiLama == null) {
            form.add(new JLabel("Kata sandi lama"));
            form.add(lama);
        } else {
            form.add(new JLabel("Anda wajib mengganti kata sandi bawaan."));
        }
        form.add(new JLabel("Kata sandi baru (min. 6 karakter)"));
        form.add(baru);
        form.add(new JLabel("Ulangi kata sandi baru"));
        form.add(ulang);
        while (JOptionPane.showConfirmDialog(induk, form, "Ganti Kata Sandi", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String isi = new String(baru.getPassword());
            if (!isi.equals(new String(ulang.getPassword()))) {
                JOptionPane.showMessageDialog(induk, "Ulangan kata sandi tidak sama.");
                continue;
            }
            try {
                auth.gantiSandi(sesi, sandiLama != null ? sandiLama : new String(lama.getPassword()), isi);
                JOptionPane.showMessageDialog(induk, "Kata sandi berhasil diganti.");
                return true;
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(induk, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        }
        return false;
    }
}
