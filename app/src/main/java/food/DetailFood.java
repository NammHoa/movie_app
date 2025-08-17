package food;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;


import com.bumptech.glide.Glide;
import com.github.clans.fab.FloatingActionButton;
import com.example.store5ae.R;
import com.google.android.gms.tasks.OnSuccessListener;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
public class DetailFood extends AppCompatActivity {

    TextView detailFoodTitle, detailFoodPrice;
    ImageView detailFoodImage, backDetailFood;
    FloatingActionButton deleteButtonFood,editButtonFood;
    String key = "";
    String imageUrl = "";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_food);
        detailFoodImage = findViewById(R.id.detailFoodImage);
        detailFoodTitle = findViewById(R.id.detailFoodTitle);
        deleteButtonFood = findViewById(R.id.btnFoodDelete);
        editButtonFood = findViewById(R.id.btnFoodEdit);
        detailFoodPrice = findViewById(R.id.detailFoodPrice);
        backDetailFood = findViewById(R.id.backDetailFood);
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            detailFoodTitle.setText(bundle.getString("Title"));
            detailFoodPrice.setText(bundle.getString("Price"));
            key = bundle.getString("Key");
            imageUrl = bundle.getString("Image");

            if (imageUrl != null && !imageUrl.isEmpty()) {
                Glide.with(this).load(imageUrl).into(detailFoodImage);
            } else {
                Toast.makeText(this, "Hình ảnh bị thiếu", Toast.LENGTH_SHORT).show();
            }
        }
        //Xử lý nút quay lại quay từ trang chi tiết sản phẩm chuyển sang trang chủ đồ ăn
        backDetailFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
             Intent intent = new Intent(DetailFood.this, HomeFoodActivity.class);
             startActivity(intent);

            }
        });
        //Xử lý nút xóa đồ ăn
        deleteButtonFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!key.isEmpty() && !imageUrl.isEmpty()) {
                    final DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Đồ ăn thức uống");
                    try {
                        FirebaseStorage storage = FirebaseStorage.getInstance();
                        StorageReference storageReference = storage.getReferenceFromUrl(imageUrl);

                        storageReference.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                reference.child(key).removeValue();
                                Toast.makeText(DetailFood.this, "Đã xóa", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(getApplicationContext(), HomeFoodActivity.class));
                                finish();
                            }
                        }).addOnFailureListener(e -> {
                            Toast.makeText(DetailFood.this, "Không thể xóa: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
                    } catch (IllegalArgumentException e) {
                        Toast.makeText(DetailFood.this, "Hình ảnh không hợp lệ: " + imageUrl, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(DetailFood.this, "Hình ảnh hoặc khóa không hợp lệ", Toast.LENGTH_SHORT).show();
                }
            }
        });
        //Xử lý nút sửa sản phẩm
        editButtonFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(DetailFood.this, UpdateFood.class)
                        .putExtra("Title", detailFoodTitle.getText().toString())
                        .putExtra("Price", detailFoodPrice.getText().toString())
                        .putExtra("Image", imageUrl)
                        .putExtra("Key", key);
                startActivity(intent);
            }
        });
    }
}