package myRehab.RehabTrack.y2024v1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.SurfaceTexture;
import android.os.Bundle;
import com.google.android.material.snackbar.Snackbar;

import java.util.Calendar;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class instructionHR_ind extends AppCompatActivity {
    private static final String TAG = "INST. HR INDIVIDUAL";

//    protected void onResume() {
//        super.onResume();
//
//        Calendar expirationDate = Calendar.getInstance();
//        expirationDate.set(2024, 11, 13);  //hardcoded expiration date
//        Calendar t = Calendar.getInstance();  //Calendar with current time/date
//        if (t.compareTo(expirationDate) == 1)
//            finish();
//    }

    String name = "";
    String email = "";
    int stepsTaken = 0;
    int rotationCounterValue;
    float distanceMeasured = 0f;
    String selectedBorgscaleB4 = "";
    String testConductivityStatus = "";
    int spo2before;
    int hrbefore;
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "", bookingTime = "", selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instruction_hr_ind);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());

        Button buttonstartHR = this.findViewById(R.id.StartHR);


        Intent measureHRIntent = getIntent();
        name = measureHRIntent.getStringExtra("name");
        email = measureHRIntent.getStringExtra("email");
        phoneNumber = measureHRIntent.getStringExtra("phoneNumber");
        passport = measureHRIntent.getStringExtra("passport");
        weight = measureHRIntent.getStringExtra("weight");
        height = measureHRIntent.getStringExtra("height");
        age = measureHRIntent.getStringExtra("age");
        username = measureHRIntent.getStringExtra("username");
        password = measureHRIntent.getStringExtra("password");
        address = measureHRIntent.getStringExtra("address");
        gender = measureHRIntent.getStringExtra("gender");
        selectedClinician = measureHRIntent.getStringExtra("selectedClinician");
        bookingMethod = measureHRIntent.getStringExtra("consultationMethod");
        condition = measureHRIntent.getStringExtra("healthCondition");
        bookingDate  = measureHRIntent.getStringExtra("bookingDate");
        bookingTime  = measureHRIntent.getStringExtra("bookingTime");

        targetDistance = measureHRIntent.getStringExtra("targetDistance");

        Log.d(TAG, "Username: " + username);
        Log.d(TAG, "Password: " + password);
        Log.d(TAG, "phoneNumber: " + phoneNumber);
        Log.d(TAG, "Passport: " + passport);
        Log.d(TAG, "weight: " + weight);
        Log.d(TAG, "Height: " + height);
        Log.d(TAG, "bookingDate: " + bookingDate);
        Log.d(TAG, "bookingTime: " + bookingTime);
        Log.d(TAG, "selectedClinician: " + selectedClinician);
        Log.d(TAG, "Address: " + address );
        Log.d(TAG, "Gender: " + gender );
        Log.d(TAG, "Age: " + age );
        Log.d(TAG, "targetdistance: " + targetDistance );

        Log.d(TAG, "Name: " + name);
        Log.d(TAG, "Email: " + email);


        buttonstartHR.setOnClickListener( v-> {

            Intent instrucHRindIntent = new Intent(v.getContext(), measureheartrate_ind.class);

            instrucHRindIntent.putExtra("name", name);
            instrucHRindIntent.putExtra("email", email);
            instrucHRindIntent.putExtra("passport", passport);
            instrucHRindIntent.putExtra("selectedClinician", selectedClinician);
            instrucHRindIntent.putExtra("consultationMethod", bookingMethod);
            instrucHRindIntent.putExtra("healthCondition", condition);
            instrucHRindIntent.putExtra("selectedClinician", selectedClinician);
            instrucHRindIntent.putExtra("password", password);
            instrucHRindIntent.putExtra("username", username);
            instrucHRindIntent.putExtra("phoneNumber", phoneNumber);
            instrucHRindIntent.putExtra("age", age);
            instrucHRindIntent.putExtra("bookingTime", bookingTime);
            instrucHRindIntent.putExtra("gender", gender);
            instrucHRindIntent.putExtra("bookingDate", bookingDate);
            instrucHRindIntent.putExtra("weight", weight);
            instrucHRindIntent.putExtra("height", height);
            instrucHRindIntent.putExtra("address", address);
            instrucHRindIntent.putExtra("targetDistance", targetDistance);

            startActivity(instrucHRindIntent);
            finish();
        });


    }

    public void backButton(View view) {

        super.onBackPressed();

        Intent dashboardIntent = new Intent( instructionHR_ind.this, dashboardActivity.class);

        dashboardIntent.putExtra("name", name);
        dashboardIntent.putExtra("email", email);
        dashboardIntent.putExtra("passport", passport);
        dashboardIntent.putExtra("selectedClinician", selectedClinician);
        dashboardIntent.putExtra("consultationMethod", bookingMethod);

        dashboardIntent.putExtra("healthCondition", condition);
        dashboardIntent.putExtra("selectedClinician", selectedClinician);
        dashboardIntent.putExtra("password", password);
        dashboardIntent.putExtra("username", username);
        dashboardIntent.putExtra("weight", weight);
        dashboardIntent.putExtra("height", height);
        dashboardIntent.putExtra("phoneNumber", phoneNumber);
        dashboardIntent.putExtra("age", age);
        dashboardIntent.putExtra("bookingDate", bookingDate);
        dashboardIntent.putExtra("bookingTime", bookingTime);

        dashboardIntent.putExtra("gender", gender);
        dashboardIntent.putExtra("address", address);
        dashboardIntent.putExtra("targetDistance", targetDistance);
        startActivity(dashboardIntent);
        finish();
    }
}

