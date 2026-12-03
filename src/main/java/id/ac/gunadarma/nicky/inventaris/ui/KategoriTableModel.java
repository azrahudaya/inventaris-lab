package id.ac.gunadarma.nicky.inventaris.ui;

import id.ac.gunadarma.nicky.inventaris.dao.KategoriDao;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class KategoriTableModel extends AbstractTableModel {

    private static final String[] KOLOM = {"Kategori", "Keterangan", "Barang"};

    private List<KategoriDao.Baris> data = new ArrayList<>();

    public void setData(List<KategoriDao.Baris> data) {
        this.data = data;
        fireTableDataChanged();
    }

    public KategoriDao.Baris baris(int index) {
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
        KategoriDao.Baris isi = data.get(baris);
        return switch (kolom) {
            case 0 -> isi.kategori().getNama();
            case 1 -> isi.kategori().getKeterangan() == null || isi.kategori().getKeterangan().isBlank()
                    ? "-" : isi.kategori().getKeterangan();
            case 2 -> isi.jumlahBarang() + " item";
            default -> "";
        };
    }
}
