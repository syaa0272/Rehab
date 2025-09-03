package myRehab.RehabTrack.y2024v1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

import myRehab.RehabTrack.y2024v1.HealthInfo;
import myRehab.RehabTrack.y2024v1.NewAppointment;
import myRehab.RehabTrack.y2024v1.UserProfile;
import myRehab.RehabTrack.y2024v1.analysisActivity;
import myRehab.RehabTrack.y2024v1.homeFragment;
import myRehab.RehabTrack.y2024v1.instructionHR_ind;
import myRehab.RehabTrack.y2024v1.instructionsSpO2ind;
import myRehab.RehabTrack.y2024v1.trendanalysis;

public class dashboardActivity extends AppCompatActivity {

    String name = "";
    String email = "";
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance ="";
    int stepsTaken = 0;
    float distanceMeasured = 0f;
    String selectedBorgscaleB4 = "";
    String selectedBorgscaleAfter = "";
    String testConductivityStatus = "";
    int spo2before;
    int spo2after;
    int hrbefore;
    int hrafter;

    String bookingDate = "", bookingTime = "", selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="", currentDateString ="";
    String sharedTimestamp; // TODO-IJN: Shared timestamp patient data collection is created
    SharedPreferences.Editor editor;

    //declare bottom navigation bar
    BottomNavigationView bottomNavigationView;

    Fragment fragment;

    public void chooseOption(View view) {

        // Setting up different Activity Intents
        //  Intent howToIntent = new Intent(getApplicationContext(), howToConductActivity.class);
        Intent analysisIntent = new Intent(getApplicationContext(), DataCollection.class); // Todo: to bypass set it direct to the algorithm class (or change the manifest first lauch page), ltr reset analysisActivity.class
        //Intent whatYouNeedToKnowIntent = new Intent(getApplicationContext(), whatYouNeedToKnow.class);
        // Intent bookAppointment = new Intent("appointments.intent.action.Launch");
        Intent measureSpo2Intent = new Intent(getApplicationContext(), instructionsSpO2ind.class);
        Intent measureHRIntent = new Intent(getApplicationContext(), instructionHR_ind.class);
        Intent trendanalysisIntent = new Intent(getApplicationContext(), trendanalysis.class);

        // Controlling switching between different activities from the dashboard
        switch (view.getId()) {
            case R.id.testButton:
                // pass data to intent
                analysisIntent.putExtra("name", name);
                analysisIntent.putExtra("email", email);
                analysisIntent.putExtra("passport", passport);
                analysisIntent.putExtra("selectedClinician", selectedClinician);
                analysisIntent.putExtra("consultationMethod", bookingMethod);
                analysisIntent.putExtra("passport", passport);
                analysisIntent.putExtra("healthCondition", condition);
                analysisIntent.putExtra("selectedClinician", selectedClinician);
                analysisIntent.putExtra("password", password);
                analysisIntent.putExtra("username", username);
                analysisIntent.putExtra("weight", weight);
                analysisIntent.putExtra("height", height);
                analysisIntent.putExtra("phoneNumber", phoneNumber);
                analysisIntent.putExtra("age", age);
                analysisIntent.putExtra("bookingDate", bookingDate);
                analysisIntent.putExtra("bookingTime", bookingTime);
                analysisIntent.putExtra("gender", gender);
                analysisIntent.putExtra("address", address);
                analysisIntent.putExtra("targetDistance", targetDistance);
                analysisIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created


                // Status key to control UI View at the Analysis Activity
                editor = this.getSharedPreferences("analysisStatusKey", MODE_PRIVATE).edit();
                editor.putInt("analysisStatusKey", 1);
                editor.apply();

                startActivity(analysisIntent);
                break;

//            case R.id.measureSpo2Button:
//
//                measureSpo2Intent.putExtra("name", name);
//                measureSpo2Intent.putExtra("email", email);
//                measureSpo2Intent.putExtra("passport", passport);
//                measureSpo2Intent.putExtra("selectedClinician", selectedClinician);
//                measureSpo2Intent.putExtra("bookingDate", currentDateString);
//                measureSpo2Intent.putExtra("consultationMethod", bookingMethod);
//                measureSpo2Intent.putExtra("passport", passport);
//                measureSpo2Intent.putExtra("healthCondition", condition);
//                measureSpo2Intent.putExtra("selectedClinician", selectedClinician);
//                measureSpo2Intent.putExtra("password", password);
//                measureSpo2Intent.putExtra("username", username);
//                measureSpo2Intent.putExtra("weight", weight);
//                measureSpo2Intent.putExtra("height", height);
//                measureSpo2Intent.putExtra("phoneNumber", phoneNumber);
//                measureSpo2Intent.putExtra("age", age);
//                measureSpo2Intent.putExtra("bookingDate", bookingDate);
//                measureSpo2Intent.putExtra("bookingTime", bookingTime);
//                measureSpo2Intent.putExtra("gender", gender);
//                measureSpo2Intent.putExtra("address", address);
//                measureSpo2Intent.putExtra("targetDistance", targetDistance);
//                measureSpo2Intent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created
//
//                startActivity(measureSpo2Intent);
//
//                Log.d("SEND TO SPO2 IND", "Name: " + name);
//                Log.d("SEND TO SPO2 IND", "Email: " + email);
//
//                break;
//
//            case R.id.measureHRButton:
//
//                measureHRIntent.putExtra("name", name);
//                measureHRIntent.putExtra("email", email);
//                measureHRIntent.putExtra("passport", passport);
//                measureHRIntent.putExtra("selectedClinician", selectedClinician);
//                measureHRIntent.putExtra("consultationMethod", bookingMethod);
//                measureHRIntent.putExtra("passport", passport);
//                measureHRIntent.putExtra("healthCondition", condition);
//                measureHRIntent.putExtra("selectedClinician", selectedClinician);
//                measureHRIntent.putExtra("password", password);
//                measureHRIntent.putExtra("username", username);
//                measureHRIntent.putExtra("weight", weight);
//                measureHRIntent.putExtra("height", height);
//                measureHRIntent.putExtra("phoneNumber", phoneNumber);
//                measureHRIntent.putExtra("age", age);
//                measureHRIntent.putExtra("bookingDate", bookingDate);
//                measureHRIntent.putExtra("bookingTime", bookingTime);
//                measureHRIntent.putExtra("gender", gender);
//                measureHRIntent.putExtra("address", address);
//                measureHRIntent.putExtra("targetDistance", targetDistance);
//                measureHRIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created
//
//                startActivity(measureHRIntent);
//
//                break;
//
//            case R.id.trendanalysisButton:
//
//                trendanalysisIntent.putExtra("name", name);
//                trendanalysisIntent.putExtra("email", email);
//                trendanalysisIntent.putExtra("passport", passport);
//                trendanalysisIntent.putExtra("selectedClinician", selectedClinician);
//                trendanalysisIntent.putExtra("consultationMethod", bookingMethod);
//                trendanalysisIntent.putExtra("passport", passport);
//                trendanalysisIntent.putExtra("healthCondition", condition);
//                trendanalysisIntent.putExtra("selectedClinician", selectedClinician);
//                trendanalysisIntent.putExtra("password", password);
//                trendanalysisIntent.putExtra("username", username);
//                trendanalysisIntent.putExtra("weight", weight);
//                trendanalysisIntent.putExtra("height", height);
//                trendanalysisIntent.putExtra("phoneNumber", phoneNumber);
//                trendanalysisIntent.putExtra("age", age);
//                trendanalysisIntent.putExtra("bookingDate", bookingDate);
//                trendanalysisIntent.putExtra("bookingTime", bookingTime);
//                trendanalysisIntent.putExtra("gender", gender);
//                trendanalysisIntent.putExtra("address", address);
//                trendanalysisIntent.putExtra("targetDistance", targetDistance);
//                trendanalysisIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created
//
//                startActivity(trendanalysisIntent);
//
//                break;
        }
    }

    private static final String TAG = dashboardActivity.class.getSimpleName();
    // ChipNavigationBar bottomNav;
    FragmentManager fragmentManager;
    BottomNavigationView navigationView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.updated_dashboard);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());

        SharedPreferences preferences = getSharedPreferences("testHistory", MODE_PRIVATE);
        bookingDate = preferences.getString("bookingDate", "");
        bookingTime = preferences.getString("bookingTime", "");


        Intent dashboardIntent = getIntent();
        name = dashboardIntent.getStringExtra("name");
        email = dashboardIntent.getStringExtra("email");
        phoneNumber = dashboardIntent.getStringExtra("phoneNumber");
        passport = dashboardIntent.getStringExtra("passport");
        weight = dashboardIntent.getStringExtra("weight");
        height = dashboardIntent.getStringExtra("height");
        age = dashboardIntent.getStringExtra("age");
        username = dashboardIntent.getStringExtra("username");
        password = dashboardIntent.getStringExtra("password");
        address = dashboardIntent.getStringExtra("address");
        gender = dashboardIntent.getStringExtra("gender");
        selectedClinician = dashboardIntent.getStringExtra("selectedClinician");
        bookingMethod = dashboardIntent.getStringExtra("consultationMethod");
        condition = dashboardIntent.getStringExtra("healthCondition");
        bookingDate  = dashboardIntent.getStringExtra("bookingDate");
        bookingTime = dashboardIntent.getStringExtra("bookingTime");
        targetDistance = dashboardIntent.getStringExtra("targetDistance");
        sharedTimestamp = dashboardIntent.getStringExtra("Shared Timestamp"); // TODO-IJN: Shared timestamp patient data collection is created

        Log.d("DASHBOARD", "Name: " + name);
        Log.d("DASHBOARD", "Email: " + email);
        Log.d("DASHBOARD", "Username: " + username);
        Log.d("DASHBOARD", "Password: " + password);
        Log.d("DASHBOARD", "phoneNumber: " + phoneNumber);
        Log.d("DASHBOARD", "Passport: " + passport);
        Log.d("DASHBOARD", "weight: " + weight);
        Log.d("DASHBOARD", "Height: " + height);
        Log.d("DASHBOARD", "bookingDate: " + bookingDate);
        Log.d("DASHBOARD", "bookingTime: " + bookingTime);
        Log.d("DASHBOARD", "selectedClinician: " + selectedClinician);
        Log.d("DASHBOARD", "Address: " + address );
        Log.d("DASHBOARD", "Gender: " + gender );
        Log.d("DASHBOARD", "Age: " + age );
        Log.d("DASHBOARD", "targetdistance: " + targetDistance );
        Log.d("DASHBOARD", "Shared Timestamp"+ sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        Intent QuitTestIntent= getIntent();
        name = QuitTestIntent.getStringExtra("name");
        email = QuitTestIntent.getStringExtra("email");
        phoneNumber = QuitTestIntent.getStringExtra("phoneNumber");
        passport = QuitTestIntent.getStringExtra("passport");
        weight = QuitTestIntent.getStringExtra("weight");
        height = QuitTestIntent.getStringExtra("height");
        age = QuitTestIntent.getStringExtra("age");
        username = QuitTestIntent.getStringExtra("username");
        password = QuitTestIntent.getStringExtra("password");
        address = QuitTestIntent.getStringExtra("address");
        gender = QuitTestIntent.getStringExtra("gender");
        selectedClinician = QuitTestIntent.getStringExtra("selectedClinician");
        bookingMethod = QuitTestIntent.getStringExtra("consultationMethod");
        bookingDate = QuitTestIntent.getStringExtra("bookingDate");
        bookingTime = QuitTestIntent.getStringExtra("bookingTime");
        condition = QuitTestIntent.getStringExtra("healthCondition");
        targetDistance = QuitTestIntent.getStringExtra("targetDistance");
        selectedBorgscaleB4 = QuitTestIntent.getStringExtra("selectedBorgscaleB4");
        selectedBorgscaleAfter = QuitTestIntent.getStringExtra("selectedBorgscaleAfter");
        spo2before = QuitTestIntent.getIntExtra("spo2before", 0); // 0 is the default value if "spo2before" key does not exist
        spo2after = QuitTestIntent.getIntExtra("spo2after", 0);
        hrbefore = QuitTestIntent.getIntExtra("hrbefore", 0); // 0 is the default value if "spo2before" key does not exist
        hrafter = QuitTestIntent.getIntExtra("hrafter", 0);
        distanceMeasured  = QuitTestIntent.getFloatExtra("distanceMeasured", 0);
        stepsTaken = QuitTestIntent.getIntExtra("stepCount", 0);
        testConductivityStatus = QuitTestIntent.getStringExtra("Test Conductivity Status");
        sharedTimestamp = QuitTestIntent.getStringExtra("Shared Timestamp"); // TODO-IJN: Shared timestamp patient data collection is created

        Log.d("Receive from QuitTest", "Name: " + name);
        Log.d("Receive from QuitTest", "Email: " + email);


        //declare to connect all 4 features in the bottom navigation bar

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.newhome);

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {

            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                switch (item.getItemId()) {
                    case R.id.userprofile:

                        // pass data to intent
                        Intent userprofileIntent = new Intent(getApplicationContext(), UserProfile.class);

                        userprofileIntent.putExtra("name", name);
                        userprofileIntent.putExtra("email", email);
                        userprofileIntent.putExtra("passport", passport);
                        userprofileIntent.putExtra("selectedClinician", selectedClinician);
                        userprofileIntent.putExtra("bookingDate", bookingDate);
                        userprofileIntent.putExtra("bookingTime", bookingTime);
                        userprofileIntent.putExtra("consultationMethod", bookingMethod);
                        userprofileIntent.putExtra("passport", passport);
                        userprofileIntent.putExtra("healthCondition", condition);
                        userprofileIntent.putExtra("selectedClinician", selectedClinician);
                        userprofileIntent.putExtra("password", password);
                        userprofileIntent.putExtra("username", username);
                        userprofileIntent.putExtra("weight", weight);
                        userprofileIntent.putExtra("height", height);
                        userprofileIntent.putExtra("phoneNumber", phoneNumber);
                        userprofileIntent.putExtra("age", age);
                        userprofileIntent.putExtra("gender", gender);
                        userprofileIntent.putExtra("address", address);
                        userprofileIntent.putExtra("targetDistance", targetDistance);

                        startActivity(userprofileIntent);
                        overridePendingTransition(0, 0);
                        return true;

                    case R.id.newhome:

                        return true;

                    case R.id.appointment:

                        Intent NewAppointmentIntent = new Intent(getApplicationContext(), NewAppointment.class);
                        NewAppointmentIntent.putExtra("name", name);
                        NewAppointmentIntent.putExtra("email", email);
                        NewAppointmentIntent.putExtra("passport", passport);
                        NewAppointmentIntent.putExtra("selectedClinician", selectedClinician);
                        NewAppointmentIntent.putExtra("consultationMethod", bookingMethod);
                        NewAppointmentIntent.putExtra("healthCondition", condition);
                        NewAppointmentIntent.putExtra("password", password);
                        NewAppointmentIntent.putExtra("username", username);
                        NewAppointmentIntent.putExtra("phoneNumber", phoneNumber);
                        NewAppointmentIntent.putExtra("age", age);
                        NewAppointmentIntent.putExtra("bookingDate", bookingDate);
                        NewAppointmentIntent.putExtra("bookingTime", bookingTime);
                        NewAppointmentIntent.putExtra("weight", weight);
                        NewAppointmentIntent.putExtra("height", height);
                        NewAppointmentIntent.putExtra("gender", gender);
                        NewAppointmentIntent.putExtra("address", address);
                        NewAppointmentIntent.putExtra("targetDistance", targetDistance);

                        startActivity(NewAppointmentIntent);

                        overridePendingTransition(0, 0);
                        return true;

                    case R.id.healthinfo:

                        Intent HealthInfoIntent = new Intent(getApplicationContext(), HealthInfo.class);
                        HealthInfoIntent.putExtra("name", name);
                        HealthInfoIntent.putExtra("email", email);
                        HealthInfoIntent.putExtra("passport", passport);
                        HealthInfoIntent.putExtra("selectedClinician", selectedClinician);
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
                        HealthInfoIntent.putExtra("weight", weight);
                        HealthInfoIntent.putExtra("height", height);
                        HealthInfoIntent.putExtra("targetDistance", targetDistance);

                        startActivity(HealthInfoIntent);

                        overridePendingTransition(0, 0);
                        return true;
                }
                return false;
            }

        });

        if (savedInstanceState == null) {
            fragmentManager = getSupportFragmentManager();
            homeFragment home = new homeFragment();
            fragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, home)
                    .commit();
        }


    }

    private void loadFragment(Fragment fragment){
        // load fragment
        fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }


}