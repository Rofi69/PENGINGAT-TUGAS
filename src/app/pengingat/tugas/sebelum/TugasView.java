package app.pengingat.tugas.sebelum;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Kelas View (View) yang bertanggung jawab untuk membuat dan menata semua
 * komponen UI. Kelas ini "bodoh" dan tidak berisi logika aplikasi.
 */
public class TugasView {

    private VBox rootLayout;
    private TableView<Tugas> tabelTugas;
    private TextField inputMatkul;
    private TextField inputDeskripsi;
    private DatePicker inputTanggal;
    private ComboBox<String> inputJam;
    private ComboBox<String> inputMenit;
    private Button tombolTambah;

    /**
     * Konstruktor untuk TugasView.
     * Membangun seluruh hierarki node UI.
     */
    public TugasView() {
        tabelTugas = createTabelTugas();
        GridPane formInput = createInputForm();

        rootLayout = new VBox(AppConfig.SPACING,
                new Label("Daftar Tugas Anda:"),
                tabelTugas,
                new Separator(),
                new Label("Tambah Tugas Baru:"),
                formInput);
        rootLayout.setPadding(new Insets(AppConfig.PADDING));
    }

    /**
     * Method helper privat untuk membuat dan mengonfigurasi TableView.
     * @return TableView yang sudah dikonfigurasi penuh.
     */
    private TableView<Tugas> createTabelTugas() {
        TableView<Tugas> tabel = new TableView<>();
        tabel.setEditable(true);

        // --- Konfigurasi Kolom ---
        TableColumn<Tugas, Boolean> kolomSelesai = new TableColumn<>("Selesai");
        kolomSelesai.setPrefWidth(AppConfig.KOLOM_SELESAI_WIDTH);
        kolomSelesai.setCellValueFactory(cellData -> cellData.getValue().selesaiProperty());
        kolomSelesai.setCellFactory(CheckBoxTableCell.forTableColumn(kolomSelesai));

        TableColumn<Tugas, String> kolomMatkul = new TableColumn<>("Mata Kuliah");
        kolomMatkul.setCellValueFactory(cellData -> cellData.getValue().mataKuliahProperty());

        TableColumn<Tugas, String> kolomDeskripsi = new TableColumn<>("Deskripsi Tugas");
        kolomDeskripsi.setCellValueFactory(cellData -> cellData.getValue().deskripsiTugasProperty());

        TableColumn<Tugas, String> kolomTanggal = new TableColumn<>("Tanggal Deadline");
        kolomTanggal.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTanggalDeadlineFormatted()));

        TableColumn<Tugas, String> kolomWaktu = new TableColumn<>("Waktu Deadline");
        kolomWaktu.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getWaktuDeadlineFormatted()));

        TableColumn<Tugas, String> kolomSisaWaktu = new TableColumn<>("Sisa Waktu");
        kolomSisaWaktu.setPrefWidth(AppConfig.KOLOM_SISA_WAKTU_WIDTH);
        kolomSisaWaktu.setCellValueFactory(cellData -> cellData.getValue().sisaWaktuProperty());

        tabel.getColumns().addAll(kolomSelesai, kolomMatkul, kolomDeskripsi, kolomTanggal, kolomWaktu, kolomSisaWaktu);

        // Logika pewarnaan baris (RowFactory) ada di View karena ini murni presentasi visual.
        tabel.setRowFactory(tv -> new TableRow<Tugas>() {
            private final ChangeListener<Boolean> selesaiListener = (obs, wasSelesai, isSelesai) -> updateRowStyle(isSelesai);

            @Override
            protected void updateItem(Tugas item, boolean empty) {
                if (getItem() != null) getItem().selesaiProperty().removeListener(selesaiListener);
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else {
                    item.selesaiProperty().addListener(selesaiListener);
                    updateRowStyle(item.isSelesai());
                }
            }

            private void updateRowStyle(boolean isSelesai) {
                if (isSelesai) setStyle("-fx-background-color: #D4EDDA; -fx-strikethrough: true;");
                else setStyle("-fx-background-color: #F8D7DA; -fx-strikethrough: false;");
            }
        });

        return tabel;
    }

    /**
     * Method helper privat untuk membuat form input tugas baru.
     * @return GridPane yang berisi form.
     */
    private GridPane createInputForm() {
        GridPane form = new GridPane();
        form.setPadding(new Insets(AppConfig.PADDING));
        form.setVgap(AppConfig.FORM_VGAP);
        form.setHgap(AppConfig.FORM_HGAP);

        inputMatkul = new TextField();
        inputMatkul.setPromptText("Contoh: Pemrograman Lanjut");
        inputDeskripsi = new TextField();
        inputDeskripsi.setPromptText("Contoh: Mengerjakan Modul 2");
        inputTanggal = new DatePicker();
        inputTanggal.setPromptText("Pilih tanggal");
        inputJam = new ComboBox<>();
        for (int i = 0; i < 24; i++) inputJam.getItems().add(String.format("%02d", i));
        inputJam.setPromptText("Jam");
        inputMenit = new ComboBox<>();
        for (int i = 0; i < 60; i++) inputMenit.getItems().add(String.format("%02d", i));
        inputMenit.setPromptText("Menit");
        tombolTambah = new Button("Tambah Tugas");

        form.add(new Label("Mata Kuliah:"), 0, 0); form.add(inputMatkul, 1, 0);
        form.add(new Label("Deskripsi:"), 0, 1); form.add(inputDeskripsi, 1, 1);
        form.add(new Label("Tanggal:"), 0, 2); form.add(inputTanggal, 1, 2);
        form.add(new Label("Waktu:"), 0, 3);
        form.add(new HBox(5, inputJam, new Label(":"), inputMenit), 1, 3);
        form.add(tombolTambah, 1, 4);

        return form;
    }

    // --- Kumpulan Getter untuk Komponen UI ---
    // Diperlukan agar Controller dapat mengakses dan memasang event handler.

    public VBox getRootLayout() { return rootLayout; }
    public TableView<Tugas> getTabelTugas() { return tabelTugas; }
    public TextField getInputMatkul() { return inputMatkul; }
    public TextField getInputDeskripsi() { return inputDeskripsi; }
    public DatePicker getInputTanggal() { return inputTanggal; }
    public ComboBox<String> getInputJam() { return inputJam; }
    public ComboBox<String> getInputMenit() { return inputMenit; }
    public Button getTombolTambah() { return tombolTambah; }
}