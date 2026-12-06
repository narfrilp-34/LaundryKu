package laundryku.model;

public class PelangganVip extends Pelanggan {
    public PelangganVip(int id, String nama, String noHp, String alamat) {
        super(id, nama, noHp, alamat);
    }

    @Override
    public int hitungDiskon(int subtotal) { return subtotal * 10 / 100; }
         
    @Override
    public String getJenis() { return "vip"; }
}
