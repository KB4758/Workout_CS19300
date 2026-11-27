package com.example.workout;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private Button addButton;
    private Button removeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Create CSV files
        createCsvFile("exercises.csv",
                "name,category\n" +
                        "Chest Press,Chest\n" +
                        "Bicep Curl,Biceps\n" +
                        "Lateral Raise,Shoulders");

        createCsvFile("sets.csv", "date,exercise,weight,reps");

        addButton = findViewById(R.id.addButton);
        removeButton = findViewById(R.id.removeButton);

        addButton.setOnClickListener(v -> {
            addToCsv("exercises.csv", "Test,TestCategory");
        });

        removeButton.setOnClickListener(v -> {
            removeFromCsv("exercises.csv", "Test,TestCategory");
        });
    }

    private void createCsvFile(String fileName, String content) {
        File file = new File(getFilesDir(), fileName);

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println(content);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void addToCsv(String fileName, String content) {
        File file = new File(getFilesDir(), fileName);

        try (PrintWriter pw = new PrintWriter(new FileWriter(file, true))) {
            pw.println(content);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void removeFromCsv(String fileName, String content) {
        File file = new File(getFilesDir(), fileName);
        ArrayList<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        lines.remove(content);
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (String line : lines) {
                pw.println(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void readCsv(String fileName) {
        File file = new File(getFilesDir(), fileName);

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}