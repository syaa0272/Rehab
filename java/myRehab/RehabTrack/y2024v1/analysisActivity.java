package myRehab.RehabTrack.y2024v1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.FirebaseDatabase;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.ScatterChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.ScatterData;
import com.github.mikephil.charting.data.ScatterDataSet;
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.github.mikephil.charting.interfaces.datasets.IScatterDataSet;

import java.util.ArrayList;
import java.util.Calendar;
import java.time.LocalDate;

public class analysisActivity extends AppCompatActivity {


    //     https://www.javatpoint.com/java-localdate
    // version 2 cannot
//    protected void onResume() {
//        super.onResume();
//
//        LocalDate expirationDate = LocalDate.now();
//        LocalDate a = LocalDate.of(2023, 9, 30);
//        if (expirationDate.isEqual(a))
//            finish();
//    }

    //version 3
    //Calendar expirationDate;
//    protected void onResume() {
//        super.onResume();
//
//        //version 1
//        Calendar expirationDate = Calendar.getInstance();
//        expirationDate.set(2024, 10, 13);  //hardcoded expiration date
//        Calendar t = Calendar.getInstance();  //Calendar with current time/date
//        if (t.compareTo(expirationDate) == 1)
//            finish();
//    }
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
    int stepsTaken;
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

    TextView firstTimeTestAlert;
    TextView nameTextView;
    TextView stepsTakenTextView;
    TextView distanceMeasuredTextView;
    TextView lapsTakenTextView;
    TextView conductivityStatusTextView;
    TextView achievementTextView;
    TextView borgscaleB4TextView;
    TextView spo2B4TextView;
    TextView heartrateB4TextView;

    // Variable Declaration
    Button continuePostMeasurementButton;
    Button start6MWTButton;
    String sharedTimestamp, turncount; // TODO-IJN: Shared timestamp patient data collection is created

    FirestoreDatabase firestoreDatabase;

    private static final String TAG = "analysisActivity";
   // private LineChart mChart;
    private BarChart mChart;

    //      1.0     Start 6MWT Function
    public void start6MWTButton (View view){
        Log.d("BUTTONS","start6MWTButton" +" is tapped");

        // Intent SixMWTIntent = new Intent(getApplicationContext(), algorithm.class);
       //SixMWTIntent.putExtra("name", name);
       // SixMWTIntent.putExtra("email", email);
       // Intent SixMWTIntent = new Intent(getApplicationContext(),  ListViewBorgScaleActivity.class);
        Intent borgscaleintent = new Intent(getApplicationContext(), borgscale.class);

        borgscaleintent.putExtra("name", name);
        borgscaleintent.putExtra("email", email);
        borgscaleintent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        borgscaleintent.putExtra("spo2before", spo2before);
        borgscaleintent.putExtra("hrbefore", hrbefore);
        borgscaleintent.putExtra("distanceMeasured", distanceMeasured);
        borgscaleintent.putExtra("rotationCounterValue", rotationCounterValue);
        borgscaleintent.putExtra("Test Conductivity Status", testConductivityStatus);
        borgscaleintent.putExtra("stepCount", stepsTaken);
        borgscaleintent.putExtra("passport", passport);
        borgscaleintent.putExtra("selectedClinician", selectedClinician);
        borgscaleintent.putExtra("consultationMethod", bookingMethod);
        borgscaleintent.putExtra("healthCondition", condition);
        borgscaleintent.putExtra("selectedClinician", selectedClinician);
        borgscaleintent.putExtra("password", password);
        borgscaleintent.putExtra("username", username);
        borgscaleintent.putExtra("phoneNumber", phoneNumber);
        borgscaleintent.putExtra("age", age);
        borgscaleintent.putExtra("bookingDate", bookingDate);
        borgscaleintent.putExtra("bookingTime", bookingTime);
        borgscaleintent.putExtra("weight", weight);
        borgscaleintent.putExtra("height", height);
        borgscaleintent.putExtra("gender", gender);
        borgscaleintent.putExtra("address", address);
        borgscaleintent.putExtra("targetDistance", targetDistance);
        borgscaleintent.putExtra("Turn count", turncount);
        borgscaleintent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created



//        startActivity(new Intent(getApplicationContext(), preTest.class));
        startActivity(borgscaleintent);
        finish();
    }


    //      2.0     Back Button Function
    public void backButton(View view){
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
        setContentView(R.layout.activity_analysis);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());


//        // Retrieve shared timestamp from intent
//        String sharedTimestamp = getIntent().getStringExtra("sharedTimestamp");
//        // Initialize Firestore with the shared timestamp
//        FirestoreDatabase firestoreDB = new FirestoreDatabase(sharedTimestamp);

        FirebaseDatabase.getInstance().setPersistenceEnabled(true);

        //      3.1     Initializing Views
        firstTimeTestAlert = findViewById(R.id.firstTimeTestAlert);
        nameTextView = findViewById(R.id.nameTextView);
        stepsTakenTextView = findViewById(R.id.stepsTakenTextView);
        distanceMeasuredTextView = findViewById(R.id.distanceMeasuredTextView);
        lapsTakenTextView = findViewById(R.id.lapsTakenTextView);
        conductivityStatusTextView = findViewById(R.id.conductivityStatusTextView);
        achievementTextView = findViewById(R.id.achievementTextView);
        continuePostMeasurementButton = findViewById(R.id.continuePostMeasurementButton);
        start6MWTButton = findViewById(R.id.start6MWTButton);

        mChart = findViewById(R.id.lineChart);

        //      3.2     Initializing Views Visibility
        firstTimeTestAlert.setVisibility(View.GONE);
        mChart.setVisibility(View.GONE);
        nameTextView.setVisibility(View.INVISIBLE);
        stepsTakenTextView.setVisibility(View.INVISIBLE);
        distanceMeasuredTextView.setVisibility(View.INVISIBLE);
        lapsTakenTextView.setVisibility(View.INVISIBLE);
        conductivityStatusTextView.setVisibility(View.INVISIBLE);
        achievementTextView.setVisibility(View.INVISIBLE);

        // Initially, the start6mwtButton is visible and the continuePostMeasurementButton is invisible
        start6MWTButton.setVisibility(View.VISIBLE);
        continuePostMeasurementButton.setVisibility(View.INVISIBLE);


        //      3.3     Getting Data from SharedPreferences db
        SharedPreferences prefs = getSharedPreferences("analysisStatusKey", MODE_PRIVATE);
        int analysisStatusKey = prefs.getInt("analysisStatusKey", 0); //0 is the default value.

       /* SharedPreferences.Editor editor = prefs.edit();
        editor.putString("selectedBorgscaleB4", selectedBorgscaleB4);
        editor.putInt("spo2before", spo2before);
        editor.putInt("hrbefore", hrbefore);
        editor.apply(); */

        SharedPreferences firstTimeKeyeditor = getSharedPreferences("firstTimeKey", MODE_PRIVATE);
        int firstTimeKey = firstTimeKeyeditor.getInt("firstTimeKey", 0);

        //      3.4     Getting Passed Intent Extras
       /* Intent intent = getIntent();
        name = intent.getStringExtra("name");
        email = intent.getStringExtra("email"); */

        Intent analysisIntent = getIntent();

        name = analysisIntent.getStringExtra("name");
        email = analysisIntent.getStringExtra("email");
        selectedBorgscaleB4 = analysisIntent.getStringExtra("selectedBorgscaleB4");
        spo2before = analysisIntent.getIntExtra("spo2before", 0); // 0 is the default value if "spo2before" key does not exist
        hrbefore = analysisIntent.getIntExtra("hrbefore", 0); // 0 is the default value if "spo2before" key does not exist
        phoneNumber = analysisIntent.getStringExtra("phoneNumber");
        passport = analysisIntent.getStringExtra("passport");
        weight = analysisIntent.getStringExtra("weight");
        height = analysisIntent.getStringExtra("height");
        age = analysisIntent.getStringExtra("age");
        username = analysisIntent.getStringExtra("username");
        password = analysisIntent.getStringExtra("password");
        address = analysisIntent.getStringExtra("address");
        gender = analysisIntent.getStringExtra("gender");
        selectedClinician = analysisIntent.getStringExtra("selectedClinician");
        bookingMethod = analysisIntent.getStringExtra("consultationMethod");
        condition = analysisIntent.getStringExtra("healthCondition");
        bookingDate  = analysisIntent.getStringExtra("bookingDate");
        bookingTime  = analysisIntent.getStringExtra("bookingTime");
        targetDistance = analysisIntent.getStringExtra("targetDistance");
        turncount = analysisIntent.getStringExtra("Turn count");
        sharedTimestamp = analysisIntent.getStringExtra("Shared Timestamp"); // TODO-IJN: Shared timestamp patient data collection is created

        Log.d("ANALYSIS", "AnalysisStatusKey: " + analysisStatusKey);
        Log.d("ANALYSIS", "firstTimeKey: " + firstTimeKey);
        Log.d("ANALYSIS", "Name: " + name);
        Log.d("ANALYSIS", "Email: " + email);
        Log.d("ANALYSIS", "Username: " + username);
        Log.d("ANALYSIS", "Password: " + password);
        Log.d("ANALYSIS", "phoneNumber: " + phoneNumber);
        Log.d("ANALYSIS", "Passport: " + passport);
        Log.d("ANALYSIS", "weight: " + weight);
        Log.d("ANALYSIS", "Height: " + height);
        Log.d("ANALYSIS", "bookingDate: " + bookingDate);
        Log.d("ANALYSIS", "bookingTime: " + bookingTime);
        Log.d("ANALYSIS", "selectedClinician: " + selectedClinician);
        Log.d("ANALYSIS", "Address: " + address );
        Log.d("ANALYSIS", "Gender: " + gender );
        Log.d("ANALYSIS", "Age: " + age );
        Log.d("ANALYSIS", "targetdistance: " + targetDistance );
        Log.d("ANALYSIS", "Borg scale: " + selectedBorgscaleB4);
        Log.d("ANALYSIS", "spo2before: " + spo2before);
        Log.d("ANALYSIS", "hfbefore: " + hrbefore);
        Log.d("ANALYSIS", "Turn count: " + turncount);
        Log.d("ANALYSIS", "Shared Timestamp " + sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created


        //      3.5     User Flow to Analysis Activity Controller
        /*
        * From sharedPreferences :
        * analysisStatusKey = 1 : user opened from dashboard
        * analysisStatusKey = 2 : user opened from 6MWT
        * firstTimeKey = 1 : User has conducted a test
        * */
        if (firstTimeKey == 1){
            // User had conducted a test for one time

            //      3.5.1       Get User Test History
            SharedPreferences testHistory = getSharedPreferences("testHistory", MODE_PRIVATE);
            stepsTaken = testHistory.getInt("stepCount", 0);
            distanceMeasured = testHistory.getFloat("distanceMeasured", 0);
            rotationCounterValue = testHistory.getInt("rotationCounterValue", 0);
            testConductivityStatus = testHistory.getString("conductivityStatus", " ");

            //      3.5.2       Setting Visibility for Text Views For One Test Conducted Case
            nameTextView.setVisibility(View.VISIBLE);
            stepsTakenTextView.setVisibility(View.VISIBLE);
            distanceMeasuredTextView.setVisibility(View.VISIBLE);
            lapsTakenTextView.setVisibility(View.VISIBLE);
            conductivityStatusTextView.setVisibility(View.INVISIBLE);
            achievementTextView.setVisibility(View.INVISIBLE);
            continuePostMeasurementButton.setVisibility(View.VISIBLE);

            mChart.setVisibility(View.INVISIBLE); // TODO-IJN: Disable the chart function temporary

            if (analysisStatusKey == 1){
                //      3.5.3       User Directed from Dashboard
                nameTextView.setText("Name: "+ name);
                stepsTakenTextView.setText(String.valueOf(stepsTaken));
                distanceMeasuredTextView.setText(String.format("%.2f", distanceMeasured));
                lapsTakenTextView.setText(String.valueOf(rotationCounterValue));
                conductivityStatusTextView.setText(testConductivityStatus);

                continuePostMeasurementButton.setVisibility(View.INVISIBLE);
                start6MWTButton.setVisibility(View.VISIBLE);

            }else if (analysisStatusKey == 2){
                //      3.5.4       User Directed from 6MWT Activity
                continuePostMeasurementButton.setVisibility(View.INVISIBLE);
                start6MWTButton.setVisibility(View.VISIBLE);

                if ( ((distanceMeasured == 0) && (stepsTaken == 0))
                     || Double.isNaN((double)distanceMeasured)
                     || distanceMeasured == 0){
                    // user did not take any step nor any distance
                    testConductivityStatus = "Test was not completed";
                }else {

                    float percentage = (distanceMeasured / 440) * 100;
                    testConductivityStatus = String.format("%.2f", percentage) + "%";

                }

                nameTextView.setText("Name: "+ name);
                stepsTakenTextView.setText(String.valueOf(stepsTaken));

                if (Double.isNaN((double) distanceMeasured)){
                    distanceMeasured = 0;
                    distanceMeasuredTextView.setText("0 m");
                }else {
                    distanceMeasuredTextView.setText( String.format("%.2f", distanceMeasured) + "m");
                }

                lapsTakenTextView.setText(String.valueOf(rotationCounterValue));
                conductivityStatusTextView.setText(testConductivityStatus);

                conductivityStatusTextView.setVisibility(View.INVISIBLE);
                achievementTextView.setVisibility(View.INVISIBLE);

                start6MWTButton.setVisibility(View.INVISIBLE);
                continuePostMeasurementButton.setVisibility(View.VISIBLE);
            }
        }else{
            //      3.5.5       User Opened First Time Case
            firstTimeTestAlert.setVisibility(View.VISIBLE);
            start6MWTButton.setVisibility(View.VISIBLE);
            continuePostMeasurementButton.setVisibility(View.INVISIBLE);
        }
        //TODO-HY: TEMPORARY DISABLE //mChartFunction();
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
        /*
        * analysisStatusKey = 1 : user opened from dashboard
        * analysisStatusKey = 2 : user opened from 6MWT
        */
        SharedPreferences prefs = getSharedPreferences("analysisStatusKey", MODE_PRIVATE);
        int analysisStatusKey = prefs.getInt("analysisStatusKey", 0);
        if (analysisStatusKey == 1 || analysisStatusKey == 2){
            Intent analysisBackIntent = new Intent(this, dashboardActivity.class);
            analysisBackIntent.putExtra("name", name);

        }
    }

    //to pass values to post test measurements, after clicking continue button
    public void continuePostMeasurementButton(View view) {
        Log.d("BUTTONS","continuePostMeasurementButton" +" is tapped");

        Intent continuePostMeasurementintent = new Intent(getApplicationContext(), borgscale_after.class);
        continuePostMeasurementintent.putExtra("name", name);
        continuePostMeasurementintent.putExtra("email", email);
        continuePostMeasurementintent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        continuePostMeasurementintent.putExtra("spo2before", spo2before);
        continuePostMeasurementintent.putExtra("hrbefore", hrbefore);
        continuePostMeasurementintent.putExtra("distanceMeasured", distanceMeasured);
        continuePostMeasurementintent.putExtra("rotationCounterValue", rotationCounterValue);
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
        continuePostMeasurementintent.putExtra("gender", gender);
        continuePostMeasurementintent.putExtra("address", address);
        continuePostMeasurementintent.putExtra("targetDistance", targetDistance);
        continuePostMeasurementintent.putExtra("Turn count", turncount);
        continuePostMeasurementintent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        startActivity(continuePostMeasurementintent);
        finish();
    }

    //graph

    public void mChartFunction() {
        mChart.setDragEnabled(true);
        mChart.setScaleEnabled(false);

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

        YAxis rightYAxis = mChart.getAxisRight();
        rightYAxis.setEnabled(false);

        YAxis leftYAxis = mChart.getAxisLeft();
        leftYAxis.setAxisMinimum(0f); // Set the minimum value
        leftYAxis.setAxisMaximum(800f); // Set the maximum value
        leftYAxis.setLabelCount(7); // Adjust the number of labels as needed

        Description description = new Description();
        description.setEnabled(false); // Disable the description label
        mChart.setDescription(description);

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
