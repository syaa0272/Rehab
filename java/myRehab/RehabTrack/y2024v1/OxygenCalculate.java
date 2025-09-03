package myRehab.RehabTrack.y2024v1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class OxygenCalculate extends AppCompatActivity {
    private static final String TAG = "Oxygen Calculate";// LOGGING

    String name = "";
    String email = "";
    int stepsTaken = 0;
    int rotationCounterValue;
    float distanceMeasured = 0f;
    String selectedBorgscaleB4 = "";
    String testConductivityStatus = "";
    int spo2before = 0;
    int hrbefore = 0;
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "", bookingTime = "",selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="";
    String sharedTimestamp; // TODO-IJN: Shared timestamp patient data collection is created



    private String Date;
    DateFormat df = new SimpleDateFormat ( "MM/dd/yyyy HH:mm:ss");
    java.util.Date today = Calendar.getInstance().getTime();

    FirestoreDatabase firestoreDatabase;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // rmb to start with setContentView
        setContentView(R.layout.activity_oxygen_calculate);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());

        Date = df.format(today);
        //spo2 value shown
        TextView Ro2 = this.findViewById(R.id.o2r);
        TextView Rbpmbefore = this.findViewById(R.id.bpmbeforesc);

        Button newSpO2 = this.findViewById(R.id.newmeasureSpo2button);

        // Getting user information passed from previous intent
        Intent OxygenCalculateIntent = getIntent();
        name = OxygenCalculateIntent.getStringExtra("name");
        email = OxygenCalculateIntent.getStringExtra("email");
        selectedBorgscaleB4 = OxygenCalculateIntent.getStringExtra("selectedBorgscaleB4");
        phoneNumber = OxygenCalculateIntent.getStringExtra("phoneNumber");
        passport = OxygenCalculateIntent.getStringExtra("passport");
        weight = OxygenCalculateIntent.getStringExtra("weight");
        height = OxygenCalculateIntent.getStringExtra("height");
        age = OxygenCalculateIntent.getStringExtra("age");
        username = OxygenCalculateIntent.getStringExtra("username");
        password = OxygenCalculateIntent.getStringExtra("password");
        address = OxygenCalculateIntent.getStringExtra("address");
        gender = OxygenCalculateIntent.getStringExtra("gender");
        selectedClinician = OxygenCalculateIntent.getStringExtra("selectedClinician");
        bookingMethod = OxygenCalculateIntent.getStringExtra("consultationMethod");
        condition = OxygenCalculateIntent.getStringExtra("healthCondition");
        bookingDate  = OxygenCalculateIntent.getStringExtra("bookingDate");
        bookingTime  = OxygenCalculateIntent.getStringExtra("bookingTime");
        spo2before = OxygenCalculateIntent.getIntExtra("spo2before", 0);
        hrbefore = OxygenCalculateIntent.getIntExtra("hrbefore", 0);
        targetDistance = OxygenCalculateIntent.getStringExtra("targetDistance");
        sharedTimestamp = OxygenCalculateIntent.getStringExtra("Shared Timestamp"); // TODO-IJN: Shared timestamp patient data collection is created



        //log.d content different from intent
        //Log.d used for???
        //https://stackoverflow.com/questions/7959263/android-log-v-log-d-log-i-log-w-log-e-when-to-use-each-one
        // for record purpose, like if got the bug, it will be shown at the logCAT
        Log.d("Result Spo2 B4", "Name: " + name);
        Log.d("Result Spo2 B4", "Email: " + email);
        Log.d("Result Spo2 B4", "Username: " + username);
        Log.d("Result Spo2 B4", "Password: " + password);
        Log.d("Result Spo2 B4", "Passport: " + passport);
        Log.d("Result Spo2 B4", "weight: " + weight);
        Log.d("Result Spo2 B4", "height: " + height);
        Log.d("Result Spo2 B4", "bookingDate: " + bookingDate);
        Log.d("Result Spo2 B4", "bookingTime: " + bookingTime);

        Log.d("Result Spo2 B4", "selectedClinician: " + selectedClinician);
        Log.d("Result Spo2 B4", "Address: " + address );
        Log.d("Result Spo2 B4", "Gender: " + gender );
        Log.d("Result Spo2 B4", "Age: " + age );
        Log.d("Result Spo2 B4", "targetdistance: " + targetDistance );
        Log.d("Result Spo2 B4", "selectedBorgscaleB4: " + selectedBorgscaleB4 );
        Log.d("Result Spo2 B4", "Shared Timestamp " + sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created


        // getExtras - retrieve a map of extended data from the intent
        //https://stackoverflow.com/questions/47249706/what-is-meant-by-getintent-getextras
        Bundle bundle = getIntent().getExtras();

        if(bundle!=null) //result will come from processing
        {
            spo2before = bundle.getInt("spo2before");
            Ro2.setText(String.valueOf(spo2before) + "%");
            hrbefore = bundle.getInt("hrbefore");
            Rbpmbefore.setText(String.valueOf(hrbefore) + " bpm");

        }

        //firestoreDatabase = new FirestoreDatabase();
        //firestoreDatabase.saveToDatabase("users" ,name, email, stepsTaken, String.format("%.2f", distanceMeasured), testConductivityStatus, spo2before, selectedBorgscaleB4, hrbefore);

    }

    public void newmeasureSpo2 (View view) {
        Intent spo2Intent = new Intent(this, instructionsmeasurement.class);
        SharedPreferences.Editor duringTestMeasurementEditor =
                getSharedPreferences("duringTestMeasurement", MODE_PRIVATE).edit();
        duringTestMeasurementEditor.putInt("duringTestMeasurement", 2);
        duringTestMeasurementEditor.commit();

        spo2Intent.putExtra("name", name);
        spo2Intent.putExtra("email", email);
        spo2Intent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        spo2Intent.putExtra("email", email);
        spo2Intent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        spo2Intent.putExtra("passport", passport);
        spo2Intent.putExtra("healthCondition", condition);
        spo2Intent.putExtra("selectedClinician", selectedClinician);
        spo2Intent.putExtra("username", username);
        spo2Intent.putExtra("phoneNumber", phoneNumber);
        spo2Intent.putExtra("age", age);
        spo2Intent.putExtra("bookingDate", bookingDate);
        spo2Intent.putExtra("bookingTime", bookingTime);
        spo2Intent.putExtra("height", height);
        spo2Intent.putExtra("weight", weight);
        spo2Intent.putExtra("gender", gender);
        spo2Intent.putExtra("address", address);
        spo2Intent.putExtra("targetDistance", targetDistance);
        spo2Intent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        // change to other intent
        startActivity(spo2Intent);
    }

    public void startHRButton(View view){
//        Intent instructionsmeasurement2Intent = new Intent(getApplicationContext(), instructionmeasurement2.class);
//
//        instructionsmeasurement2Intent.putExtra("name", name);
//        instructionsmeasurement2Intent.putExtra("email", email);
//        instructionsmeasurement2Intent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
//        instructionsmeasurement2Intent.putExtra("spo2before", spo2before);
//
//        instructionsmeasurement2Intent.putExtra("email", email);
//        instructionsmeasurement2Intent.putExtra("passport", passport);
//        instructionsmeasurement2Intent.putExtra("healthCondition", condition);
//        instructionsmeasurement2Intent.putExtra("selectedClinician", selectedClinician);
//        instructionsmeasurement2Intent.putExtra("username", username);
//        instructionsmeasurement2Intent.putExtra("phoneNumber", phoneNumber);
//        instructionsmeasurement2Intent.putExtra("age", age);
//        instructionsmeasurement2Intent.putExtra("bookingDate", bookingDate);
//        instructionsmeasurement2Intent.putExtra("bookingTime", bookingTime);
//
//        instructionsmeasurement2Intent.putExtra("height", height);
//        instructionsmeasurement2Intent.putExtra("gender", gender);
//        instructionsmeasurement2Intent.putExtra("address", address);
//        instructionsmeasurement2Intent.putExtra("targetDistance", targetDistance);
//
//        startActivity(instructionsmeasurement2Intent);
//        finish();

        Intent SixMWTIntent = new Intent(getApplicationContext(), algorithm.class); // TODO: replace updated 6MWT algorithm.class here (if need)

        SixMWTIntent.putExtra("name", name);
        SixMWTIntent.putExtra("email", email);
        SixMWTIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        SixMWTIntent.putExtra("spo2before", spo2before);
        SixMWTIntent.putExtra("hrbefore",hrbefore);
        SixMWTIntent.putExtra("passport", passport);
        SixMWTIntent.putExtra("healthCondition", condition);
        SixMWTIntent.putExtra("selectedClinician", selectedClinician);
        SixMWTIntent.putExtra("username", username);
        SixMWTIntent.putExtra("phoneNumber", phoneNumber);
        SixMWTIntent.putExtra("age", age);
        SixMWTIntent.putExtra("bookingDate", bookingDate);
        SixMWTIntent.putExtra("bookingTime", bookingTime);
        SixMWTIntent.putExtra("height", height);
        SixMWTIntent.putExtra("weight", weight);
        SixMWTIntent.putExtra("gender", gender);
        SixMWTIntent.putExtra("address", address);
        SixMWTIntent.putExtra("targetDistance", targetDistance);
        SixMWTIntent.putExtra("bookingMethod", bookingMethod);
        SixMWTIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        startActivity(SixMWTIntent);
        finish();

    }

    //public void backButton(View view) {

    @Override
    public void onBackPressed() {
        super.onBackPressed();


        Intent spo2Intent = new Intent(this, instructionsmeasurement.class);
        spo2Intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

        spo2Intent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        spo2Intent.putExtra("email", email);
        spo2Intent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        spo2Intent.putExtra("passport", passport);
        spo2Intent.putExtra("healthCondition", condition);
        spo2Intent.putExtra("selectedClinician", selectedClinician);
        spo2Intent.putExtra("username", username);
        spo2Intent.putExtra("phoneNumber", phoneNumber);
        spo2Intent.putExtra("age", age);
        spo2Intent.putExtra("bookingDate", bookingDate);
        spo2Intent.putExtra("bookingTime", bookingTime);

        spo2Intent.putExtra("height", height);
        spo2Intent.putExtra("weight", weight);
        spo2Intent.putExtra("gender", gender);
        spo2Intent.putExtra("address", address);
        spo2Intent.putExtra("targetDistance", targetDistance);
        spo2Intent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created
        startActivity(spo2Intent);
        finish();
    }
}


