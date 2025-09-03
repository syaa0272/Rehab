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

public class borgscale<InstanceState> extends AppCompatActivity {
    private static final String TAG = "BorgScaleBefore";// LOGGING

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

    ListView listview;

    FirestoreDatabase firestoreDatabase;
    String sharedTimestamp; // TODO-IJN: Shared timestamp patient data collection is created


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.borgscale);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());


        listview = (ListView) findViewById(R.id.borgscaleListView);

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
                String selectedItem = (String) parent.getItemAtPosition(position);
                selectedBorgscaleB4 = selectedItem; // assign the value to the variable


                Intent borgscaleintent = new Intent(borgscale.this, analysisActivity.class);

                borgscaleintent.putExtra("selectedBorgscaleB4", selectedItem);

                //firestoreDatabase = new FirestoreDatabase();
                //firestoreDatabase.saveToDatabase("users" ,name, email, stepsTaken, String.format("%.2f", distanceMeasured), testConductivityStatus, spo2before, selectedBorgscaleB4, hrbefore);
            }

        });

        //receive name and email from analysisActivity.java
        Intent borgscaleintent = getIntent();
        name = borgscaleintent.getStringExtra("name");
        email = borgscaleintent.getStringExtra("email");
        phoneNumber = borgscaleintent.getStringExtra("phoneNumber");
        passport = borgscaleintent.getStringExtra("passport");
        weight = borgscaleintent.getStringExtra("weight");
        height = borgscaleintent.getStringExtra("height");
        age = borgscaleintent.getStringExtra("age");
        username = borgscaleintent.getStringExtra("username");
        password = borgscaleintent.getStringExtra("password");
        address = borgscaleintent.getStringExtra("address");
        gender = borgscaleintent.getStringExtra("gender");
        selectedClinician = borgscaleintent.getStringExtra("selectedClinician");
        bookingMethod = borgscaleintent.getStringExtra("consultationMethod");
        condition = borgscaleintent.getStringExtra("healthCondition");
        bookingDate  = borgscaleintent.getStringExtra("bookingDate");
        bookingTime  = borgscaleintent.getStringExtra("bookingTime");
        targetDistance = borgscaleintent.getStringExtra("targetDistance");
        sharedTimestamp = borgscaleintent.getStringExtra("Shared Timestamp"); // TODO-IJN: Shared timestamp patient data collection is created


        Log.d("BORGSCALEB4", "Name: " + name);
        Log.d("BORGSCALEB4", "Email: " + email);
        Log.d("BORGSCALEB4", "Username: " + username);
        Log.d("BORGSCALEB4", "Password: " + password);
        Log.d("BORGSCALEB4", "phoneNumber: " + phoneNumber);
        Log.d("BORGSCALEB4", "Passport: " + passport);
        Log.d("BORGSCALEB4", "weight: " + weight);
        Log.d("BORGSCALEB4", "Height: " + height);
        Log.d("BORGSCALEB4", "bookingDate: " + bookingDate);
        Log.d("BORGSCALEB4", "bookingTime: " + bookingTime);
        Log.d("BORGSCALEB4", "selectedClinician: " + selectedClinician);
        Log.d("BORGSCALEB4", "Address: " + address );
        Log.d("BORGSCALEB4", "Gender: " + gender );
        Log.d("BORGSCALEB4", "Age: " + age );
        Log.d("BORGSCALEB4", "targetdistance: " + targetDistance );
        Log.d("BORGSCALEB4", "Shared Timestamp " + sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created


    }
    public void startmeasureSpo2Button(View view){
        Log.d("BUTTONS","startmeasureSpo2Button" +" is tapped");

        Intent spo2Intent = new Intent(getApplicationContext(), instructionsmeasurement.class);
        spo2Intent.putExtra("name", name);
        spo2Intent.putExtra("email", email);
        spo2Intent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        spo2Intent.putExtra("passport", passport);
        spo2Intent.putExtra("selectedClinician", selectedClinician);
        spo2Intent.putExtra("healthCondition", condition);
        spo2Intent.putExtra("selectedClinician", selectedClinician);
        spo2Intent.putExtra("password", password);
        spo2Intent.putExtra("username", username);
        spo2Intent.putExtra("phoneNumber", phoneNumber);
        spo2Intent.putExtra("age", age);
        spo2Intent.putExtra("bookingDate", bookingDate);
        spo2Intent.putExtra("bookingTime", bookingTime);
        spo2Intent.putExtra("weight", weight);
        spo2Intent.putExtra("height", height);
        spo2Intent.putExtra("gender", gender);
        spo2Intent.putExtra("address", address);
        spo2Intent.putExtra("targetDistance", targetDistance);
        spo2Intent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created


        startActivity(spo2Intent);
        finish();

    }

    //public void backButton(View view) {

    @Override
    public void onBackPressed() {
        super.onBackPressed();

        Intent analysisIntent = new Intent(this, analysisActivity.class);
        analysisIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

        // analysisIntent.putExtra("Shared Timestamp", sharedTimestamp); // No data change, this line unnecessary for back to previous // TODO-IJN: Shared timestamp patient data collection is created

        analysisIntent.putExtra("passport", passport);
        analysisIntent.putExtra("Name", name);
        analysisIntent.putExtra("selectedClinician", selectedClinician);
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
        analysisIntent.putExtra("gender", gender);
        analysisIntent.putExtra("address", address);
        analysisIntent.putExtra("targetDistance", targetDistance);
        analysisIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created
        startActivity(analysisIntent);
        finish();
    }
}
