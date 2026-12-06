package laundryku.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import laundryku.dao.TransaksiDao;
import laundryku.model.Pesanan;

public class LaporanService {

    public static class Ringkasan {
        public final int jumlah;
        public final int tagihan;
        public final int terbayar;
        public final Map<String, Long> perStatus;

        public Ringkasan(int jumlah, int tagihan, int terbayar, Map<String, Long> perStatus) {
            this.jumlah = jumlah;
            this.tagihan = tagihan;
            this.terbayar = terbayar;
            this.perStatus = perStatus;
        }

        public int getBelumBayar() { return tagihan - terbayar; }
    }

    private final TransaksiDao dao = new TransaksiDao();

    public List<Pesanan> ambil(LocalDate dari, LocalDate sampai) throws SQLException {
        return dao.cariPeriode(dari, sampai);
    }

    // pengolahan laporan dengan stream
    public Ringkasan hitung(List<Pesanan> data) {
        int tagihan = data.stream().mapToInt(Pesanan::getTotal).sum();
        int terbayar = data.stream()
                .filter(Pesanan::isLunas)
                .mapToInt(Pesanan::getTotal)
                .sum();
        Map<String, Long> perStatus = data.stream()
                .collect(Collectors.groupingBy(Pesanan::getStatus, Collectors.counting()));
        return new Ringkasan(data.size(), tagihan, terbayar, perStatus);
    }
}