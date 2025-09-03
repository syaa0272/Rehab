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
//import java.util.Date;
//import java.text.SimpleDateFormat;
//import java.util.Locale;
//
//public class instructionmeasurement2 extends AppCompatActivity {
//
//    String name = "";
//    String email = "";
//    int stepsTaken = 0;
//    int rotationCounterValue;
//    float distanceMeasured = 0f;
//    String selectedBorgscaleB4 = "";
//    String testConductivityStatus = "";
//    int spo2before;
//    int hrbefore;
//    String phoneNumber = "";
//    String passport = "";
//    String username = "";
//    String weight= "";
//    String height = "";
//    String password = "", age = "", targetDistance ="";
//    String bookingDate = "", bookingTime= "",selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="";
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_instructionmeasurement2);
//        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
//
//        Button buttonstartHR = this.findViewById(R.id.StartHR);
//
//        // Getting user information passed from previous intent
//        Intent instructionsmeasurement2Intent = getIntent();
//        name = instructionsmeasurement2Intent.getStringExtra("name");
//        email = instructionsmeasurement2Intent.getStringExtra("email");
//        selectedBorgscaleB4 = instructionsmeasurement2Intent.getStringExtra("selectedBorgscaleB4");
//        spo2before = instructionsmeasurement2Intent.getIntExtra("spo2before", 0); // 0 is the default value if "spo2before" key does not exist
//        phoneNumber = instructionsmeasurement2Intent.getStringExtra("phoneNumber");
//        passport = instructionsmeasurement2Intent.getStringExtra("passport");
//        weight = instructionsmeasurement2Intent.getStringExtra("weight");
//        height = instructionsmeasurement2Intent.getStringExtra("height");
//        age = instructionsmeasurement2Intent.getStringExtra("age");
//        username = instructionsmeasurement2Intent.getStringExtra("username");
//        password = instructionsmeasurement2Intent.getStringExtra("password");
//        address = instructionsmeasurement2Intent.getStringExtra("address");
//        gender = instructionsmeasurement2Intent.getStringExtra("gender");
//        selectedClinician = instructionsmeasurement2Intent.getStringExtra("selectedClinician");
//        bookingMethod = instructionsmeasurement2Intent.getStringExtra("consultationMethod");
//        condition = instructionsmeasurement2Intent.getStringExtra("healthCondition");
//        bookingDate  = instructionsmeasurement2Intent.getStringExtra("bookingDate");
//        bookingTime  = instructionsmeasurement2Intent.getStringExtra("bookingTime");
//        targetDistance = instructionsmeasurement2Intent.getStringExtra("targetDistance");
//
//        Log.d("HR INSTRUCTIONS", "Name: " + name);
//        Log.d("HR INSTRUCTIONS", "Email: " + email);
//        Log.d("HR INSTRUCTIONS", "Username: " + username);
//        Log.d("HR INSTRUCTIONS", "Password: " + password);
//        Log.d("HR INSTRUCTIONS", "Passport: " + passport);
//        Log.d("HR INSTRUCTIONS", "weight: " + weight);
//        Log.d("HR INSTRUCTIONS", "bookingDate: " + bookingDate);
//        Log.d("HR INSTRUCTIONS", "bookingTime: " + bookingTime);
//        Log.d("HR INSTRUCTIONS", "selectedClinician: " + selectedClinician);
//        Log.d("HR INSTRUCTIONS", "Address: " + address );
//        Log.d("HR INSTRUCTIONS", "Gender: " + gender );
//        Log.d("HR INSTRUCTIONS", "Age: " + age );
//        Log.d("HR INSTRUCTIONS", "targetdistance: " + targetDistance );
//        Log.d("HR INSTRUCTIONS", "selectedBorgscaleB4: " + selectedBorgscaleB4 );
//        Log.d("HR INSTRUCTIONS", "spo2before: " + spo2before);
//
//        buttonstartHR.setOnClickListener( v-> {
//
//            Intent HRIntent = new Intent(getApplicationContext(), measureheartrate.class);
//            HRIntent.putExtra("name", name);
//            HRIntent.putExtra("email", email);
//            HRIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
//            HRIntent.putExtra("spo2before", spo2before);
//            HRIntent.putExtra("email", email);
//            HRIntent.putExtra("passport", passport);
//            HRIntent.putExtra("healthCondition", condition);
//            HRIntent.putExtra("selectedClinician", selectedClinician);
//            HRIntent.putExtra("username", username);
//            HRIntent.putExtra("phoneNumber", phoneNumber);
//            HRIntent.putExtra("age", age);
//            HRIntent.putExtra("bookingDate", bookingDate);
//            HRIntent.putExtra("bookingTime", bookingTime);
//            HRIntent.putExtra("height", height);
//            HRIntent.putExtra("gender", gender);
//            HRIntent.putExtra("address", address);
//            HRIntent.putExtra("targetDistance", targetDistance);
//
//            startActivity(HRIntent);
//            finish();
//        });
//
//
//    }
//
//    public void backButton(View view) {
//
//        super.onBackPressed();
//
//        Intent OxygenCalculateIntent = new Intent( instructionmeasurement2.this, OxygenCalculate.class);
//        OxygenCalculateIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
//        OxygenCalculateIntent.putExtra("email", email);
//        OxygenCalculateIntent.putExtra("passport", passport);
//        OxygenCalculateIntent.putExtra("healthCondition", condition);
//        OxygenCalculateIntent.putExtra("selectedClinician", selectedClinician);
//        OxygenCalculateIntent.putExtra("username", username);
//        OxygenCalculateIntent.putExtra("phoneNumber", phoneNumber);
//        OxygenCalculateIntent.putExtra("age", age);
//        OxygenCalculateIntent.putExtra("bookingDate", bookingDate);
//        OxygenCalculateIntent.putExtra("bookingTime", bookingTime);
//        OxygenCalculateIntent.putExtra("height", height);
//        OxygenCalculateIntent.putExtra("gender", gender);
//        OxygenCalculateIntent.putExtra("address", address);
//        OxygenCalculateIntent.putExtra("targetDistance", targetDistance);
//        OxygenCalculateIntent.putExtra("spo2before", spo2before);
//        startActivity(OxygenCalculateIntent);
//        finish();
//    }
//}
//
