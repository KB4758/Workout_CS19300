package com.example.workout;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private Button addButton;
    private EditText exerciseInput;
    private EditText categoryInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        createCsvFile("exercises.csv",
                "name,category\n");

        createCsvFile("log.csv", "date,exercise,sets,weight,reps");

        addButton = findViewById(R.id.addButton);
        exerciseInput = findViewById(R.id.exerciseInput);
        categoryInput = findViewById(R.id.categoryInput);

        addButton.setOnClickListener(v -> {
            addExercise();
        });
    }

    private void addExercise() {
        String exercise = exerciseInput.getText().toString().trim();
        String categories = categoryInput.getText().toString().trim();

        if (exercise.isEmpty() || categories.isEmpty()
                || exercise.contains(",") || exercise.contains("\"")
                || categories.contains("\"")) {
            return;
        }

        categories = categories.replaceAll("\\s*,\\s*", ";");

        if (addToCsv("exercises.csv", exercise + "," + categories)) {
            exerciseInput.setText("");
            categoryInput.setText("");
        }
    }

    private void createCsvFile(String fileName, String content) {
        File file = new File(getFilesDir(), fileName);

        if (!file.exists()) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
                pw.println(content);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private boolean addToCsv(String fileName, String content) {
        File file = new File(getFilesDir(), fileName);

        try (PrintWriter pw = new PrintWriter(new FileWriter(file, true))) {
            pw.println(content);
            return !pw.checkError();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}