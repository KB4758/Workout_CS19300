package com.example.workout;

import android.os.Bundle;
import android.widget.Button;
import android.graphics.Color;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button addSetButton;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //button stuff
        addSetButton = findViewById(R.id.button);
        addSetButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(Color.RED));
    }
}