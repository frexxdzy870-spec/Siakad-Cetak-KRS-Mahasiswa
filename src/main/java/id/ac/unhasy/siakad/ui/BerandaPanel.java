package id.ac.unhasy.siakad.ui;

import id.ac.unhasy.siakad.model.Mahasiswa;
import id.ac.unhasy.siakad.model.MataKuliah;
import id.ac.unhasy.siakad.model.Peran;
import id.ac.unhasy.siakad.service.AkademikService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/** Ringkasan sesuai peran: kartu angka, grafik sebaran grade, dan jadwal hari ini. */
class BerandaPanel extends JPanel {
    private final AkademikService service;

    BerandaPanel(AkademikService service) {
        super(new BorderLayout());
        this.service = service;
    }

    void muatUlang() {
        removeAll();
        boolean mahasiswa = service.sesi().peran() == Peran.MAHASISWA;
        List<Mahasiswa> daftar = service.semuaMahasiswa();
        JPanel kartu = new JPanel(new GridLayout(1, 0, 16, 0));
        kartu.setOpaque(false);
        List<MataKuliah> jadwal;
        if (mahasiswa) {
            Mahasiswa saya = daftar.isEmpty() ? null : daftar.get(0);
            jadwal = saya == null ? List.of() : service.krsMilik(saya.getNim());
            kartu.add(angka("Nilai", saya == null ? "-" : String.format("%.2f", saya.getNilai()), Tema.UTAMA));
            kartu.add(angka("Grade", saya == null ? "-" : saya.getGrade(), Tema.UNGU));
            kartu.add(angka("Status", saya == null ? "-" : saya.getStatus(),
                    saya != null && saya.isLulus() ? Tema.SUKSES : Tema.BAHAYA));
            kartu.add(angka("SKS Diambil", AkademikService.totalSks(jadwal) + " / " + AkademikService.MAKS_SKS,
                    Tema.PERINGATAN));
        } else {
            jadwal = service.semuaMataKuliah();
            double rata = daftar.stream().mapToDouble(Mahasiswa::getNilai).average().orElse(0);
            double lulus = daftar.isEmpty() ? 0
                    : 100.0 * daftar.stream().filter(Mahasiswa::isLulus).count() / daftar.size();
            kartu.add(angka("Total Mahasiswa", String.valueOf(daftar.size()), Tema.UTAMA));
            kartu.add(angka("Rata-Rata Kelas", String.format("%.2f", rata), Tema.SUKSES));
            kartu.add(angka("Tingkat Kelulusan", String.format("%.1f%%", lulus), Tema.UNGU));
            kartu.add(angka("Mata Kuliah", String.valueOf(jadwal.size()), Tema.PERINGATAN));
        }

        String hari = MataKuliah.DAFTAR_HARI.get(LocalDate.now().getDayOfWeek().getValue() - 1);
        DefaultTableModel model = Tema.model("Jam", "Mata Kuliah", "Ruang");
        jadwal.stream().filter(m -> m.getHari().equals(hari))
                .forEach(m -> model.addRow(new Object[] { m.getJam(), m.getNama(), m.getRuang() }));
        Tema.Kartu hariIni = judul("Jadwal Hari Ini (" + hari + ")");
        if (model.getRowCount() == 0) {
            JLabel kosong = new JLabel("Tidak ada kuliah hari ini.", JLabel.CENTER);
            kosong.setForeground(Tema.REDUP);
            hariIni.add(kosong, BorderLayout.CENTER);
        } else {
            javax.swing.JTable tabel = Tema.tabel(model);
            tabel.getColumnModel().getColumn(1).setPreferredWidth(220);
            hariIni.add(Tema.gulung(tabel), BorderLayout.CENTER);
        }

        JPanel bawah = new JPanel(new GridLayout(1, 0, 16, 0));
        bawah.setOpaque(false);
        if (!mahasiswa) {
            Tema.Kartu grafik = judul("Sebaran Grade");
            grafik.add(new Grafik(daftar), BorderLayout.CENTER);
            bawah.add(grafik);
        }
        bawah.add(hariIni);

        JPanel isi = Tema.panel();
        isi.add(kartu, BorderLayout.NORTH);
        isi.add(bawah, BorderLayout.CENTER);
        add(isi);
        revalidate();
        repaint();
    }

    private static Tema.Kartu judul(String teks) {
        Tema.Kartu k = new Tema.Kartu(new BorderLayout(0, 12));
        JLabel l = new JLabel(teks);
        l.setFont(Tema.huruf(Font.BOLD, 15));
        k.add(l, BorderLayout.NORTH);
        return k;
    }

    private static JPanel angka(String nama, String nilai, Color warna) {
        Tema.Kartu k = new Tema.Kartu(new BorderLayout(0, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = Tema.halus(g);
                g2.setColor(warna);
                g2.fillRoundRect(18, 0, 44, 5, 5, 5);
                g2.dispose();
            }
        };
        JLabel atas = new JLabel(nama);
        atas.setForeground(Tema.REDUP);
        JLabel bawah = new JLabel(nilai);
        bawah.setFont(Tema.huruf(Font.BOLD, 26));
        k.add(atas, BorderLayout.NORTH);
        k.add(bawah, BorderLayout.CENTER);
        k.setPreferredSize(new Dimension(150, 100));
        return k;
    }

    /** Diagram batang jumlah mahasiswa per grade. Arahkan kursor untuk rincian. */
    private static class Grafik extends JComponent {
        private static final String[] GRADE = { "A", "B", "C", "D", "E" };
        private final int[] jumlah = new int[GRADE.length];

        Grafik(List<Mahasiswa> daftar) {
            for (Mahasiswa m : daftar) {
                for (int i = 0; i < GRADE.length; i++) {
                    if (GRADE[i].equals(m.getGrade())) jumlah[i]++;
                }
            }
            setToolTipText("");
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            int i = Math.min(GRADE.length - 1, e.getX() * GRADE.length / Math.max(1, getWidth()));
            return "Grade " + GRADE[i] + ": " + jumlah[i] + " mahasiswa";
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            int maks = 1;
            for (int j : jumlah) maks = Math.max(maks, j);
            int kolom = getWidth() / GRADE.length;
            int dasar = getHeight() - 24;
            for (int i = 0; i < GRADE.length; i++) {
                int tinggi = (dasar - 24) * jumlah[i] / maks;
                int x = i * kolom + kolom / 4;
                g2.setColor(Tema.UTAMA);
                g2.fillRoundRect(x, dasar - tinggi, kolom / 2, tinggi, 8, 8);
                g2.setColor(Tema.TEKS);
                g2.setFont(Tema.huruf(Font.BOLD, 12));
                g2.drawString(String.valueOf(jumlah[i]), x + kolom / 4 - 4, dasar - tinggi - 6);
                g2.drawString(GRADE[i], x + kolom / 4 - 4, getHeight() - 6);
            }
            g2.setColor(Tema.GARIS);
            g2.drawLine(0, dasar, getWidth(), dasar);
            g2.dispose();
        }
    }
}
