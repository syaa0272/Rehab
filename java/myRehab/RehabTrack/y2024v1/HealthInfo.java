package myRehab.RehabTrack.y2024v1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HealthInfo extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;

    String name = "", email = "", bookingDate = "", bookingTime =""
            , bookingMethod = "", passport = "", selectedClinician = "", condition = "" ;
    String currentDateString = "";
    String phoneNumber = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "";
    String address = "", gender = "", targetDistance ="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_info);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.healthinfo);

        Intent HealthInfoIntent = getIntent();
        name = HealthInfoIntent.getStringExtra("name");
        email = HealthInfoIntent.getStringExtra("email");
        phoneNumber = HealthInfoIntent.getStringExtra("phoneNumber");
        passport = HealthInfoIntent.getStringExtra("passport");
        weight = HealthInfoIntent.getStringExtra("weight");
        height = HealthInfoIntent.getStringExtra("height");
        age = HealthInfoIntent.getStringExtra("age");
        username = HealthInfoIntent.getStringExtra("username");
        password = HealthInfoIntent.getStringExtra("password");
        address = HealthInfoIntent.getStringExtra("address");
        gender = HealthInfoIntent.getStringExtra("gender");
        selectedClinician = HealthInfoIntent.getStringExtra("selectedClinician");
        bookingMethod = HealthInfoIntent.getStringExtra("consultationMethod");
        condition = HealthInfoIntent.getStringExtra("healthCondition");
        bookingDate  = HealthInfoIntent.getStringExtra("bookingDate");
        bookingTime  = HealthInfoIntent.getStringExtra("bookingTime");
        targetDistance  = HealthInfoIntent.getStringExtra("targetDistance");

        Log.d("HealthInfo", "Name: " + name);
        Log.d("HealthInfo", "Email: " + email);
        Log.d("HealthInfo", "Username: " + username);
        Log.d("HealthInfo", "Password: " + password);
        Log.d("HealthInfo", "phoneNumber: " + phoneNumber);
        Log.d("HealthInfo", "Passport: " + passport);
        Log.d("HealthInfo", "weight: " + weight);
        Log.d("HealthInfo", "Height: " + height);
        Log.d("HealthInfo", "bookingDate: " + bookingDate);
        Log.d("HealthInfo", "bookingTime: " + bookingTime);
        Log.d("HealthInfo", "selectedClinician: " + selectedClinician);
        Log.d("HealthInfo", "Address: " + address );
        Log.d("HealthInfo", "Gender: " + gender );
        Log.d("HealthInfo", "Age: " + age );
        Log.d("HealthInfo", "targetDistance: " + targetDistance );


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
                        userprofileIntent.putExtra("consultationMethod", bookingMethod);
                        userprofileIntent.putExtra("passport", passport);
                        userprofileIntent.putExtra("healthCondition", condition);
                        userprofileIntent.putExtra("selectedClinician", selectedClinician);
                        userprofileIntent.putExtra("password", password);
                        userprofileIntent.putExtra("username", username);
                        userprofileIntent.putExtra("phoneNumber", phoneNumber);
                        userprofileIntent.putExtra("age", age);
                        userprofileIntent.putExtra("bookingDate", bookingDate);
                        userprofileIntent.putExtra("gender", gender);
                        userprofileIntent.putExtra("address", address);
                        userprofileIntent.putExtra("weight", weight);
                        userprofileIntent.putExtra("height", height);
                        userprofileIntent.putExtra("targetDistance", targetDistance);
                        userprofileIntent.putExtra("bookingTime", bookingTime);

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
                        dashboardIntent.putExtra("gender", gender);
                        dashboardIntent.putExtra("address", address);
                        dashboardIntent.putExtra("targetDistance", targetDistance);
                        dashboardIntent.putExtra("bookingTime", bookingTime);


                        startActivity(dashboardIntent);
                        overridePendingTransition(0, 0);
                        return true;

                    case R.id.appointment:

                        Intent NewAppointmentIntent = new Intent(getApplicationContext(), NewAppointment.class);
                        NewAppointmentIntent.putExtra("name", name);
                        NewAppointmentIntent.putExtra("email", email);
                        NewAppointmentIntent.putExtra("passport", passport);
                        NewAppointmentIntent.putExtra("bookingDate", bookingDate);
                        NewAppointmentIntent.putExtra("bookingTime", bookingTime);
                        NewAppointmentIntent.putExtra("selectedClinician", selectedClinician);
                        NewAppointmentIntent.putExtra("consultationMethod", bookingMethod);
                        NewAppointmentIntent.putExtra("passport", passport);
                        NewAppointmentIntent.putExtra("healthCondition", condition);
                        NewAppointmentIntent.putExtra("selectedClinician", selectedClinician);
                        NewAppointmentIntent.putExtra("password", password);
                        NewAppointmentIntent.putExtra("username", username);
                        NewAppointmentIntent.putExtra("phoneNumber", phoneNumber);
                        NewAppointmentIntent.putExtra("age", age);
                        NewAppointmentIntent.putExtra("bookingDate", bookingDate);
                        NewAppointmentIntent.putExtra("gender", gender);
                        NewAppointmentIntent.putExtra("address", address);
                        NewAppointmentIntent.putExtra("weight", weight);
                        NewAppointmentIntent.putExtra("height", height);
                        NewAppointmentIntent.putExtra("targetDistance", targetDistance);

                        startActivity(NewAppointmentIntent);
                        overridePendingTransition(0, 0);
                        return true;

                    case R.id.healthinfo:

                        return true;
                }
                return false;
            }
        });
    }

    public void chooseOption(View view) {

        Intent howToIntent = new Intent(getApplicationContext(), howToConductActivity.class);
        Intent whatYouNeedToKnowIntent = new Intent(getApplicationContext(), whatYouNeedToKnow.class);
        Intent heartrateInfoIntent = new Intent(getApplicationContext(), HeartRateInfo.class);

        // Controlling switching between different activities from the health info interfaces

        switch (view.getId()) {

            case R.id.howDistanceMeasuredButton:

                // go to How To Conduct Activity // 6MWT

                howToIntent.putExtra("name", name);
                howToIntent.putExtra("email", email);
                howToIntent.putExtra("passport", passport);
                howToIntent.putExtra("bookingDate", bookingDate);
                howToIntent.putExtra("bookingTime", bookingTime);
                howToIntent.putExtra("selectedClinician", selectedClinician);
                howToIntent.putExtra("consultationMethod", bookingMethod);
                howToIntent.putExtra("passport", passport);
                howToIntent.putExtra("healthCondition", condition);
                howToIntent.putExtra("selectedClinician", selectedClinician);
                howToIntent.putExtra("password", password);
                howToIntent.putExtra("username", username);
                howToIntent.putExtra("phoneNumber", phoneNumber);
                howToIntent.putExtra("age", age);
                howToIntent.putExtra("bookingDate", bookingDate);
                howToIntent.putExtra("gender", gender);
                howToIntent.putExtra("address", address);
                howToIntent.putExtra("weight", weight);
                howToIntent.putExtra("height", height);
                howToIntent.putExtra("targetDistance", targetDistance);
                startActivity(howToIntent);
                break;

            case R.id.processButton:
                // go to "What u need to know" Activity

                whatYouNeedToKnowIntent.putExtra("name", name);
                whatYouNeedToKnowIntent.putExtra("email", email);
                whatYouNeedToKnowIntent.putExtra("passport", passport);
                whatYouNeedToKnowIntent.putExtra("bookingDate", bookingDate);
                whatYouNeedToKnowIntent.putExtra("bookingTime", bookingTime);
                whatYouNeedToKnowIntent.putExtra("selectedClinician", selectedClinician);
                whatYouNeedToKnowIntent.putExtra("consultationMethod", bookingMethod);
                whatYouNeedToKnowIntent.putExtra("passport", passport);
                whatYouNeedToKnowIntent.putExtra("healthCondition", condition);
                whatYouNeedToKnowIntent.putExtra("selectedClinician", selectedClinician);
                whatYouNeedToKnowIntent.putExtra("password", password);
                whatYouNeedToKnowIntent.putExtra("username", username);
                whatYouNeedToKnowIntent.putExtra("phoneNumber", phoneNumber);
                whatYouNeedToKnowIntent.putExtra("age", age);
                whatYouNeedToKnowIntent.putExtra("bookingDate", bookingDate);
                whatYouNeedToKnowIntent.putExtra("gender", gender);
                whatYouNeedToKnowIntent.putExtra("address", address);
                whatYouNeedToKnowIntent.putExtra("weight", weight);
                whatYouNeedToKnowIntent.putExtra("height", height);
                whatYouNeedToKnowIntent.putExtra("targetDistance", targetDistance);

                startActivity(whatYouNeedToKnowIntent);
                break;

            case R.id.heartrateInfoButton:
                // go to "Heart Rate Info" Activity

                heartrateInfoIntent.putExtra("name", name);
                heartrateInfoIntent.putExtra("email", email);
                heartrateInfoIntent.putExtra("passport", passport);
                heartrateInfoIntent.putExtra("bookingDate", bookingDate);
                heartrateInfoIntent.putExtra("bookingTime", bookingTime);
                heartrateInfoIntent.putExtra("selectedClinician", selectedClinician);
                heartrateInfoIntent.putExtra("consultationMethod", bookingMethod);
                heartrateInfoIntent.putExtra("passport", passport);
                heartrateInfoIntent.putExtra("healthCondition", condition);
                heartrateInfoIntent.putExtra("selectedClinician", selectedClinician);
                heartrateInfoIntent.putExtra("password", password);
                heartrateInfoIntent.putExtra("username", username);
                heartrateInfoIntent.putExtra("phoneNumber", phoneNumber);
                heartrateInfoIntent.putExtra("age", age);
                heartrateInfoIntent.putExtra("bookingDate", bookingDate);
                heartrateInfoIntent.putExtra("gender", gender);
                heartrateInfoIntent.putExtra("address", address);
                heartrateInfoIntent.putExtra("weight", weight);
                heartrateInfoIntent.putExtra("height", height);
                heartrateInfoIntent.putExtra("targetDistance", targetDistance);
                startActivity(heartrateInfoIntent);
                break;
        }
    }
}