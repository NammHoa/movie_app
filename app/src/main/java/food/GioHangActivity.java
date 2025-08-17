package food;

import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.store5ae.R;
import com.example.store5ae.ThanhToanThanhCong;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class GioHangActivity extends AppCompatActivity {
    private Toolbar toolbar;
    Button bntThanhToan, btnMuathem;
    ListView lvgiohang;
    static TextView txtthongbao, txttongtien;
    public static ArrayList<GioHang> arr_giohang = new ArrayList<>();// Khởi tạo danh sách giỏ hàng
    RadioButton payByCard, payByCash;
    DatabaseReference gioHangRef;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gio_hang);
        addControl();
        ActionToolBar();
        // Lấy dữ liệu từ Firebase
        getGioHangFromFirebase();
        addEvent();
    }
    @Override
    protected void onResume() {
        super.onResume();
        getGioHangFromFirebase();
        // Cập nhật lại dữ liệu giỏ hàng khi Activity được mở lại
        listView();
        TongTien();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Xóa dữ liệu giỏ hàng khi Activity bị hủy
        arr_giohang.clear();
        TongTien();
    }
    //Xử lý tổng tiền
    public static void TongTien() {
        long tongtien = 0;
        for (int i = 0; i < arr_giohang.size(); i++) {
            // Parse the price from string to long
            tongtien += Long.parseLong(arr_giohang.get(i).getGiaGH().replace(".", "")) * arr_giohang.get(i).getSlGH();
        }
        DecimalFormat decimalFormat = new DecimalFormat("###,###,###");
        txttongtien.setText(decimalFormat.format(tongtien) + " vnđ");
    }
    //Xử lý danh sách trong view
    private void listView() {
        if (!arr_giohang.isEmpty()) {
            txtthongbao.setText("");
            GioHangAdapter gioHangAdapter = new GioHangAdapter(GioHangActivity.this, arr_giohang);
            lvgiohang.setAdapter(gioHangAdapter);
            gioHangAdapter.notifyDataSetChanged();
        } else {
            txtthongbao.setText("Giỏ hàng trống");
        }
    }
    //Xử lý cái toolbar
    private void ActionToolBar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        Drawable drawable = toolbar.getNavigationIcon();
        if (drawable != null) {
            // Thay đổi màu của biểu tượng
            drawable.setColorFilter(getResources().getColor(R.color.white), PorterDuff.Mode.SRC_ATOP);
            // Đặt lại biểu tượng đã thay đổi vào nút back
            getSupportActionBar().setHomeAsUpIndicator(drawable);
        }
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    //Xử lý dữ liệu
    private void addEvent() {
        btnMuathem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(GioHangActivity.this, HomeFoodUserActivity.class);
                startActivity(intent);
            }
        });
        bntThanhToan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String payBy = "";
                if (payByCard.isChecked()) {
                    payBy = "Thanh toán bằng thẻ";
                } else if (payByCash.isChecked()) {
                    payBy = "Thanh toán bằng tiền mặt";
                } else {
                    Toast.makeText(GioHangActivity.this, "Chọn phương thức thanh toán", Toast.LENGTH_SHORT).show();
                    return;
                }
            Intent intent = new Intent(GioHangActivity.this, ThanhToanThanhCong.class);
                startActivity(intent);
                // Xóa giỏ hàng và kết thúc Activity
                arr_giohang.clear();
                TongTien(); // Cập nhật tổng tiền trước khi kết thúc
                finish();
            }
        });
    }
    private void addControl() {
        toolbar = findViewById(R.id.toolbarGioHang);
        lvgiohang = findViewById(R.id.lvGioHang);
        bntThanhToan = findViewById(R.id.btnThanhToan);
        txtthongbao = findViewById(R.id.txtthongbao);
        txttongtien = findViewById(R.id.txttongtien);
        payByCard = findViewById(R.id.payByCard);
        payByCash = findViewById(R.id.payByCash);
        btnMuathem = findViewById(R.id.btnMuathem);
    }
    //Xử lý giỏ hàng
    private void getGioHangFromFirebase() {
        // Khởi tạo reference đến nút dữ liệu trong Firebase
        gioHangRef = FirebaseDatabase.getInstance().getReference("GioHang");
        // Lắng nghe sự thay đổi dữ liệu
        gioHangRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                arr_giohang.clear(); // Xóa danh sách cũ trước khi thêm dữ liệu mới

                // Duyệt qua tất cả các mục trong snapshot
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    GioHang gioHang = snapshot.getValue(GioHang.class);
                    if (gioHang != null) {
                        arr_giohang.add(gioHang);
                    }
                }
                // Cập nhật ListView
                listView();
                TongTien(); // Cập nhật tổng tiền
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Xử lý lỗi khi lấy dữ liệu từ Firebase
                Log.e("GioHangActivity", "Failed to read value.", databaseError.toException());
            }
        });
    }
}
