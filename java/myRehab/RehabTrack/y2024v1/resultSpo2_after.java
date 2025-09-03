package myRehab.RehabTrack.y2024v1;

import android.content.ActivityNotFoundException;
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

public class resultSpo2_after extends AppCompatActivity {
    private static final String TAG = "Result SpO2 after";// LOGGING

    String name = "";
    String email = "";
    int stepsTaken = 0;
    int rotationCounterValue;
    float distanceMeasured = 0f;
    String selectedBorgscaleB4 = "";
    String selectedBorgscaleAfter = "";
    String testConductivityStatus = "";
    int spo2before = 0;
    int spo2after = 0;
    int hrbefore = 0;
    int hrafter = 0;
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "", bookingTime = "",selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="";
    String sharedTimestamp, turncount; // TODO-IJN: Shared timestamp patient data collection is created


    private String Date;
    DateFormat df = new SimpleDateFormat ( "MM/dd/yyyy HH:mm:ss");
    java.util.Date today = Calendar.getInstance().getTime();

    FirestoreDatabase firestoreDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result_spo2_after);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());

        Date = df.format(today);
        TextView Ro2 = this.findViewById(R.id.o2r);
        TextView Rbpmafter = this.findViewById(R.id.bpmaftersc);
        Button newSpO2 = this.findViewById(R.id.newmeasureSpo2button);

        // Getting user information passed from instructionSpo2_after.java
        Intent Spo2AfterIntent = getIntent();
        name = Spo2AfterIntent.getStringExtra("name");
        email = Spo2AfterIntent.getStringExtra("email");
        selectedBorgscaleB4 = Spo2AfterIntent.getStringExtra("selectedBorgscaleB4");
        selectedBorgscaleAfter = Spo2AfterIntent.getStringExtra("selectedBorgscaleAfter");
        spo2before = Spo2AfterIntent.getIntExtra("spo2before", 0); // 0 is the default value if "spo2before" key does not exist
        spo2after = Spo2AfterIntent.getIntExtra("spo2after", 0);
        hrbefore = Spo2AfterIntent.getIntExtra("hrbefore", 0); // 0 is the default value if "spo2before" key does not exist
        hrafter = Spo2AfterIntent.getIntExtra("hrafter",0);
        distanceMeasured  = Spo2AfterIntent.getFloatExtra("distanceMeasured", 0);
        stepsTaken = Spo2AfterIntent.getIntExtra("stepCount", 0);
        testConductivityStatus = Spo2AfterIntent.getStringExtra("Test Conductivity Status");
        phoneNumber = Spo2AfterIntent.getStringExtra("phoneNumber");
        passport = Spo2AfterIntent.getStringExtra("passport");
        weight = Spo2AfterIntent.getStringExtra("weight");
        height = Spo2AfterIntent.getStringExtra("height");
        age = Spo2AfterIntent.getStringExtra("age");
        username = Spo2AfterIntent.getStringExtra("username");
        password = Spo2AfterIntent.getStringExtra("password");
        address = Spo2AfterIntent.getStringExtra("address");
        gender = Spo2AfterIntent.getStringExtra("gender");
        selectedClinician = Spo2AfterIntent.getStringExtra("selectedClinician");
        bookingMethod = Spo2AfterIntent.getStringExtra("consultationMethod");
        condition = Spo2AfterIntent.getStringExtra("healthCondition");
        bookingDate  = Spo2AfterIntent.getStringExtra("bookingDate");
        bookingTime  = Spo2AfterIntent.getStringExtra("bookingTime");

        targetDistance = Spo2AfterIntent.getStringExtra("targetDistance");
        turncount = Spo2AfterIntent.getStringExtra("Turn count");
        sharedTimestamp = Spo2AfterIntent.getStringExtra("Shared Timestamp"); // TODO-IJN: Shared timestamp patient data collection is created

        Log.d("RESULT Spo2 After", "Username: " + username);
        Log.d("RESULT Spo2 After", "Password: " + password);
        Log.d("RESULT Spo2 After", "phoneNumber: " + phoneNumber);
        Log.d("RESULT Spo2 After", "Passport: " + passport);
        Log.d("RESULT Spo2 After", "weight: " + weight);
        Log.d("RESULT Spo2 After", "height: " + height);
        Log.d("RESULT Spo2 After", "bookingDate: " + bookingDate);
        Log.d("RESULT Spo2 After", "bookingTime: " + bookingTime);
        Log.d("RESULT Spo2 After", "selectedClinician: " + selectedClinician);
        Log.d("RESULT Spo2 After", "Address: " + address );
        Log.d("RESULT Spo2 After", "Gender: " + gender );
        Log.d("RESULT Spo2 After", "Age: " + age );
        Log.d("RESULT Spo2 After", "targetdistance: " + targetDistance );

        Log.d("RESULT Spo2 After", "Name: " + name);
        Log.d("RESULT Spo2 After", "Email: " + email);
        Log.d("RESULT Spo2 After", "Borg scale B4: " + selectedBorgscaleB4);
        Log.d("RESULT Spo2 After", "Borg scale After: " + selectedBorgscaleAfter);
        Log.d("RESULT Spo2 After", "spo2before: " + spo2before);
        Log.d("RESULT Spo2 After", "hrbefore: " + hrbefore);
        Log.d("RESULT Spo2 After", "Distance: " + distanceMeasured );
        Log.d("RESULT Spo2 After", "Total Steps Taken: " + stepsTaken);
        Log.d("RESULT Spo2 After", "Test Conductivity Status: " + testConductivityStatus);
        Log.d("RESULT Spo2 After", "Turn count: " + turncount);
        Log.d("RESULT Spo2 After", "Shared Timestamp： " + sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created


        Bundle bundle = getIntent().getExtras();
        if(bundle!=null) //result will come from processing
        {
            spo2after = bundle.getInt("spo2after");
            Ro2.setText(String.valueOf(spo2after) + "%");
            hrafter = bundle.getInt("hrafter");
            Rbpmafter.setText(String.valueOf(hrafter) + " bpm");
        }

        //firestoreDatabase = new FirestoreDatabase();
        //firestoreDatabase.saveToDatabase("users" ,name, email, stepsTaken, String.format("%.2f", distanceMeasured), testConductivityStatus, spo2before, selectedBorgscaleB4, hrbefore);

    }

    public void newmeasureSpo2 (View view) {
        Intent InstructionSpo2AfterIntent = new Intent(this, instructionSpo2_after.class);

        InstructionSpo2AfterIntent.putExtra("name", name);
        InstructionSpo2AfterIntent.putExtra("email", email);
        InstructionSpo2AfterIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        InstructionSpo2AfterIntent.putExtra("selectedBorgscaleAfter", selectedBorgscaleAfter);
        InstructionSpo2AfterIntent.putExtra("spo2after", spo2after);
        InstructionSpo2AfterIntent.putExtra("spo2before", spo2before);
        InstructionSpo2AfterIntent.putExtra("hrbefore", hrbefore);
        InstructionSpo2AfterIntent.putExtra("distanceMeasured", distanceMeasured);
        InstructionSpo2AfterIntent.putExtra("Test Conductivity Status", testConductivityStatus);
        InstructionSpo2AfterIntent.putExtra("stepCount", stepsTaken);
        InstructionSpo2AfterIntent.putExtra("passport", passport);
        InstructionSpo2AfterIntent.putExtra("selectedClinician", selectedClinician);
        InstructionSpo2AfterIntent.putExtra("consultationMethod", bookingMethod);
        InstructionSpo2AfterIntent.putExtra("healthCondition", condition);
        InstructionSpo2AfterIntent.putExtra("selectedClinician", selectedClinician);
        InstructionSpo2AfterIntent.putExtra("password", password);
        InstructionSpo2AfterIntent.putExtra("username", username);
        InstructionSpo2AfterIntent.putExtra("phoneNumber", phoneNumber);
        InstructionSpo2AfterIntent.putExtra("age", age);
        InstructionSpo2AfterIntent.putExtra("bookingDate", bookingDate);
        InstructionSpo2AfterIntent.putExtra("bookingTime", bookingTime);

        InstructionSpo2AfterIntent.putExtra("weight", weight);
        InstructionSpo2AfterIntent.putExtra("height", height);
        InstructionSpo2AfterIntent.putExtra("address", address);
        InstructionSpo2AfterIntent.putExtra("targetDistance", targetDistance);
        InstructionSpo2AfterIntent.putExtra("Turn count", turncount);
        InstructionSpo2AfterIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        startActivity(InstructionSpo2AfterIntent);
    }

    public void startHRButton(View view){

//        Intent resultSpo2AfterIntent = new Intent(getApplicationContext(), instructionHR_after.class);
//
//        resultSpo2AfterIntent.putExtra("name", name);
//        resultSpo2AfterIntent.putExtra("email", email);
//        resultSpo2AfterIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
//        resultSpo2AfterIntent.putExtra("selectedBorgscaleAfter", selectedBorgscaleAfter);
//        resultSpo2AfterIntent.putExtra("spo2after", spo2after);
//        resultSpo2AfterIntent.putExtra("spo2before", spo2before);
//        resultSpo2AfterIntent.putExtra("hrbefore", hrbefore);
//        resultSpo2AfterIntent.putExtra("bpmafter", bpmafter);
//        resultSpo2AfterIntent.putExtra("distanceMeasured", distanceMeasured);
//        resultSpo2AfterIntent.putExtra("Test Conductivity Status", testConductivityStatus);
//        resultSpo2AfterIntent.putExtra("stepCount", stepsTaken);
//        resultSpo2AfterIntent.putExtra("stepCount", stepsTaken);
//        resultSpo2AfterIntent.putExtra("passport", passport);
//        resultSpo2AfterIntent.putExtra("selectedClinician", selectedClinician);
//        resultSpo2AfterIntent.putExtra("consultationMethod", bookingMethod);
//        resultSpo2AfterIntent.putExtra("healthCondition", condition);
//        resultSpo2AfterIntent.putExtra("selectedClinician", selectedClinician);
//        resultSpo2AfterIntent.putExtra("password", password);
//        resultSpo2AfterIntent.putExtra("username", username);
//        resultSpo2AfterIntent.putExtra("phoneNumber", phoneNumber);
//        resultSpo2AfterIntent.putExtra("age", age);
//        resultSpo2AfterIntent.putExtra("bookingDate", bookingDate);
//        resultSpo2AfterIntent.putExtra("bookingTime", bookingTime);
//
//        resultSpo2AfterIntent.putExtra("weight", weight);
//        resultSpo2AfterIntent.putExtra("height", height);
//        resultSpo2AfterIntent.putExtra("address", address);
//        resultSpo2AfterIntent.putExtra("targetDistance", targetDistance);
//
//        startActivity(resultSpo2AfterIntent);
//        finish();

        Intent EndTestIntent = new Intent(getApplicationContext(), analysis2.class);

        EndTestIntent.putExtra("name", name);
        EndTestIntent.putExtra("email", email);
        EndTestIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        EndTestIntent.putExtra("selectedBorgscaleAfter", selectedBorgscaleAfter);
        EndTestIntent.putExtra("spo2before", spo2before);
        EndTestIntent.putExtra("spo2after", spo2after);
        EndTestIntent.putExtra("hrbefore", hrbefore);
        EndTestIntent.putExtra("hrafter",hrafter);
        EndTestIntent.putExtra("distanceMeasured", distanceMeasured);
        EndTestIntent.putExtra("Test Conductivity Status", testConductivityStatus);
        EndTestIntent.putExtra("stepCount", stepsTaken);
        EndTestIntent.putExtra("passport", passport);
        EndTestIntent.putExtra("selectedClinician", selectedClinician);
        EndTestIntent.putExtra("consultationMethod", bookingMethod);
        EndTestIntent.putExtra("healthCondition", condition);
        EndTestIntent.putExtra("selectedClinician", selectedClinician);
        EndTestIntent.putExtra("password", password);
        EndTestIntent.putExtra("username", username);
        EndTestIntent.putExtra("phoneNumber", phoneNumber);
        EndTestIntent.putExtra("age", age);
        EndTestIntent.putExtra("bookingDate", bookingDate);
        EndTestIntent.putExtra("bookingTime", bookingTime);
        EndTestIntent.putExtra("weight", weight);
        EndTestIntent.putExtra("height", height);
        EndTestIntent.putExtra("address", address);
        EndTestIntent.putExtra("targetDistance", targetDistance);
        EndTestIntent.putExtra("Turn count", turncount);
        EndTestIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        startActivity(EndTestIntent);
        finish();

    }

    //public void backButton(View view) {
    @Override
    public void onBackPressed() {
        super.onBackPressed();


    Intent measureSpo2AfterIntent = new Intent(resultSpo2_after.this, instructionSpo2_after.class);
        measureSpo2AfterIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

        measureSpo2AfterIntent.putExtra("name", name);
        measureSpo2AfterIntent.putExtra("email", email);
        measureSpo2AfterIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        measureSpo2AfterIntent.putExtra("selectedBorgscaleAfter", selectedBorgscaleAfter);
        measureSpo2AfterIntent.putExtra("spo2before", spo2before);
        measureSpo2AfterIntent.putExtra("hrbefore",hrbefore);
        measureSpo2AfterIntent.putExtra("distanceMeasured", distanceMeasured);
        measureSpo2AfterIntent.putExtra("Test Conductivity Status", testConductivityStatus);
        measureSpo2AfterIntent.putExtra("stepCount", stepsTaken);
        measureSpo2AfterIntent.putExtra("passport", passport);
        measureSpo2AfterIntent.putExtra("selectedClinician", selectedClinician);
        measureSpo2AfterIntent.putExtra("consultationMethod", bookingMethod);
        measureSpo2AfterIntent.putExtra("healthCondition", condition);
        measureSpo2AfterIntent.putExtra("selectedClinician", selectedClinician);
        measureSpo2AfterIntent.putExtra("password", password);
        measureSpo2AfterIntent.putExtra("username", username);
        measureSpo2AfterIntent.putExtra("phoneNumber", phoneNumber);
        measureSpo2AfterIntent.putExtra("age", age);
        measureSpo2AfterIntent.putExtra("bookingDate", bookingDate);
        measureSpo2AfterIntent.putExtra("bookingTime", bookingTime);

        measureSpo2AfterIntent.putExtra("weight", weight);
        measureSpo2AfterIntent.putExtra("height", height);
        measureSpo2AfterIntent.putExtra("address", address);
        measureSpo2AfterIntent.putExtra("targetDistance", targetDistance);
        measureSpo2AfterIntent.putExtra("Turn count", turncount);
        measureSpo2AfterIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created
        startActivity(measureSpo2AfterIntent);
        finish();
    }
}


