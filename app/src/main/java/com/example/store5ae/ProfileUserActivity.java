package com.example.store5ae;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import food.GioHangActivity;
import food.HomeFoodUserActivity;

public class ProfileUserActivity extends AppCompatActivity {
    TextView txtHomeProfile, txtMovieProfile,txtShoppingcart, txtHomeFood;
    Button btnLog;
    TextView  showemail;
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile_user);
        txtHomeProfile = findViewById(R.id.txtHomeProfile);
        txtMovieProfile = findViewById(R.id.txtHomeMovie);
        txtShoppingcart = findViewById(R.id.txtHomeShoppingCart);
        txtHomeFood = findViewById(R.id.txtHomeFood);
        btnLog = findViewById(R.id.btnlog);
        showemail =findViewById(R.id.showemail);



        //Xử lý nút chuyển sang trang danh mục đồ ăn
        txtHomeFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileUserActivity.this, HomeFoodUserActivity.class);
                startActivity(intent);
            }
        });
        //Xử lý nút chuyển từ trang cá nhân sang trang chủ
        txtHomeProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileUserActivity.this, Home.class);
                startActivity(intent);
            }
        });

        //Xử lý nút từ trang cá nhân user sang trang sản phẩm phim
        txtMovieProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileUserActivity.this,ProductActivity.class);
                startActivity(intent);
            }
        });

        //Xử lý nút đăng xuất
        btnLog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileUserActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });
        //Xử lý nút chuyển sang trang giỏ hàng
        txtShoppingcart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileUserActivity.this, GioHangActivity.class);
                startActivity(intent);
            }
        });
        //Xử lý hiển thị email
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if(user == null){
            //Nếu không có người dùng đăng nhập, thoát và không thực hiện thêm chức năng gì nữa
            return;
        }
        String email = user.getEmail();// Lấy email người dùng
        showemail.setText(email);//Gán email để hiển thị lên màn hình
    }
}
