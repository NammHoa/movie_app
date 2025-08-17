package com.example.store5ae;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import Movie.Movie;

import food.HomeFoodUserActivity;
import me.relex.circleindicator.CircleIndicator;

public class Home extends AppCompatActivity {
    private ViewPager viewPager;//Khai báo dùng để hiển thị các hình ảnh
    private CircleIndicator circleIndicator;//Khai báo hiển thị để tạo các hình tròn
    private PhotoAdapter photoAdapter;// Adapter kết nối dữ liệu ảnh với ViewPager
    TextView txtAllMovie; // TextView để hiển thị hoặc nhấn vào để xem tất cả phim
    ImageView homeBottom, productBottom, profileBottom, popcorn;  //Các nút hình ảnh chuyển đổi giữa các màn hình
    DatabaseReference databaseReference; // Tham chiếu tới cơ sở dữ liệu Firebase cho dữ liệu phi
    RecyclerView ryc_category; // RecyclerView để hiển thị danh sách danh mục phim
    List<DataClass> dataList; // Danh sách dữ liệu các mục phim từ Firebase
    MyAdapterUser adapterUser; // Adapter kết nối dữ liệu phim với RecyclerView
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        txtAllMovie = findViewById(R.id.btnAllMovie);
        homeBottom = findViewById(R.id.homebottom);
        productBottom = findViewById(R.id.productBottom);
        profileBottom = findViewById(R.id.profileBottom);
        popcorn =findViewById(R.id.popcorn);
        //Chuyển trang từ trang chủ sang trang danh mục phim
        txtAllMovie.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Home.this, ProductActivity.class);
                startActivity(intent);
            }
        });
        //Chuyển trang từ trang chủ sang trang đồ ăn thức uống
        popcorn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Home.this, HomeFoodUserActivity.class);
                startActivity(intent);
            }
        });
        //Chuyển trang chủ
        homeBottom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Home.this, Home.class);
                startActivity(intent);
            }
        });

        //Chuyển trang từ trang chru sang trang thông tin cá nhân user
        profileBottom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Home.this, ProfileUserActivity.class);
                startActivity(intent);
            }
        });

        //Chuyển trang chủ từ trang chủ sang trang Sản phẩm
        productBottom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Home.this,ProductActivity.class);
                startActivity(intent);
            }
        });

        viewPager = findViewById(R.id.viewpager);
        circleIndicator = findViewById(R.id.circle_indicator);
        photoAdapter = new PhotoAdapter(this, getListPhoto());//Dùng để cung cấp ảnh
        viewPager.setAdapter(photoAdapter);

        circleIndicator.setViewPager(viewPager);//Hiển thị các chấm tròn để người dùng biết số trang đang hiện
        photoAdapter.registerDataSetObserver(circleIndicator.getDataSetObserver());

        ryc_category = findViewById(R.id.rcv_category);
        ryc_category.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.HORIZONTAL,false));//Được cấu hình để hiển thị danh mục phim theo chiều ngang
        dataList = new ArrayList<>();//Lấy danh sách phim từ firebase
        adapterUser = new MyAdapterUser(Home.this, dataList);//adapter được thiết lập cho recyclerView
        ryc_category.setAdapter(adapterUser);
        databaseReference = FirebaseDatabase.getInstance().getReference("Rap phim");//Tham chiếu đến vị trị trong FirebaseRealtime là Rap phim

        //Dữ liệu thay đổi
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                dataList.clear();
                for (DataSnapshot i: snapshot.getChildren()){
                    DataClass dataClass = i.getValue(DataClass.class);
                    dataClass.setKey(i.getKey());
                    dataList.add(dataClass);
                    //Khi thay đổi dữ liệu thì nó cập nhật dataList với các dataClass mới từ Firebase về RecyclerView
                }
                adapterUser.notifyDataSetChanged();//Khi xảy ra lỗi, nó đóng nếu xảy ra lỗi

            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                finish();
            }
        });
    }
    //Danh sách hình ảnh để trả về trong ViewPager
    private List<Photo> getListPhoto() {
        List<Photo> list = new ArrayList<>();
        list.add(new Photo(R.drawable.img_1));
        list.add(new Photo(R.drawable.img_2));
        list.add(new Photo(R.drawable.img_3));
        list.add(new Photo(R.drawable.img_4));
        return list;
    }
}
