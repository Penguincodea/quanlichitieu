
package com.hynguyen.chitieucanhan.mdel;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tb_thuc_quy")
public class ThucQuy {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "thuc_quy_id")
    private int thucQuyId;

    @ColumnInfo(name = "so_tien")
    private double soTien;

    @ColumnInfo(name = "ngay_cap_nhat")
    private String ngayCapNhat;

    public ThucQuy() {
    }

    public ThucQuy(double soTien, String ngayCapNhat) {
        this.soTien = soTien;
        this.ngayCapNhat = ngayCapNhat;
    }

    public int getThucQuyId() {
        return thucQuyId;
    }

    public void setThucQuyId(int thucQuyId) {
        this.thucQuyId = thucQuyId;
    }

    public double getSoTien() {
        return soTien;
    }

    public void setSoTien(double soTien) {
        this.soTien = soTien;
    }

    public String getNgayCapNhat() {
        return ngayCapNhat;
    }

    public void setNgayCapNhat(String ngayCapNhat) {
        this.ngayCapNhat = ngayCapNhat;
    }
}
