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

public class instructionsSpO2ind extends AppCompatActivity {


//    protected void onResume() {
//        super.onResume();
//
//        Calendar expirationDate = Calendar.getInstance();
//        expirationDate.set(2024, 11, 3);  //hardcoded expiration date
//        Calendar t = Calendar.getInstance();  //Calendar with current time/date
//        if (t.compareTo(expirationDate) == 1)
//            finish();
//    }

    String name = "";
    String email = "";
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "", selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="", bookingTime ="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instructions_sp_o2ind);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);

        // why get intent from measure spo2 intent? becuz instruc is before measure rt
        Intent measureSpo2Intent = getIntent();
        name = measureSpo2Intent.getStringExtra("name");
        email = measureSpo2Intent.getStringExtra("email");
        phoneNumber = measureSpo2Intent.getStringExtra("phoneNumber");
        passport = measureSpo2Intent.getStringExtra("passport");
        weight = measureSpo2Intent.getStringExtra("weight");
        height = measureSpo2Intent.getStringExtra("height");
        age = measureSpo2Intent.getStringExtra("age");
        username = measureSpo2Intent.getStringExtra("username");
        password = measureSpo2Intent.getStringExtra("password");
        address = measureSpo2Intent.getStringExtra("address");
        gender = measureSpo2Intent.getStringExtra("gender");
        selectedClinician = measureSpo2Intent.getStringExtra("selectedClinician");
        bookingMethod = measureSpo2Intent.getStringExtra("consultationMethod");
        condition = measureSpo2Intent.getStringExtra("healthCondition");
        bookingDate  = measureSpo2Intent.getStringExtra("bookingDate");
        bookingTime  = measureSpo2Intent.getStringExtra("bookingTime");
        targetDistance = measureSpo2Intent.getStringExtra("targetDistance");

        Log.d("SPO2 IND INSTRUCTIONS", "Username: " + username);
        Log.d("SPO2 IND INSTRUCTIONS", "Password: " + password);
        Log.d("SPO2 IND INSTRUCTIONS", "phoneNumber: " + phoneNumber);
        Log.d("SPO2 IND INSTRUCTIONS", "Passport: " + passport);
        Log.d("SPO2 IND INSTRUCTIONS", "weight: " + weight);
        Log.d("SPO2 IND INSTRUCTIONS", "Height: " + height);
        Log.d("SPO2 IND INSTRUCTIONS", "bookingDate: " + bookingDate);
        Log.d("SPO2 IND INSTRUCTIONS", "selectedClinician: " + selectedClinician);
        Log.d("SPO2 IND INSTRUCTIONS", "Address: " + address );
        Log.d("SPO2 IND INSTRUCTIONS", "Gender: " + gender );
        Log.d("SPO2 IND INSTRUCTIONS", "Age: " + age );
        Log.d("SPO2 IND INSTRUCTIONS", "targetdistance: " + targetDistance );

        Log.d("SPO2 IND INSTRUCTIONS", "Name: " + name);
        Log.d("SPO2 IND INSTRUCTIONS", "Email: " + email);

        Button actionWrk = this.findViewById(R.id.StartVS);

        actionWrk.setOnClickListener( v-> {

            Intent instrucspo2indIntent = new Intent(v.getContext(), measurespo2individual.class);

            instrucspo2indIntent.putExtra("name", name);
            instrucspo2indIntent.putExtra("email", email);
            instrucspo2indIntent.putExtra("passport", passport);
            instrucspo2indIntent.putExtra("selectedClinician", selectedClinician);
            instrucspo2indIntent.putExtra("consultationMethod", bookingMethod);
            instrucspo2indIntent.putExtra("healthCondition", condition);
            instrucspo2indIntent.putExtra("selectedClinician", selectedClinician);
            instrucspo2indIntent.putExtra("password", password);
            instrucspo2indIntent.putExtra("username", username);
            instrucspo2indIntent.putExtra("phoneNumber", phoneNumber);
            instrucspo2indIntent.putExtra("age", age);
            instrucspo2indIntent.putExtra("bookingDate", bookingDate);
            instrucspo2indIntent.putExtra("bookingTime", bookingTime);
            instrucspo2indIntent.putExtra("weight", weight);
            instrucspo2indIntent.putExtra("height", height);
            instrucspo2indIntent.putExtra("address", address);
            instrucspo2indIntent.putExtra("targetDistance", targetDistance);
            instrucspo2indIntent.putExtra("gender", gender);

            startActivity(instrucspo2indIntent);
            finish();
        });

    }

    public void backButton(View view) {

        super.onBackPressed();

        Intent dashboardIntent = new Intent( instructionsSpO2ind.this, dashboardActivity.class);
        dashboardIntent.putExtra("name", name);
        dashboardIntent.putExtra("email", email);
        dashboardIntent.putExtra("passport", passport);
        dashboardIntent.putExtra("selectedClinician", selectedClinician);
        dashboardIntent.putExtra("consultationMethod", bookingMethod);
        dashboardIntent.putExtra("healthCondition", condition);
        dashboardIntent.putExtra("selectedClinician", selectedClinician);
        dashboardIntent.putExtra("password", password);
        dashboardIntent.putExtra("username", username);
        dashboardIntent.putExtra("phoneNumber", phoneNumber);
        dashboardIntent.putExtra("age", age);
        dashboardIntent.putExtra("bookingDate", bookingDate);
        dashboardIntent.putExtra("bookingTime", bookingTime);
        dashboardIntent.putExtra("weight", weight);
        dashboardIntent.putExtra("height", height);
        dashboardIntent.putExtra("address", address);
        dashboardIntent.putExtra("targetDistance", targetDistance);
        dashboardIntent.putExtra("gender", gender);
        startActivity(dashboardIntent);
        finish();
    }
}

