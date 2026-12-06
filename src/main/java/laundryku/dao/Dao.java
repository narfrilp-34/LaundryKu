package laundryku.dao;

import java.sql.SQLException;
import java.util.List;

public interface Dao<T, ID> {
    void simpan(T t) throws SQLException;
    void ubah(T t) throws SQLException;
    void hapus(ID id) throws SQLException;
    List<T> cariSemua() throws SQLException;
    T cariById(ID id) throws SQLException;
}
