package laundryku.model;

public abstract class Pelanggan {
    private int id;
    private String nama;
    private String noHp;
    private String alamat;

    public Pelanggan(int id, String nama, String noHp, String alamat) {
        this.id = id;
        setNama(nama);
        this.noHp = noHp;
        this.alamat = alamat;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getNoHp() { return noHp; }
    public String getAlamat() { return alamat; }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public abstract int hitungDiskon(int subtotal);
    public abstract String getJenis();
}