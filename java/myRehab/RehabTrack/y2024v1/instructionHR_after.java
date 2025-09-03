//package myRehab.RehabTrack.y2024v1;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.util.Log;
//import android.view.View;
//import android.view.WindowManager;
//import android.widget.Button;
//import android.Manifest;
//import android.annotation.SuppressLint;
//import android.app.Activity;
//import android.content.Intent;
//import android.content.pm.PackageManager;
//import android.graphics.SurfaceTexture;
//import android.os.Bundle;
//import com.google.android.material.snackbar.Snackbar;
//
//import java.util.Calendar;
//import java.util.Date;
//import java.text.SimpleDateFormat;
//import java.util.Locale;
//
//public class instructionHR_after extends AppCompatActivity {
//
//
//
//    String name = "";
//    String email = "";
//    int stepsTaken = 0;
//    int rotationCounterValue;
//    float distanceMeasured = 0f;
//    String selectedBorgscaleB4 = "";
//    String selectedBorgscaleAfter = "";
//    String testConductivityStatus = "";
//    int spo2before;
//    int spo2after;
//    int hrbefore;
//    String phoneNumber = "";
//    String passport = "";
//    String username = "";
//    String weight= "";
//    String height = "";
//    String password = "", age = "", targetDistance ="";
//    String bookingDate = "", bookingTime ="", selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="";
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_instruction_hr_after);
//        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
//
//        Button buttonstartHR = this.findViewById(R.id.StartHR);
//
//        // Getting user information passed from resultSpo2_after.calss
//        Intent resultSpo2AfterIntent = getIntent();
//        name = resultSpo2AfterIntent.getStringExtra("name");
//        email = resultSpo2AfterIntent.getStringExtra("email");
//        selectedBorgscaleB4 = resultSpo2AfterIntent.getStringExtra("selectedBorgscaleB4");
//        selectedBorgscaleAfter = resultSpo2AfterIntent.getStringExtra("selectedBorgscaleAfter");
//        spo2before = resultSpo2AfterIntent.getIntExtra("spo2before", 0); // 0 is the default value if "spo2before" key does not exist
//        spo2after = resultSpo2AfterIntent.getIntExtra("spo2after", 0);
//        hrbefore = resultSpo2AfterIntent.getIntExtra("hrbefore", 0); // 0 is the default value if "spo2before" key does not exist
//        distanceMeasured  = resultSpo2AfterIntent.getFloatExtra("distanceMeasured", 0);
//        stepsTaken = resultSpo2AfterIntent.getIntExtra("stepCount", 0);
//        testConductivityStatus = resultSpo2AfterIntent.getStringExtra("Test Conductivity Status");
//        bookingTime = resultSpo2AfterIntent.getStringExtra("bookingTime");
//
//        phoneNumber = resultSpo2AfterIntent.getStringExtra("phoneNumber");
//        passport = resultSpo2AfterIntent.getStringExtra("passport");
//        weight = resultSpo2AfterIntent.getStringExtra("weight");
//        height = resultSpo2AfterIntent.getStringExtra("height");
//        age = resultSpo2AfterIntent.getStringExtra("age");
//        username = resultSpo2AfterIntent.getStringExtra("username");
//        password = resultSpo2AfterIntent.getStringExtra("password");
//        address = resultSpo2AfterIntent.getStringExtra("address");
//        gender = resultSpo2AfterIntent.getStringExtra("gender");
//        selectedClinician = resultSpo2AfterIntent.getStringExtra("selectedClinician");
//        bookingMethod = resultSpo2AfterIntent.getStringExtra("consultationMethod");
//        condition = resultSpo2AfterIntent.getStringExtra("healthCondition");
//        bookingDate  = resultSpo2AfterIntent.getStringExtra("bookingDate");
//        targetDistance = resultSpo2AfterIntent.getStringExtra("targetDistance");
//
//        Log.d("Inst. HR After", "Username: " + username);
//        Log.d("Inst. HR  After", "Password: " + password);
//        Log.d("Inst. HR  Aftert", "phoneNumber: " + phoneNumber);
//        Log.d("Inst. HR  After", "Passport: " + passport);
//        Log.d("Inst. HR  After", "weight: " + weight);
//        Log.d("Inst. HR  After", "Height: " + height);
//        Log.d("Inst. HR  After", "bookingDate: " + bookingDate);
//        Log.d("Inst. HR  After", "bookingTime: " + bookingTime);
//        Log.d("Inst. HR  After", "selectedClinician: " + selectedClinician);
//        Log.d("Inst. HR  After", "Address: " + address );
//        Log.d("Inst. HR  After", "Gender: " + gender );
//        Log.d("Inst. HR  After", "Age: " + age );
//        Log.d("Inst. HR  After", "targetdistance: " + targetDistance );
//
//        Log.d("Inst. HR After", "Name: " + name);
//        Log.d("Inst. HR After", "Email: " + email);
//        Log.d("Inst. HR After", "Borg scale B4: " + selectedBorgscaleB4);
//        Log.d("Inst. HR After", "Borg scale After: " + selectedBorgscaleAfter);
//        Log.d("Inst. HR After", "spo2before: " + spo2before);
//        Log.d("Inst. HR After", "spo2after: " + spo2after);
//        Log.d("Inst. HR After", "hrbefore: " + hrbefore);
//        Log.d("Inst. HR After", "Distance: " + distanceMeasured );
//        Log.d("Inst. HR After", "Total Steps Taken: " + stepsTaken);
//        Log.d("Inst. HR After", "Test Conductivity Status: " + testConductivityStatus);
//
//        buttonstartHR.setOnClickListener( v-> {
//
//            //send data to measureHR_after.class
//            Intent measureHRAfterIntent = new Intent(getApplicationContext(), measureHR_after.class);
//
//            measureHRAfterIntent.putExtra("name", name);
//            measureHRAfterIntent.putExtra("email", email);
//            measureHRAfterIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
//            measureHRAfterIntent.putExtra("selectedBorgscaleAfter", selectedBorgscaleAfter);
//            measureHRAfterIntent.putExtra("spo2after", spo2after);
//            measureHRAfterIntent.putExtra("spo2before", spo2before);
//            measureHRAfterIntent.putExtra("hrbefore", hrbefore);
//            measureHRAfterIntent.putExtra("distanceMeasured", distanceMeasured);
//            measureHRAfterIntent.putExtra("Test Conductivity Status", testConductivityStatus);
//            measureHRAfterIntent.putExtra("stepCount", stepsTaken);
//            measureHRAfterIntent.putExtra("passport", passport);
//            measureHRAfterIntent.putExtra("selectedClinician", selectedClinician);
//            measureHRAfterIntent.putExtra("consultationMethod", bookingMethod);
//            measureHRAfterIntent.putExtra("healthCondition", condition);
//            measureHRAfterIntent.putExtra("selectedClinician", selectedClinician);
//            measureHRAfterIntent.putExtra("password", password);
//            measureHRAfterIntent.putExtra("username", username);
//            measureHRAfterIntent.putExtra("phoneNumber", phoneNumber);
//            measureHRAfterIntent.putExtra("age", age);
//            measureHRAfterIntent.putExtra("bookingDate", bookingDate);
//            measureHRAfterIntent.putExtra("bookingTime", bookingTime);
//            measureHRAfterIntent.putExtra("weight", weight);
//            measureHRAfterIntent.putExtra("height", height);
//            measureHRAfterIntent.putExtra("address", address);
//            measureHRAfterIntent.putExtra("targetDistance", targetDistance);
//
//            startActivity(measureHRAfterIntent);
//            finish();
//        });
//
//    }
//
//    public void backButton(View view) {
//
//        Intent Spo2AfterIntent = new Intent(instructionHR_after.this, resultSpo2_after.class);
//
//        super.onBackPressed();
//        Spo2AfterIntent.putExtra("name", name);
//        Spo2AfterIntent.putExtra("email", email);
//        Spo2AfterIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
//        Spo2AfterIntent.putExtra("spo2before", spo2before);
//        Spo2AfterIntent.putExtra("spo2after", spo2after);
//        Spo2AfterIntent.putExtra("hrbefore", hrbefore);
//        Spo2AfterIntent.putExtra("distanceMeasured", distanceMeasured);
//        Spo2AfterIntent.putExtra("Test Conductivity Status", testConductivityStatus);
//        Spo2AfterIntent.putExtra("stepCount", stepsTaken);
//        Spo2AfterIntent.putExtra("passport", passport);
//        Spo2AfterIntent.putExtra("selectedClinician", selectedClinician);
//        Spo2AfterIntent.putExtra("consultationMethod", bookingMethod);
//        Spo2AfterIntent.putExtra("healthCondition", condition);
//        Spo2AfterIntent.putExtra("selectedClinician", selectedClinician);
//        Spo2AfterIntent.putExtra("password", password);
//        Spo2AfterIntent.putExtra("username", username);
//        Spo2AfterIntent.putExtra("phoneNumber", phoneNumber);
//        Spo2AfterIntent.putExtra("age", age);
//        Spo2AfterIntent.putExtra("bookingDate", bookingDate);
//        Spo2AfterIntent.putExtra("bookingTime", bookingTime);
//
//        Spo2AfterIntent.putExtra("weight", weight);
//        Spo2AfterIntent.putExtra("height", height);
//        Spo2AfterIntent.putExtra("address", address);
//        Spo2AfterIntent.putExtra("targetDistance", targetDistance);
//        startActivity(Spo2AfterIntent);
//        finish();
//    }
//}
//
