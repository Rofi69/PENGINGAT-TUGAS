package app.pengingat.tugas.sebelum;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Adapter kustom untuk Gson.
 * Mengajari Gson cara mengubah objek Tugas menjadi JSON dan sebaliknya.
 * Ini diperlukan karena Gson tidak tahu cara menangani JavaFX Properties
 * dan LocalDateTime secara default.
 */
public class TugasAdapter extends TypeAdapter<Tugas> {

    /**
     * Logika untuk MENULIS objek Tugas ke file JSON.
     */
    @Override
    public void write(JsonWriter out, Tugas tugas) throws IOException {
        out.beginObject();
        out.name("mataKuliah").value(tugas.getMataKuliah());
        out.name("deskripsiTugas").value(tugas.getDeskripsiTugas());
        out.name("deadline").value(tugas.deadline.toString()); // Simpan sebagai String ISO
        out.name("selesai").value(tugas.isSelesai());
        out.endObject();
    }

    /**
     * Logika untuk MEMBACA file JSON dan mengubahnya kembali menjadi objek Tugas.
     */
    @Override
    public Tugas read(JsonReader in) throws IOException {
        in.beginObject();
        String mataKuliah = null;
        String deskripsiTugas = null;
        LocalDateTime deadline = null;
        boolean selesai = false;

        while (in.hasNext()) {
            String name = in.nextName();
            switch (name) {
                case "mataKuliah":
                    mataKuliah = in.nextString();
                    break;
                case "deskripsiTugas":
                    deskripsiTugas = in.nextString();
                    break;
                case "deadline":
                    deadline = LocalDateTime.parse(in.nextString()); // Ubah String ISO kembali ke LocalDateTime
                    break;
                case "selesai":
                    selesai = in.nextBoolean();
                    break;
                default:
                    in.skipValue();
                    break;
            }
        }
        in.endObject();

        if (mataKuliah == null || deskripsiTugas == null || deadline == null) {
            throw new IOException("File JSON korup, field penting tidak ditemukan.");
        }

        Tugas tugas = new Tugas(mataKuliah, deskripsiTugas, deadline.toLocalDate(), deadline.toLocalTime());
        tugas.setSelesai(selesai);
        return tugas;
    }
}