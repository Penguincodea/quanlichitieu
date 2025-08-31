
package com.hynguyen.chitieucanhan.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.hynguyen.chitieucanhan.mdel.ThucQuy;

@Dao
public interface ThucQuyDao {
    @Insert
    void themThucQuy(ThucQuy thucQuy);

    @Update
    void capNhatThucQuy(ThucQuy thucQuy);

    @Query("SELECT * FROM tb_thuc_quy ORDER BY thuc_quy_id DESC LIMIT 1")
    LiveData<ThucQuy> xuatThucQuyHienTai();

    @Query("SELECT * FROM tb_thuc_quy ORDER BY thuc_quy_id DESC LIMIT 1")
    ThucQuy layThucQuyHienTai();

    @Query("UPDATE tb_thuc_quy SET so_tien = so_tien + :soTien, ngay_cap_nhat = :ngayCapNhat WHERE thuc_quy_id = (SELECT MAX(thuc_quy_id) FROM tb_thuc_quy)")
    void napTien(double soTien, String ngayCapNhat);

    @Query("UPDATE tb_thuc_quy SET so_tien = so_tien - :soTien, ngay_cap_nhat = :ngayCapNhat WHERE thuc_quy_id = (SELECT MAX(thuc_quy_id) FROM tb_thuc_quy)")
    void truTien(double soTien, String ngayCapNhat);
}
