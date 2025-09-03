package myRehab.RehabTrack.y2024v1;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Environment;
import android.os.Parcelable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import static java.lang.Math.ceil;
import static java.lang.Math.sqrt;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.ImageFormat;
import android.graphics.Rect;
import android.graphics.YuvImage;
import android.hardware.Camera;
import android.hardware.Camera.PreviewCallback;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.WindowManager;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import myRehab.RehabTrack.y2024v1.Math.Fft;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import androidx.activity.OnBackPressedCallback;

public class DataCollection extends AppCompatActivity{

    public File patientDir;
    private static final String TAG = "DATA COLLECTION";// LOGGING
    LinearLayout historyLayout, patientInfoLayout;
    Spinner patientSpinner;
    TextView ageTextview;
    Button dataCollectionButton, birthdatePickerButton;
    DatePickerDialog datePickerDialog;
    Spinner genderSpinner;
    String gender, sharedTimestamp;
    EditText nameEditText, emailEditText, contactNoEditText, passportICEditText, addressDataEditText, poscodeDataEditText, stateDataEditText, countryDataEditText, weightEditText, heightEditText;
    EditText bdDDEditText, bdMMEditText, bdYYYYEditText;
    int age;
    String email = "";
    SharedPreferences.Editor editor;
    FirestoreDatabase firestoreDB = new FirestoreDatabase();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_datacollection);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());
        //receive name and email from analysisActivity.java
        Intent dataCollection = getIntent();
        email = dataCollection.getStringExtra("email");

        if (savedInstanceState != null) {
            try {
                Parcelable autofillData = savedInstanceState.getParcelable("android:lastAutoFilledData");
            } catch (ClassCastException e) {
                Log.w("DataCollection", "Invalid autofill data, ignoring.");
                savedInstanceState.remove("android:lastAutoFilledData");
            }
        }

        initializeView();
        setupBirthdateWatchers();

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        // Create intent with FLAG_CLEAR_TOP to prevent multiple instances
        Intent backToInstructionsIntent = new Intent(DataCollection.this, dashboardActivity.class);
        backToInstructionsIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    private void initializeView() {
        patientInfoLayout = findViewById(R.id.patientInfoLayout);

        nameEditText = findViewById(R.id.nameData);
        emailEditText = findViewById(R.id.emailData);
        contactNoEditText = findViewById(R.id.contactData);
        passportICEditText = findViewById(R.id.passportICData);
        addressDataEditText = findViewById(R.id.addressLineData);
        poscodeDataEditText = findViewById(R.id.poscodeData);
        stateDataEditText = findViewById(R.id.stateData);
        countryDataEditText = findViewById(R.id.countryData);
        genderSpinner = findViewById(R.id.genderSpinner);

        //birthdatePickerButton = findViewById(R.id.BDDataPickerButton);
        bdDDEditText = findViewById(R.id.bdDD);
        bdMMEditText = findViewById(R.id.bdMM);
        bdYYYYEditText = findViewById(R.id.bdYYYY);
        ageTextview = findViewById(R.id.ageTextView);
        weightEditText = findViewById(R.id.weightData);
        heightEditText = findViewById(R.id.heightData);

        dataCollectionButton = findViewById(R.id.dataCollectionButton);

        //initDatePicker();
        // Open the DatePicker when the button is clicked
        //birthdatePickerButton.setOnClickListener(v -> openDatePicker(v));

        // Gender spinner
        String[] genderOptions = {
                "Select an option",  // Default option
                "Female",
                "Male"
        };

        // Set up ArrayAdapter
        ArrayAdapter<String> adapter = new ArrayAdapter<>(DataCollection.this, android.R.layout.simple_spinner_item, genderOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderSpinner.setAdapter(adapter);

        // Set default selection to "Select an option"
        genderSpinner.setSelection(0);

        // Handle item selection
        genderSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    // Prompt user to select a valid option
                    Toast.makeText(getApplicationContext(), "Please select a gender", Toast.LENGTH_SHORT).show();
                } else {
                    gender = genderOptions[position].trim();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void buttonPressed(){

        dataCollectionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String patientIDcode = nameEditText.getText().toString().trim();
                final String patientID = "IJN" + patientIDcode;
                //final String email = emailEditText.getText().toString().trim();
                final String contactNo = contactNoEditText.getText().toString().trim();
                final String passportIC = passportICEditText.getText().toString().trim();
                final String height_m = heightEditText.getText().toString().trim();
                final String weight_kg = weightEditText.getText().toString().trim();
                final String addressline = addressDataEditText.getText().toString().trim();
                final String poscode = poscodeDataEditText.getText().toString().trim();
                final String state = stateDataEditText.getText().toString().trim();
                final String country = countryDataEditText.getText().toString().trim();

                // FIXED: Get birthday from EditText fields instead of DatePicker button
                final String birthday = getBirthdateString(); // Gets DDMMYYYY format
                final String age = ageTextview.getText().toString().trim();

                Log.d("Buttons", "Data Collection button tapped");


//                if (TextUtils.isEmpty(email)){
//                    emailEditText.setError("Email is required");
//                    return;
//                }
//                if (TextUtils.isEmpty(contactNo)){
//                    contactNoEditText.setError("Contact Number is required");
//                    return;
//                }
//                if (TextUtils.isEmpty(passportIC)){
//                    passportICEditText.setError("Passport/IC No. is required");
//                    return;
//                }
//                if (TextUtils.isEmpty(addressline)){
//                    addressDataEditText.setError("Address line is required");
//                    return;
//                }
//                if (TextUtils.isEmpty(poscode)){
//                    poscodeDataEditText.setError("Postal Code is required");
//                    return;
//                }
//                if (TextUtils.isEmpty(state)){
//                    stateDataEditText.setError("State is required");
//                    return;
//                }
//                if (TextUtils.isEmpty(country)){
//                    countryDataEditText.setError("Country is required");
//                    return;
//                }
//                if (TextUtils.isEmpty(weight_kg)){
//                    weightEditText.setError("Weight is required");
//                    return;
//                }
//                if (TextUtils.isEmpty(height_m)){
//                    heightEditText.setError("Height is required");
//                    return;
//                }
//                try {
//                    float heightValue = Float.parseFloat(height_m);
//                    if (heightValue <= 0 || heightValue > 3) {
//                        heightEditText.setError("Enter a valid height in meters (e.g., 1.75)");
//                        return;
//                    }
//                } catch (NumberFormatException e) {
//                    heightEditText.setError("Height must be a number in meters (e.g., 1.75)");
//                    return;
//                }
                // validating the data with if-else structure
                if (TextUtils.isEmpty(patientIDcode)) {
                    nameEditText.setError("Patient ID is required");
                    return;
                }
                if (gender.isEmpty()) {
                    // Show an error message and return
                    Toast.makeText(DataCollection.this, "Please select gender", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (TextUtils.isEmpty(birthday)) {
                    bdDDEditText.setError("Birth Date is required");
                    bdMMEditText.setError("Birth Month is required");
                    bdYYYYEditText.setError("Birth Year is required");
                    return;
                }
                if (TextUtils.isEmpty(age)) {
                    Toast.makeText(DataCollection.this, "Please enter a valid birthdate to calculate age", Toast.LENGTH_SHORT).show();
                    return;
                }
                    // All validations passed - enable button and proceed

                    // Join addressline
                    String residentAddress = addressline + ", " + poscode + " " + state + ", " + country;

                    String createTime = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                    sharedTimestamp = createTime + "-" + patientID;

                    // local store
                    File downloadDirectory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                    String RehabTrackDir = downloadDirectory + "/RehabTrack/";
                    patientDir = new File(RehabTrackDir, patientID);
                    Log.d(TAG, "Created directory: " + patientDir.getAbsolutePath());

                    // Check if the directory exists or create it
                    if (!patientDir.exists()) {
                        if (!patientDir.mkdirs()) {
                            Log.e(TAG, "Failed to create Download directory: " + patientDir.getAbsolutePath());
                            return;
                        }
                    }

                    // sending patient profile data to firestore
                    firestoreDB.saveToIJNData(patientID, email, contactNo, passportIC, height_m,
                            weight_kg, residentAddress, birthday, age, gender, sharedTimestamp);

                    // start new 6MWT analysis page
                    Intent analysisIntent = new Intent(getApplicationContext(), analysisActivity.class);

                    // pass data to intent
                    analysisIntent.putExtra("name", patientID);
                    analysisIntent.putExtra("email", email);
                    analysisIntent.putExtra("passport", passportIC);
                    analysisIntent.putExtra("weight", weight_kg);
                    analysisIntent.putExtra("height", height_m);
                    analysisIntent.putExtra("phoneNumber", contactNo);
                    analysisIntent.putExtra("age", age);
                    analysisIntent.putExtra("gender", gender);
                    analysisIntent.putExtra("address", residentAddress);
                    analysisIntent.putExtra("Shared Timestamp", sharedTimestamp);

                    // LOG
                    Log.d("Data_Collection", "Name: " + patientID);
                    Log.d("Data_Collection", "Email: " + email);
                    Log.d("Data_Collection", "Passport/IC: " + passportIC);
                    Log.d("Data_Collection", "Weight (kg): " + weight_kg);
                    Log.d("Data_Collection", "Height (m): " + height_m);
                    Log.d("Data_Collection", "Phone Number: " + contactNo);
                    Log.d("Data_Collection", "Age: " + age);
                    Log.d("Data_Collection", "Gender: " + gender);
                    Log.d("Data_Collection", "Address: " + residentAddress);
                    Log.d("Data_Collection", "Birthday: " + birthday);
                    Log.d("Data_Collection", "Shared Timestamp: " + sharedTimestamp);

                    SharedPreferences.Editor editor;
                    editor = getSharedPreferences("analysisStatusKey", MODE_PRIVATE).edit();
                    editor.putInt("analysisStatusKey", 1);
                    editor.apply();

                    SharedPreferences.Editor firstTimeKeyeditor =
                            getSharedPreferences("firstTimeKey", MODE_PRIVATE).edit();
                    firstTimeKeyeditor.putInt("firstTimeKey", 0);
                    firstTimeKeyeditor.commit();

                    startActivity(analysisIntent);

            }
        });
    }

    // Method to setup TextWatchers for auto age calculation
    private void setupBirthdateWatchers() {
        TextWatcher birthdateWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                calculateAndDisplayAge();
            }
        };

        bdDDEditText.addTextChangedListener(birthdateWatcher);
        bdMMEditText.addTextChangedListener(birthdateWatcher);
        bdYYYYEditText.addTextChangedListener(birthdateWatcher);
        buttonPressed();
    }

    // Method to calculate and display age from EditText fields
    private void calculateAndDisplayAge() {
        try {
            String day = bdDDEditText.getText().toString().trim();
            String month = bdMMEditText.getText().toString().trim();
            String year = bdYYYYEditText.getText().toString().trim();

            // Check if all fields have input
            if (!day.isEmpty() && !month.isEmpty() && !year.isEmpty()) {
                int dayInt = Integer.parseInt(day);
                int monthInt = Integer.parseInt(month);
                int yearInt = Integer.parseInt(year);

                // Basic validation
                if (dayInt >= 1 && dayInt <= 31 &&
                        monthInt >= 1 && monthInt <= 12 &&
                        yearInt >= 1900 && yearInt <= LocalDate.now().getYear()) {

                    // Calculate age
                    age = calculateAge(yearInt, monthInt, dayInt);
                    ageTextview.setText(Integer.toString(age));
                } else {
                    ageTextview.setText("");
                }
            } else {
                ageTextview.setText("");
            }
        } catch (NumberFormatException e) {
            ageTextview.setText("");
        }
    }

    // Calculate age method
    private int calculateAge(int year, int month, int day) {
        Calendar today = Calendar.getInstance();
        int currentYear = today.get(Calendar.YEAR);
        int currentMonth = today.get(Calendar.MONTH) + 1;
        int currentDay = today.get(Calendar.DAY_OF_MONTH);

        int age = currentYear - year;

        // Adjust age if the current date is before the birthday
        if (currentMonth < month || (currentMonth == month && currentDay < day)) {
            age--;
        }

        return age;
    }

    // Method to get birthdate in DDMMYYYY format for database storage
    private String getBirthdateString() {
        try {
            String day = bdDDEditText.getText().toString().trim();
            String month = bdMMEditText.getText().toString().trim();
            String year = bdYYYYEditText.getText().toString().trim();

            if (day.isEmpty() || month.isEmpty() || year.isEmpty()) {
                return "";
            }

            int dayInt = Integer.parseInt(day);
            int monthInt = Integer.parseInt(month);
            int yearInt = Integer.parseInt(year);

            // Basic validation
            if (dayInt < 1 || dayInt > 31 ||
                    monthInt < 1 || monthInt > 12 ||
                    yearInt < 1900 || yearInt > LocalDate.now().getYear()) {
                return "";
            }

            // Format with leading zeros
            String formattedDay = String.format("%02d", dayInt);
            String formattedMonth = String.format("%02d", monthInt);
            String formattedYear = String.format("%04d", yearInt);

            return formattedDay + formattedMonth + formattedYear;

        } catch (NumberFormatException e) {
            return "";
        }
    }

    // Method to set birthdate from DDMMYYYY string (for loading from database)
    private void setBirthdateFromString(String birthdateString) {
        if (birthdateString != null && birthdateString.length() == 8) {
            try {
                String day = birthdateString.substring(0, 2);
                String month = birthdateString.substring(2, 4);
                String year = birthdateString.substring(4, 8);

                bdDDEditText.setText(day);
                bdMMEditText.setText(month);
                bdYYYYEditText.setText(year);

                // Age will be calculated automatically by TextWatcher

            } catch (Exception e) {
                Log.e(TAG, "Error setting birthdate from string: " + e.getMessage());
            }
        }
    }

    // Method to get formatted date string for display (DD MMM YYYY)
    private String getFormattedDateString() {
        try {
            String day = bdDDEditText.getText().toString().trim();
            String month = bdMMEditText.getText().toString().trim();
            String year = bdYYYYEditText.getText().toString().trim();

            if (!day.isEmpty() && !month.isEmpty() && !year.isEmpty()) {
                int dayInt = Integer.parseInt(day);
                int monthInt = Integer.parseInt(month);
                int yearInt = Integer.parseInt(year);

                return makeDateString(dayInt, monthInt, yearInt);
            }
            return "";

        } catch (NumberFormatException e) {
            return "";
        }
    }

    // Helper method to format date string
    private String makeDateString(int day, int month, int year) {
        return day + " " + getMonthFormat(month) + " " + year;
    }

    // Helper method to get month abbreviation
    private String getMonthFormat(int month) {
        if(month == 1) return "JAN";
        if(month == 2) return "FEB";
        if(month == 3) return "MAR";
        if(month == 4) return "APR";
        if(month == 5) return "MAY";
        if(month == 6) return "JUN";
        if(month == 7) return "JUL";
        if(month == 8) return "AUG";
        if(month == 9) return "SEP";
        if(month == 10) return "OCT";
        if(month == 11) return "NOV";
        if(month == 12) return "DEC";
        return "JAN"; // default
    }

    // REMOVED: Old DatePicker methods are commented out since you're using EditText fields
    /*
    private void initDatePicker() {
        // This method is no longer needed since we're using EditText fields
    }

    public void openDatePicker(View view) {
        // This method is no longer needed since we're using EditText fields
    }
    */
}