package id.ac.unhasy.siakad.ui;

import id.ac.unhasy.siakad.model.Peran;
import id.ac.unhasy.siakad.model.Sesi;
import id.ac.unhasy.siakad.service.AkademikService;
import id.ac.unhasy.siakad.service.AuthService;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Jendela utama: sidebar navigasi dan halaman sesuai peran. */
public class MainFrame extends JFrame {
    private final CardLayout kartu = new CardLayout();
    private final JPanel halaman = new JPanel(kartu);
    private final JPanel menu = new JPanel(new GridLayout(0, 1, 0, 6));
    private final JLabel judulHalaman = new JLabel();
    private final List<Menu> daftarMenu = new ArrayList<>();

    public MainFrame(AkademikService service, AuthService auth, Runnable logout) {
        super("SIAKAD - Universitas Hasyim Asy'ari");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        Sesi sesi = service.sesi();
        Peran peran = sesi.peran();
        menu.setOpaque(false);

        KrsPanel krs = new KrsPanel(service);
        JadwalPanel jadwal = new JadwalPanel(service, () -> { });
        BerandaPanel beranda = new BerandaPanel(service);
        tambahHalaman("Beranda", beranda, beranda::muatUlang);
        if (peran != Peran.MAHASISWA) {
            MahasiswaPanel mahasiswa = new MahasiswaPanel(service,
                    nim -> auth.resetSandiMahasiswa(sesi, nim), () -> { });
            tambahHalaman("Data & Nilai Mahasiswa", mahasiswa, mahasiswa::muatUlang);
        }
        tambahHalaman(peran == Peran.ADMIN ? "Mata Kuliah & Jadwal" : "Jadwal Kuliah", jadwal, jadwal::muatUlang);
        tambahHalaman(peran == Peran.MAHASISWA ? "KRS Saya" : "KRS", krs, krs::muatUlang);
        if (peran == Peran.ADMIN) {
            AkunPanel akun = new AkunPanel(auth, sesi);
            tambahHalaman("Akun Dosen", akun, akun::muatUlang);
        }

        JPanel atas = new JPanel(new BorderLayout());
        atas.setBackground(Tema.LATAR);
        atas.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        judulHalaman.setFont(Tema.huruf(Font.BOLD, 22));
        JLabel siapa = new JLabel(sesi.nama() + "  •  " + peran.name().toLowerCase());
        siapa.setForeground(Tema.REDUP);
        atas.add(judulHalaman, BorderLayout.WEST);
        atas.add(siapa, BorderLayout.EAST);

        JPanel isi = new JPanel(new BorderLayout());
        isi.add(atas, BorderLayout.NORTH);
        isi.add(halaman, BorderLayout.CENTER);
        add(sidebar(auth, sesi, logout), BorderLayout.WEST);
        add(isi, BorderLayout.CENTER);

        daftarMenu.get(0).doClick();
    }

    private void tambahHalaman(String nama, JComponent isi, Runnable muat) {
        halaman.add(isi, nama);
        Menu tombol = new Menu(nama);
        tombol.addActionListener(e -> Tema.jalankanAman(this, () -> {
            daftarMenu.forEach(m -> m.setSelected(m == tombol));
            judulHalaman.setText(nama);
            muat.run();
            kartu.show(halaman, nama);
            menu.repaint();
        }));
        daftarMenu.add(tombol);
        menu.add(tombol);
    }

    private JPanel sidebar(AuthService auth, Sesi sesi, Runnable logout) {
        JPanel sisi = new JPanel(new BorderLayout(0, 24));
        sisi.setBackground(Tema.SIDEBAR);
        sisi.setBorder(BorderFactory.createEmptyBorder(20, 14, 18, 14));
        sisi.setPreferredSize(new Dimension(220, 0));

        JPanel merek = new JPanel(new BorderLayout(0, 6));
        merek.setOpaque(false);
        URL logo = MainFrame.class.getResource("/logo.png");
        if (logo != null) {
            Image gambar = new ImageIcon(logo).getImage();
            setIconImages(Tema.ikon());
            merek.add(new JLabel(new ImageIcon(gambar.getScaledInstance(-1, 64, Image.SCALE_SMOOTH))),
                    BorderLayout.NORTH);
        }
        merek.add(teks("SIAKAD", Font.BOLD, 20, Color.WHITE), BorderLayout.CENTER);
        merek.add(teks("Univ. Hasyim Asy'ari", Font.PLAIN, 11, new Color(250, 204, 21)), BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setOpaque(false);
        tengah.add(menu, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new GridLayout(0, 1, 0, 8));
        bawah.setOpaque(false);
        bawah.add(Tema.tombol("Ganti Sandi", new Color(51, 65, 85), () -> {
            SandiDialog.tampilkan(this, auth, sesi, null);
        }));
        bawah.add(Tema.tombol("Logout", Tema.BAHAYA, () -> {
            dispose();
            logout.run();
        }));

        sisi.add(merek, BorderLayout.NORTH);
        sisi.add(tengah, BorderLayout.CENTER);
        sisi.add(bawah, BorderLayout.SOUTH);
        return sisi;
    }

    private static JLabel teks(String isi, int gaya, int ukuran, Color warna) {
        JLabel l = new JLabel(isi, SwingConstants.CENTER);
        l.setFont(Tema.huruf(gaya, ukuran));
        l.setForeground(warna);
        return l;
    }

    /** Item menu sidebar; menyala saat disorot atau aktif. */
    private static class Menu extends JButton {
        private boolean sorot;

        Menu(String nama) {
            super(nama);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(Tema.huruf(Font.BOLD, 12));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 8));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { sorot = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { sorot = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            if (isSelected() || sorot || isFocusOwner()) {
                g2.setColor(isSelected() ? Tema.UTAMA : new Color(30, 41, 59));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            g2.dispose();
            setForeground(isSelected() ? Color.WHITE : new Color(203, 213, 225));
            super.paintComponent(g);
        }
    }
}
