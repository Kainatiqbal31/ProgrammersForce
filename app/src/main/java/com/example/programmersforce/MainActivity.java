package com.example.programmersforce;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                initViews();
            }
        }, 4000);
    }

    private void initViews() {
        Intent homeIntent = new Intent(MainActivity.this, WebActivity.class);
        startActivity(homeIntent);
        finish();
    }
}