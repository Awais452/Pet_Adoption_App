package com.example.pet_adoption_app;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
public class AdminActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);
        findViewById(R.id.btn_manage_posts).setOnClickListener(v -> {
            // startActivity(new Intent(this, ManagePostsActivity.class));
            Toast.makeText(this, "Manage Posts Clicked (Not Implemented)", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btn_manage_users).setOnClickListener(v -> {
            startActivity(new Intent(this, ManageUsersActivity.class));
        });

        findViewById(R.id.btn_view_reports).setOnClickListener(v -> {
            Toast.makeText(this, "View Reports Clicked (Not Implemented)", Toast.LENGTH_SHORT).show();
        });
    }}