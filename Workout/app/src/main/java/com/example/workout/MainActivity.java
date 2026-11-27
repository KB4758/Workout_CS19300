package com.example.workout;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.text.SimpleDateFormat;

public class MainActivity extends AppCompatActivity {

    private Button addButton;
    private Button addSetButton;

    private EditText exerciseInput;
    private EditText categoryInput;
    private EditText weightInput;
    private EditText repsInput;

    private Spinner exerciseSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        createCsvFile("exercises.csv",
                "name,category\n" +
                        "Chest Press,Chest\n" +
                        "Bicep Curl,Biceps\n" +
                        "Lateral Raise,Shoulders");

        createCsvFile("log.csv", "date,exercise,sets,weight,reps");

        addButton = findViewById(R.id.addButton);
        addSetButton = findViewById(R.id.addSetButton);

        exerciseInput = findViewById(R.id.exerciseInput);
        categoryInput = findViewById(R.id.categoryInput);
        weightInput = findViewById(R.id.weightInput);
        repsInput = findViewById(R.id.repsInput);

        exerciseSpinner = findViewById(R.id.exerciseSpinner);

        loadExercises();

        addButton.setOnClickListener(v -> {
            addExercise();
        });

        addSetButton.setOnClickListener(v -> {
            addSet();
        });
    }

    private void addExercise() {
        String exercise = exerciseInput.getText().toString().trim();
        String categories = categoryInput.getText().toString().trim();

        if (exercise.isEmpty() || exercise.contains(",") || exercise.contains("\"") || categories.contains("\"")) {
            return;
        }

        categories = categories.replaceAll("\\s*,\\s*", ";");

        if (addToCsv("exercises.csv", exercise + "," + categories)) {
            exerciseInput.setText("");
            categoryInput.setText("");

            loadExercises();
        }
    }

    private void loadExercises() {
        File file = new File(getFilesDir(), "exercises.csv");
        ArrayList<String> exercises = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            br.readLine();

            String line;

            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    String[] parts = line.split(",");
                    exercises.add(parts[0]);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                exercises);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        exerciseSpinner.setAdapter(adapter);
    }

    private void addSet() {
        if (exerciseSpinner.getSelectedItem() == null) {
            return;
        }

        String exercise = exerciseSpinner.getSelectedItem().toString();

        String weight = weightInput.getText().toString().trim();
        String reps = repsInput.getText().toString().trim();

        try {
            double weightValue = Double.parseDouble(weight);
            int repsValue = Integer.parseInt(reps);

            if (weightValue < 0 || repsValue <= 0
                    || Double.isNaN(weightValue)
                    || Double.isInfinite(weightValue)) {
                return;
            }
        } catch (NumberFormatException e) {
            return;
        }

        String date = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.US).format(new Date());

        if (addToCsv("log.csv",
                date + "," + exercise + ",1," + weight + "," + reps)) {

            weightInput.setText("");
            repsInput.setText("");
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