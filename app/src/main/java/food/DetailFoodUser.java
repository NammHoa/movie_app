package food;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.gif.GifOptions;
import com.example.store5ae.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class DetailFoodUser extends AppCompatActivity {
    private static final String TAG = "DetailFoodUser";
    private ArrayList<GioHang> arr_giohang;
    Button btnthemgiohang;
    TextView detailFoodTitle, detailFoodPrice;
    ImageView detailFoodImage, backDetailFoodUser;
    DataFoodClass sp;
    String key = "";
    String imageUrl = "";
    Intent intent = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_food_user);

        detailFoodImage = findViewById(R.id.detailFoodImage);
        detailFoodTitle = findViewById(R.id.detailFoodTitle);
        detailFoodPrice = findViewById(R.id.detailFoodPrice);
        btnthemgiohang = findViewById(R.id.btnthemvaogiohang);
        backDetailFoodUser = findViewById(R.id.backDetailFoodUser);


        sp = (DataFoodClass) getIntent().getSerializableExtra("Đồ ăn thức uống");//

        if (sp != null) {
            //Check nếu không có sản phẩm
            detailFoodTitle.setText(sp.getDataFoodTitle());
            detailFoodPrice.setText(sp.getGetDataFoodPrice());

            Glide.with(this).load(sp.getDataFoodImage()).into(detailFoodImage);//Xử lý glide
        } else {
            Toast.makeText(DetailFoodUser.this, "Hây thêm vào giỏ hàng khi bạn muốn thanh toán ", Toast.LENGTH_SHORT).show();
        }
        //Xử lý nút quay về từ trang chi tiwwts sản phẩm user sang trang trang chủ đò ăn thức uống user
        backDetailFoodUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DetailFoodUser.this, HomeFoodUserActivity.class);
                startActivity(intent);
            }
        });
        //Xử lý bundle
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            detailFoodTitle.setText(bundle.getString("Title", "N/A"));
            detailFoodPrice.setText(bundle.getString("Price", "N/A"));
            key = bundle.getString("Key", "");
            imageUrl = bundle.getString("Image", "");
            if (imageUrl != null && !imageUrl.isEmpty()) {
                //Xử lý nếu bỏ trống ảnh
                Glide.with(this).load(imageUrl).into(detailFoodImage);
            } else {
                Toast.makeText(this, "Hình ảnh bị thiếu", Toast.LENGTH_SHORT).show();
            }
        } else {
            Log.e(TAG, "Bundle is null");
        }
        //Xử lý nút thêm giỏ hàng
        btnthemgiohang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                themvaogiohang();
            }
        });
    }
    //Xử lý thêm vào giỏ hàng
    private void themvaogiohang() {
        String name = detailFoodTitle.getText().toString();
        String gia = detailFoodPrice.getText().toString();
        int sl = 1;
        String hinh = imageUrl;
        GioHang gioHang = new GioHang(name, gia, hinh, sl);
        DatabaseReference gioHangRef = FirebaseDatabase.getInstance().getReference("GioHang");//Lưu sản phẩm vào GioHang trong realtime database
        gioHangRef.push().setValue(gioHang).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                Toast.makeText(DetailFoodUser.this, "Thêm vào giỏ hàng thành công", Toast.LENGTH_SHORT).show();
                //Check nếu thêm sản phẩm thì hiển thị giỏ hàng thành  công
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                //Check nếu lỗi thì xuất hiện lỗi
                Toast.makeText(DetailFoodUser.this, "Lỗi khi thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
            }
        });

        GioHangActivity.arr_giohang.add(gioHang);

    }
}

