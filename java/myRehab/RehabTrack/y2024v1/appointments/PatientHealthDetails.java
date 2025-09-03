package myRehab.RehabTrack.y2024v1.appointments;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;
import android.app.TimePickerDialog;
import android.widget.TimePicker;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;

import myRehab.RehabTrack.y2024v1.dashboardActivity;
import myRehab.RehabTrack.y2024v1.R;

import java.text.DateFormat;
import java.util.Locale;

public class PatientHealthDetails extends AppCompatActivity implements DatePickerDialog.OnDateSetListener {

    String gender = "";
    Button nextButton;
    EditText editTextTextMultiLine;
    TextView maleTextView, femaleTextView, dateTextView, bookingtimeTextView,timeTextView, patientName, patientEmail, patientPassport, nameofSelectedClinician;
    LinearLayout chooseDate;
    String currentDateString = "", name = "", email = "", method = "", passport = "";
    String phoneNumber = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance =" ";
    String bookingDate = "", bookingTime =" ", selectedClinician = "", address = "", condition = "";

    public void closeConsultation(View view){
        startActivity(new Intent(getApplicationContext(), dashboardActivity.class));
        finish();
    }

    public void backButton(View view) {

        super.onBackPressed();

        Intent bookAppointmentIntent = new Intent( PatientHealthDetails.this, bookAppointments.class);
        bookAppointmentIntent.putExtra("name", name);
        bookAppointmentIntent.putExtra("email", email);
        bookAppointmentIntent.putExtra("passport", passport);
        bookAppointmentIntent.putExtra("selectedClinician", selectedClinician);
        bookAppointmentIntent.putExtra("selectedClinician", selectedClinician);
        bookAppointmentIntent.putExtra("username", username);
        bookAppointmentIntent.putExtra("phoneNumber", phoneNumber);
        bookAppointmentIntent.putExtra("age", age);
        bookAppointmentIntent.putExtra("bookingDate", bookingDate);
        bookAppointmentIntent.putExtra("bookingTime", bookingTime);
        bookAppointmentIntent.putExtra("weight", weight);
        bookAppointmentIntent.putExtra("height", height);
        bookAppointmentIntent.putExtra("address", address);
        bookAppointmentIntent.putExtra("targetDistance", targetDistance);

        startActivity(bookAppointmentIntent);
        finish();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_health_details);

        SharedPreferences testHistory = getSharedPreferences("testHistory", MODE_PRIVATE);
        SharedPreferences.Editor editor = testHistory.edit();
        editor.putString("bookingDate", bookingDate);
        editor.putString("bookingTime", bookingTime);
        editor.apply();

        nextButton = findViewById(R.id.nextButton);
        editTextTextMultiLine = findViewById(R.id.editTextTextMultiLine);
        chooseDate = findViewById(R.id.chooseDate);
        patientName = findViewById(R.id.patientName);
        patientEmail = findViewById(R.id.patientEmail);
        patientPassport = findViewById(R.id.patientPassport);
        nameofSelectedClinician = findViewById(R.id.nameofSelectedClinician);
        dateTextView = findViewById(R.id.dateTextView);
        timeTextView = findViewById(R.id.timeTextView);
        bookingtimeTextView = findViewById(R.id.bookingtimeTextView);

        // Getting consultation method.
        Intent patientHealthDetailsIntent = getIntent();

        method = patientHealthDetailsIntent.getStringExtra("method");
        name = patientHealthDetailsIntent.getStringExtra("name");
        email = patientHealthDetailsIntent.getStringExtra("email");
        passport = patientHealthDetailsIntent.getStringExtra("passport");
        phoneNumber = patientHealthDetailsIntent.getStringExtra("phoneNumber");
        selectedClinician = patientHealthDetailsIntent.getStringExtra("selectedClinician");
        currentDateString = patientHealthDetailsIntent.getStringExtra("bookingDate");
        weight = patientHealthDetailsIntent.getStringExtra("weight");
        height = patientHealthDetailsIntent.getStringExtra("height");
        age = patientHealthDetailsIntent.getStringExtra("age");
        username = patientHealthDetailsIntent.getStringExtra("username");
        password = patientHealthDetailsIntent.getStringExtra("password");
        address = patientHealthDetailsIntent.getStringExtra("address");
        gender = patientHealthDetailsIntent.getStringExtra("gender");
        condition = patientHealthDetailsIntent.getStringExtra("healthCondition");
        targetDistance = patientHealthDetailsIntent.getStringExtra("targetDistance");

        Log.d("Patient Health Details Receive", "Name: " + name);
        Log.d("Patient Health Details Receive", "Email: " + email);
        Log.d("Patient Health Details Receive", "Username: " + username);
        Log.d("Patient Health Details Receive", "Password: " + password);
        Log.d("Patient Health Details Receive", "phoneNumber: " + phoneNumber);
        Log.d("Patient Health Details Receive", "Passport: " + passport);
        Log.d("Patient Health Details Receive", "weight: " + weight);
        Log.d("Patient Health Details Receive", "Height: " + height);
        Log.d("Patient Health Details Receive", "bookingDate: " + currentDateString);
        Log.d("Patient Health Details Receive", "selectedClinician: " + selectedClinician);
        Log.d("Patient Health Details Receive", "Address: " + address );
        Log.d("Patient Health Details Receive", "Gender: " + gender );
        Log.d("Patient Health Details Receive", "targetDistance: " + targetDistance );

        patientName.setText(name);
        patientEmail.setText(email);
        patientPassport.setText(passport);
        nameofSelectedClinician.setText(selectedClinician);

        chooseDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogFragment datePicker = new DatePickerFragment();
                datePicker.show(getSupportFragmentManager(), "Date Picker");
            }
        });

        Button chooseTimeButton = findViewById(R.id.chooseTimeButton);
        chooseTimeButton.setOnClickListener(new View.OnClickListener() {
                                                @Override
                                                public void onClick(View v) {
                                                    Calendar currentTime = Calendar.getInstance();
                                                    int hour = currentTime.get(Calendar.HOUR_OF_DAY);
                                                    int minute = currentTime.get(Calendar.MINUTE);

                                                    TimePickerDialog timePickerDialog = new TimePickerDialog(PatientHealthDetails.this, new TimePickerDialog.OnTimeSetListener() {
                                                        @Override
                                                        public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                                                            // Convert the selected hour to 12-hour format

                                                            int hour = hourOfDay % 12;
                                                            String amPm = (hourOfDay >= 12) ? "PM" : "AM";

                                                            // Adjust hour 0 to 12 for 12-hour format
                                                            if (hour == 0) {
                                                                hour = 12;
                                                            }

                                                            // Store the selected time in your bookingTime variable
                                                            bookingTime = String.format(Locale.getDefault(), "%02d:%02d %s", hour, minute, amPm);

                                                            // Update the timeTextView to display the selected time
                                                            bookingtimeTextView.setText(bookingTime);
                                                        }
                                                    },
                                                            hour,
                                                            minute,
                                                            false
                                                    );

                                                    timePickerDialog.show();
                                                }
                                            });

        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String condition = editTextTextMultiLine.getText().toString().trim();

                // Check if a value has been selected
                //already choose clinician & gender during sign up

                if (currentDateString == "" || currentDateString == null){
                    Toast.makeText(PatientHealthDetails.this, "An appointment date is required.", Toast.LENGTH_SHORT).show();
                }

                if (TextUtils.isEmpty(condition)){
                    // if it is true, user have not entered any value
                    editTextTextMultiLine.setError("A brief on your health condition is required.");
                    return;
                }

                // Direct user to summary page & confirmation
                Intent summaryDetailsIntent = new Intent(PatientHealthDetails.this, summaryDetailsConfirmation.class);
                summaryDetailsIntent.putExtra("name", name);
                summaryDetailsIntent.putExtra("email", email);
                summaryDetailsIntent.putExtra("bookingDate", currentDateString);
                summaryDetailsIntent.putExtra("consultationMethod", method);
                summaryDetailsIntent.putExtra("passport", passport);
                summaryDetailsIntent.putExtra("healthCondition", condition);
                summaryDetailsIntent.putExtra("selectedClinician", selectedClinician);
                summaryDetailsIntent.putExtra("password", password);
                summaryDetailsIntent.putExtra("weight", weight);
                summaryDetailsIntent.putExtra("height", height);
                summaryDetailsIntent.putExtra("username", username);
                summaryDetailsIntent.putExtra("phoneNumber", phoneNumber);
                summaryDetailsIntent.putExtra("age", age);
                summaryDetailsIntent.putExtra("gender", gender);
                summaryDetailsIntent.putExtra("address", address);
                summaryDetailsIntent.putExtra("targetDistance", targetDistance);
                summaryDetailsIntent.putExtra("bookingTime", bookingTime);
                startActivity(summaryDetailsIntent);


            }
        });

    }

    @Override
    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.YEAR, year);
        c.set(Calendar.MONTH, month);
        c.set(Calendar.DAY_OF_MONTH, dayOfMonth);

        currentDateString = DateFormat.getDateInstance(DateFormat.FULL).format(c.getTime());

        dateTextView.setText(currentDateString);
    }



}