package myRehab.RehabTrack.y2024v1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

public class instructionSpo2_after extends AppCompatActivity {
    private static final String TAG = "InstructionSPO2After";// LOGGING

    String name = "";
    String email = "";
    int stepsTaken = 0;
    int rotationCounterValue;
    float distanceMeasured = 0f;
    String selectedBorgscaleB4 = "";
    String selectedBorgscaleAfter = "";
    String testConductivityStatus = "";
    int spo2before;
    int hrbefore;
    int hrafter = 0;
    int spo2after = 0;
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "",bookingTime = "", selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="";
    String sharedTimestamp, turncount; // TODO-IJN: Shared timestamp patient data collection is created

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instruction_spo2_after);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());

        SharedPreferences duringTestMeasurementEditor = getSharedPreferences("duringTestMeasurement", MODE_PRIVATE);
        duringTestMeasurementEditor.getInt("duringTestMeasurement", 0);

        Button actionWrk = this.findViewById(R.id.StartVS);

        // Getting user information passed from borgscale_after.java
        Intent InstructionSpo2AfterIntent = getIntent();
        name = InstructionSpo2AfterIntent.getStringExtra("name");
        email = InstructionSpo2AfterIntent.getStringExtra("email");
        selectedBorgscaleB4 = InstructionSpo2AfterIntent.getStringExtra("selectedBorgscaleB4");
        selectedBorgscaleAfter = InstructionSpo2AfterIntent.getStringExtra("selectedBorgscaleAfter");
        spo2before = InstructionSpo2AfterIntent.getIntExtra("spo2before", 0); // 0 is the default value if "spo2before" key does not exist
        hrbefore = InstructionSpo2AfterIntent.getIntExtra("hrbefore", 0); // 0 is the default value if "spo2before" key does not exist
        distanceMeasured  = InstructionSpo2AfterIntent.getFloatExtra("distanceMeasured", 0);
        stepsTaken = InstructionSpo2AfterIntent.getIntExtra("stepCount", 0);
        testConductivityStatus = InstructionSpo2AfterIntent.getStringExtra("Test Conductivity Status");
        phoneNumber = InstructionSpo2AfterIntent.getStringExtra("phoneNumber");
        passport = InstructionSpo2AfterIntent.getStringExtra("passport");
        weight = InstructionSpo2AfterIntent.getStringExtra("weight");
        height = InstructionSpo2AfterIntent.getStringExtra("height");
        age = InstructionSpo2AfterIntent.getStringExtra("age");
        username = InstructionSpo2AfterIntent.getStringExtra("username");
        password = InstructionSpo2AfterIntent.getStringExtra("password");
        address = InstructionSpo2AfterIntent.getStringExtra("address");
        gender = InstructionSpo2AfterIntent.getStringExtra("gender");
        selectedClinician = InstructionSpo2AfterIntent.getStringExtra("selectedClinician");
        bookingMethod = InstructionSpo2AfterIntent.getStringExtra("consultationMethod");
        condition = InstructionSpo2AfterIntent.getStringExtra("healthCondition");
        bookingDate  = InstructionSpo2AfterIntent.getStringExtra("bookingDate");
        bookingTime  = InstructionSpo2AfterIntent.getStringExtra("bookingTime");

        targetDistance = InstructionSpo2AfterIntent.getStringExtra("targetDistance");
        turncount = InstructionSpo2AfterIntent.getStringExtra("Turn count");
        sharedTimestamp = InstructionSpo2AfterIntent.getStringExtra("Shared Timestamp"); // TODO-IJN: Shared timestamp patient data collection is created

        Log.d("Inst. Spo2 After", "Name: " + name);
        Log.d("Inst. Spo2 After", "Email: " + email);
        Log.d("Inst. Spo2 After", "Borg scale B4: " + selectedBorgscaleB4);
        Log.d("Inst. Spo2 After", "Borg scale After: " + selectedBorgscaleAfter);
        Log.d("Inst. Spo2 After", "spo2before: " + spo2before);
        Log.d("Inst. Spo2 After", "hrbefore: " + hrbefore);
        Log.d("Inst. Spo2 After", "Distance: " + distanceMeasured );
        Log.d("Inst. Spo2 After", "stepCount"+ stepsTaken);
        Log.d("Inst. Spo2 After", "Test Conductivity Status: " + testConductivityStatus);
        Log.d("Inst. Spo2 After", "Username: " + username);
        Log.d("Inst. Spo2 After", "Password: " + password);
        Log.d("Inst. Spo2 After", "phoneNumber: " + phoneNumber);
        Log.d("Inst. Spo2 After", "Passport: " + passport);
        Log.d("Inst. Spo2 After", "weight: " + weight);
        Log.d("Inst. Spo2 After", "Height: " + height);
        Log.d("Inst. Spo2 After", "bookingDate: " + bookingDate);
        Log.d("Inst. Spo2 After", "bookingTime: " + bookingTime);
        Log.d("Inst. Spo2 After", "selectedClinician: " + selectedClinician);
        Log.d("Inst. Spo2 After", "Address: " + address );
        Log.d("Inst. Spo2 After", "Gender: " + gender );
        Log.d("Inst. Spo2 After", "Age: " + age );
        Log.d("Inst. Spo2 After", "targetdistance: " + targetDistance );
        Log.d("Inst. Spo2 After", "Turn count: " + turncount );
        Log.d("Inst. Spo2 After","Shared Timestamp: "+ sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        //     User Flow to instruction spo2_after Activity Controller
        /*
         * From sharedPreferences :
         * duringTestMeasurement = 1 : user opened during 6MWT
         * duringTestMeasurement = 0 : user opened not during 6MWT
         * */


        // measure HR and SPO2 during 6MWT
        actionWrk.setOnClickListener(v -> {

            Intent measureSpo2AfterIntent = new Intent(v.getContext(), VitalSignProcessAfter.class); //measureSpo2_after.class

            //send data to measureSpo2_after.class
            measureSpo2AfterIntent.putExtra("name", name);
            measureSpo2AfterIntent.putExtra("email", email);
            measureSpo2AfterIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
            measureSpo2AfterIntent.putExtra("selectedBorgscaleAfter", selectedBorgscaleAfter);
            measureSpo2AfterIntent.putExtra("spo2before", spo2before);
            measureSpo2AfterIntent.putExtra("hrbefore", hrbefore);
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
        });
    }
    public void startHRButtonInst(View view){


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

    public void backButton(View view) {

        super.onBackPressed();

            Intent continuePostMeasurementintent = new Intent(instructionSpo2_after.this, algorithm.class);
            continuePostMeasurementintent.putExtra("name", name);
            continuePostMeasurementintent.putExtra("email", email);
            continuePostMeasurementintent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
            continuePostMeasurementintent.putExtra("spo2before", spo2before);
            continuePostMeasurementintent.putExtra("hrbefore", hrbefore);
            continuePostMeasurementintent.putExtra("distanceMeasured", distanceMeasured);
            continuePostMeasurementintent.putExtra("Test Conductivity Status", testConductivityStatus);
            continuePostMeasurementintent.putExtra("stepCount", stepsTaken);
            continuePostMeasurementintent.putExtra("passport", passport);
            continuePostMeasurementintent.putExtra("selectedClinician", selectedClinician);
            continuePostMeasurementintent.putExtra("consultationMethod", bookingMethod);
            continuePostMeasurementintent.putExtra("healthCondition", condition);
            continuePostMeasurementintent.putExtra("selectedClinician", selectedClinician);
            continuePostMeasurementintent.putExtra("password", password);
            continuePostMeasurementintent.putExtra("username", username);
            continuePostMeasurementintent.putExtra("phoneNumber", phoneNumber);
            continuePostMeasurementintent.putExtra("age", age);
            continuePostMeasurementintent.putExtra("bookingDate", bookingDate);
            continuePostMeasurementintent.putExtra("bookingTime", bookingTime);
            continuePostMeasurementintent.putExtra("weight", weight);
            continuePostMeasurementintent.putExtra("height", height);
            continuePostMeasurementintent.putExtra("address", address);
            continuePostMeasurementintent.putExtra("targetDistance", targetDistance);
            continuePostMeasurementintent.putExtra("Turn count", turncount);
            continuePostMeasurementintent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created
            startActivity(continuePostMeasurementintent);
            finish();
    }
}

