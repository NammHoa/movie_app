package com.example.store5ae;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import food.HomeFoodActivity;

public class profileActivityAdmin extends AppCompatActivity {

    ImageView IVMovieProfile,IVFoodProflie;
    Button btnLogoutAdmin;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile_admin);
        IVMovieProfile = findViewById(R.id.IVMovieAdmin);
        IVFoodProflie = findViewById(R.id.IVFoodAdmin);
        btnLogoutAdmin = findViewById(R.id.btnLogoutAdmin);
        //Xử lý nút chuyên từ trang trang cá nhân admin chuyển sang trang danh quản lý phim của admin
        IVMovieProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(profileActivityAdmin.this,MainActivity.class);//chuyển trang
                startActivity(intent);
                AlertDialog.Builder builder = new AlertDialog.Builder(profileActivityAdmin.this);//Hiển thị bảng dialog để hiển thị load
                builder.setCancelable(false);
                builder.setView(R.layout.progress_layout);
                AlertDialog dialog = builder.create();
                dialog.show();//Mở dialog
                dialog.dismiss();//Kiểm tra lỗi và tắt dialog
            }
        });
        //Xử lý nút từ trang cá nhân admin sang trang quản lý đổ ăn thức uoong
        IVFoodProflie.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(profileActivityAdmin.this,HomeFoodActivity.class);
                startActivity(intent);
                AlertDialog.Builder builder = new AlertDialog.Builder(profileActivityAdmin.this);
                builder.setCancelable(false);
                builder.setView(R.layout.progress_layout);
                AlertDialog dialog = builder.create();
                dialog.show();
                dialog.dismiss();
            }
        });
        //Xử lý nút đăng xuất admin
        btnLogoutAdmin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               Intent intent = new Intent(profileActivityAdmin.this,LoginActivity.class);
               startActivity(intent);
            }
        });
    }
}