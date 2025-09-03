package myRehab.RehabTrack.y2024v1;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.util.Log;
import android.view.View;
import android.widget.Adapter;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.List;

public class  borgscale_after<InstanceState> extends AppCompatActivity {
    private static final String TAG = "BorgScaleAfter";// LOGGING

    String name = "";
    String email = "";
    int rotationCounterValue;
    float distanceMeasured = 0f;
    String selectedBorgscaleB4 = "";
    String selectedBorgscaleAfter = "";
    String testConductivityStatus = "";
    int spo2before;
    int hrbefore;
    int stepCount;
    int stepsTaken;
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "", bookingTime = "",selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="";

    ListView listview;

    FirestoreDatabase firestoreDatabase;

    String sharedTimestamp, turncount; // TODO-IJN: Shared timestamp patient data collection is created

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_borgscale_after);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());

        listview = (ListView) findViewById(R.id.borgscaleListView);


        Intent continuePostMeasurementintent = getIntent();
        name = continuePostMeasurementintent.getStringExtra("name");
        email = continuePostMeasurementintent.getStringExtra("email");
        selectedBorgscaleB4 = continuePostMeasurementintent.getStringExtra("selectedBorgscaleB4");
        spo2before = continuePostMeasurementintent.getIntExtra("spo2before", 0); // 0 is the default value if "spo2before" key does not exist
        hrbefore = continuePostMeasurementintent.getIntExtra("hrbefore", 0); // 0 is the default value if "spo2before" key does not exist
        distanceMeasured  = continuePostMeasurementintent.getFloatExtra("distanceMeasured", 0);
        stepsTaken = continuePostMeasurementintent.getIntExtra("stepCount", 0);
        testConductivityStatus = continuePostMeasurementintent.getStringExtra("Test Conductivity Status");
        phoneNumber = continuePostMeasurementintent.getStringExtra("phoneNumber");
        passport = continuePostMeasurementintent.getStringExtra("passport");
        weight = continuePostMeasurementintent.getStringExtra("weight");
        height = continuePostMeasurementintent.getStringExtra("height");
        age = continuePostMeasurementintent.getStringExtra("age");
        username = continuePostMeasurementintent.getStringExtra("username");
        password = continuePostMeasurementintent.getStringExtra("password");
        address = continuePostMeasurementintent.getStringExtra("address");
        gender = continuePostMeasurementintent.getStringExtra("gender");
        selectedClinician = continuePostMeasurementintent.getStringExtra("selectedClinician");
        bookingMethod = continuePostMeasurementintent.getStringExtra("consultationMethod");
        condition = continuePostMeasurementintent.getStringExtra("healthCondition");
        bookingDate  = continuePostMeasurementintent.getStringExtra("bookingDate");
        bookingTime  = continuePostMeasurementintent.getStringExtra("bookingTime");

        targetDistance = continuePostMeasurementintent.getStringExtra("targetDistance");
        turncount = continuePostMeasurementintent.getStringExtra("Turn count");
        sharedTimestamp = continuePostMeasurementintent.getStringExtra("Shared Timestamp"); // TODO-IJN: Shared timestamp patient data collection is created

        Log.d("Cont. Post Measurement", "Username: " + username);
        Log.d("Cont. Post Measurement", "Password: " + password);
        Log.d("Cont. Post Measurement", "phoneNumber: " + phoneNumber);
        Log.d("Cont. Post Measurement", "Passport: " + passport);
        Log.d("Cont. Post Measurement", "weight: " + weight);
        Log.d("Cont. Post Measurement", "Height: " + height);
        Log.d("Cont. Post Measurement", "bookingDate: " + bookingDate);
        Log.d("Cont. Post Measurement", "selectedClinician: " + selectedClinician);
        Log.d("Cont. Post Measurement", "Address: " + address );
        Log.d("Cont. Post Measurement", "Gender: " + gender );
        Log.d("Cont. Post Measurement", "Age: " + age );
        Log.d("Cont. Post Measurement", "targetdistance: " + targetDistance );
        Log.d("Cont. Post Measurement", "bookingTime: " + bookingTime);
        Log.d("Cont. Post Measurement", "Name: " + name);
        Log.d("Cont. Post Measurement", "Email: " + email);
        Log.d("Cont. Post Measurement", "Borg scale: " + selectedBorgscaleB4);
        Log.d("Cont. Post Measurement", "spo2before: " + spo2before);
        Log.d("Cont. Post Measurement", "hrbefore: " + hrbefore);

        Log.d("Cont. Post Measurement", "Distance: " + distanceMeasured );
        Log.d("Cont. Post Measurement", "Total Steps Taken: " + stepsTaken);
        Log.d("Cont. Post Measurement", "Test Conductivity Status: " + testConductivityStatus);
        Log.d("Cont. Post Measurement", "Turn count: " + turncount);
        Log.d("Cont. Post Measurement", "Shared Timestamp" + sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        List<String> list = new ArrayList<>();

        list.add("0      Noting at all");
        list.add("0.5    Very, very slight (just noticeable)");
        list.add("1      Very slight");
        list.add("2      Slight (light)");
        list.add("3      Moderate");
        list.add("4      Somewhat severe");
        list.add("5      Severe (heavy)");
        list.add("6 ");
        list.add("7      Very severe");
        list.add("8 ");
        list.add("9 ");
        list.add("10     Very,very severe (maximal)");

        ArrayAdapter arrayAdapter = new ArrayAdapter(getApplicationContext(), android.R.layout.simple_list_item_1, list);
        listview.setAdapter(arrayAdapter);

        listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedItemAfter = (String) parent.getItemAtPosition(position);
                selectedBorgscaleAfter = selectedItemAfter; // assign the value to the variable


                Intent borgscaleintent = new Intent(borgscale_after.this, analysis2.class); // TODO-HY: replace from analysis2

                borgscaleintent.putExtra("selectedBorgscaleAfter", selectedItemAfter);

                //firestoreDatabase = new FirestoreDatabase();
                //firestoreDatabase.saveToDatabase("users" ,name, email, stepsTaken, String.format("%.2f", distanceMeasured), testConductivityStatus, spo2before, selectedBorgscaleB4, hrbefore);
            }

        });


    }

    public void startmeasureSpo2AfterButton(View view){

        Log.d("BUTTONS","startmeasureSpo2AfterButton" +" is tapped");

        Intent borgscaleAfterIntent = new Intent(getApplicationContext(), instructionSpo2_after.class);

        borgscaleAfterIntent.putExtra("name", name);
        borgscaleAfterIntent.putExtra("email", email);
        borgscaleAfterIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        borgscaleAfterIntent.putExtra("selectedBorgscaleAfter", selectedBorgscaleAfter);
        borgscaleAfterIntent.putExtra("spo2before", spo2before);
        borgscaleAfterIntent.putExtra("hrbefore", hrbefore);
        borgscaleAfterIntent.putExtra("distanceMeasured", distanceMeasured);
        borgscaleAfterIntent.putExtra("Test Conductivity Status", testConductivityStatus);
        borgscaleAfterIntent.putExtra("stepCount", stepsTaken);
        borgscaleAfterIntent.putExtra("passport", passport);
        borgscaleAfterIntent.putExtra("selectedClinician", selectedClinician);
        borgscaleAfterIntent.putExtra("consultationMethod", bookingMethod);
        borgscaleAfterIntent.putExtra("healthCondition", condition);
        borgscaleAfterIntent.putExtra("selectedClinician", selectedClinician);
        borgscaleAfterIntent.putExtra("password", password);
        borgscaleAfterIntent.putExtra("username", username);
        borgscaleAfterIntent.putExtra("phoneNumber", phoneNumber);
        borgscaleAfterIntent.putExtra("age", age);
        borgscaleAfterIntent.putExtra("bookingDate", bookingDate);
        borgscaleAfterIntent.putExtra("bookingTime", bookingTime);
        borgscaleAfterIntent.putExtra("weight", weight);
        borgscaleAfterIntent.putExtra("height", height);
        borgscaleAfterIntent.putExtra("address", address);
        borgscaleAfterIntent.putExtra("targetDistance", targetDistance);
        borgscaleAfterIntent.putExtra("Turn count", turncount);
        borgscaleAfterIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        startActivity(borgscaleAfterIntent);
        finish();

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();

        Intent analysisIntent = new Intent( borgscale_after.this, analysisActivity.class);
        analysisIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

        analysisIntent.putExtra("name", name);
        analysisIntent.putExtra("email", email);
        analysisIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        analysisIntent.putExtra("spo2before", spo2before);
        analysisIntent.putExtra("hrbefore", hrbefore);
        analysisIntent.putExtra("distanceMeasured", distanceMeasured);
        analysisIntent.putExtra("Test Conductivity Status", testConductivityStatus);
        analysisIntent.putExtra("stepCount", stepsTaken);
        analysisIntent.putExtra("passport", passport);
        analysisIntent.putExtra("selectedClinician", selectedClinician);
        analysisIntent.putExtra("consultationMethod", bookingMethod);
        analysisIntent.putExtra("healthCondition", condition);
        analysisIntent.putExtra("selectedClinician", selectedClinician);
        analysisIntent.putExtra("password", password);
        analysisIntent.putExtra("username", username);
        analysisIntent.putExtra("phoneNumber", phoneNumber);
        analysisIntent.putExtra("age", age);
        analysisIntent.putExtra("bookingDate", bookingDate);
        analysisIntent.putExtra("bookingTime", bookingTime);
        analysisIntent.putExtra("weight", weight);
        analysisIntent.putExtra("height", height);
        analysisIntent.putExtra("address", address);
        analysisIntent.putExtra("targetDistance", targetDistance);
        analysisIntent.putExtra("Turn count", turncount);
        analysisIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created
        startActivity(analysisIntent);
        finish();
    }
}
