package id.ac.gunadarma.nicky.inventaris.ui;

import id.ac.gunadarma.nicky.inventaris.model.Barang;

import javax.swing.table.AbstractTableModel;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BarangTableModel extends AbstractTableModel {

    private static final String[] KOLOM = {"Kode", "Nama", "Kategori", "Stok", "Kondisi", "Lokasi", "Masuk"};
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private List<Barang> data = new ArrayList<>();

    public void setData(List<Barang> data) {
        this.data = data;
        fireTableDataChanged();
    }

    public Barang baris(int index) {
        return data.get(index);
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return KOLOM.length;
    }

    @Override
    public String getColumnName(int kolom) {
        return KOLOM[kolom];
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Barang barang = data.get(baris);
        return switch (kolom) {
            case 0 -> barang.getKode();
            case 1 -> barang.getNama();
            case 2 -> barang.getKategori().getNama();
            case 3 -> barang.getStok() + " " + barang.getSatuan();
            case 4 -> barang.getKondisi();
            case 5 -> barang.getLokasi() == null || barang.getLokasi().isBlank() ? "-" : barang.getLokasi();
            case 6 -> format(barang.getTanggalMasuk());
            default -> "";
        };
    }

    private String format(LocalDate tanggal) {
        return tanggal == null ? "-" : TANGGAL.format(tanggal);
    }
}
