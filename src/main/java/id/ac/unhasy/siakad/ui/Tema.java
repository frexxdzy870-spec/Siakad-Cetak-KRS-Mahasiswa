package id.ac.unhasy.siakad.ui;

import javax.swing.ImageIcon;
import java.util.stream.Stream;
import java.util.List;
import java.net.URL;
import java.awt.Image;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Warna, huruf, dan komponen bersama agar tampilan seragam dan modern. */
public final class Tema {
    static final Color UTAMA = new Color(37, 99, 235);
    static final Color SUKSES = new Color(5, 150, 105);
    static final Color BAHAYA = new Color(220, 38, 38);
    static final Color PERINGATAN = new Color(217, 119, 6);
    static final Color NETRAL = new Color(100, 116, 139);
    static final Color UNGU = new Color(124, 58, 237);
    static final Color LATAR = new Color(241, 245, 249);
    static final Color TEKS = new Color(15, 23, 42);
    static final Color REDUP = new Color(100, 116, 139);
    static final Color GARIS = new Color(226, 232, 240);
    static final Color SIDEBAR = new Color(15, 23, 42);

    private Tema() { }

    /** Logo Unhasy dalam beberapa ukuran untuk ikon jendela dan taskbar. */
    static List<Image> ikon() {
        URL url = Tema.class.getResource("/logo.png");
        if (url == null) return List.of();
        Image asli = new ImageIcon(url).getImage();
        return Stream.of(16, 24, 32, 48, 64, 128, 256)
                .map(u -> new ImageIcon(asli.getScaledInstance(u, u, Image.SCALE_SMOOTH)).getImage())
                .toList();
    }

    /** Dipanggil sekali sebelum komponen pertama dibuat. */
    public static void pasang() {
        // Dialog tanpa induk (mis. pesan gagal database) ikut memakai logo ini.
        JOptionPane.getRootFrame().setIconImages(ikon());
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ex) {
            throw new IllegalStateException("Tampilan tidak dapat dipasang", ex);
        }
        for (String jenis : new String[] { "Label", "TextField", "PasswordField", "ComboBox", "Button",
                "CheckBox", "Spinner", "Table", "OptionPane.message", "OptionPane.button" }) {
            UIManager.put(jenis + (jenis.startsWith("OptionPane") ? "Font" : ".font"), huruf(Font.PLAIN, 13));
        }
        UIManager.put("Label.foreground", TEKS);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", new Color(219, 234, 254));
        UIManager.put("ComboBox.selectionForeground", TEKS);
        UIManager.put("Button.background", Color.WHITE);
        UIManager.put("Button.select", GARIS);
    }

    static Font huruf(int gaya, int ukuran) { return new Font("Segoe UI", gaya, ukuran); }

    static Graphics2D halus(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    /** Tombol membulat dengan efek saat disorot, ditekan, dan difokuskan. */
    static class Tombol extends JButton {
        private final Color warna;
        private boolean sorot;

        Tombol(String teks, Color warna) {
            super(teks);
            this.warna = warna;
            setFont(huruf(Font.BOLD, 12));
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { sorot = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { sorot = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            Color isi = getModel().isPressed() ? warna.darker() : sorot ? campur(warna, Color.BLACK, 0.12) : warna;
            g2.setColor(isi);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            if (isFocusOwner()) {
                g2.setColor(new Color(255, 255, 255, 180));
                g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 9, 9);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static Color campur(Color a, Color b, double porsi) {
        return new Color((int) (a.getRed() * (1 - porsi) + b.getRed() * porsi),
                (int) (a.getGreen() * (1 - porsi) + b.getGreen() * porsi),
                (int) (a.getBlue() * (1 - porsi) + b.getBlue() * porsi));
    }

    static JButton tombol(String teks, Color warna, Runnable aksi) {
        JButton b = new Tombol(teks, warna);
        b.addActionListener(e -> jalankanAman(b, aksi));
        return b;
    }

    /** Kartu putih bersudut bulat. */
    static class Kartu extends JPanel {
        Kartu(java.awt.LayoutManager tata) {
            super(tata);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(GARIS);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
        }
    }

    /** Memberi isian bingkai membulat yang menyala saat difokuskan. */
    static <T extends JComponent> T hias(T isian) {
        JComponent fokus = isian instanceof JSpinner s
                ? ((JSpinner.DefaultEditor) s.getEditor()).getTextField() : isian;
        Runnable pasangBingkai = () -> {
            Color garis = fokus.isFocusOwner() ? UTAMA : new Color(203, 213, 225);
            int tepi = isian instanceof JComboBox || isian instanceof JSpinner ? 2 : 8;
            isian.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(garis, fokus.isFocusOwner() ? 2 : 1, true),
                    BorderFactory.createEmptyBorder(fokus.isFocusOwner() ? 4 : 5, tepi,
                            fokus.isFocusOwner() ? 4 : 5, tepi)));
        };
        pasangBingkai.run();
        fokus.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { pasangBingkai.run(); }
            @Override public void focusLost(FocusEvent e) { pasangBingkai.run(); }
        });
        isian.setBackground(Color.WHITE);
        if (isian instanceof JComboBox<?> pilihan) {
            // UI dasar tanpa bingkai bawaan Metal, supaya tidak berbingkai ganda
            pilihan.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
                @Override
                protected JButton createArrowButton() {
                    JButton panah = new javax.swing.plaf.basic.BasicArrowButton(SwingConstants.SOUTH,
                            Color.WHITE, Color.WHITE, REDUP, Color.WHITE);
                    panah.setBorder(BorderFactory.createEmptyBorder());
                    return panah;
                }
            });
        }
        if (fokus instanceof JTextField t && isian instanceof JSpinner) t.setBorder(null);
        return isian;
    }

    /** Kolom teks dengan teks bantuan saat masih kosong. */
    static class Isian extends JTextField {
        private final String bantuan;

        Isian(String bantuan) { this.bantuan = bantuan; }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = halus(g);
                g2.setColor(new Color(148, 163, 184));
                g2.setFont(getFont());
                g2.drawString(bantuan, getInsets().left, getBaseline(getWidth(), getHeight()));
                g2.dispose();
            }
        }
    }

    /** Menampilkan kesalahan validasi maupun database sebagai dialog. */
    static void jalankanAman(Component induk, Runnable aksi) {
        try {
            aksi.run();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(induk, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(induk, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Notifikasi singkat di bagian bawah jendela yang hilang sendiri. */
    static void sukses(Component induk, String pesan) {
        JRootPane akar = SwingUtilities.getRootPane(induk);
        if (akar == null) return;
        JLayeredPane lapisan = akar.getLayeredPane();
        JLabel toast = new JLabel(pesan, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = halus(g);
                g2.setColor(SUKSES);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        toast.setFont(huruf(Font.BOLD, 13));
        toast.setForeground(Color.WHITE);
        Dimension d = toast.getPreferredSize();
        int lebar = d.width + 48;
        toast.setBounds((lapisan.getWidth() - lebar) / 2, lapisan.getHeight() - 70, lebar, 40);
        lapisan.add(toast, JLayeredPane.POPUP_LAYER);
        lapisan.repaint();
        Timer waktu = new Timer(2200, e -> {
            lapisan.remove(toast);
            lapisan.repaint();
        });
        waktu.setRepeats(false);
        waktu.start();
    }

    static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolomKe) { return false; }
        };
    }

    /** Tabel dengan baris selang-seling, sorotan kursor, dan lencana status. */
    static JTable tabel(DefaultTableModel model) {
        int[] disorot = { -1 };
        JTable t = new JTable(model);
        t.setRowHeight(36);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean terpilih,
                    boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(tabel, nilai, terpilih, false, baris, kolom);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setBackground(terpilih ? new Color(191, 219, 254)
                        : baris == disorot[0] ? new Color(239, 246, 255)
                        : baris % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                boolean status = "Lulus".equals(nilai) || "Tidak Lulus".equals(nilai);
                setForeground(!status ? TEKS : "Lulus".equals(nilai) ? SUKSES : BAHAYA);
                setFont(huruf(status ? Font.BOLD : Font.PLAIN, 13));
                setToolTipText(nilai == null ? null : nilai.toString());
                return this;
            }
        });
        MouseAdapter sorot = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { atur(t.rowAtPoint(e.getPoint())); }
            @Override public void mouseExited(MouseEvent e) { atur(-1); }
            private void atur(int baris) {
                if (baris != disorot[0]) {
                    disorot[0] = baris;
                    t.repaint();
                }
            }
        };
        t.addMouseListener(sorot);
        t.addMouseMotionListener(sorot);
        DefaultTableCellRenderer kepala = new DefaultTableCellRenderer();
        kepala.setOpaque(true);
        t.getTableHeader().setDefaultRenderer((tabel, nilai, s, f, baris, kolom) -> {
            kepala.setText(String.valueOf(nilai));
            kepala.setFont(huruf(Font.BOLD, 12));
            kepala.setForeground(REDUP);
            kepala.setBackground(new Color(248, 250, 252));
            kepala.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)));
            return kepala;
        });
        t.getTableHeader().setReorderingAllowed(false);
        for (int i = 0; i < t.getColumnCount(); i++) {
            switch (t.getColumnName(i)) {
                case "Jam" -> t.getColumnModel().getColumn(i).setMinWidth(118);
                case "SKS" -> t.getColumnModel().getColumn(i).setMinWidth(46);
                case "NIM" -> t.getColumnModel().getColumn(i).setMinWidth(104);
                default -> { }
            }
        }
        return t;
    }

    static JScrollPane gulung(JTable tabel) {
        JScrollPane s = new JScrollPane(tabel);
        s.setBorder(BorderFactory.createLineBorder(GARIS));
        s.getViewport().setBackground(Color.WHITE);
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    static JPanel panel() {
        JPanel p = new JPanel(new BorderLayout(16, 16));
        p.setBackground(LATAR);
        p.setBorder(BorderFactory.createEmptyBorder(4, 20, 20, 20));
        return p;
    }

    /** Form satu kolom. Tombol pertama selebar form, sisanya dua per baris. */
    static JPanel form(String judul, String[] label, JComponent[] isian, JButton... tombol) {
        JPanel isi = new JPanel(new GridBagLayout());
        isi.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        JLabel j = new JLabel(judul);
        j.setFont(huruf(Font.BOLD, 17));
        isi.add(j, c);
        for (int i = 0; i < label.length; i++) {
            JLabel l = new JLabel(label[i]);
            l.setFont(huruf(Font.BOLD, 11));
            l.setForeground(REDUP);
            l.setLabelFor(isian[i]);
            c.insets = new Insets(8, 0, 3, 0);
            isi.add(l, c);
            c.insets = new Insets(0, 0, 0, 0);
            isi.add(hias(isian[i]), c);
        }
        if (tombol.length > 0) {
            c.insets = new Insets(14, 0, 0, 0);
            isi.add(tombol[0], c);
        }
        for (int i = 1; i < tombol.length; i += 2) {
            JPanel baris = new JPanel(new GridLayout(1, 0, 8, 0));
            baris.setOpaque(false);
            baris.add(tombol[i]);
            if (i + 1 < tombol.length) baris.add(tombol[i + 1]);
            c.insets = new Insets(8, 0, 0, 0);
            isi.add(baris, c);
        }
        Kartu kartu = new Kartu(new BorderLayout());
        kartu.add(isi, BorderLayout.NORTH);
        kartu.setPreferredSize(new Dimension(290, isi.getPreferredSize().height + 32));
        return kartu;
    }
}
