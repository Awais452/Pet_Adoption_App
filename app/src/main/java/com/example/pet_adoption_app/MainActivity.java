package com.example.pet_adoption_app;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

public class MainActivity extends AppCompatActivity {
    private static final int SPLASH_DISPLAY_LENGTH = 3000;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        new Handler().postDelayed(() -> {
            Intent mainIntent = new Intent(MainActivity.this, Sign_Up.class);
            startActivity(mainIntent);
            finish(); // close splash activity
        }, SPLASH_DISPLAY_LENGTH);
    }
    }
