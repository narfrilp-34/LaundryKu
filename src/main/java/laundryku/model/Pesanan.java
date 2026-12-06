package laundryku.model;

import java.time.LocalDate;

public class Pesanan {
    private final int id;
    private final String kode;
    private final String namaPelanggan;
    private final LocalDate tglMasuk;
    private final int total;
    private final String status;
    private final int dibayar;

    public Pesanan(int id, String kode, String namaPelanggan, LocalDate tglMasuk,
                   int total, String status, int dibayar) {
        this.id = id;
        this.kode = kode;
        this.namaPelanggan = namaPelanggan;
        this.tglMasuk = tglMasuk;
        this.total = total;
        this.status = status;
        this.dibayar = dibayar;
    }

    public int getId() { return id; }
    public String getKode() { return kode; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public LocalDate getTglMasuk() { return tglMasuk; }
    public int getTotal() { return total; }
    public String getStatus() { return status; }
    public int getDibayar() { return dibayar; }
    public boolean isLunas() { return dibayar >= total; }
}
