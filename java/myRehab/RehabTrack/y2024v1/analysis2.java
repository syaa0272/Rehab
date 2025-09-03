package myRehab.RehabTrack.y2024v1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class analysis2 extends AppCompatActivity {

    //  Table of Contents
    //      0.0     Variables Declaration
    //      1.0     Start 6MWT Function
    //      2.0     Back Button Function
    //      3.0     OnCreate Method
    //      3.1     Initializing Views
    //      3.2     Initializing Views Visibility
    //      3.3     Getting Data from SharedPreferences db
    //      3.4     Getting Passed Intent Extras
    //      3.5     User Flow to Analysis Activity Controller
    //      3.5.1   Get User Test History
    //      3.5.2   Setting Visibility for Text Views For One Test Conducted Case
    //      3.5.3   User Directed from Dashboard
    //      3.5.4   User Directed from 6MWT Activity
    //      3.5.5   User Opened First Time Case
    //      3.6     mChart Visualization Block


    //      0.0     Variables Declaration
    String name = "";
    String email = "";
    int stepsTaken = 0;
    int rotationCounterValue;
    float distanceMeasured = 0f;
    String selectedBorgscaleB4 = "";
    String selectedBorgscaleAfter = "";
    String testConductivityStatus = "";
    int spo2before;
    int spo2after;
    int hrbefore;
    int hrafter;
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "", bookingTime = "",selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="";
    String sharedTimestamp, turncount; // TODO-IJN: Shared timestamp patient data collection is created

    TextView firstTimeTestAlert;
    TextView nameTextView;
    TextView stepsTakenTextView;
    TextView distanceMeasuredTextView;
    TextView lapsTakenTextView;
    TextView conductivityStatusTextView;
    TextView borgscaleB4TextView;
    TextView borgscaleAfterTextView;
    TextView spo2B4TextView;
    TextView spo2AfterTextView;
    TextView heartrateB4TextView;
    TextView heartrateAfterTextView;
    TableLayout hrDuring6MWTLayout;
    // Variable Declaration
    Button QuitTestButton;

    FirestoreDatabase firestoreDatabase;

    private FirebaseFirestore db;
    // HR from wearable UI
    private TextView hrTimestampTextView, hrValuesTextView;
    private List<HeartRateRecord> wearableHeartRates; // list to hold parsed wearable HR data

    private static final String TAG = "analysis2";
    private BarChart mChart;

    //      2.0     Back Button Function
    public void backButton(View view){
        // Set Status Key in db for controlling Activity UI
        SharedPreferences.Editor editor =
                getSharedPreferences( "analysisStatusKey", MODE_PRIVATE).edit();
        editor.putInt("analysisStatusKey", 1);
        editor.apply();
        finish();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        // Set Status Key in db for controlling Activity UI
        SharedPreferences.Editor editor =
                getSharedPreferences( "analysisStatusKey", MODE_PRIVATE).edit();
        editor.putInt("analysisStatusKey", 1);
        editor.apply();
        finish();
    }

    //      3.0     OnCreate Method
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analysis2);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());

        // Initialize FirestoreDatabase
        firestoreDatabase = new FirestoreDatabase();

        //      3.1     Initializing Views
        nameTextView = findViewById(R.id.nameTextView);
        stepsTakenTextView = findViewById(R.id.stepsTakenTextView);
        distanceMeasuredTextView = findViewById(R.id.distanceMeasuredTextView);
       // lapsTakenTextView = findViewById(R.id.lapsTakenTextView);
        // conductivityStatusTextView = findViewById(R.id.conductivityStatusTextView); // TODO-IJN: temporary hide
        spo2B4TextView = findViewById(R.id.spo2B4TextView);
        borgscaleB4TextView = findViewById(R.id.borgscaleB4TextView);
        heartrateB4TextView = findViewById(R.id.heartrateB4TextView);
        spo2AfterTextView = findViewById(R.id.spo2AfterTextView);
        borgscaleAfterTextView = findViewById(R.id.borgscaleAfterTextView);
        heartrateAfterTextView = findViewById(R.id.heartrateAfterTextView);

        // HR from wearable
        hrTimestampTextView = findViewById(R.id.hrTimestamp);
        hrValuesTextView = findViewById(R.id.hrValues);
        hrDuring6MWTLayout = findViewById(R.id.hrDuring6MWT);

        QuitTestButton = findViewById(R.id.QuitTestButton);


        // mChart = findViewById(R.id.lineChart);// TODO-IJN: Chart function temporary disabled

        FirebaseDatabase.getInstance().setPersistenceEnabled(true);

        //      3.2     Initializing Views Visibility

        // mChart.setVisibility(View.VISIBLE); // // TODO-IJN: temporary hide
        nameTextView.setVisibility(View.VISIBLE);
        stepsTakenTextView.setVisibility(View.VISIBLE);
        distanceMeasuredTextView.setVisibility(View.VISIBLE);
        //lapsTakenTextView.setVisibility(View.VISIBLE);
        // conductivityStatusTextView.setVisibility(View.INVISIBLE); // TODO-IJN: temporary hide
        spo2B4TextView.setVisibility(View.VISIBLE);
        borgscaleB4TextView.setVisibility(View.VISIBLE);
        heartrateB4TextView.setVisibility(View.VISIBLE);
        spo2AfterTextView.setVisibility(View.VISIBLE);
        borgscaleAfterTextView.setVisibility(View.VISIBLE);
        heartrateAfterTextView.setVisibility(View.VISIBLE);
        QuitTestButton.setVisibility(View.VISIBLE);


        //      3.3     Getting Data from SharedPreferences db
        SharedPreferences prefs = getSharedPreferences("analysisStatusKey", MODE_PRIVATE);
        int analysisStatusKey = prefs.getInt("analysisStatusKey", 0); //0 is the default value.

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("selectedBorgscaleB4", selectedBorgscaleB4);
        editor.putInt("spo2before", spo2before);
        editor.putInt("hrbefore", hrbefore);
        editor.putString("selectedBorgscaleAfter", selectedBorgscaleAfter);
        editor.putInt("spo2after", spo2after);
        editor.putInt("hrafter", hrafter);
        editor.apply();

        SharedPreferences firstTimeKeyeditor = getSharedPreferences("firstTimeKey", MODE_PRIVATE);
        int firstTimeKey = firstTimeKeyeditor.getInt("firstTimeKey", 0);

        //      3.4     Getting Passed Intent Extras
       /* Intent intent = getIntent();
        name = intent.getStringExtra("name");
        email = intent.getStringExtra("email"); */

        // Getting user information passed from measureHR_after.java
        Intent EndTestIntent = getIntent();

        name = EndTestIntent.getStringExtra("name");
        email = EndTestIntent.getStringExtra("email");
        selectedBorgscaleB4 = EndTestIntent.getStringExtra("selectedBorgscaleB4");
        selectedBorgscaleAfter = EndTestIntent.getStringExtra("selectedBorgscaleAfter");
        spo2before = EndTestIntent.getIntExtra("spo2before", 0); // 0 is the default value if "spo2before" key does not exist
        spo2after = EndTestIntent.getIntExtra("spo2after", 0);
        hrbefore = EndTestIntent.getIntExtra("hrbefore", 0); // 0 is the default value if "spo2before" key does not exist
        hrafter = EndTestIntent.getIntExtra("hrafter", 0);
        distanceMeasured  = EndTestIntent.getFloatExtra("distanceMeasured", 0);
        stepsTaken = EndTestIntent.getIntExtra("stepCount", 0);
        testConductivityStatus = EndTestIntent.getStringExtra("Test Conductivity Status");
        phoneNumber = EndTestIntent.getStringExtra("phoneNumber");
        passport = EndTestIntent.getStringExtra("passport");
        weight = EndTestIntent.getStringExtra("weight");
        height = EndTestIntent.getStringExtra("height");
        age = EndTestIntent.getStringExtra("age");
        username = EndTestIntent.getStringExtra("username");
        password = EndTestIntent.getStringExtra("password");
        address = EndTestIntent.getStringExtra("address");
        gender = EndTestIntent.getStringExtra("gender");
        selectedClinician = EndTestIntent.getStringExtra("selectedClinician");
        bookingMethod = EndTestIntent.getStringExtra("consultationMethod");
        condition = EndTestIntent.getStringExtra("healthCondition");
        bookingDate  = EndTestIntent.getStringExtra("bookingDate");
        bookingTime  = EndTestIntent.getStringExtra("bookingTime");
        targetDistance = EndTestIntent.getStringExtra("targetDistance");
        turncount = EndTestIntent.getStringExtra("Turn count");
        sharedTimestamp = EndTestIntent.getStringExtra("Shared Timestamp"); // TODO-IJN: Shared timestamp patient data collection is created

        Log.d("FINAL ANALYSIS", "Username: " + username);
        Log.d("FINAL ANALYSIS", "Password: " + password);
        Log.d("FINAL ANALYSIS", "phoneNumber: " + phoneNumber);
        Log.d("FINAL ANALYSIS", "Passport: " + passport);
        Log.d("FINAL ANALYSIS", "weight: " + weight);
        Log.d("FINAL ANALYSIS", "Height: " + height);
        Log.d("FINAL ANALYSIS", "bookingDate: " + bookingDate);
        Log.d("FINAL ANALYSIS", "selectedClinician: " + selectedClinician);
        Log.d("FINAL ANALYSIS", "Address: " + address );
        Log.d("FINAL ANALYSIS", "Gender: " + gender );
        Log.d("FINAL ANALYSIS", "Age: " + age );
        Log.d("FINAL ANALYSIS", "targetdistance: " + targetDistance );

        Log.d("FINAL ANALYSIS", "Name: " + name);
        Log.d("FINAL ANALYSIS", "Email: " + email);
        Log.d("FINAL ANALYSIS", "Borg scale B4: " + selectedBorgscaleB4);
        Log.d("FINAL ANALYSIS", "Borg scale After: " + selectedBorgscaleAfter);
        Log.d("FINAL ANALYSIS", "spo2before: " + spo2before);
        Log.d("FINAL ANALYSIS", "spo2after: " + spo2after);
        Log.d("FINAL ANALYSIS", "hrbefore: " + hrbefore);
        Log.d("FINAL ANALYSIS", "hrafter: " + hrafter);
        Log.d("FINAL ANALYSIS", "Distance: " + distanceMeasured );
        Log.d("FINAL ANALYSIS", "Total Steps Taken: " + stepsTaken);
        Log.d("FINAL ANALYSIS", "Test Conductivity Status: " + testConductivityStatus);
        Log.d("FINAL ANALYSIS", "Turn count: " + turncount);
        Log.d("FINAL ANALYSIS", "Shared Timestamp: "+ sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        // TODO-HY: retrieve wearable heart rate
        db = FirebaseFirestore.getInstance();
        db.collection("IJN DATA COLLECTION")
                .document(sharedTimestamp)
                .collection("6MWT RESULTS")
                .document("heart_rates")
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String rawHrData = documentSnapshot.getString("dataCSV");
                        if (rawHrData != null) {
                            wearableHeartRates = HeartRateRecord.parseFromCSV(rawHrData);

                            // Build timestamp string (left)
                            StringBuilder timestampBuilder = new StringBuilder();
                            // Build heart rate string (right)
                            StringBuilder hrValuesBuilder = new StringBuilder();

                            for (HeartRateRecord rec : wearableHeartRates) {
                                timestampBuilder.append(rec.getTimestamp()).append("\n");
                                hrValuesBuilder.append(rec.getHeartRate()).append("\n");
                            }

                            // Set textViews
                            hrDuring6MWTLayout.setVisibility(View.VISIBLE);
                            hrTimestampTextView.setText(timestampBuilder.toString());
                            hrValuesTextView.setText(hrValuesBuilder.toString());
                        }
                    }
                    else {
                        hrDuring6MWTLayout.setVisibility(View.GONE);
                        Log.d(TAG, "No HR data found at heart_rates document");
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Failed to fetch HR data", e));



        nameTextView.setText("Name: "+ name);
        /*
        stepsTakenTextView.setText("Number of steps taken: " + stepsTaken);
        distanceMeasuredTextView.setText("Total distance measured: " + String.format("%.2f", distanceMeasured) + "m" );
        conductivityStatusTextView.setText("Test conductivity status: " + testConductivityStatus);
        borgscaleB4TextView.setText("Fatigue Level before 6MWT: " + selectedBorgscaleB4);
        spo2B4TextView.setText("Spo2 before 6MWT (%): " + spo2before);
        heartrateB4TextView.setText("Heart Rate before 6MWT (bpm): " + hrbefore);
            borgscaleAfterTextView.setText("Fatigue Level after 6MWT: " + selectedBorgscaleAfter);
            spo2AfterTextView.setText("Spo2 after 6MWT (%): " + spo2after);
            heartrateAfterTextView.setText("Heart Rate after 6MWT (bpm): " + hrafter);
            */

        stepsTakenTextView.setText(String.valueOf(stepsTaken));
        distanceMeasuredTextView.setText( String.format("%.2f", distanceMeasured));
       // conductivityStatusTextView.setText(testConductivityStatus); // TODO-IJN: temporary hide
        borgscaleB4TextView.setText(selectedBorgscaleB4);
        spo2B4TextView.setText(String.valueOf(spo2before));
        heartrateB4TextView.setText(String.valueOf(hrbefore));
        borgscaleAfterTextView.setText(selectedBorgscaleAfter);
        spo2AfterTextView.setText(String.valueOf(spo2after));
        heartrateAfterTextView.setText(String.valueOf(hrafter));

        // HR from wearable UI


        // Sending to DB - add a button and send by onClick
                // ParseDB parseDB = new ParseDB();
                // parseDB.saveToDatabase("PatientDatabase", name, email, stepsTaken, String.format("%.2f", distanceMeasured), testConductivityStatus);
                firestoreDatabase = new FirestoreDatabase();
                //firestoreDatabase.saveToDatabase("6MWT Results" ,name, email, stepsTaken, String.format("%.2f", distanceMeasured), testConductivityStatus, spo2before, selectedBorgscaleB4,hrbefore, spo2after, selectedBorgscaleAfter,hrafter);

        // TODO-IJN: Save 6MWT data to firestore
        firestoreDatabase.saveToIJN6MWT(sharedTimestamp, stepsTaken, String.format("%.2f", distanceMeasured), testConductivityStatus, spo2before, selectedBorgscaleB4,hrbefore, spo2after, selectedBorgscaleAfter,hrafter, turncount);

            //mChartFunction(); // TODO-IJN: Chart function temporary disabled
    }


    public void QuitTestButton(View view) {

        Intent QuitTestIntent = new Intent(getApplicationContext(), dashboardActivity.class);

        QuitTestIntent.putExtra("name", name);
        QuitTestIntent.putExtra("email", email);
        QuitTestIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        QuitTestIntent.putExtra("selectedBorgscaleAfter", selectedBorgscaleAfter);
        QuitTestIntent.putExtra("spo2before", spo2before);
        QuitTestIntent.putExtra("spo2after", spo2after);
        QuitTestIntent.putExtra("hrbefore",hrbefore);
        QuitTestIntent.putExtra("hrafter",hrafter);
        QuitTestIntent.putExtra("distanceMeasured", distanceMeasured);
        QuitTestIntent.putExtra("Test Conductivity Status", testConductivityStatus);
        QuitTestIntent.putExtra("stepCount", stepsTaken);
        QuitTestIntent.putExtra("passport", passport);
        QuitTestIntent.putExtra("selectedClinician", selectedClinician);
        QuitTestIntent.putExtra("consultationMethod", bookingMethod);
        QuitTestIntent.putExtra("healthCondition", condition);
        QuitTestIntent.putExtra("selectedClinician", selectedClinician);
        QuitTestIntent.putExtra("password", password);
        QuitTestIntent.putExtra("username", username);
        QuitTestIntent.putExtra("phoneNumber", phoneNumber);
        QuitTestIntent.putExtra("age", age);
        QuitTestIntent.putExtra("bookingDate", bookingDate);
        QuitTestIntent.putExtra("bookingTime", bookingTime);
        QuitTestIntent.putExtra("weight", weight);
        QuitTestIntent.putExtra("height", height);
        QuitTestIntent.putExtra("address", address);
        QuitTestIntent.putExtra("targetDistance", targetDistance);
        QuitTestIntent.putExtra("Turn count", turncount);
        QuitTestIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        startActivity(QuitTestIntent);

        finish();


    }

    //      3.6     mChart Visualization Block
    //graph

    public void mChartFunction() {
        mChart.setDragEnabled(true);
        mChart.setScaleEnabled(false);

        Description description = new Description();
        description.setEnabled(false); // Disable the description label
        mChart.setDescription(description);

        // Convert the target distance string to a float
        float targetDistanceFloat = Float.parseFloat(targetDistance);

        // User distance covered
        ArrayList<BarEntry> userDistance = new ArrayList<>();
        userDistance.add(new BarEntry(2, distanceMeasured));

        // Target distance
        ArrayList<BarEntry> targetDistances = new ArrayList<>();
        targetDistances.add(new BarEntry(1, targetDistanceFloat));

        // Create bar data sets
        BarDataSet userDataSet = new BarDataSet(userDistance, "Distance taken (m)");
        userDataSet.setColor(Color.GREEN);

        BarDataSet targetDataSet = new BarDataSet(targetDistances, "Targeted Distance (m)");
        targetDataSet.setColor(Color.RED);

        //delete right y axis
        YAxis rightYAxis = mChart.getAxisRight();
        rightYAxis.setEnabled(false);

        YAxis leftYAxis = mChart.getAxisLeft();
        leftYAxis.setAxisMinimum(0f); // Set the minimum value
        leftYAxis.setAxisMaximum(800f); // Set the maximum value
        leftYAxis.setLabelCount(7); // Adjust the number of labels as needed

        // Create data sets
        ArrayList<IBarDataSet> dataSets = new ArrayList<>();
        dataSets.add(userDataSet);
        dataSets.add(targetDataSet);

        // Bar data
        BarData barData = new BarData(dataSets);
        barData.setBarWidth(0.4f);

        // Set data to mChart
        BarChart barChart = (BarChart) mChart; // Cast the chart to BarChart
        barChart.setData(barData);

        // Hide x-axis labels and grid lines
        barChart.getXAxis().setEnabled(false);
    }



}