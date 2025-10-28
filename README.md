# Aplikasi Pengingat Tugas (JavaFX)

Aplikasi desktop sederhana yang dibuat dengan JavaFX untuk mengelola dan melacak daftar tugas. Aplikasi ini menyediakan hitung mundur *real-time*, notifikasi otomatis, dan menyimpan data antar sesi.

## Fitur Utama

* **Manajemen Tugas (CRUD)**: Pengguna dapat **Menambah**, **Mengedit**, dan **Menghapus** tugas.
* **Penyimpanan Data (Persistence)**: Daftar tugas secara otomatis **disimpan** ke file `pengingat_tugas.json` saat aplikasi ditutup dan **dimuat** kembali saat aplikasi dibuka.
* **Hitung Mundur Langsung**: Kolom "Sisa Waktu" menampilkan hitung mundur *real-time* yang diperbarui setiap detik.
* **Status Visual**:
    * Tugas yang belum selesai ditandai dengan warna **merah**.
    * Tugas yang selesai ditandai dengan **kotak centang**, diberi warna **hijau**, dan teksnya **dicoret**.
* **Notifikasi Otomatis**: Aplikasi akan menampilkan notifikasi *pop-up* pada:
    * 48 jam sebelum tenggat waktu.
    * 24 jam sebelum tenggat waktu.
* **Hapus Otomatis**: Tugas yang telah melewati tenggat waktunya akan dihapus secara otomatis dari daftar.

## Arsitektur Proyek (MVC)

Proyek ini menerapkan pola desain **Model-View-Controller (MVC)** untuk memisahkan logika, data, dan tampilan.

* **Model (`Tugas.java`)**: Merepresentasikan satu objek tugas. Berisi data (Mata Kuliah, Deadline, dll.) dan properti JavaFX untuk *data binding*.
* **View (`TugasView.java`)**: Bertanggung jawab **hanya** untuk membuat dan menata semua komponen UI (tabel, tombol, *form*). Tidak berisi logika aplikasi.
* **Controller (`TugasController.java`)**: Bertindak sebagai "otak" aplikasi. Menangani semua *event* (klik tombol), logika *timer* (`Timeline`), logika notifikasi, dan manajemen data (Simpan/Muat/Edit/Hapus).
* **Main Class (`AplikasiPengingatFX.java`)**: Titik masuk utama. Bertugas "merakit" View dan Controller lalu menampilkannya di layar.
* **Konfigurasi (`AppConfig.java`)**: Menyimpan semua konstanta (*magic numbers*) seperti ukuran window dan *padding*.
* **Adapter (`TugasAdapter.java`)**: Kelas bantuan untuk *library* Gson, mengajari cara mengubah objek `Tugas` kustom (dengan `LocalDateTime` dan JavaFX Properties) menjadi format JSON dan sebaliknya.

## Dependensi

* **JavaFX**: Untuk semua komponen antarmuka pengguna (UI).
* **Gson**: *Library* dari Google untuk serialisasi/deserialisasi data (Objek Java <-> JSON).

## Cara Menjalankan

1.  **Prasyarat**:
    * JDK (Java Development Kit) 11 atau yang lebih baru.
    * *Library* JavaFX SDK.
    * *Library* Gson (`.jar` file).
2.  **Konfigurasi IDE (IntelliJ IDEA)**:
    * Unduh file `gson-x.x.x.jar`.
    * Tambahkan JavaFX SDK dan `gson.jar` ke *library* proyek:
        * Buka `File` > `Project Structure...`.
        * Pilih `Modules` > `Dependencies`.
        * Klik `+` > `JARs or Directories...` dan tambahkan *folder* `lib` dari JavaFX SDK serta file `gson.jar` Anda.
    * Atur VM Options agar JavaFX dapat berjalan:
        * Buka `Run` > `Edit Configurations...`.
        * Di bagian `VM options`, tambahkan: `--module-path /path/to/your/javafx-sdk-xx/lib --add-modules javafx.controls,javafx.fxml` (sesuaikan path-nya).
3.  **Jalankan**:
    * Jalankan *method* `main` di kelas `AplikasiPengingatFX.java`.