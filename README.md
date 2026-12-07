# SIAKAD Cetak KRS Mahasiswa

Aplikasi desktop Java Swing + MySQL untuk data nilai mahasiswa, jadwal mata kuliah, dan cetak KRS.

## Fitur
- Tampilan modern: sidebar, beranda dengan grafik sebaran grade dan jadwal hari ini, notifikasi
- CRUD mahasiswa, pencarian, grade, status, dan statistik kelas
- CRUD mata kuliah dan jadwal
- Penyusunan KRS: tolak mata kuliah ganda, jadwal bentrok, dan lebih dari 24 SKS
- Foto mahasiswa, preview dan cetak KRS A4

## Login
| Peran | Username | Sandi awal | Hak akses |
|---|---|---|---|
| Admin | `admin` | `admin123` | Semua data dan akun dosen |
| Dosen | dibuat admin | sama dengan username | Isi nilai, lihat jadwal dan KRS, cetak |
| Mahasiswa | NIM | NIM | Lihat nilai sendiri, isi dan cetak KRS sendiri, foto |

Sandi awal wajib diganti saat login pertama. Sandi disimpan sebagai hash PBKDF2.

## Struktur
    src/main/java/id/ac/unhasy/siakad
      App.java        titik awal
      model/          Mahasiswa, MataKuliah, Akun, Peran, Sesi
      repository/     SiakadRepository (interface), MysqlRepository
      service/        AkademikService (aturan dan hak akses), AuthService (login), KataSandi
      ui/             MainFrame (sidebar), panel tiap halaman, Tema, dokumen KRS
    src/test/java     uji aturan bisnis

## Menjalankan
1. Nyalakan MySQL (misalnya lewat XAMPP). Database dan tabel dibuat otomatis.
2. Bila user/password bukan `root` tanpa password, salin `db.properties.example` menjadi `db.properties`.
3. `mvn clean package` lalu `java -jar target/app/siakad.jar`

## Membuat .exe (Windows)
Jalankan `build-exe.bat`. Hasilnya `dist\SIAKAD\SIAKAD.exe`. Salin **seluruh folder** `dist\SIAKAD`
bila dipindahkan. Komputer tujuan tetap membutuhkan MySQL.

## Uji
    java -cp target/classes:target/test-classes AkademikServiceTest    (Windows: ganti : dengan ;)
