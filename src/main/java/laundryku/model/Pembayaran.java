package laundryku.model;

import java.time.LocalDate;

public class Pembayaran {
    private int idTransaksi;
    private int idUser;
    private LocalDate tglBayar;
    private String metode;
    private int jumlahBayar;

    public Pembayaran(int idTransaksi, int idUser, String metode, int jumlahBayar) {
        this.idTransaksi = idTransaksi;
        this.idUser = idUser;
        this.tglBayar = LocalDate.now();
        this.metode = metode;
        this.jumlahBayar = jumlahBayar;
    }

    public int getIdTransaksi() { return idTransaksi; }
    public int getIdUser() { return idUser; }
    public LocalDate getTglBayar() { return tglBayar; }
    public String getMetode() { return metode; }
    public int getJumlahBayar() { return jumlahBayar; }
}
