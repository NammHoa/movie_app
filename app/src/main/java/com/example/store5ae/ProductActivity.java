package com.example.store5ae;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import food.GioHangActivity;

public class ProductActivity extends AppCompatActivity {

    SearchView searchView;
    DatabaseReference databaseReference;
    ValueEventListener eventListener;
    RecyclerView RycProduct;
    ImageView shoppingcartmovie;
    List<DataClass> dataList;
    MyAdapterUser adapterUser;
    ImageView btnBackHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product);

        searchView = findViewById(R.id.searchProduct);
        searchView.clearFocus();

        shoppingcartmovie = findViewById(R.id.shopingcartmovie);
        shoppingcartmovie.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProductActivity.this, GioHangActivity.class);
                startActivity(intent);
            }
        });
        btnBackHome = findViewById(R.id.btnBackHome);
        btnBackHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProductActivity.this,Home.class);
                startActivity(intent);
            }
        });

        RycProduct = findViewById(R.id.rycProduct);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(ProductActivity.this, 2);
        RycProduct.setLayoutManager(gridLayoutManager);
        dataList = new ArrayList<>();
        adapterUser = new MyAdapterUser(ProductActivity.this, dataList);
        RycProduct.setAdapter(adapterUser);
        databaseReference = FirebaseDatabase.getInstance().getReference("Rap phim");

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                dataList.clear();
                for (DataSnapshot i : snapshot.getChildren()) {
                    DataClass dataClass = i.getValue(DataClass.class);
                    dataClass.setKey(i.getKey());
                    dataList.add(dataClass);
                }
                adapterUser.notifyDataSetChanged();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                finish();
            }
        });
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
    public void searchList(String text){
        ArrayList<DataClass> searchList = new ArrayList<>();
        String lowerCaseText = text.toLowerCase();

        for (DataClass dataClass : dataList) {
            if (dataClass.getDataTitle().toLowerCase().contains(lowerCaseText) ||
                    dataClass.getDataCategory().toLowerCase().contains(lowerCaseText))
            {

                searchList.add(dataClass);
            }
        }
        adapterUser.searchDataList(searchList);
    }


    }

