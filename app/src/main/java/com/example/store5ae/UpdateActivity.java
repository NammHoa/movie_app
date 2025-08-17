package com.example.store5ae;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

public class UpdateActivity extends AppCompatActivity {

    ImageView updateImage;//Khai báo hình ảnh hiển thị
    Button updateButton; //Khai báo nút cập nhật phim
    EditText updateDesc, updateTitle, updateLang, updateCate, updatePrice; //Khai báo các trường nhập dữ liệu cho người dùng nhập
    String title, desc, lang, cate, price;
    String imageUrl; //Khai báo chuỗi URL của ảnh đã tải lên Firebase Storage
    String key, oldImageURL;
    Uri uri; //Đường dẫn URI của ảnh được chọn từ thư viện
    DatabaseReference databaseReference; //Đến Realtime Database
    StorageReference storageReference; //Đến Storage

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update);

        updateButton = findViewById(R.id.UpdateButton);
        updateDesc = findViewById(R.id.updateDesc);
        updateImage = findViewById(R.id.updateImage);
        updateLang = findViewById(R.id.updateLang);
        updateTitle = findViewById(R.id.updateTitle);
        updateCate = findViewById(R.id.updateCate);
        updatePrice=findViewById(R.id.updatePrice);

        //Xử lý kết quả trả về sau khi chọn hình ảnh
        ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            //Nếu chọn thành công thì sẽ lưu uri của ảnh đó và hiển thị ảnh trong update
                            Intent data = result.getData();
                            uri = data.getData();
                            updateImage.setImageURI(uri);
                        } else {
                            //Nếu thoát ra màkhoonng chọn aảnh thì sẽ  hiển thị thông báo
                            Toast.makeText(UpdateActivity.this, "Không chọn được ảnh", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            Glide.with(UpdateActivity.this).load(bundle.getString("Image")).into(updateImage);//Xử dụng glide để tải ảnh từ url và hiển thị
            updateTitle.setText(bundle.getString("Title")); //tên
            updateDesc.setText(bundle.getString("Description")); //Mô tả
            updateLang.setText(bundle.getString("Language")); //Thời lượng
            updateCate.setText(bundle.getString("Category"));//Thể loại
            updatePrice.setText(bundle.getString("Price"));//Giá
            key = bundle.getString("Key"); //Lấy giá trị key cần cập nhật
            oldImageURL = bundle.getString("Image"); //Dùng để xóa ảnh cũ trong firebase nếu người dùng thay ảnh mới
        }

        databaseReference = FirebaseDatabase.getInstance().getReference("Rap phim").child(key);//truy cập vào nhánh Rap phim trong Firebase
        //Xử lý khi nhấn vào thì mở thư viện ảnh
        updateImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent photoPicker = new Intent(Intent.ACTION_PICK);
                photoPicker.setType("image/*");
                activityResultLauncher.launch(photoPicker);
            }
        });

        //Xử lý cập nhật phim
        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (uri != null) {
                    saveData();
                } else {
                    updateData(oldImageURL);
                    Intent intent = new Intent(UpdateActivity.this, MainActivity.class);
                    startActivity(intent);
                }
            }
        });
    }

    public void saveData() {
        storageReference = FirebaseStorage.getInstance().getReference().child("Android Images").child(uri.getLastPathSegment());//Khởi tạo tham chiếu tới thư mục Android Images trong Firebase Storage để lưu ảnh
        AlertDialog.Builder builder = new AlertDialog.Builder(UpdateActivity.this); //Tạo hộp thoại loading để thông báo cho người dùng là đang trong quá trình tải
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
                imageUrl = urlImage.toString(); //Đổi url thành chuỗi
                updateData(imageUrl);
                dialog.dismiss();//Cập nhật hoàn tất
            }
        }).addOnFailureListener(new OnFailureListener() {
            //Nếu xảy ra lỗi thì hiển thị lỗi
            @Override
            public void onFailure(@NonNull Exception e) {
                dialog.dismiss();
            }
        });
    }

    public void updateData(String imageUrl) {
        //Lấy dữ liệu các trường nhập dữ liệu
        title = updateTitle.getText().toString().trim();
        desc = updateDesc.getText().toString().trim();
        lang = updateLang.getText().toString();
        cate = updateCate.getText().toString();
        price = updatePrice.getText().toString();
        DataClass dataClass = new DataClass(title, desc, lang, cate, price, imageUrl);

        databaseReference.setValue(dataClass).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    if (uri != null) {
                        //Check nếu người dùng chọn ảnh mới thì sẽ nhận ảnh mới và thông báo đã cập nhật
                        StorageReference reference = FirebaseStorage.getInstance().getReferenceFromUrl(oldImageURL);
                        reference.delete();
                    }
                    Toast.makeText(UpdateActivity.this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                //Check nếu có lỗi thì hiển thị thông báo lỗi cho người dùng
                Toast.makeText(UpdateActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}
