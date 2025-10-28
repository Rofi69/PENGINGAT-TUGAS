package app.pengingat.tugas.sebelum;
/**
 * Kelas utilitas untuk menyimpan konstanta (magic numbers) aplikasi.
 * Ini membantu menghindari penulisan angka secara langsung di dalam kode (code smell).
 */
public class AppConfig {
    // Pengaturan window utama
    public static final double WINDOW_WIDTH = 950;
    public static final double WINDOW_HEIGHT = 550;

    // Pengaturan layout
    public static final double PADDING = 10;
    public static final double SPACING = 10;

    // Pengaturan form
    public static final double FORM_VGAP = 8;
    public static final double FORM_HGAP = 10;

    // Pengaturan kolom tabel
    public static final double KOLOM_SELESAI_WIDTH = 60;
    public static final double KOLOM_SISA_WAKTU_WIDTH = 250;
}