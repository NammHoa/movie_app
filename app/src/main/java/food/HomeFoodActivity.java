package food;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.store5ae.DataClass;
import com.example.store5ae.R;
import com.example.store5ae.profileActivityAdmin;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class HomeFoodActivity extends AppCompatActivity {
    ImageView btnBackHomeFood;
    FloatingActionButton fabFood;
    RecyclerView recyclerViewFood;
    List<DataFoodClass> dataListFood;
    DatabaseReference databaseReferenceFood;
    ValueEventListener eventListenerFood;
    SearchView searchViewFood;
    MyFoodAdapter myFoodAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_food);
        btnBackHomeFood = findViewById(R.id.btnBackHomeFood);
        //Xử lý nút chuyển trang từ trang chủ đồ ăn thức uống sang trang cá nhân admin
        btnBackHomeFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeFoodActivity.this, profileActivityAdmin.class);
                startActivity(intent);
            }
        });
        fabFood = findViewById(R.id.fabFood);//Xử lý nút thêm sản phẩm
        recyclerViewFood = findViewById(R.id.recyclerViewFood);
        searchViewFood = findViewById(R.id.searchFood);
        searchViewFood.clearFocus();
        GridLayoutManager gridLayoutManager = new GridLayoutManager(HomeFoodActivity.this, 1);//Xử lý gridlayout theo dạng cột và chỉ hiển thị 1 dòng
        recyclerViewFood.setLayoutManager(gridLayoutManager);
        AlertDialog.Builder builder = new AlertDialog.Builder(HomeFoodActivity.this);//XUất hiện dialog thông báo cho người dùng dữ liệu tải
        builder.setCancelable(false);
        builder.setView(R.layout.progress_layout);
        AlertDialog dialog = builder.create();
        dialog.show();
        dataListFood = new ArrayList<>();
        myFoodAdapter = new MyFoodAdapter(HomeFoodActivity.this, dataListFood);//Khởi tạo danh sách món
        recyclerViewFood.setAdapter(myFoodAdapter);//Gắn adapter vào RecyclerView để hiển thị danh sách món ăn.
        databaseReferenceFood = FirebaseDatabase.getInstance().getReference("Đồ ăn thức uống");//Kết realtime để lấy dữ liệu danh sách
        dialog.show();
        eventListenerFood = databaseReferenceFood.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                dataListFood.clear();;//Xóa đanh sách cũ
                for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                    //Dữ liệu không bị trùng
                    DataFoodClass dataFoodClass = itemSnapshot.getValue(DataFoodClass.class);
                    dataFoodClass.setKey(itemSnapshot.getKey());
                    dataListFood.add(dataFoodClass);
                }
                myFoodAdapter.notifyDataSetChanged();//Cập nhật giao diện
                dialog.dismiss();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {

                dialog.dismiss();
            }
        });
        //Xử lý chức năng tìm kiếm đồ ăn thức uống
        searchViewFood.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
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
        //Xuwr lý nút thêm đồ ăn thức uống
        fabFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeFoodActivity.this, Uploadfood.class);
                startActivity(intent);
            }
        });
    }
    public void searchListFood(String text){
        ArrayList<DataFoodClass> searchListFood = new ArrayList<>();
        for (DataFoodClass dataFoodClass:dataListFood){
            if(dataFoodClass.getDataFoodTitle().toLowerCase().contains(text.toLowerCase())){
                searchListFood.add(dataFoodClass);
            }
        }
        myFoodAdapter.searchDataListFood(searchListFood);

    }
}