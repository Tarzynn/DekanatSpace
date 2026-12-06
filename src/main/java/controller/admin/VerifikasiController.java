package controller.admin;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import app.App;
import exception.AplikasiException;
import exception.DatabaseException;
import exception.FileSuratException;
import exception.PengajuanSudahDiputuskanException;
import exception.ValidasiException;
import model.DetailPeminjaman;
import model.Peminjaman;
import service.PengajuanService;

public class VerifikasiController {
    @FXML private Button btnFilterMenunggu;
    @FXML private Button btnFilterDisetujui;
    @FXML private Button btnFilterDitolak;
    @FXML private Button btnFilterSemua;
    @FXML private VBox listPengajuanContainer;

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.of("id", "ID"));

    private final PengajuanService pengajuanService = new PengajuanService();
    private static final String SEMUA = "SEMUA";
    private String filterAktif = "MENUNGGU";

    @FXML
    public void initialize() {
        btnFilterMenunggu.setOnAction(e -> pilihFilter("MENUNGGU", btnFilterMenunggu));
        btnFilterDisetujui.setOnAction(e -> pilihFilter("DISETUJUI", btnFilterDisetujui));
        btnFilterDitolak.setOnAction(e -> pilihFilter("DITOLAK", btnFilterDitolak));
        btnFilterSemua.setOnAction(e -> pilihFilter(SEMUA, btnFilterSemua));

        renderKartu();
    }

    public void tampilkanSemua() {
        pilihFilter(SEMUA, btnFilterSemua);
    }

    private void pilihFilter(String status, Button tombol) {
        filterAktif = status;
        for (Button b : List.of(btnFilterMenunggu, btnFilterDisetujui, btnFilterDitolak, btnFilterSemua)) {
            b.getStyleClass().remove("Btn_filter_aktif");
        }
        tombol.getStyleClass().add("Btn_filter_aktif");
        renderKartu();
    }

    private void renderKartu() {
        listPengajuanContainer.getChildren().clear();

        List<Peminjaman> hasil;
        try {
            hasil = filterAktif.equals(SEMUA)
                    ? pengajuanService.aktivitasTerbaru(0)
                    : pengajuanService.pengajuanByStatus(filterAktif);
        } catch (DatabaseException e) {
            e.printStackTrace();
            tampilkanTeks(e.getMessage());
            return;
        }

        if (hasil.isEmpty()) {
            tampilkanTeks(filterAktif.equals(SEMUA)
                    ? "Belum ada pengajuan."
                    : "Tidak ada pengajuan dengan status \"" + filterAktif.toLowerCase() + "\".");
            return;
        }
        for (Peminjaman p : hasil) {
            listPengajuanContainer.getChildren().add(buatKartuPengajuan(p));
        }
    }

    private void tampilkanTeks(String isi) {
        Label teks = new Label(isi);
        teks.getStyleClass().add("Teks_kosong");
        listPengajuanContainer.getChildren().setAll(teks);
    }

    private VBox buatKartuPengajuan(Peminjaman item) {
        VBox card = new VBox();
        card.getStyleClass().add("Kotak_peminjamanterbaru");

        VBox header = new VBox(4);
        header.getStyleClass().add("Kotak_judulbagian");

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label lblKode = new Label(item.getIdPeminjaman());
        lblKode.getStyleClass().add("Judul_bagian");
        Label lblKategori = new Label(item.getJenisKebutuhan());
        lblKategori.getStyleClass().add("Tag_putih");
        Region spasiHeader = new Region();
        HBox.setHgrow(spasiHeader, Priority.ALWAYS);
        Label lblStatus = new Label(item.getLabelStatus());
        lblStatus.getStyleClass().addAll("Badge", "Badge_" + item.getStatus().toLowerCase());
        topRow.getChildren().addAll(lblKode, lblKategori, spasiHeader, lblStatus);

        String tglAjuan = item.getDiajukanPada() == null ? "-" : item.getDiajukanPada().format(FORMAT_TANGGAL);
        Label lblMeta = new Label(item.getNamaPeminjam() + " · " + item.getLabelPeran() + " · diajukan " + tglAjuan);
        lblMeta.getStyleClass().add("Meta_putih");
        header.getChildren().addAll(topRow, lblMeta);

        VBox body = new VBox(18);
        body.getStyleClass().add("Isi_kartu");

        Label lblKegiatan = new Label("Kegiatan: " + item.getNamaKegiatan());
        lblKegiatan.getStyleClass().add("Kartu_judul");
        body.getChildren().addAll(lblKegiatan, buatTabelJadwal(item));

        if (item.adaSurat()) {
            body.getChildren().add(buatKotakSurat(item));
        }

        if (item.getStatus().equals("MENUNGGU")) {
            body.getChildren().addAll(buatAksi(item));
        } else if (item.getCatatanAdmin() != null && !item.getCatatanAdmin().isBlank()) {
            Label lblCatatan = new Label("Catatan admin: " + item.getCatatanAdmin());
            lblCatatan.getStyleClass().add("Label_form");
            lblCatatan.setWrapText(true);
            body.getChildren().add(lblCatatan);
        }

        card.getChildren().addAll(header, body);
        return card;
    }

    private GridPane buatTabelJadwal(Peminjaman item) {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(10);
        for (double w : new double[]{24, 20, 22, 17, 17}) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(w);
            grid.getColumnConstraints().add(col);
        }

        String[] judul = {"Ruangan", "Tanggal", "Jam", "Durasi", "Peserta"};
        for (int c = 0; c < judul.length; c++) {
            Label h = new Label(judul[c]);
            h.getStyleClass().add("Header_tabel");
            grid.add(h, c, 0);
        }
        grid.add(new Separator(), 0, 1, 5, 1);

        int baris = 2;
        for (DetailPeminjaman d : item.getDetailList()) {
            String[] isi = {
                d.getNamaRuangan(),
                d.getTanggal().format(FORMAT_TANGGAL),
                d.getJamFormatted(),
                d.getDurasiSks() + " SKS",
                String.valueOf(d.getJumlahPeserta())
            };
            for (int c = 0; c < isi.length; c++) {
                Label cell = new Label(isi[c]);
                cell.getStyleClass().add("Sel_tabel");
                grid.add(cell, c, baris);
            }
            baris++;
            grid.add(new Separator(), 0, baris, 5, 1);
            baris++;
        }
        return grid;
    }

    private HBox buatKotakSurat(Peminjaman item) {
        HBox pdfBox = new HBox(12);
        pdfBox.setAlignment(Pos.CENTER_LEFT);
        pdfBox.getStyleClass().add("Kotak_surat");

        Label lblFile = new Label(item.getFileSurat());
        lblFile.getStyleClass().add("Kartu_judul");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnLihatSurat = new Button("Lihat surat");
        btnLihatSurat.getStyleClass().add("Btn_utama");
        btnLihatSurat.setOnAction(e -> {
            try {
                App.bukaFile(pengajuanService.lokasiSurat(item));
            } catch (FileSuratException ex) {
                Popup.peringatan(ex.getMessage());
            }
        });

        pdfBox.getChildren().addAll(lblFile, spacer, btnLihatSurat);
        return pdfBox;
    }

    private List<javafx.scene.Node> buatAksi(Peminjaman item) {
        VBox catatanBox = new VBox(6);
        Label lblCatatan = new Label("Catatan untuk peminjam (wajib jika menolak)");
        lblCatatan.getStyleClass().add("Label_form");
        TextField txtCatatan = new TextField();
        txtCatatan.setPromptText("Contoh: surat belum ada stempel");
        txtCatatan.getStyleClass().add("Isian_form");
        catatanBox.getChildren().addAll(lblCatatan, txtCatatan);

        HBox actionRow = new HBox(12);
        actionRow.setAlignment(Pos.CENTER_RIGHT);

        Button btnTolak = new Button("Tolak");
        btnTolak.getStyleClass().addAll("Btn_merah", "Btn_keputusan");
        btnTolak.setOnAction(e -> putuskan(item, false, txtCatatan.getText()));

        Button btnSetujui = new Button("Setujui");
        btnSetujui.getStyleClass().addAll("Btn_hijau", "Btn_keputusan");
        btnSetujui.setOnAction(e -> putuskan(item, true, txtCatatan.getText()));

        actionRow.getChildren().addAll(btnTolak, btnSetujui);
        return List.of(catatanBox, actionRow);
    }

    private void putuskan(Peminjaman item, boolean setujui, String catatan) {
        try {
            if (setujui) {
                pengajuanService.setujui(item, catatan);
            } else {
                pengajuanService.tolak(item, catatan);
            }
            Popup.info("Pengajuan " + item.getIdPeminjaman() + (setujui ? " disetujui." : " ditolak."));
            renderKartu();
        } catch (PengajuanSudahDiputuskanException e) {
            Popup.peringatan(e.getMessage());
            renderKartu();
        } catch (ValidasiException e) {
            Popup.peringatan(e.getMessage());
        } catch (AplikasiException e) {
            e.printStackTrace();
            Popup.error(e.getMessage());
        }
    }
}
