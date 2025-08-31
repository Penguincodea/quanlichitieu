package com.hynguyen.chitieucanhan.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.hynguyen.chitieucanhan.R;
import com.hynguyen.chitieucanhan.database.AppViewModel;
import com.hynguyen.chitieucanhan.database.ThucQuy;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.Locale;

import es.dmoral.toasty.Toasty;

public class ThucQuyActivity extends AppCompatActivity implements View.OnClickListener {

    private MaterialToolbar tbThucQuy;
    private TextView txtSoTienThucQuy;
    private Button btnNapTien, btnTruTien, btnKiemTra;
    private ImageView imgQRCode;
    private AppViewModel appViewModel;

    private long soTienThucQuy = 0;
    private String cassoApiKey = "AK_CS.740d47f085ce11f0822589def7417bea.lV2sT1ANh0QBhEidiTxSxG9wDYS5hm9VpJnx69Gp7LMOfS7TzlpPInsnfUFnv5lNUWwToytZ";
    private NumberFormat numberFormat;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_thuc_quy);

            initViews();
            setupToolbar();
            loadThucQuyData();
        } catch (Exception e) {
            e.printStackTrace();
            finish();
        }
    }

    private void initViews() {
        tbThucQuy = findViewById(R.id.tbThucQuy);
        txtSoTienThucQuy = findViewById(R.id.txtSoTienThucQuy);
        btnNapTien = findViewById(R.id.btnNapTien);
        btnTruTien = findViewById(R.id.btnTruTien);
        btnKiemTra = findViewById(R.id.btnKiemTra);
        imgQRCode = findViewById(R.id.imgQRCode);

        btnNapTien.setOnClickListener(this);
        btnTruTien.setOnClickListener(this);
        btnKiemTra.setOnClickListener(this);

        numberFormat = NumberFormat.getNumberInstance(Locale.getDefault());
        requestQueue = Volley.newRequestQueue(this);
        appViewModel = new ViewModelProvider(this).get(AppViewModel.class);
    }

    private void setupToolbar() {
        tbThucQuy.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void loadThucQuyData() {
        try {
            if (appViewModel != null) {
                appViewModel.getThucQuy().observe(this, new Observer<ThucQuy>() {
                    @Override
                    public void onChanged(ThucQuy thucQuy) {
                        if (thucQuy != null) {
                            NumberFormat numberFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
                            txtSoTienThucQuy.setText(numberFormat.format(thucQuy.getSoTien()) + " VND");
                        } else {
                            txtSoTienThucQuy.setText("0 VND");
                        }
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            txtSoTienThucQuy.setText("0 VND");
        }
    }

    private void saveSoTien() {
        getSharedPreferences("ThucQuy", MODE_PRIVATE)
                .edit()
                .putLong("soTien", soTienThucQuy)
                .apply();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btnNapTien:
                showNapTienDialog();
                break;
            case R.id.btnTruTien:
                showTruTienDialog();
                break;
            case R.id.btnKiemTra:
                kiemTraBienDongSoDu();
                break;
        }
    }

    private void showNapTienDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_nap_tien, null);

        EditText edtSoTien = view.findViewById(R.id.edtSoTienNap);
        Button btnXacNhan = view.findViewById(R.id.btnXacNhanNap);
        Button btnHuy = view.findViewById(R.id.btnHuyNap);
        ImageView imgQR = view.findViewById(R.id.imgQRNap);

        AlertDialog dialog = builder.setView(view).create();

        btnXacNhan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String soTienStr = edtSoTien.getText().toString().trim();
                if (!soTienStr.isEmpty()) {
                    try {
                        long soTien = Long.parseLong(soTienStr);
                        if (soTien > 0) {
                            // Tạo mã QR VietQR
                            String qrUrl = generateVietQRUrl(soTien);
                            Glide.with(ThucQuyActivity.this)
                                    .load(qrUrl)
                                    .into(imgQR);
                            imgQR.setVisibility(View.VISIBLE);
                            Toasty.success(ThucQuyActivity.this, "Mã QR đã được tạo. Vui lòng quét để thanh toán.", Toasty.LENGTH_LONG, true).show();
                        } else {
                            Toasty.error(ThucQuyActivity.this, "Số tiền phải lớn hơn 0", Toasty.LENGTH_SHORT, true).show();
                        }
                    } catch (NumberFormatException e) {
                        Toasty.error(ThucQuyActivity.this, "Số tiền không hợp lệ", Toasty.LENGTH_SHORT, true).show();
                    }
                } else {
                    Toasty.error(ThucQuyActivity.this, "Vui lòng nhập số tiền", Toasty.LENGTH_SHORT, true).show();
                }
            }
        });

        btnHuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private void showTruTienDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_tru_tien, null);

        EditText edtSoTien = view.findViewById(R.id.edtSoTienTru);
        Button btnXacNhan = view.findViewById(R.id.btnXacNhanTru);
        Button btnHuy = view.findViewById(R.id.btnHuyTru);

        AlertDialog dialog = builder.setView(view).create();

        btnXacNhan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String soTienStr = edtSoTien.getText().toString().trim();
                if (!soTienStr.isEmpty()) {
                    try {
                        long soTien = Long.parseLong(soTienStr);
                        if (soTien > 0) {
                            if (soTien <= soTienThucQuy) {
                                soTienThucQuy -= soTien;
                                updateSoTienDisplay();
                                saveSoTien();
                                dialog.dismiss();
                                Toasty.success(ThucQuyActivity.this, "Đã trừ " + numberFormat.format(soTien) + " VNĐ", Toasty.LENGTH_SHORT, true).show();
                            } else {
                                Toasty.error(ThucQuyActivity.this, "Số dư không đủ", Toasty.LENGTH_SHORT, true).show();
                            }
                        } else {
                            Toasty.error(ThucQuyActivity.this, "Số tiền phải lớn hơn 0", Toasty.LENGTH_SHORT, true).show();
                        }
                    } catch (NumberFormatException e) {
                        Toasty.error(ThucQuyActivity.this, "Số tiền không hợp lệ", Toasty.LENGTH_SHORT, true).show();
                    }
                } else {
                    Toasty.error(ThucQuyActivity.this, "Vui lòng nhập số tiền", Toasty.LENGTH_SHORT, true).show();
                }
            }
        });

        btnHuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private String generateVietQRUrl(long amount) {
        return "https://api.vietqr.io/image/970448-0816122932-Of482RL.jpg?accountName=VI%20TRUNG%20VIET&amount=" + amount + "&addInfo=ThucQuy";
    }

    private void kiemTraBienDongSoDu() {
        String url = "https://oauth.casso.vn/v2/transactions";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            JSONArray transactions = response.getJSONArray("data");
                            // Kiểm tra giao dịch mới nhất
                            if (transactions.length() > 0) {
                                JSONObject latestTransaction = transactions.getJSONObject(0);
                                long amount = latestTransaction.getLong("amount");
                                String description = latestTransaction.getString("description");

                                // Kiểm tra nếu giao dịch có chứa "ThucQuy"
                                if (description.contains("ThucQuy")) {
                                    soTienThucQuy += amount;
                                    updateSoTienDisplay();
                                    saveSoTien();
                                    Toasty.success(ThucQuyActivity.this, "Đã nhận " + numberFormat.format(amount) + " VNĐ", Toasty.LENGTH_LONG, true).show();
                                } else {
                                    Toasty.info(ThucQuyActivity.this, "Không có giao dịch mới cho Thực quỹ", Toasty.LENGTH_SHORT, true).show();
                                }
                            } else {
                                Toasty.info(ThucQuyActivity.this, "Không có giao dịch nào", Toasty.LENGTH_SHORT, true).show();
                            }
                        } catch (JSONException e) {
                            Toasty.error(ThucQuyActivity.this, "Lỗi xử lý dữ liệu", Toasty.LENGTH_SHORT, true).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toasty.error(ThucQuyActivity.this, "Lỗi kết nối API Casso", Toasty.LENGTH_SHORT, true).show();
                    }
                }) {
            @Override
            public java.util.Map<String, String> getHeaders() {
                java.util.Map<String, String> headers = new java.util.HashMap<>();
                headers.put("Authorization", "Apikey " + cassoApiKey);
                return headers;
            }
        };

        requestQueue.add(request);
    }

    private String formatMoney(long money) {
        return String.format("%,d", money).replace(',', '.');
    }
}