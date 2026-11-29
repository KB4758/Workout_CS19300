package com.example.workout;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.text.TextWatcher;
import android.text.Editable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.OnBackPressedCallback;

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

    private SearchableDropdown exerciseSpinner;

    private EditText setsInput;
    private EditText weightInput;
    private EditText repsInput;
    private EditText exerciseInput;
    private EditText categoryInput;

    private Button startButton;
    private Button nextButton;
    private Button backButton;
    private Button plusButton;
    private Button addExerciseButton;
    private ImageButton exerciseBackButton;

    private TextView setLabel;
    private TextView lastWorkoutText;

    private ProgressBar progressBar;

    private LinearLayout setCountSection;
    private LinearLayout setEntrySection;
    private LinearLayout logPage;
    private LinearLayout addExercisePage;

    private int totalSets;
    private int currentSet;

    private String workoutDate;

    //number of sets vary but the order/format of each set is set which is why I did an array list of a normal String array
    private ArrayList<String[]> pendingSets = new ArrayList<>();
    private ArrayList<String> exercises = new ArrayList<>();

    private OnBackPressedCallback pageBackCallback;

    //Creates the main screen at first w all components getting set to the correct XML objects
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

        exerciseSpinner = findViewById(R.id.exerciseSpinner);

        setsInput = findViewById(R.id.setsInput);
        weightInput = findViewById(R.id.weightInput);
        repsInput = findViewById(R.id.repsInput);
        exerciseInput = findViewById(R.id.exerciseInput);
        categoryInput = findViewById(R.id.categoryInput);

        startButton = findViewById(R.id.startButton);
        nextButton = findViewById(R.id.nextButton);
        backButton = findViewById(R.id.backButton);
        plusButton = findViewById(R.id.plusButton);
        addExerciseButton = findViewById(R.id.addExerciseButton);
        exerciseBackButton = findViewById(R.id.exerciseBackButton);

        setLabel = findViewById(R.id.setLabel);
        lastWorkoutText = findViewById(R.id.lastWorkoutText);

        progressBar = findViewById(R.id.progressBar);

        setCountSection = findViewById(R.id.setCountSection);
        setEntrySection = findViewById(R.id.setEntrySection);
        logPage = findViewById(R.id.logPage);
        addExercisePage = findViewById(R.id.addExercisePage);

        loadExercises();

        // Open the exercise dropdown
        exerciseSpinner.setOnClickListener(v -> {
            String text = exerciseSpinner.getText().toString();

            //ArrayAdapter is just how the spinners formats it's contents
            ArrayAdapter<?> adapter =
                    (ArrayAdapter<?>) exerciseSpinner.getAdapter();

            String filter = text;

            if (getSelectedExercise() != null) {
                exerciseSpinner.selectAll();
                filter = "";
            }

            // this part is confusing, but it runs the filter() method on the
            // adapter's Filter object, which filters through all the exercise names.
            // it then sets the variable count to how many exercises it found and
            // runs the lambda and only shows results if there is more than 0 entries (count > 0)
            adapter.getFilter().filter(filter, count -> {
                if (exerciseSpinner.hasFocus()
                        && exerciseSpinner.isEnabled()
                        && exerciseSpinner.isShown()
                        && exerciseSpinner.getText().toString().equals(text)
                        && count > 0) {
                    exerciseSpinner.showDropDown();
                }
            });
        });

        // Updates the history when the exercise input changes
        exerciseSpinner.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s,
                                          int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s,
                                      int start, int before, int count) {
                if (currentSet == 0) {
                    resetWorkout();
                }
            }
            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        startButton.setOnClickListener(v -> {
            startWorkout();
        });

        nextButton.setOnClickListener(v -> {
            nextSet();
        });

        backButton.setOnClickListener(v -> {
            previousSet();
        });

        plusButton.setOnClickListener(v -> {
            showAddExercisePage();
        });

        exerciseBackButton.setOnClickListener(v -> {
            showLogPage();
        });

        addExerciseButton.setOnClickListener(v -> {
            addExercise();
        });

        //this is for dealing with when we press androids back button.
        pageBackCallback = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                showLogPage();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, pageBackCallback);

        //Allows for the done button on keyboard to start workout instead of needing to press the "Start workout" button.
        //next few are the same just for the next pages
        setsInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                startWorkout();
                return true;
            }

            return false;
        });

        weightInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                repsInput.requestFocus();
                return true;
            }

            return false;
        });

        repsInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                nextSet();
                return true;
            }

            return false;
        });

        exerciseInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                categoryInput.requestFocus();
                return true;
            }

            return false;
        });

        categoryInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addExercise();
                return true;
            }

            return false;
        });

        resetWorkout();
    }

    private void showAddExercisePage() {
        exerciseSpinner.dismissDropDown();
        hideKeyboard();

        logPage.setVisibility(View.GONE);
        addExercisePage.setVisibility(View.VISIBLE);

        pageBackCallback.setEnabled(true);

        exerciseInput.requestFocus();
    }

    private void showLogPage() {
        hideKeyboard();

        exerciseInput.setText("");
        categoryInput.setText("");

        exerciseInput.setError(null);
        categoryInput.setError(null);

        addExercisePage.setVisibility(View.GONE);
        logPage.setVisibility(View.VISIBLE);

        pageBackCallback.setEnabled(false);
    }

    private void addExercise() {
        String exercise = exerciseInput.getText().toString().trim();
        String categories = categoryInput.getText().toString().trim();

        if (exercise.isEmpty() || exercise.contains(",")
                || exercise.contains("\"")
                || exercise.contains("\n")
                || exercise.contains("\r")
                || exercise.equalsIgnoreCase("Select an exercise")) {

            exerciseInput.setError("Enter a valid exercise name");
            return;
        }

        if (categories.isEmpty() || categories.contains("\"")
                || categories.contains("\n")
                || categories.contains("\r")) {

            categoryInput.setError("Enter valid categories");
            return;
        }

        for (String existing : exercises) {
            if (existing.equalsIgnoreCase(exercise)) {
                exerciseInput.setError("Exercise already exists");
                return;
            }
        }

        categories = categories.replaceAll("\\s*,\\s*", ";");

        if (addToCsv("exercises.csv", exercise + "," + categories)) {

            showLogPage();

            loadExercises();

            exerciseSpinner.setText(exercise, false);

            resetWorkout();

            Toast.makeText(this, "Exercise added",
                    Toast.LENGTH_SHORT).show();

        } else {
            Toast.makeText(this, "Could not add exercise",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private String getSelectedExercise() {
        String selected = exerciseSpinner.getText().toString().trim();

        for (String exercise : exercises) {
            if (exercise.equalsIgnoreCase(selected)) {
                return exercise;
            }
        }

        return null;
    }

    private void startWorkout() {
        if (getSelectedExercise() == null || currentSet > 0) {
            return;
        }

        try {
            totalSets = Integer.parseInt(
                    setsInput.getText().toString());

            if (totalSets <= 0) {
                setsInput.setError("Enter a positive number");
                return;
            }

        } catch (NumberFormatException e) {
            setsInput.setError("Enter number of sets");
            return;
        }

        currentSet = 1;
        pendingSets.clear();

        workoutDate = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.US).format(new Date());

        exerciseSpinner.dismissDropDown();
        exerciseSpinner.setEnabled(false);
        plusButton.setEnabled(false);

        setCountSection.setVisibility(View.GONE);
        setEntrySection.setVisibility(View.VISIBLE);

        progressBar.setMax(totalSets);

        displaySet();
    }

    private void nextSet() {
        if (currentSet == 0) {
            return;
        }

        double weight;
        int reps;

        try {
            weight = Double.parseDouble(
                    weightInput.getText().toString());

            if (weight < 0 || Double.isNaN(weight)
                    || Double.isInfinite(weight)) {
                weightInput.setError("Enter a valid weight");
                weightInput.requestFocus();
                return;
            }

        } catch (NumberFormatException e) {
            weightInput.setError("Enter weight");
            weightInput.requestFocus();
            return;
        }

        try {
            reps = Integer.parseInt(
                    repsInput.getText().toString());

            if (reps <= 0) {
                repsInput.setError("Enter valid reps");
                repsInput.requestFocus();
                return;
            }

        } catch (NumberFormatException e) {
            repsInput.setError("Enter reps");
            repsInput.requestFocus();
            return;
        }

        storeCurrentSet();

        if (currentSet == totalSets) {
            saveWorkout();
        } else {
            currentSet++;
            displaySet();
        }
    }

    private void previousSet() {
        if (currentSet > 1) {
            storeCurrentSet();
            currentSet--;
            displaySet();

        } else if (currentSet == 1) {
            int previousTotal = totalSets;

            resetWorkout();

            setsInput.setText(String.valueOf(previousTotal));
            setsInput.requestFocus();
            setsInput.selectAll();
        }
    }

    private void storeCurrentSet() {
        String[] set = {
                weightInput.getText().toString(),
                repsInput.getText().toString()
        };

        if (currentSet > pendingSets.size()) {
            pendingSets.add(set);
        } else {
            pendingSets.set(currentSet - 1, set);
        }
    }

    private void displaySet() {
        weightInput.setError(null);
        repsInput.setError(null);

        if (currentSet <= pendingSets.size()) {
            String[] set = pendingSets.get(currentSet - 1);

            weightInput.setText(set[0]);
            repsInput.setText(set[1]);
        } else {
            weightInput.setText("");
            repsInput.setText("");
        }

        setLabel.setText("Set " + currentSet + " of " + totalSets);

        progressBar.setProgress(currentSet - 1);

        backButton.setEnabled(true);

        if (currentSet == totalSets) {
            nextButton.setText("Save Workout");
        } else {
            nextButton.setText("Next Set");
        }

        weightInput.requestFocus();
        weightInput.setSelection(weightInput.getText().length());
    }

    private void saveWorkout() {
        String exercise = getSelectedExercise();

        if (exercise == null) {
            return;
        }

        String rows = "";

        for (String[] set : pendingSets) {
            rows += workoutDate + "," + exercise + ",1,"
                    + set[0] + "," + set[1] + "\n";
        }

        if (addToCsv("log.csv", rows.trim())) {
            hideKeyboard();
            resetWorkout();
        }
    }

    //the history part
    private void updateLastWorkouts() {
        lastWorkoutText.setText("");

        String exercise = getSelectedExercise();

        if (exercise == null) {
            lastWorkoutText.setVisibility(View.GONE);
            return;
        }

        lastWorkoutText.setVisibility(View.VISIBLE);

        File file = new File(getFilesDir(), "log.csv");

        String latestDate = "";
        ArrayList<String[]> latestSets = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            br.readLine();

            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length != 5 || !parts[1].equals(exercise)) {
                    continue;
                }

                String date = parts[0];

                if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    continue;
                }

                if (date.compareTo(latestDate) > 0) {
                    latestDate = date;
                    latestSets.clear();
                }

                if (date.equals(latestDate)) {
                    latestSets.add(parts);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            lastWorkoutText.setText("Could not load workout history");
            return;
        }

        if (latestSets.isEmpty()) {
            lastWorkoutText.setText("No previous workouts");
            return;
        }

        String[] dateParts = latestDate.split("-");

        String shortDate = Integer.parseInt(dateParts[1])
                + "/" + Integer.parseInt(dateParts[2]);

        String output = "Last Workout\n\n";

        output += String.format(Locale.US,
                "%-8s %-5s %-9s %s\n",
                "Date", "Set", "Weight", "Reps");

        for (int i = latestSets.size() - 1; i >= 0; i--) {
            String[] set = latestSets.get(i);

            output += String.format(Locale.US,
                    "%-8s %-5d %-9s %s\n",
                    shortDate, i + 1, set[3], set[4]);
        }

        lastWorkoutText.setText(output.trim());
    }

    private void resetWorkout() {
        currentSet = 0;
        totalSets = 0;
        workoutDate = null;

        pendingSets.clear();

        setsInput.setText("");
        weightInput.setText("");
        repsInput.setText("");

        setsInput.setError(null);
        weightInput.setError(null);
        repsInput.setError(null);

        progressBar.setProgress(0);
        setLabel.setText("");

        exerciseSpinner.setEnabled(true);
        plusButton.setEnabled(true);

        setEntrySection.setVisibility(View.GONE);

        if (getSelectedExercise() != null) {
            setCountSection.setVisibility(View.VISIBLE);
        } else {
            setCountSection.setVisibility(View.GONE);
        }

        updateLastWorkouts();
    }

    private void hideKeyboard() {
        InputMethodManager keyboard =
                (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);

        if (keyboard != null) {
            keyboard.hideSoftInputFromWindow(
                    logPage.getWindowToken(), 0);
        }
    }

    private void loadExercises() {
        File file = new File(getFilesDir(), "exercises.csv");

        exercises.clear();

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
                android.R.layout.simple_dropdown_item_1line,
                new ArrayList<>(exercises));

        exerciseSpinner.setAdapter(adapter);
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