package app.pengingat.tugas.sebelum;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Kelas Model (Model) yang merepresentasikan satu entitas tugas.
 * Berisi semua data dan properti yang terkait dengan sebuah tugas.
 */
public class Tugas {

    // Menggunakan JavaFX Properties untuk data binding dengan View
    private final StringProperty mataKuliah;
    private final StringProperty deskripsiTugas;
    private final BooleanProperty selesai;
    private final StringProperty sisaWaktu;

    public LocalDateTime deadline;
    public NotifStatus statusNotifikasi = NotifStatus.BELUM;

    /**
     * Enum untuk melacak status notifikasi yang telah dikirim.
     */
    public enum NotifStatus { BELUM, SUDAH_48_JAM, SUDAH_24_JAM }

    /**
     * Konstruktor untuk membuat objek Tugas baru.
     *
     * @param mataKuliah     Nama mata kuliah.
     * @param deskripsiTugas Deskripsi singkat tugas.
     * @param tanggal        Tanggal tenggat waktu.
     * @param waktu          Waktu tenggat waktu.
     */
    public Tugas(String mataKuliah, String deskripsiTugas, LocalDate tanggal, LocalTime waktu) {
        this.mataKuliah = new SimpleStringProperty(mataKuliah);
        this.deskripsiTugas = new SimpleStringProperty(deskripsiTugas);
        this.deadline = LocalDateTime.of(tanggal, waktu);
        this.selesai = new SimpleBooleanProperty(false);
        this.sisaWaktu = new SimpleStringProperty(""); // Diinisialisasi kosong
    }

    /**
     * Menghitung sisa waktu antara sekarang dan tenggat waktu,
     * lalu memperbarui properti sisaWaktu.
     * Dipanggil oleh Timeline di Controller.
     */
    public void updateSisaWaktu() {
        Duration durasi = Duration.between(LocalDateTime.now(), deadline);
        if (durasi.isNegative() || durasi.isZero()) {
            sisaWaktu.set("Menghapus...");
            return;
        }
        long hari = durasi.toDays();
        long jam = durasi.toHours() % 24;
        long menit = durasi.toMinutes() % 60;
        long detik = durasi.getSeconds() % 60;
        sisaWaktu.set(String.format("%d hari, %d jam, %d menit, %d detik", hari, jam, menit, detik));
    }

    // --- Kumpulan Getter dan Property Getter ---
    // (JavaDoc standar untuk getter biasanya opsional, tetapi ini untuk kelengkapan)

    public String getMataKuliah() { return mataKuliah.get(); }
    public StringProperty mataKuliahProperty() { return mataKuliah; }

    public String getDeskripsiTugas() { return deskripsiTugas.get(); }
    public StringProperty deskripsiTugasProperty() { return deskripsiTugas; }

    /**
     * Mengembalikan tanggal tenggat waktu yang sudah diformat.
     * @return String tanggal (misal: "15 Oktober 2025")
     */
    public String getTanggalDeadlineFormatted() {
        return deadline.format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
    }

    /**
     * Mengembalikan waktu tenggat waktu yang sudah diformat.
     * @return String waktu (misal: "05:50")
     */
    public String getWaktuDeadlineFormatted() {
        return deadline.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public String getSisaWaktu() { return sisaWaktu.get(); }
    public StringProperty sisaWaktuProperty() { return sisaWaktu; }

    public boolean isSelesai() { return selesai.get(); }
    public BooleanProperty selesaiProperty() { return selesai; }
}