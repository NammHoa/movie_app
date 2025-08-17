package food;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.store5ae.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ProductFoodUser extends AppCompatActivity {

    SearchView searchView;
    DatabaseReference databaseReference;
    ValueEventListener eventListener;
    RecyclerView rycProductFood;
    List<DataFoodClass> dataListFood;
    MyFoodAdapter adapterFood;
    ImageView btnBackHomeFood;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product_food_user);
        searchView = findViewById(R.id.searchProductFood);
        searchView.clearFocus();
        btnBackHomeFood = findViewById(R.id.btnBackHomeFood);
        //Xử lý nút quay về từ trang sản phẩm đồ ăn sang trang chủ
        btnBackHomeFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProductFoodUser.this, HomeFoodActivity.class);
                startActivity(intent);
            }
        });
        //recylerView của sản phẩm đồ ăn
        rycProductFood = findViewById(R.id.rycProductFood);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(ProductFoodUser.this, 1);//Xuất hiện sản pẩm theo dạng cột và chỉ xuất hiện 1 hàng
        rycProductFood.setLayoutManager(gridLayoutManager);
        dataListFood = new ArrayList<>();
        adapterFood = new MyFoodAdapter(ProductFoodUser.this, dataListFood);
        rycProductFood.setAdapter(adapterFood);
        databaseReference = FirebaseDatabase.getInstance().getReference("Đồ ăn thức uống");//Lấy dữ liệu từ firebase realtime
        //Tham chiếu đến firebase
        databaseReference.addValueEventListener(new ValueEventListener() {
            //Xử lý khi dữ liệu thay đổi
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                dataListFood.clear();
                for (DataSnapshot i : snapshot.getChildren()) {
                    DataFoodClass dataFoodClass = i.getValue(DataFoodClass.class);
                    dataFoodClass.setKey(i.getKey());
                    dataListFood.add(dataFoodClass);
                }
                adapterFood.notifyDataSetChanged();//Thông báo dữ liệu đã thay đổi
            }
            //Xử lý truy ván
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                finish();
            }
        });
        //Xử lý tìm kiếm dữ liệu trong danh sách
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchList(newText);
                return true;
            }
        });
    }
    //Xử lý
    public void searchList(String text) {
        ArrayList<DataFoodClass> searchList = new ArrayList<>();//Lọc danh sách
        for (DataFoodClass dataFoodClass : dataListFood) {
            if (dataFoodClass.getDataFoodTitle().toLowerCase().contains(text.toLowerCase())) {
                //Tìm kiếm bằng tến sản phẩm, hoặc 1 ký tự
                searchList.add(dataFoodClass);
            }
        }
        adapterFood.searchDataListFood(searchList);//Hiển thị danh sách
    }
}
