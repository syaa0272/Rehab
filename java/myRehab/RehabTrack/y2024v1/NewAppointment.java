package myRehab.RehabTrack.y2024v1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import myRehab.RehabTrack.y2024v1.appointments.PatientHealthDetails;
import myRehab.RehabTrack.y2024v1.appointments.bookAppointments;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NewAppointment extends AppCompatActivity {

    String name = "";
    String email = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "";
    String phoneNumber = "", address = "", gender = "" , age = "";
    String passport = "", bookingDate = "", bookingTime = "", selectedClinician = "";
    String condition = "", bookingMethod ="", currentDateString ="", targetDistance ="";


    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_appointment);

        BottomNavigationView bottomNavigationView;
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.appointment);

        //to receive data from dashboard.java
        Intent NewAppointmentIntent = getIntent();

        name = NewAppointmentIntent.getStringExtra("name");
        email = NewAppointmentIntent.getStringExtra("email");
        phoneNumber = NewAppointmentIntent.getStringExtra("phoneNumber");
        passport = NewAppointmentIntent.getStringExtra("passport");
        selectedClinician = NewAppointmentIntent.getStringExtra("selectedClinician");
        bookingDate = NewAppointmentIntent.getStringExtra("bookingDate");
        bookingTime = NewAppointmentIntent.getStringExtra("bookingTime");
        weight = NewAppointmentIntent.getStringExtra("weight");
        height = NewAppointmentIntent.getStringExtra("height");
        age = NewAppointmentIntent.getStringExtra("age");
        username = NewAppointmentIntent.getStringExtra("username");
        password = NewAppointmentIntent.getStringExtra("password");
        address = NewAppointmentIntent.getStringExtra("address");
        gender = NewAppointmentIntent.getStringExtra("gender");
        targetDistance = NewAppointmentIntent.getStringExtra("targetDistance");


        Log.d("New Appointment Receive", "Name: " + name);
        Log.d("New Appointment Receive", "Email: " + email);
        Log.d("New Appointment Receive", "Username: " + username);
        Log.d("New Appointment Receive", "Password: " + password);
        Log.d("New Appointment Receive", "phoneNumber: " + phoneNumber);
        Log.d("New Appointment Receive", "Passport: " + passport);
        Log.d("New Appointment Receive", "weight: " + weight);
        Log.d("New Appointment Receive", "Height: " + height);
        Log.d("New Appointment Receive", "bookingDate: " + bookingDate);
        Log.d("New Appointment Receive", "selectedClinician: " + selectedClinician);
        Log.d("New Appointment Receive", "Address: " + address );
        Log.d("New Appointment Receive", "Gender: " + gender );
        Log.d("New Appointment Receive", "targetDistance: " + targetDistance );

       // TextView upcomingAppointmentTextView = findViewById(R.id.upcomingAppointmentTextView);

       // upcomingAppointmentTextView.setText("Your upcoming appointment: " + bookingDate + " " + bookingTime);

        //button that linked to website
        Button linktodashboard = (Button) findViewById(R.id.linktodashboardButton);
        linktodashboard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //to access website/dashboard

                Intent rehabtrackdashboard = new Intent(Intent.ACTION_VIEW);
                rehabtrackdashboard.setData(Uri.parse("https://rehab-track-2a816617bc98.herokuapp.com/"));
                startActivity(rehabtrackdashboard);

            }
        });

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {

            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                switch (item.getItemId()) {
                    case R.id.userprofile:

                        Intent userprofileIntent = new Intent(getApplicationContext(), UserProfile.class);

                        userprofileIntent.putExtra("name", name);
                        userprofileIntent.putExtra("email", email);
                        userprofileIntent.putExtra("passport", passport);
                        userprofileIntent.putExtra("selectedClinician", selectedClinician);
                        userprofileIntent.putExtra("bookingDate", currentDateString);
                        userprofileIntent.putExtra("consultationMethod", bookingMethod);
                        userprofileIntent.putExtra("passport", passport);
                        userprofileIntent.putExtra("healthCondition", condition);
                        userprofileIntent.putExtra("selectedClinician", selectedClinician);
                        userprofileIntent.putExtra("password", password);
                        userprofileIntent.putExtra("username", username);
                        userprofileIntent.putExtra("phoneNumber", phoneNumber);
                        userprofileIntent.putExtra("age", age);
                        userprofileIntent.putExtra("bookingDate", bookingDate);
                        userprofileIntent.putExtra("bookingTime", bookingTime);
                        userprofileIntent.putExtra("gender", gender);
                        userprofileIntent.putExtra("address", address);
                        userprofileIntent.putExtra("weight", weight);
                        userprofileIntent.putExtra("height", height);
                        userprofileIntent.putExtra("targetDistance", targetDistance);

                        startActivity(userprofileIntent);
                        overridePendingTransition(0, 0);
                        return true;

                    case R.id.newhome:

                        Intent dashboardIntent = new Intent(getApplicationContext(), dashboardActivity.class);
                        dashboardIntent.putExtra("name", name);
                        dashboardIntent.putExtra("email", email);
                        dashboardIntent.putExtra("passport", passport);
                        dashboardIntent.putExtra("selectedClinician", selectedClinician);
                        dashboardIntent.putExtra("weight", weight);
                        dashboardIntent.putExtra("height", height);
                        dashboardIntent.putExtra("consultationMethod", bookingMethod);
                        dashboardIntent.putExtra("passport", passport);
                        dashboardIntent.putExtra("healthCondition", condition);
                        dashboardIntent.putExtra("selectedClinician", selectedClinician);
                        dashboardIntent.putExtra("password", password);
                        dashboardIntent.putExtra("username", username);
                        dashboardIntent.putExtra("phoneNumber", phoneNumber);
                        dashboardIntent.putExtra("age", age);
                        dashboardIntent.putExtra("bookingDate", bookingDate);
                        dashboardIntent.putExtra("bookingTime", bookingTime);
                        dashboardIntent.putExtra("gender", gender);
                        dashboardIntent.putExtra("address", address);
                        dashboardIntent.putExtra("targetDistance", targetDistance);

                        startActivity(dashboardIntent);
                        overridePendingTransition(0, 0);
                        return true;

                    case R.id.appointment:

                        return true;

                    case R.id.healthinfo:

                        Intent HealthInfoIntent = new Intent(getApplicationContext(), HealthInfo.class);
                        HealthInfoIntent.putExtra("name", name);
                        HealthInfoIntent.putExtra("email", email);
                        HealthInfoIntent.putExtra("passport", passport);
                        HealthInfoIntent.putExtra("selectedClinician", selectedClinician);
                        HealthInfoIntent.putExtra("weight", weight);
                        HealthInfoIntent.putExtra("height", height);
                        HealthInfoIntent.putExtra("consultationMethod", bookingMethod);
                        HealthInfoIntent.putExtra("passport", passport);
                        HealthInfoIntent.putExtra("healthCondition", condition);
                        HealthInfoIntent.putExtra("selectedClinician", selectedClinician);
                        HealthInfoIntent.putExtra("password", password);
                        HealthInfoIntent.putExtra("username", username);
                        HealthInfoIntent.putExtra("phoneNumber", phoneNumber);
                        HealthInfoIntent.putExtra("age", age);
                        HealthInfoIntent.putExtra("bookingDate", bookingDate);
                        HealthInfoIntent.putExtra("bookingTime", bookingTime);
                        HealthInfoIntent.putExtra("gender", gender);
                        HealthInfoIntent.putExtra("address", address);
                        HealthInfoIntent.putExtra("targetDistance", targetDistance);

                        startActivity(HealthInfoIntent);
                        overridePendingTransition(0, 0);
                        return true;
                }
                return false;
            }
        });
    }

    /*public void chooseOption(View view) {

        //send to bookAppointment.java

        Intent bookAppointmentIntent = new Intent(NewAppointment.this, bookAppointments.class);

        switch (view.getId()) {

            case R.id.bookAppointment:

                bookAppointmentIntent.putExtra("name", name);
                bookAppointmentIntent.putExtra("email", email);
                bookAppointmentIntent.putExtra("passport", passport);
                bookAppointmentIntent.putExtra("password", password);
                bookAppointmentIntent.putExtra("username", username);
                bookAppointmentIntent.putExtra("phoneNumber", phoneNumber);
                bookAppointmentIntent.putExtra("age", age);
                bookAppointmentIntent.putExtra("weight", weight);
                bookAppointmentIntent.putExtra("height", height);
                bookAppointmentIntent.putExtra("bookingDate", bookingDate);
                bookAppointmentIntent.putExtra("bookingTime", bookingTime);
                bookAppointmentIntent.putExtra("selectedClinician", selectedClinician);
                bookAppointmentIntent.putExtra("gender", gender);
                bookAppointmentIntent.putExtra("address", address);
                bookAppointmentIntent.putExtra("selectedClinician", selectedClinician);
                bookAppointmentIntent.putExtra("targetDistance", targetDistance);
                startActivity(bookAppointmentIntent);
                break;


        }
    }*/

    public void chooseOption(View view) {


    }
}
