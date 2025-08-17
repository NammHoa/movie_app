
package com.example.store5ae;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {
    // Khai báo các biến
    private FirebaseAuth auth; //Khai báo biến FirebaseAuth để quản lý người dùng với firebase
    private EditText loginEmail,loginPassword; // Khai báo các trường nhập dữ liệu cho người dùng nhập email và password
    private Button loginButton; //Khai báo nút đăng nhập
    private TextView signupRedirectText; //Khai báo biến để người dùng chuyển sang màn hình đăng ký nếu cần
    TextView forgotPassword; //Khai báo cho tính năng quên mật khẩu

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth=FirebaseAuth.getInstance();
        loginEmail=findViewById(R.id.login_email);
        loginPassword=findViewById(R.id.login_password);
        loginButton=findViewById(R.id.btnLogin);
        signupRedirectText=findViewById(R.id.SignUpRedirectText);
        forgotPassword=findViewById(R.id.forgot_password);


        // Xử lý nút đăng nhập
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = loginEmail.getText().toString().trim(); //Lấy chuỗi email người dùng nhập vào và loại bỏ khoảng trắng đầu và cuối
                String pass = loginPassword.getText().toString().trim();//Lấy chuỗi mật khẩu người dùng nhập vào và loại bỏ khoảng trắng đầu và cuối

                //Xử lý đăng nhập admin
                if (email.equals("admin") && pass.equals("123")) {
                    //Check nếu đăng nhập tài khoản là admin và mật khẩu là 123 sẽ đăng nhập vào tài khoản admin
                    Toast.makeText(LoginActivity.this, "Đăng nhập admin thành công", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, profileActivityAdmin.class));
                    //Chuyển người dùng sang màn hình giao diện cá nhân admin
                    finish();
                } else {
                    // Xử lý đăng nhập user
                    if (!email.isEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        //Check email có hợp lệ không
                        if (!pass.isEmpty()) {
                            //Check mật khẩu có bị bỏ trống không
                            if (pass.length() >= 6) {
                                //Check mật khẩu phải có tối ta 6 ký tự trở lên

                                //Gọi Firebase Authentication để đăng nhập người dùng với email và mật khẩu.
                                auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                                    @Override
                                    public void onComplete(@NonNull Task<AuthResult> task) {
                                        if (task.isSuccessful()) {
                                            //Check nếu đăng nhập thành công thì chuyển sang trang chủ người dùng
                                            Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                                            startActivity(new Intent(LoginActivity.this, Home.class));
                                            finish();
                                        } else {
                                            //Check nếu thất bại, thông báo lỗi
                                            Toast.makeText(LoginActivity.this, "Đăng nhập thất bại!", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                }).addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        Toast.makeText(LoginActivity.this, "Đăng nhập thất bại!", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            } else {
                                loginPassword.setError("Mật khẩu phải dài ít nhất 6 kí tự");
                                //Mật khẩu nếu đặt dưới 6 ký tự sẽ xuất hiện lỗi
                            }
                        } else {
                            loginPassword.setError("Mật khẩu không thể để trống");
                            //Mật khẩu nếu bỏ trống sẽ xuất hiện lỗi
                        }
                    } else if (email.isEmpty()) {
                        //Check nếu email bỏ trống thì sẽ xuất hiện lỗi
                        loginEmail.setError("Email không thể để trống");
                    } else {
                        loginEmail.setError("Vui lòng nhập email hợp lệ");
                    }
                }
            }
        });


        //Chuyển đến màn hình đăng ký
        signupRedirectText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
            }
        });

        //Chức năng quên mật khẩu
        forgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);//Tạo 1 hộp thoại để nhập email quên mật khẩu
                View dialogView = getLayoutInflater().inflate(R.layout.dialog_forgot,null);
                EditText emailBox=dialogView.findViewById(R.id.emailBox);
                builder.setView(dialogView);
                AlertDialog dialog =builder.create();

                //Xử lý khôi phục mật khẩu
                dialogView.findViewById(R.id.btnReset).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        String userEmail =emailBox.getText().toString();
                        if(TextUtils.isEmpty(userEmail) && !Patterns.EMAIL_ADDRESS.matcher(userEmail).matches()){
                            //Check userEmail có bỏ trống không
                            Toast.makeText(LoginActivity.this,"Nhập email đăng kí của bạn",Toast.LENGTH_SHORT).show();
                            return;
                        }
                        //Gửi email khôi phục mật khẩu đến userEmail qua Firebase
                        auth.sendPasswordResetEmail(userEmail).addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                if(task.isSuccessful()){
                                    //Check nếu thaành công thì sẽ chuyển mail về email của mình
                                    Toast.makeText(LoginActivity.this,"Kiểm tra email của bạn!",Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                }else {
                                    //Check nếu lỗi thì xuất hiện lỗi
                                    Toast.makeText(LoginActivity.this,"Không thể gửi, email của bạn không tồn tại!",Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    }
                });
                //Xử lý nút cancel
                dialogView.findViewById(R.id.btnCancel).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialog.dismiss();
                    }
                });
                if(dialog.getWindow() != null){
                    //Check xem đã xuất hiện dialog hay chưa
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
                }
                dialog.show();
            }
        });
    }
}