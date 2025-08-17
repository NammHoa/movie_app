package food;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.store5ae.Home;
import com.example.store5ae.R;
import com.example.store5ae.profileActivityAdmin;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.net.CookieHandler;
import java.util.ArrayList;
import java.util.List;

public class HomeFoodUserActivity extends AppCompatActivity {
    public static ArrayList<GioHang> arr_giohang;
    ImageView btnBackHomeFoodUser, shopingcart;
    RecyclerView recyclerViewFoodUser;
    List<DataFoodClass> dataListFood;
    DatabaseReference databaseReferenceFood;
    ValueEventListener eventListenerFood;
    SearchView searchViewFoodUser;
    MyFoodUserAdapter myFoodUserAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_food_user);
        recyclerViewFoodUser = findViewById(R.id.recyclerViewFoodUser);
        searchViewFoodUser = findViewById(R.id.searchFoodUser);
        searchViewFoodUser.clearFocus();
        btnBackHomeFoodUser = findViewById(R.id.btnBackHomeFoodUser);
        shopingcart = findViewById(R.id.shopingcart);
        //Xử lý chuển trang từ trang chủ đồ ăn thức uống user sang trang Giỏ hàng
        shopingcart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeFoodUserActivity.this,GioHangActivity.class);
                startActivity(intent);
            }
        });
        //Xử lý nút quay về từ trang chủ đồ ăn thức uống user sang trang chủ user
        btnBackHomeFoodUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(HomeFoodUserActivity.this, Home.class);
                startActivity(intent);
            }
        });
        GridLayoutManager gridLayoutManager = new GridLayoutManager(HomeFoodUserActivity.this, 1);//Xử lý gridlayout theo dạng cột và chỉ hiển thị 1 dòng
        recyclerViewFoodUser.setLayoutManager(gridLayoutManager);
        AlertDialog.Builder builder = new AlertDialog.Builder(HomeFoodUserActivity.this);//XUất hiện dialog thông báo cho người dùng dữ liệu tải
        builder.setCancelable(false);//Ngăn người dùng đóng
        builder.setView(R.layout.progress_layout);
        AlertDialog dialog = builder.create();
        dialog.show();//Hiện
        dataListFood = new ArrayList<>();
        myFoodUserAdapter = new MyFoodUserAdapter(HomeFoodUserActivity.this, dataListFood);//Khởi tạo danh sách món
        recyclerViewFoodUser.setAdapter(myFoodUserAdapter);//Gắn adapter vào RecyclerView để hiển thị danh sách món ăn.
        databaseReferenceFood = FirebaseDatabase.getInstance().getReference("Đồ ăn thức uống");//Kết realtime để lấy dữ liệu danh sách
        dialog.show();
        eventListenerFood = databaseReferenceFood.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                dataListFood.clear();//Xóa đanh sách cũ
                for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                    //Dữ liệu không bị trùng
                    DataFoodClass dataFoodClass = itemSnapshot.getValue(DataFoodClass.class);
                    dataFoodClass.setKey(itemSnapshot.getKey());
                    dataListFood.add(dataFoodClass);
                }
                myFoodUserAdapter.notifyDataSetChanged();//Cập nhật giao diện
                dialog.dismiss();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {

                dialog.dismiss();
            }
        });
        //Xử lý chức năng tìm kiếm đồ ăn thức uống
        searchViewFoodUser.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchListFood(newText);
                return true;
            }
        });
    }
    //Xử lý chức năng tìm kiếm danh sách
    public void searchListFood(String text){
        ArrayList<DataFoodClass> searchListFood = new ArrayList<>();//Tạo danh sách tạm thời
        for (DataFoodClass dataFoodClass:dataListFood){
            if(dataFoodClass.getDataFoodTitle().toLowerCase().contains(text.toLowerCase())){
                //TÌm kiếm sản phẩm từ 1 chữ
                searchListFood.add(dataFoodClass);
            }
        }
        myFoodUserAdapter.searchDataListFood(searchListFood);

    }
}