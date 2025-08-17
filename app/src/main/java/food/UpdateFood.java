package food;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.store5ae.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

public class UpdateFood extends AppCompatActivity {
    ImageView updateFoodImage;//Khai báo hình ảnh hiển thị
    Button updateFoodButton;//Khai báo nút cập nhật đồ ăn thức uống
    EditText updateFoodTitle, updateFoodPrice;//Khai báo các trường nhập dữ liệu cho người dùng nhập
    String titleFood, priceFood;
    String imageUrl;//Khai báo chuỗi URL của ảnh đã tải lên Firebase Storage
    String key, oldImageURL;
    Uri uri;//Đường dẫn URI của ảnh được chọn từ thư viện
    DatabaseReference databaseReference;//Đến Realtime Database
    StorageReference storageReference;//Đến Storage

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_food);
        updateFoodTitle = findViewById(R.id.updateFoodTitle);
        updateFoodPrice = findViewById(R.id.updateFoodPrice);
        updateFoodImage = findViewById(R.id.updateFoodImage);
        updateFoodButton = findViewById(R.id.UpdateFoodButton);
        //Xử lý kết quả trả về sau khi chọn hình ảnh
        ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult o) {
                        if (o.getResultCode() == Activity.RESULT_OK) {
                            //Nếu chọn thành công thì sẽ lưu uri của ảnh đó và hiển thị ảnh trong update
                            Intent data = o.getData();
                            uri = data.getData();
                            updateFoodImage.setImageURI(uri);
                        } else {
                            //Nếu thoát ra mà không chọn aảnh thì sẽ  hiển thị thông báo
                            Toast.makeText(UpdateFood.this, "Không chọn được ảnh", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            Glide.with(UpdateFood.this).load(bundle.getString("Image")).into(updateFoodImage);//Xử dụng glide để tải ảnh từ url và hiển thị
            updateFoodTitle.setText(bundle.getString("Title"));//Tên
            updateFoodPrice.setText(bundle.getString("Price"));//Giá
            key = bundle.getString("Key"); //Lấy giá trị key cần cập nhật
            oldImageURL = bundle.getString("Image");//Dùng để xóa ảnh cũ trong firebase nếu người dùng thay ảnh mới
        }
        databaseReference = FirebaseDatabase.getInstance().getReference("Đồ ăn thức uống").child(key);//truy cập vào nhánh Rap phim trong Firebase
        //Xử lý khi nhấn vào thì mở thư viện ảnh
        updateFoodImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent photoPicker = new Intent(Intent.ACTION_PICK);
                photoPicker.setType("image/*");
                activityResultLauncher.launch(photoPicker);
            }
        });
        //Xử lý cập nhật đồ ăn thức uống
        updateFoodButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(uri != null){
                    saveDataFood();
                } else {
                updateDataFood(imageUrl);
            }
                updateDataFood(oldImageURL);
                Intent intent = new Intent(UpdateFood.this, HomeFoodActivity.class);
                startActivity(intent);
            }
        });
    }
    public void saveDataFood() {
        if (uri != null) {
            storageReference = FirebaseStorage.getInstance().getReference().child("Android Images").child(uri.getLastPathSegment());//Khởi tạo tham chiếu tới thư mục Android Images trong Firebase Storage để lưu ảnh
            AlertDialog.Builder builder = new AlertDialog.Builder(UpdateFood.this);//Tạo hộp thoại loading để thông báo cho người dùng là đang trong quá trình tải
            builder.setCancelable(false);
            builder.setView(R.layout.progress_layout);
            AlertDialog dialog = builder.create();
            dialog.show();
            //Tải ảnh lên đường dẫn đã chọn
            storageReference.putFile(uri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    Task<Uri> uriTask = taskSnapshot.getStorage().getDownloadUrl();//Lấy địa chỉ url của ảnh để lưu vào urlImage
                    while (!uriTask.isComplete()) ;
                    Uri urlImage = uriTask.getResult();
                    imageUrl = urlImage.toString();
                    updateDataFood(oldImageURL);//Đổi url thành chuỗi
                    dialog.dismiss();
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    //Nếu xảy ra lỗi thì hiển thị lỗi
                    dialog.dismiss();
                }
            });
        } else {
            updateDataFood(oldImageURL);
            imageUrl = oldImageURL;
        }
    }
    public void updateDataFood(String imageUrl) {
        //Lấy dữ liệu các trường nhập dữ liệu
        titleFood = updateFoodTitle.getText().toString().trim();
        priceFood = updateFoodPrice.getText().toString().trim();
        DataFoodClass dataFoodClass = new DataFoodClass(titleFood, priceFood, imageUrl);
        databaseReference.setValue(dataFoodClass).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    if (uri != null) {
                        //Check nếu người dùng chọn ảnh mới thì sẽ nhận ảnh mới và thông báo đã cập nhật
                        StorageReference reference = FirebaseStorage.getInstance().getReferenceFromUrl(UpdateFood.this.oldImageURL);
                        reference.delete();
                    }
                    Toast.makeText(UpdateFood.this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                //Check nếu có lỗi thì hiển thị thông báo lỗi cho người dùng
                Toast.makeText(UpdateFood.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
