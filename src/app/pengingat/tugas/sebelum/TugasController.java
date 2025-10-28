package app.pengingat.tugas.sebelum;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.util.Duration;

// Import baru untuk Gson dan File I/O
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
// Import lain
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Kelas Controller (Controller) yang bertindak sebagai "otak" aplikasi.
 */
public class TugasController {

    private final TugasView view;
    private final ObservableList<Tugas> daftarTugas;
    private Timeline timeline;
    private boolean isAlertShowing = false;

    // --- FIELD BARU ---
    private static final String NAMA_FILE_SIMPAN = "pengingat_tugas.json";
    private Gson gson;
    private Tugas tugasYangSedangDiedit = null;
    // --- AKHIR FIELD BARU ---

    /**
     * Konstruktor untuk Controller.
     */
    public TugasController(TugasView view) {
        this.view = view;
        this.daftarTugas = FXCollections.observableArrayList();
    }

    /**
     * Menginisialisasi Controller.
     */
    public void initialize() {
        view.getTabelTugas().setItems(daftarTugas);

        // --- MODIFIKASI HANDLER ---
        view.getTombolTambah().setOnAction(e -> handleSimpanTugas()); // Ganti nama handler

        // --- HANDLER BARU ---
        view.getTombolHapus().setOnAction(e -> handleHapusTugas());
        view.getTombolEdit().setOnAction(e -> handleMulaiEdit());
        view.getTombolBatal().setOnAction(e -> handleBatalEdit());

        // --- INISIALISASI GSON DAN MUAT DATA ---
        setupGson();
        muatTugasDariFile(); // Muat data saat aplikasi dimulai

        setupTimeline();
        timeline.play();
    }

    /**
     * Menangani logika untuk tombol "Tambah" dan "Simpan Perubahan".
     * Membedakan logika berdasarkan apakah sedang dalam mode edit atau tidak.
     */
    private void handleSimpanTugas() {
        LocalDate tanggal = view.getInputTanggal().getValue();
        String jamStr = view.getInputJam().getValue();
        String menitStr = view.getInputMenit().getValue();
        String matkul = view.getInputMatkul().getText();
        String deskripsi = view.getInputDeskripsi().getText();

        if (matkul.isEmpty() || deskripsi.isEmpty() || tanggal == null || jamStr == null || menitStr == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Semua field harus diisi!");
            return;
        }

        LocalTime waktu = LocalTime.of(Integer.parseInt(jamStr), Integer.parseInt(menitStr));
        LocalDateTime deadlineBaru = LocalDateTime.of(tanggal, waktu);

        if (tugasYangSedangDiedit != null) {
            // --- LOGIKA EDIT ---
            tugasYangSedangDiedit.setMataKuliah(matkul);
            tugasYangSedangDiedit.setDeskripsiTugas(deskripsi);
            tugasYangSedangDiedit.setDeadline(deadlineBaru);
            tugasYangSedangDiedit.updateSisaWaktu();
            view.getTabelTugas().refresh(); // Segarkan tabel
        } else {
            // --- LOGIKA TAMBAH BARU ---
            Tugas tugasBaru = new Tugas(matkul, deskripsi, tanggal, waktu);
            tugasBaru.updateSisaWaktu();
            daftarTugas.add(tugasBaru);
        }

        handleBatalEdit(); // Reset form
    }

    /**
     * Menangani logika saat tombol "Hapus Tugas" diklik.
     */
    private void handleHapusTugas() {
        Tugas selected = view.getTabelTugas().getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "Info", "Pilih tugas yang ingin dihapus.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Konfirmasi Hapus");
        confirmAlert.setHeaderText("Hapus Tugas: " + selected.getMataKuliah());
        confirmAlert.setContentText("Apakah Anda yakin ingin menghapus tugas ini?");

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                daftarTugas.remove(selected);
            }
        });
    }

    /**
     * Menangani logika saat tombol "Edit Tugas" diklik.
     */
    private void handleMulaiEdit() {
        Tugas selected = view.getTabelTugas().getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "Info", "Pilih tugas yang ingin diedit.");
            return;
        }

        tugasYangSedangDiedit = selected;

        // Isi form
        view.getInputMatkul().setText(selected.getMataKuliah());
        view.getInputDeskripsi().setText(selected.getDeskripsiTugas());
        view.getInputTanggal().setValue(selected.deadline.toLocalDate());
        view.getInputJam().setValue(String.format("%02d", selected.deadline.getHour()));
        view.getInputMenit().setValue(String.format("%02d", selected.deadline.getMinute()));

        // Ubah UI ke "Mode Edit"
        view.getTombolTambah().setText("Simpan Perubahan");
        view.getTombolBatal().setVisible(true);
        view.getTombolEdit().setDisable(true);
        view.getTombolHapus().setDisable(true);
    }

    /**
     * Menangani logika saat tombol "Batal Edit" diklik.
     */
    private void handleBatalEdit() {
        tugasYangSedangDiedit = null;
        view.clearFormInputs();

        // Kembalikan UI ke "Mode Tambah"
        view.getTombolTambah().setText("Tambah Tugas");
        view.getTombolBatal().setVisible(false);
        view.getTombolEdit().setDisable(false);
        view.getTombolHapus().setDisable(false);
    }

    /**
     * Mengatur Timeline utama yang berjalan setiap detik.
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
     * Memeriksa apakah sebuah tugas memerlukan notifikasi.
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

    // --- METHOD BARU UNTUK SIMPAN/MUAT ---

    /**
     * Menginisialisasi instance Gson dengan adapter kustom.
     */
    private void setupGson() {
        gson = new GsonBuilder()
                .registerTypeAdapter(Tugas.class, new TugasAdapter())
                .setPrettyPrinting()
                .create();
    }

    /**
     * Menyimpan seluruh daftarTugas ke file JSON.
     */
    public void simpanTugasKeFile() {
        try (Writer writer = new FileWriter(NAMA_FILE_SIMPAN)) {
            gson.toJson(daftarTugas, writer);
            System.out.println("Data tugas berhasil disimpan.");
        } catch (IOException e) {
            System.err.println("Gagal menyimpan tugas ke file: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal menyimpan data tugas ke file.");
        }
    }

    /**
     * Memuat daftar tugas dari file JSON saat aplikasi dimulai.
     */
    private void muatTugasDariFile() {
        File file = new File(NAMA_FILE_SIMPAN);
        if (!file.exists()) {
            System.out.println("File simpanan tidak ditemukan, memulai dengan daftar kosong.");
            return;
        }

        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken<ArrayList<Tugas>>() {}.getType();
            List<Tugas> loadedList = gson.fromJson(reader, type);

            if (loadedList != null) {
                daftarTugas.addAll(loadedList);
                System.out.println("Data tugas berhasil dimuat.");
            }
        } catch (Exception e) {
            System.err.println("Gagal memuat tugas dari file: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal memuat data. File mungkin korup.");
        }
    }
}