package app.pengingat.tugas.sebelum;


import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Kelas Main (Main Class) dari aplikasi.
 * Bertanggung jawab untuk merakit komponen MVC (Model, View, Controller)
 * dan menampilkan window (Stage) utama.
 *
 * @author Anda (ganti dengan nama Anda)
 * @version 1.0 (setelah refactor MVC)
 */
public class AplikasiPengingatFX extends Application {

    /**
     * Titik masuk utama untuk semua aplikasi JavaFX.
     *
     * @param primaryStage Stage utama yang disediakan oleh JavaFX runtime.
     */
    @Override
    public void start(Stage primaryStage) {
        // 1. Buat View (yang membangun UI)
        TugasView view = new TugasView();

        // 2. Buat Controller (yang berisi logika)
        TugasController controller = new TugasController(view);

        // 3. Inisialisasi Controller
        controller.initialize();

        // 4. Atur Stage (Window)
        primaryStage.setTitle("Aplikasi Pengingat Tugas");
        Scene scene = new Scene(view.getRootLayout(), AppConfig.WINDOW_WIDTH, AppConfig.WINDOW_HEIGHT);
        primaryStage.setScene(scene);

        // 5. Pastikan Timeline berhenti saat aplikasi ditutup
        primaryStage.setOnCloseRequest(e -> controller.stopTimeline());

        primaryStage.show();
    }

    /**
     * Method main, titik masuk standar aplikasi Java.
     * @param args Argumen baris perintah (tidak digunakan).
     */
    public static void main(String[] args) {
        launch(args);
    }
}