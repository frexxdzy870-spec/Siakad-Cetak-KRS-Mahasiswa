package id.ac.unhasy.siakad.ui;

import id.ac.unhasy.siakad.model.Sesi;
import id.ac.unhasy.siakad.service.AuthService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Window;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Layar login dua kolom. Mengembalikan null bila ditutup tanpa login. */
public final class LoginDialog extends JDialog {
    private final JTextField txtUser = new Tema.Isian("Username atau NIM");
    private final JPasswordField txtSandi = new JPasswordField();
    private final JLabel pesan = new JLabel(" ");
    private Sesi sesi;

    private LoginDialog(AuthService auth) {
        super((Window) null, "Login SIAKAD", Dialog.ModalityType.APPLICATION_MODAL);
        setIconImages(Tema.ikon());
        JButton masuk = new Tema.Tombol("Masuk", Tema.UTAMA);
        masuk.addActionListener(e -> {
            String sandi = new String(txtSandi.getPassword());
            txtSandi.setText("");
            pesan.setText(" ");
            try {
                Sesi hasil = auth.login(txtUser.getText(), sandi);
                if (auth.wajibGantiSandi(hasil) && !SandiDialog.tampilkan(this, auth, hasil, sandi)) return;
                sesi = hasil;
                dispose();
            } catch (IllegalArgumentException ex) {
                pesan.setText(ex.getMessage());
                txtSandi.requestFocusInWindow();
            } catch (RuntimeException ex) {
                pesan.setText("<html>" + ex.getMessage() + "</html>");
            }
        });

        char samaran = txtSandi.getEchoChar();
        JCheckBox lihat = new JCheckBox("Tampilkan kata sandi");
        lihat.setOpaque(false);
        lihat.addActionListener(e -> txtSandi.setEchoChar(lihat.isSelected() ? 0 : samaran));
        pesan.setForeground(Tema.BAHAYA);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        JLabel judul = new JLabel("Selamat datang");
        judul.setFont(Tema.huruf(Font.BOLD, 24));
        form.add(judul, c);
        JLabel sub = new JLabel("Masuk untuk melanjutkan");
        sub.setForeground(Tema.REDUP);
        form.add(sub, c);
        c.insets = new Insets(22, 0, 4, 0);
        form.add(new JLabel("Username / NIM"), c);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(Tema.hias(txtUser), c);
        c.insets = new Insets(14, 0, 4, 0);
        form.add(new JLabel("Kata Sandi"), c);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(Tema.hias(txtSandi), c);
        c.insets = new Insets(6, 0, 0, 0);
        form.add(lihat, c);
        c.insets = new Insets(16, 0, 0, 0);
        form.add(masuk, c);
        c.insets = new Insets(10, 0, 0, 0);
        form.add(pesan, c);

        add(spanduk(), BorderLayout.WEST);
        add(form, BorderLayout.CENTER);
        getRootPane().setDefaultButton(masuk);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(700, 460);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private static JPanel spanduk() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Tema.halus(g);
                g2.setPaint(new GradientPaint(0, 0, Tema.SIDEBAR, getWidth(), getHeight(), Tema.UTAMA));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillOval(-60, getHeight() - 140, 220, 220);
                g2.fillOval(getWidth() - 100, -70, 180, 180);
                g2.dispose();
            }
        };
        p.setPreferredSize(new Dimension(300, 0));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(5, 0, 5, 0);
        URL logo = LoginDialog.class.getResource("/logo.png");
        if (logo != null) {
            p.add(new JLabel(new ImageIcon(new ImageIcon(logo).getImage()
                    .getScaledInstance(-1, 130, Image.SCALE_SMOOTH))), c);
        }
        String[] baris = { "SIAKAD", "Sistem Informasi Akademik", "Universitas Hasyim Asy'ari" };
        int[] ukuran = { 28, 14, 12 };
        for (int i = 0; i < baris.length; i++) {
            JLabel l = new JLabel(baris[i], SwingConstants.CENTER);
            l.setFont(Tema.huruf(i == 0 ? Font.BOLD : Font.PLAIN, ukuran[i]));
            l.setForeground(i == 2 ? new Color(250, 204, 21) : Color.WHITE);
            p.add(l, c);
        }
        return p;
    }

    public static Sesi tampilkan(AuthService auth) {
        LoginDialog dialog = new LoginDialog(auth);
        dialog.setVisible(true);
        return dialog.sesi;
    }
}
