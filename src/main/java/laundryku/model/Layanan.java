package laundryku.model;

public class Layanan {
    private int id;
    private String nama;
    private int hargaPerKg;

    public Layanan(int id, String nama, int hargaPerKg) {
        this.id = id;
        setNama(nama);
        setHargaPerKg(hargaPerKg);
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public int getHargaPerKg() { return hargaPerKg; }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama layanan tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public void setHargaPerKg(int hargaPerKg) {
        if (hargaPerKg <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0");
        }
        this.hargaPerKg = hargaPerKg;
    }
}
