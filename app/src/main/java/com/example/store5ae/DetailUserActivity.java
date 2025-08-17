package com.example.store5ae;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.github.clans.fab.FloatingActionButton;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import food.DataFoodClass;
import food.DetailFoodUser;
import food.GioHang;
import food.GioHangActivity;
import food.GioHangAdapter;

public class DetailUserActivity extends AppCompatActivity {
    TextView detailDesc, detailTitle, detailLang, detailCate, detailPrice;
    ImageView detailImage, backDetailUser;
    private static final String TAG = "DetailUserActivity";
    Button btnthemgiohang;
    DataClass sp;
    String key = "";
    String imageUrl = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_user);

        detailDesc = findViewById(R.id.detailDesc);
        detailImage = findViewById(R.id.detailImage);
        detailTitle = findViewById(R.id.detailTitle);

        detailLang = findViewById(R.id.detailLang);
        detailCate = findViewById(R.id.detailCate);
        backDetailUser = findViewById(R.id.backDetailUser);
        detailPrice = findViewById(R.id.detailPrice);
        btnthemgiohang = findViewById(R.id.btnthemvaogiohang);

        sp = (DataClass) getIntent().getSerializableExtra("Rap phim");

        if (sp != null) {
            detailTitle.setText(sp.getDataTitle());
            detailPrice.setText(sp.getDataPrice());

            Glide.with(this).load(sp.getDataImage()).into(detailImage);
        }
        else{
            Toast.makeText(DetailUserActivity.this, "Hây thêm vào giỏ hàng khi bạn muốn thanh toán", Toast.LENGTH_SHORT).show();
        }
        backDetailUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
              Intent intent = new Intent(DetailUserActivity.this, ProductActivity.class);
              startActivity(intent);

            }
        });
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            detailDesc.setText(bundle.getString("Description"));
            detailTitle.setText(bundle.getString("Title"));
            detailLang.setText(bundle.getString("Language"));
            detailCate.setText(bundle.getString("Category"));
            detailPrice.setText(bundle.getString("Price")); //
            key = bundle.getString("Key");
            imageUrl = bundle.getString("Image");

            if (imageUrl != null && !imageUrl.isEmpty()) {
                Glide.with(this).load(imageUrl).into(detailImage);
            } else {
                Toast.makeText(this, "Hình ảnh bị thiếu", Toast.LENGTH_SHORT).show();
            }
        }

        btnthemgiohang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                themvaogiohang();
            }
        });
    }

    private void themvaogiohang() {
        String name = detailTitle.getText().toString();
        String gia = detailPrice.getText().toString();
        int sl = 1;
        String hinh = imageUrl;

        GioHang gioHang = new GioHang(name, gia, hinh, sl);

        // Thêm vào danh sách giỏ hàng
        GioHangActivity.arr_giohang.add(gioHang);
        // Cập nhật Firebase
        DatabaseReference gioHangRef = FirebaseDatabase.getInstance().getReference("GioHang");
        gioHangRef.push().setValue(gioHang).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                // Hiển thị thông báo thành công
                Toast.makeText(DetailUserActivity.this, "Thêm vào giỏ hàng thành công", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                // Hiển thị thông báo lỗi
                Toast.makeText(DetailUserActivity.this, "Lỗi khi thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
            }
        });

        // Nếu cần, có thể cập nhật danh sách giỏ hàng cục bộ
        GioHangActivity.arr_giohang.add(gioHang);

    }

    }
