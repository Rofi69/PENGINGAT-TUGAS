package app.pengingat.tugas.sebelum;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.util.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Kelas Controller (Controller) yang bertindak sebagai "otak" aplikasi.
 * Menghubungkan View dan Model, serta menangani semua logika bisnis dan event.
 */
public class TugasController {

    private final TugasView view;
    private final ObservableList<Tugas> daftarTugas;
    private Timeline timeline;
    private boolean isAlertShowing = false;

    /**
     * Konstruktor untuk Controller.
     * @param view Instance dari TugasView yang akan dikontrol.
     */
    public TugasController(TugasView view) {
        this.view = view;
        this.daftarTugas = FXCollections.observableArrayList();
    }

    /**
     * Menginisialisasi Controller.
     * Menghubungkan data ke tabel View dan memasang event handler ke tombol.
     * Memulai timeline utama.
     */
    public void initialize() {
        view.getTabelTugas().setItems(daftarTugas);
        view.getTombolTambah().setOnAction(e -> handleTambahTugas());

        setupTimeline();
        timeline.play();
    }

    /**
     * Menangani logika saat tombol "Tambah Tugas" diklik.
     * Mengambil data dari View, memvalidasi, membuat objek Tugas baru,
     * dan menambahkannya ke daftar.
     */
    private void handleTambahTugas() {
        LocalDate tanggal = view.getInputTanggal().getValue();
        String jamStr = view.getInputJam().getValue();
        String menitStr = view.getInputMenit().getValue();
        String matkul = view.getInputMatkul().getText();
        String deskripsi = view.getInputDeskripsi().getText();

        if (matkul.isEmpty() || deskripsi.isEmpty() || tanggal == null || jamStr == null || menitStr == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Semua field harus diisi!");
        } else {
            LocalTime waktu = LocalTime.of(Integer.parseInt(jamStr), Integer.parseInt(menitStr));
            Tugas tugasBaru = new Tugas(matkul, deskripsi, tanggal, waktu);
            tugasBaru.updateSisaWaktu();
            daftarTugas.add(tugasBaru);

            // Bersihkan input di View
            view.getInputMatkul().clear();
            view.getInputDeskripsi().clear();
            view.getInputTanggal().setValue(null);
            view.getInputJam().setValue(null);
            view.getInputMenit().setValue(null);
        }
    }

    /**
     * Mengatur Timeline utama yang berjalan setiap detik.
     * Timeline ini bertanggung jawab untuk memperbarui sisa waktu,
     * memeriksa notifikasi, dan menghapus tugas yang kedaluwarsa.
     */
    private void setupTimeline() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            Platform.runLater(() -> {
                List<Tugas> tugasUntukDihapus = new ArrayList<>();
                for (Tugas tugas : daftarTugas) {
                    tugas.updateSisaWaktu();
                    cekNotifikasi(tugas);
                    if (tugas.deadline.isBefore(LocalDateTime.now())) {
                        tugasUntukDihapus.add(tugas);
                    }
                }
                if (!tugasUntukDihapus.isEmpty()) {
                    daftarTugas.removeAll(tugasUntukDihapus);
                }
            });
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    /**
     * Menghentikan Timeline. Dipanggil saat aplikasi ditutup.
     */
    public void stopTimeline() {
        if (timeline != null) timeline.stop();
    }

    /**
     * Memeriksa apakah sebuah tugas memerlukan notifikasi 48 jam atau 24 jam.
     * @param tugas Tugas yang akan diperiksa.
     */
    private void cekNotifikasi(Tugas tugas) {
        if (tugas.isSelesai() || isAlertShowing) return;
        LocalDateTime sekarang = LocalDateTime.now();
        long jamTersisa = java.time.Duration.between(sekarang, tugas.deadline).toHours();
        Tugas.NotifStatus statusSaatIni = tugas.statusNotifikasi;
        if (jamTersisa <= 24 && jamTersisa > 0 && statusSaatIni != Tugas.NotifStatus.SUDAH_24_JAM) {
            showAlert(Alert.AlertType.WARNING, "PENGINGAT 24 JAM", "TUGAS SEGERA DEADLINE! \n\n'" + tugas.getDeskripsiTugas() + "' akan berakhir dalam waktu kurang dari 24 jam!");
            tugas.statusNotifikasi = Tugas.NotifStatus.SUDAH_24_JAM;
        } else if (jamTersisa <= 48 && jamTersisa > 24 && statusSaatIni == Tugas.NotifStatus.BELUM) {
            showAlert(Alert.AlertType.INFORMATION, "PENGINGAT 48 JAM", "Tugas '" + tugas.getDeskripsiTugas() + "' untuk mata kuliah '" + tugas.getMataKuliah() + "' akan berakhir dalam 2 hari!");
            tugas.statusNotifikasi = Tugas.NotifStatus.SUDAH_48_JAM;
        }
    }

    /**
     * Menampilkan notifikasi pop-up (Alert) secara non-blocking.
     * Mencegah tumpukan notifikasi dengan penanda isAlertShowing.
     *
     * @param type    Tipe Alert (Warning, Information, dll.)
     * @param title   Judul jendela alert.
     * @param content Pesan yang akan ditampilkan.
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        if (isAlertShowing) return;
        isAlertShowing = true;
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.setOnHidden(e -> isAlertShowing = false);
        alert.show();
    }
}