package perpustakaan.dao;

import java.util.List;

public interface BaseDAO<T, ID> {
    void tambah(T item);
    List<T> ambilSemua();
    T ambilBerdasarkanId(ID id);
    void ubah(T item);
    void hapus(ID id);
}