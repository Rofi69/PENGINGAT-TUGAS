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
     */
    public Tugas(String mataKuliah, String deskripsiTugas, LocalDate tanggal, LocalTime waktu) {
        this.mataKuliah = new SimpleStringProperty(mataKuliah);
        this.deskripsiTugas = new SimpleStringProperty(deskripsiTugas);
        this.deadline = LocalDateTime.of(tanggal, waktu);
        this.selesai = new SimpleBooleanProperty(false);
        this.sisaWaktu = new SimpleStringProperty("");
    }

    /**
     * Menghitung sisa waktu antara sekarang dan tenggat waktu.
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

    public String getMataKuliah() { return mataKuliah.get(); }
    public StringProperty mataKuliahProperty() { return mataKuliah; }

    public String getDeskripsiTugas() { return deskripsiTugas.get(); }
    public StringProperty deskripsiTugasProperty() { return deskripsiTugas; }

    public String getTanggalDeadlineFormatted() {
        return deadline.format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
    }
    public String getWaktuDeadlineFormatted() {
        return deadline.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public String getSisaWaktu() { return sisaWaktu.get(); }
    public StringProperty sisaWaktuProperty() { return sisaWaktu; }

    public boolean isSelesai() { return selesai.get(); }
    public BooleanProperty selesaiProperty() { return selesai; }

    // --- Kumpulan Setter (Baru untuk Fitur Edit) ---

    /**
     * Mengatur mata kuliah. Dipakai oleh fitur Edit.
     * @param mataKuliah Nama mata kuliah baru.
     */
    public void setMataKuliah(String mataKuliah) {
        this.mataKuliah.set(mataKuliah);
    }

    /**
     * Mengatur deskripsi tugas. Dipakai oleh fitur Edit.
     * @param deskripsiTugas Deskripsi tugas baru.
     */
    public void setDeskripsiTugas(String deskripsiTugas) {
        this.deskripsiTugas.set(deskripsiTugas);
    }

    /**
     * Mengatur tenggat waktu. Dipakai oleh fitur Edit.
     * @param deadline Waktu tenggat baru.
     */
    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
        this.statusNotifikasi = NotifStatus.BELUM; // Reset status notifikasi
    }

    /**
     * Mengatur status selesai. Dipakai oleh fitur Edit dan Load.
     * @param selesai Status selesai baru.
     */
    public void setSelesai(boolean selesai) {
        this.selesai.set(selesai);
    }
}