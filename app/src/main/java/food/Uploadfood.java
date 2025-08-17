package food;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.store5ae.DataClass;
import com.example.store5ae.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.text.DateFormat;
import java.util.Calendar;

public class Uploadfood extends AppCompatActivity {
    ImageView uploadFoodImage, backUploadFood;//Khai báo hiển thị hình ảnh
    Button saveFoodButton;//Khai báo nút thêm đồ ăn thức uống
    EditText uploadFoodTitle, uploadFoodPrice;//Khai báo cho các trường nhập dữ liệu
    String imageURL; //Khai báo chuỗi URL của ảnh đã tải lên Firebase Storage
    Uri uri; //Đường dẫn URI của ảnh được chọn từ thư viện
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_uploadfood);
        uploadFoodImage = findViewById(R.id.uploadImageFood);
        uploadFoodTitle = findViewById(R.id.uploadFoodTitle);
        uploadFoodPrice = findViewById(R.id.uploadFoodPrice);
        saveFoodButton = findViewById(R.id.btnSaveFood);
        backUploadFood = findViewById(R.id.backUploadFood);
        //Dùng để xử lý kết quả trả về khi chọn ảnh
        ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            //Nếu chọn thành công thì sẽ lưu uri của ảnh đó và hiển thị ảnh trong cái upload
                            Intent data = result.getData();
                            if (data != null) {
                                uri = data.getData();
                                uploadFoodImage.setImageURI(uri);
                            }
                        } else {
                            //Nếu thoát ra mà không chọn ảnh thì sẽ hiển thị thông báo
                            Toast.makeText(Uploadfood.this, "No Image", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
        //Xử lý nút quay về từ trang thêm phim về trang Danh sách phim
        backUploadFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Uploadfood.this, HomeFoodActivity.class);
                startActivity(intent);
            }
        });
        //Xử lý khi nhấn vào thì mở thư viện ảnh
        uploadFoodImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent photoPicker = new Intent(Intent.ACTION_PICK);
                photoPicker.setType("image/*");
                activityResultLauncher.launch(photoPicker);//sẽ nhận được kết quả ảnh từ chọn ảnh
            }
        });
        //Xử lý nút thêm sản phẩm
        saveFoodButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (uri != null && !uploadFoodTitle.getText().toString().isEmpty() && !uploadFoodPrice.getText().toString().isEmpty()) {
                    //Check nếu ảnh được chọn thì gọi saveData để tải lên Firebase Stroage
                    saveData();
                } else {
                    //Check nếu chưa đủ thông tin thì xuát hiện lỗi
                    Toast.makeText(Uploadfood.this, "Chưa nhập đủ thông tin!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    public void saveData() {
        StorageReference storageReference = FirebaseStorage.getInstance().getReference().child("Android Images").child(uri.getLastPathSegment()); //Khởi tạo tham chiếu tới thư mục Android Images trong Firebase Storage để lưu ảnh
        AlertDialog.Builder builder = new AlertDialog.Builder(Uploadfood.this);//Tạo hộp thoại loading để thông báo cho người dùng là đang trong quá trình tải
        builder.setCancelable(false);
        builder.setView(R.layout.progress_layout);
        AlertDialog dialog = builder.create();
        dialog.show();
        //Tải ảnh lên đường dẫn đã chọn
        storageReference.putFile(uri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                Task<Uri> uriTask = taskSnapshot.getStorage().getDownloadUrl();//Lấy địa chỉ url của ảnh để lưu vào urlImage
                uriTask.addOnCompleteListener(new OnCompleteListener<Uri>() {
                    @Override
                    public void onComplete(@NonNull Task<Uri> task) {
                        if (task.isSuccessful()) {
                            Uri urlImage = task.getResult();
                            imageURL = urlImage.toString(); //Đổi url thành chuỗi
                            UploadFoodData();
                            dialog.dismiss();//Kết thúc dialog thêm hoàn tất
                        } else {
                            dialog.dismiss();
                            //Nếu xảy ra lỗi thì hiển thị lỗi
                            Toast.makeText(Uploadfood.this, "Failed to get download URL", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                dialog.dismiss();
                Toast.makeText(Uploadfood.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    //Lấy dữ liệu các trường nhập dữ liệu
    public void UploadFoodData() {
        String titleFood = uploadFoodTitle.getText().toString();
        String priceFood = uploadFoodPrice.getText().toString();
        DataFoodClass dataFoodClass = new DataFoodClass(titleFood, imageURL, priceFood);
        // Tạo một ID duy nhất cho mỗi sản phẩm
        String uniqueKey = FirebaseDatabase.getInstance().getReference("Đồ ăn thức uống").push().getKey();//truy cập vào nhánh Đồ ăn thức uóng trong Firebase
        FirebaseDatabase.getInstance().getReference("Đồ ăn thức uống").child(uniqueKey).setValue(dataFoodClass).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    //Check nếu lưu thành công thì sẽ thông báo thêm sản phẩm thành công
                    Toast.makeText(Uploadfood.this, "Thêm sản phẩm thành công", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    //Nếu lưu thất bại thì sẽ thông báo lỗi và yêu cầu nhập lại
                    Toast.makeText(Uploadfood.this, "Failed to save data", Toast.LENGTH_SHORT).show();
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(Uploadfood.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}