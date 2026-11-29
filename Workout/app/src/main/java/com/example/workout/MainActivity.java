package com.example.workout;

import android.os.Bundle;
import android.view.View;
import android.view.Gravity;
import android.graphics.Typeface;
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
import java.util.HashMap;
import java.util.TreeMap;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;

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
    private Button historyButton;
    private ImageButton historyBackButton;

    private TextView setLabel;
    private TextView lastWorkoutText;
    private SearchableDropdown historySpinner;
    private ProgressGraphView historyGraph;

    private ProgressBar progressBar;

    private LinearLayout setCountSection;
    private LinearLayout setEntrySection;
    private LinearLayout logPage;
    private LinearLayout addExercisePage;
    private LinearLayout historyPage;
    private LinearLayout historyRows;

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

        getWindow().setStatusBarColor(
                ContextCompat.getColor(this, R.color.app_background));

        WindowCompat.getInsetsController(
                getWindow(), getWindow().getDecorView()
        ).setAppearanceLightStatusBars(false);
        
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

        historyButton = findViewById(R.id.historyButton);
        historyBackButton = findViewById(R.id.historyBackButton);
        historyPage = findViewById(R.id.historyPage);
        historyRows = findViewById(R.id.historyRows);
        historySpinner = findViewById(R.id.historySpinner);
        historyGraph = findViewById(R.id.historyGraph);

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

        // opens the history dropdown the same way as the exercise dropdown
        historySpinner.setOnClickListener(v -> {
            String text = historySpinner.getText().toString();

            ArrayAdapter<?> adapter =
                    (ArrayAdapter<?>) historySpinner.getAdapter();

            String filter = text;

            if (getHistoryExercise() != null) {
                historySpinner.selectAll();
                filter = "";
            }

            adapter.getFilter().filter(filter, count -> {
                if (historySpinner.hasFocus()
                        && historySpinner.isEnabled()
                        && historySpinner.isShown()
                        && historySpinner.getAdapter() == adapter
                        && historySpinner.getText().toString().equals(text)
                        && count > 0) {
                    historySpinner.showDropDown();
                }
            });
        });

        // updates the history when the history exercise changes
        historySpinner.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s,
                                          int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s,
                                      int start, int before, int count) {
                if (historyPage.getVisibility() == View.VISIBLE) {
                    loadHistory(s.toString().trim());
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

        historyButton.setOnClickListener(v -> {
            showHistoryPage();
        });

        historyBackButton.setOnClickListener(v -> {
            showLogPage();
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
        historyButton.setVisibility(View.GONE);

        pageBackCallback.setEnabled(true);

        exerciseInput.requestFocus();
    }

    private void showLogPage() {
        historySpinner.dismissDropDown();
        hideKeyboard();

        exerciseInput.setText("");
        categoryInput.setText("");

        exerciseInput.setError(null);
        categoryInput.setError(null);

        addExercisePage.setVisibility(View.GONE);
        historyPage.setVisibility(View.GONE);
        logPage.setVisibility(View.VISIBLE);
        historyButton.setVisibility(View.VISIBLE);
        findViewById(R.id.pageScroll).scrollTo(0, 0);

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

        historyButton.setEnabled(true);

        updateLastWorkouts();
    }

    private void showHistoryPage() {
        exerciseSpinner.dismissDropDown();
        hideKeyboard();
        findViewById(R.id.main).requestFocus();

        logPage.setVisibility(View.GONE);
        historyButton.setVisibility(View.GONE);
        historyPage.setVisibility(View.VISIBLE);
        pageBackCallback.setEnabled(true);

        // separate adapter so the two dropdowns can filter independently
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                new ArrayList<>(exercises));

        historySpinner.setAdapter(adapter);
        historySpinner.setText("", false);
        loadHistory("");

        findViewById(R.id.pageScroll).scrollTo(0, 0);
    }

    private String getHistoryExercise() {
        String selected = historySpinner.getText().toString().trim();

        for (String exercise : exercises) {
            if (exercise.equalsIgnoreCase(selected)) {
                return exercise;
            }
        }

        return null;
    }

    // gets all the sets instead of just the last workout
    private void loadHistory(String search) {
        historyRows.removeAllViews();
        historyGraph.setVisibility(View.GONE);

        ArrayList<String[]> historySets = new ArrayList<>();
        ArrayList<Integer> setNumbers = new ArrayList<>();
        HashMap<String, Integer> setCounts = new HashMap<>();
        File file = new File(getFilesDir(), "log.csv");

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine();
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length == 5 && parts[0].matches("\\d{4}-\\d{2}-\\d{2}")) {
                    historySets.add(parts);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            addHistoryMessage("Could not load workout history");
            return;
        }

        updateHistoryGraph(historySets);

        // sort by date first while keeping the sets on the same day in their original order
        historySets.sort((a, b) -> a[0].compareTo(b[0]));

        for (String[] set : historySets) {
            String key = set[0] + "," + set[1];
            int number = setCounts.getOrDefault(key, 0) + 1;
            setCounts.put(key, number);
            setNumbers.add(number);
        }

        addHistoryRow("Date", "Exercise", "Set", "Weight", "Reps", true);

        String selected = getHistoryExercise();
        boolean found = false;

        // go backwards so the newest date and last set are shown first
        for (int i = historySets.size() - 1; i >= 0; i--) {
            String[] set = historySets.get(i);

            if (selected != null) {
                if (!set[1].equals(selected)) {
                    continue;
                }
            } else if (!set[1].toLowerCase(Locale.US)
                    .contains(search.toLowerCase(Locale.US))) {
                continue;
            }

            String[] dateParts = set[0].split("-");
            String shortDate = Integer.parseInt(dateParts[1]) + "/"
                    + Integer.parseInt(dateParts[2]) + "/" + dateParts[0].substring(2);

            addHistoryRow(shortDate, set[1], String.valueOf(setNumbers.get(i)),
                    set[3], set[4], false);
            found = true;
        }

        if (!found) {
            addHistoryMessage("No previous workouts");
        }
    }

    // shows the graph only when a single exercise is selected
    private void updateHistoryGraph(ArrayList<String[]> historySets) {
        String exercise = getHistoryExercise();

        if (exercise == null) {
            historyGraph.setVisibility(View.GONE);
            return;
        }

        TreeMap<Long, Double> data = new TreeMap<>();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        format.setLenient(false);

        for (String[] set : historySets) {
            if (!set[1].equals(exercise)) {
                continue;
            }

            try {
                long date = format.parse(set[0]).getTime();
                double weight = Double.parseDouble(set[3]);

                if (weight < 0 || Double.isNaN(weight) || Double.isInfinite(weight)) {
                    continue;
                }

                // keep the highest weight for each date
                if (!data.containsKey(date) || weight > data.get(date)) {
                    data.put(date, weight);
                }
            } catch (ParseException | NumberFormatException e) {
                // skip invalid dates or weights
                continue;
            }
        }

        historyGraph.setData(data);
        historyGraph.setVisibility(View.VISIBLE);
    }

    private void addHistoryMessage(String message) {
        TextView text = new TextView(this);
        text.setText(message);
        historyRows.addView(text);
    }

    // creates one horizontal row for each set
    private void addHistoryRow(String date, String exercise, String set, String weight,
                               String reps, boolean header) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(36));

        addHistoryCell(row, date, 1.5f, header);
        addHistoryCell(row, exercise, 2.5f, header);
        addHistoryCell(row, set, 0.6f, header);
        addHistoryCell(row, weight, 1.1f, header);
        addHistoryCell(row, reps, 0.8f, header);

        if (header) {
            View space = new View(this);
            row.addView(space, new LinearLayout.LayoutParams(dp(36), dp(36)));
        } else {
            /*
            for later

            ImageButton trashButton = new ImageButton(this);
            trashButton.setImageResource(R.drawable.ic_delete);
            trashButton.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            trashButton.setPadding(0, 0, 0, 0);
            trashButton.setScaleType(ImageButton.ScaleType.CENTER);
            trashButton.setContentDescription("Delete set (not implemented yet)");
            trashButton.setClickable(false);
            trashButton.setFocusable(false);

            // not adding the delete listener yet
            row.addView(trashButton, new LinearLayout.LayoutParams(dp(36), dp(36)));
            */
        }

        historyRows.addView(row);

        View divider = new View(this);
        divider.setBackgroundColor(0x33888888);
        historyRows.addView(divider, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
    }

    private void addHistoryCell(LinearLayout row, String value,
                                float weight, boolean header) {
        TextView cell = new TextView(this);
        cell.setText(value);
        cell.setTextSize(12);
        cell.setSingleLine(true);
        cell.setEllipsize(android.text.TextUtils.TruncateAt.END);
        cell.setGravity(Gravity.CENTER);

        if (header) {
            cell.setTypeface(null, Typeface.BOLD);
        }

        row.addView(cell, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, weight));
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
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
