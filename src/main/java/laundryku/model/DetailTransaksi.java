package laundryku.model;

import laundryku.exception.BeratTidakValidException;

public class DetailTransaksi {
    private Layanan layanan;
    private double berat;

    public DetailTransaksi(Layanan layanan, double berat)
            throws BeratTidakValidException {
        if (berat <= 0 || berat > 20) {
            throw new BeratTidakValidException("Berat harus lebih dari 0 dan paling banyak 20 kg");
        }
        this.layanan = layanan;
        this.berat = berat;
    }

    public Layanan getLayanan() { return layanan; }
    public double getBerat() { return berat; }
    public int getHargaSatuan() { return layanan.getHargaPerKg(); }

    public int getSubtotal() {
        return (int) Math.round(berat * layanan.getHargaPerKg());
    }
}
