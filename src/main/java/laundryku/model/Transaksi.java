package laundryku.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import laundryku.exception.PembayaranKurangException;
import laundryku.util.FormatRupiah;

public class Transaksi implements DapatDicetak {
    private int id;
    private String kode;
    private int idUser;
    private Pelanggan pelanggan;
    private LocalDate tglMasuk = LocalDate.now();
    private List<DetailTransaksi> detail = new ArrayList<>();

    public Transaksi(String kode, int idUser, Pelanggan pelanggan) {
        this.kode = kode;
        this.idUser = idUser;
        this.pelanggan = pelanggan;
    }

    public void tambahDetail(DetailTransaksi d) { detail.add(d); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getKode() { return kode; }
    public int getIdUser() { return idUser; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public LocalDate getTglMasuk() { return tglMasuk; }
    public List<DetailTransaksi> getDetail() { return detail; }

    public int getSubtotal() {
        return detail.stream().mapToInt(DetailTransaksi::getSubtotal).sum();
    }

    // AB-02: diskon ditentukan subclass Pelanggan (polimorfisme)
    public int getDiskon() { return pelanggan.hitungDiskon(getSubtotal()); }

    public int getTotal() { return getSubtotal() - getDiskon(); }

    // AB-03: pembayaran tidak boleh kurang dari total
    public void validasiPembayaran(int jumlahBayar)
            throws PembayaranKurangException {
        if (jumlahBayar < getTotal()) {
            throw new PembayaranKurangException("Pembayaran kurang "
                    + FormatRupiah.format(getTotal() - jumlahBayar));
        }
    }

    @Override
    public String cetakStruk() {
        StringBuilder sb = new StringBuilder();
        sb.append("LAUNDRYKU\n").append("Kode : ").append(kode).append("\n");
        sb.append("Pelanggan : ").append(pelanggan.getNama()).append("\n\n");
        for (DetailTransaksi d : detail) {
            sb.append(d.getLayanan().getNama()).append("  ")
              .append(d.getBerat()).append(" kg  ")
              .append(FormatRupiah.format(d.getSubtotal())).append("\n");
        }
        sb.append("\nSubtotal : ").append(FormatRupiah.format(getSubtotal()));
        sb.append("\nDiskon   : ").append(FormatRupiah.format(getDiskon()));
        sb.append("\nTotal    : ").append(FormatRupiah.format(getTotal()));
        return sb.toString();
    }
}