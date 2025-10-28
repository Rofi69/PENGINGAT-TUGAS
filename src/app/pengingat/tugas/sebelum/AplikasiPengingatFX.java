package app.pengingat.tugas.sebelum;


import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Kelas Main (Main Class) dari aplikasi.
 * Bertanggung jawab untuk merakit komponen MVC (Model, View, Controller)
 * dan menampilkan window (Stage) utama.
 */
public class AplikasiPengingatFX extends Application {

    /**
     * Method main, titik masuk standar aplikasi Java.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Titik masuk utama untuk semua aplikasi JavaFX.
     */
    @Override
    public void start(Stage primaryStage) {
        TugasView view = new TugasView();
        TugasController controller = new TugasController(view);
        controller.initialize();

        primaryStage.setTitle("Aplikasi Pengingat Tugas");
        Scene scene = new Scene(view.getRootLayout(), AppConfig.WINDOW_WIDTH, AppConfig.WINDOW_HEIGHT);
        primaryStage.setScene(scene);

        // --- MODIFIKASI SAAT CLOSE ---
        primaryStage.setOnCloseRequest(e -> {
            controller.simpanTugasKeFile(); // Panggil method simpan
            controller.stopTimeline();      // Hentikan timeline
        });

        primaryStage.show();
    }
}