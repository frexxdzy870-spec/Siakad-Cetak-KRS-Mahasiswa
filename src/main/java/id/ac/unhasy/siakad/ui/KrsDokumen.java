package id.ac.unhasy.siakad.ui;

import id.ac.unhasy.siakad.model.Mahasiswa;
import id.ac.unhasy.siakad.model.MataKuliah;
import id.ac.unhasy.siakad.service.AkademikService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.net.URL;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/** Menyusun, menampilkan, dan mencetak dokumen KRS ukuran A4. */
final class KrsDokumen {
    private static final int LEBAR = 600;
    private static final int TINGGI = 800;

    private KrsDokumen() { }

    static JPanel buat(Mahasiswa mahasiswa, List<MataKuliah> krs) {
        JPanel dokumen = putih(new BorderLayout(0, 18));
        dokumen.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        dokumen.setPreferredSize(new Dimension(LEBAR, TINGGI));

        JPanel judul = putih(new GridLayout(2, 1, 0, 4));
        judul.add(teks("UNIVERSITAS HASYIM ASY'ARI", Font.BOLD, 15));
        judul.add(teks("KARTU RENCANA STUDI", Font.BOLD, 17));

        JPanel kepala = putih(new BorderLayout(10, 12));
        kepala.add(gambar(KrsDokumen.class.getResource("/logo.png"), 80, 80, "Logo"), BorderLayout.WEST);
        kepala.add(judul, BorderLayout.CENTER);
        JLabel foto = foto(mahasiswa.getFoto());
        foto.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        kepala.add(foto, BorderLayout.EAST);
        JPanel identitas = putih(new GridLayout(2, 1));
        identitas.add(new JLabel("NIM    : " + mahasiswa.getNim()));
        identitas.add(new JLabel("Nama : " + mahasiswa.getNama()));
        kepala.add(identitas, BorderLayout.SOUTH);

        DefaultTableModel model = Tema.model("No", "Mata Kuliah", "Hari", "Jam", "SKS");
        int nomor = 1;
        for (MataKuliah m : krs) {
            model.addRow(new Object[] { nomor++, m.getNama(), m.getHari(), m.getJam(), m.getSks() });
        }
        JTable tabel = new JTable(model);
        tabel.getTableHeader().setFont(new Font("Serif", Font.BOLD, 11));
        tabel.setFont(new Font("Serif", Font.PLAIN, 11));
        tabel.setRowHeight(22);
        tabel.setGridColor(Color.GRAY);
        int[] lebar = { 30, 270, 70, 110, 40 };
        for (int i = 0; i < lebar.length; i++) tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);

        JPanel kepalaTabel = putih(new BorderLayout());
        kepalaTabel.add(tabel.getTableHeader(), BorderLayout.NORTH);
        kepalaTabel.add(tabel, BorderLayout.CENTER);

        JPanel isi = putih(new BorderLayout(0, 12));
        isi.add(kepalaTabel, BorderLayout.NORTH);
        JPanel ringkasan = putih(new BorderLayout());
        ringkasan.add(new JLabel("Total SKS: " + AkademikService.totalSks(krs)
                + "     Semester: ________     Tahun Akademik: ________"), BorderLayout.NORTH);
        isi.add(ringkasan, BorderLayout.CENTER);

        JPanel tandaTangan = putih(new GridLayout(2, 2, 40, 60));
        tandaTangan.add(teks("Menyetujui, Dosen Wali", Font.PLAIN, 12));
        tandaTangan.add(teks("Mahasiswa", Font.PLAIN, 12));
        tandaTangan.add(teks("(______________________)", Font.PLAIN, 12));
        tandaTangan.add(teks("(" + mahasiswa.getNama() + ")", Font.PLAIN, 12));

        dokumen.add(kepala, BorderLayout.NORTH);
        dokumen.add(isi, BorderLayout.CENTER);
        dokumen.add(tandaTangan, BorderLayout.SOUTH);
        return dokumen;
    }

    static void tampilkanPreview(Component induk, Mahasiswa mahasiswa, List<MataKuliah> krs) {
        JPanel dokumen = buat(mahasiswa, krs);
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(induk),
                "Preview KRS - " + mahasiswa.getNama(), Dialog.ModalityType.APPLICATION_MODAL);
        JButton cetak = Tema.tombol("Cetak ke Printer (A4)", Tema.UTAMA, () -> cetak(dokumen));
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(cetak);
        dialog.add(new JScrollPane(dokumen), BorderLayout.CENTER);
        dialog.add(bawah, BorderLayout.SOUTH);
        dialog.setSize(660, 700);
        dialog.setLocationRelativeTo(induk);
        dialog.setVisible(true);
    }

    private static void cetak(JPanel dokumen) {
        PrinterJob pekerjaan = PrinterJob.getPrinterJob();
        pekerjaan.setJobName("Cetak KRS Mahasiswa");
        Paper kertas = new Paper();
        kertas.setSize(595.28, 841.89);
        kertas.setImageableArea(36, 36, 523.28, 769.89);
        PageFormat format = pekerjaan.defaultPage();
        format.setPaper(kertas);
        pekerjaan.setPrintable((Graphics grafik, PageFormat halaman, int indeks) -> {
            if (indeks > 0) return Printable.NO_SUCH_PAGE;
            Graphics2D g = (Graphics2D) grafik.create();
            g.translate(halaman.getImageableX(), halaman.getImageableY());
            double skala = Math.min(halaman.getImageableWidth() / LEBAR, halaman.getImageableHeight() / TINGGI);
            g.scale(skala, skala);
            dokumen.printAll(g);
            g.dispose();
            return Printable.PAGE_EXISTS;
        }, format);
        if (pekerjaan.printDialog()) {
            try {
                pekerjaan.print();
            } catch (PrinterException ex) {
                throw new IllegalStateException("Gagal mencetak KRS: " + ex.getMessage(), ex);
            }
        }
    }

    private static JLabel foto(String lokasi) {
        if (lokasi.isEmpty() || !new File(lokasi).isFile()) return kosong(80, 100, "Foto");
        ImageIcon asli = new ImageIcon(lokasi);
        JLabel label = kosong(80, 100, "");
        label.setIcon(new ImageIcon(asli.getImage().getScaledInstance(78, 98, Image.SCALE_SMOOTH)));
        return label;
    }

    private static JLabel gambar(URL sumber, int lebar, int tinggi, String cadangan) {
        if (sumber == null) return kosong(lebar, tinggi, cadangan);
        JLabel label = kosong(lebar, tinggi, "");
        label.setIcon(new ImageIcon(new ImageIcon(sumber).getImage()
                .getScaledInstance(lebar, -1, Image.SCALE_SMOOTH)));
        return label;
    }

    private static JLabel kosong(int lebar, int tinggi, String teks) {
        JLabel label = new JLabel(teks, SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(lebar, tinggi));
        return label;
    }

    private static JLabel teks(String isi, int gaya, int ukuran) {
        JLabel label = new JLabel(isi, SwingConstants.CENTER);
        label.setFont(new Font("Serif", gaya, ukuran));
        return label;
    }

    private static JPanel putih(java.awt.LayoutManager tata) {
        JPanel p = new JPanel(tata);
        p.setBackground(Color.WHITE);
        return p;
    }
}
