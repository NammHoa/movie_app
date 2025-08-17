package com.example.store5ae;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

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

public class UploadActivity extends AppCompatActivity {
    ImageView uploadImage, backArrow; //Khai báo hình ảnh hiển thị
    Button saveButton;//Khai báo nút thêm phim
    EditText uploadTopic, uploadDesc, uploadLang, uploadCate, uploadPrice; //Khai báo các trường nhập dữ liệu cho người dùng nhập
    String imageURL; //Khai báo chuỗi URL của ảnh đã tải lên Firebase Storage
    Uri uri; //Đường dẫn URI của ảnh được chọn từ thư viện

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload);
        uploadImage = findViewById(R.id.uploadImage);
        uploadDesc = findViewById(R.id.uploadDesc);
        uploadTopic = findViewById(R.id.uploadTopic);
        uploadLang = findViewById(R.id.uploadLang);
        uploadCate = findViewById(R.id.uploadCate);
        saveButton = findViewById(R.id.btnSave);
        backArrow = findViewById(R.id.backArrow);
        uploadPrice = findViewById(R.id.uploadPrice);

        //Dùng để xử lý kết quả trả về khi chọn ảnh
        ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            //Nếu chọn thành công thì sẽ lưu uri của ảnh đó và hiển thị ảnh trong cái upload
                            Intent data = result.getData();
                            uri = data.getData();
                            uploadImage.setImageURI(uri);
                        } else {
                            //Nếu thoát ra mà không chọn ảnh thì sẽ hiển thị thông báo
                            Toast.makeText(UploadActivity.this, "Không có hình ảnh nào được chọn", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
        //Xử lý nút quay về từ trang thêm phim về trang Danh sách phim
        backArrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(UploadActivity.this, MainActivity.class));
            }
        });
        //Xử lý khi nhấn vào thì mở thư viện ảnh
        uploadImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent photoPicker = new Intent(Intent.ACTION_PICK);
                photoPicker.setType("image/*");
                activityResultLauncher.launch(photoPicker);//sẽ nhận được kết quả ảnh từ chọn ảnh
            }
        });
        //Xử lý nút thêm sản phẩm
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (uri != null) {
                    //Check nếu ảnh được chọn thì gọi saveData để tải lên Firebase Stroage
                    saveData();
                } else {
                    //Check nếu chưa đủ thông tin thì xuát hiện lỗi
                    Toast.makeText(UploadActivity.this, "Chưa nhập đủ thông tin!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    public void saveData() {
        if (uri == null) {
            Toast.makeText(UploadActivity.this, "Không có hình ảnh nào được  chọn", Toast.LENGTH_SHORT).show();
            return;
        }

        StorageReference storageReference = FirebaseStorage.getInstance().getReference().child("Android Images") //Khởi tạo tham chiếu tới thư mục Android Images trong Firebase Storage để lưu ảnh
                .child(uri.getLastPathSegment());
        AlertDialog.Builder builder = new AlertDialog.Builder(UploadActivity.this);//Tạo hộp thoại loading để thông báo cho người dùng là đang trong quá trình tải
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
                imageURL = urlImage.toString(); //Đổi url thành chuỗi
                uploadData();
                dialog.dismiss();//Thêm hoàn tất
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                //Nếu xảy ra lỗi thì hiển thị lỗi
                Toast.makeText(UploadActivity.this, "Tải lên không thành công: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });
    }
    public void uploadData() {
        //Lấy dữ liệu các trường nhập dữ liệu
        String title = uploadTopic.getText().toString();
        String desc = uploadDesc.getText().toString();
        String lang = uploadLang.getText().toString();
        String cate = uploadCate.getText().toString();
        String price = uploadPrice.getText().toString();
        DataClass dataClass = new DataClass(title, desc, lang, cate, price, imageURL);
        String currentDate = DateFormat.getDateTimeInstance().format(Calendar.getInstance().getTime());//Lưu trữ ở thời gian hiện tại

        FirebaseDatabase.getInstance().getReference("Rap phim").child(currentDate)//truy cập vào nhánh Rap phim trong Firebase
                .setValue(dataClass).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            //Check nếu lưu thành công thì sẽ thông báo thêm phim thành công
                            Toast.makeText(UploadActivity.this, "Thêm phim thành công", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        //Nếu lưu thất bại thì sẽ thông báo lỗi và yêu cầu nhập lại
                        Toast.makeText(UploadActivity.this, "Lưu không thành công: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
