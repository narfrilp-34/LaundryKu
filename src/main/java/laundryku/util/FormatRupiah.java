package laundryku.util;

public class FormatRupiah {
    public static String format(int angka) {
        return "Rp" + String.format("%,d", angka).replace(',', '.');
    }
}