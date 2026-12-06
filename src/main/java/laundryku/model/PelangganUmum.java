package laundryku.model;

public class PelangganUmum extends Pelanggan {
    public PelangganUmum(int id, String nama, String noHp, String alamat) {
        super(id, nama, noHp, alamat);
    }

    @Override
    public int hitungDiskon(int subtotal) { return 0; }

    @Override
    public String getJenis() { return "umum"; }
}