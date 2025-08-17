package com.example.store5ae;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class SignUpActivity extends AppCompatActivity {
    private FirebaseAuth auth;//Khai báo biến FirebaseAuth để quản lý người dùng với firebase
    private EditText signupEmail, signupPassword; //Khai báo các trường nhập dữ liệu cho người dùng nhập email và password
    private Button signupButton; //Khai báo nút đăng ký
    private TextView loginRedirectText; //Khai báo biến để người dùng chuyển sang màn hình đăng nhập nếu đã có tài khoản

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        auth = FirebaseAuth.getInstance();
        signupEmail = findViewById(R.id.signup_email);
        signupPassword = findViewById(R.id.signup_password);
        signupButton = findViewById(R.id.btnSignup);
        loginRedirectText = findViewById(R.id.loginRedirectText);

        //Xử lý nút đăng ký
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String user = signupEmail.getText().toString().trim(); //Lấy chuỗi user(email) người dùng nhập vào và loại bỏ khoảng trắng đầu và cuối
                String pass = signupPassword.getText().toString().trim();//Lấy chuỗi pass người dùng nhập vào và loại bỏ khoảng trắng đầu và cuối

                if (user.isEmpty()) {
                    //Check nếu bỏ trống user không nếu có thì xuất lỗi
                    signupEmail.setError("Email không thể để trống");
                } else if (pass.isEmpty()) {
                    //Check nếu bỏ trống pass không nếu có thì xuất hiện lỗi
                    signupPassword.setError("Mật khẩu không thể để trống");
                } else if (pass.length() < 6) {
                    // Kiểm tra mật khẩu có ít nhất 6 ký tự
                    signupPassword.setError("Mật khẩu phải dài ít nhất 6 kí tự");
                } else {
                    //Sử dụng firebase để đăng ký tài khoản mới với email và pass
                    auth.createUserWithEmailAndPassword(user, pass).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {
                                //Nếu đằng ký thành công thì hiện thông báo và chuyển sang trang đăng nhập
                                Toast.makeText(SignUpActivity.this, "Đăng kí thành công", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
                            } else {
                                //Nếu đăng ký thất bị thì xuất hiện lỗi
                                Toast.makeText(SignUpActivity.this, "Đăng kí thất bại: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }
            }
        });

        //Xử lý nút đã có tài khoản
        loginRedirectText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //Chuyển sang trang đăng nhập
                startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
            }
        });
    }
}
