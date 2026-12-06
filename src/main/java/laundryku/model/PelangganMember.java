package laundryku.model;

public class PelangganMember extends Pelanggan {
    public PelangganMember(int id, String nama, String noHp, String alamat) {
        super(id, nama, noHp, alamat);
    }

    @Override
    public int hitungDiskon(int subtotal) { return subtotal * 5 / 100; }
         
    @Override
    public String getJenis() { return "member"; }
}