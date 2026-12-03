package id.ac.gunadarma.nicky.inventaris.model;

/**
 * Kondisi fisik barang. Disimpan sebagai string di kolom kondisi agar isi
 * database tetap terbaca tanpa membuka kode.
 */
public enum Kondisi {

    BAIK("Baik"),
    RUSAK_RINGAN("Rusak ringan"),
    RUSAK_BERAT("Rusak berat");

    private final String label;

    Kondisi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
