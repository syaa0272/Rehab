package myRehab.RehabTrack.y2024v1;

import static android.content.ContentValues.TAG;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestoreException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


import android.os.Bundle;

public class trendanalysis extends AppCompatActivity {

    String name = "";
    String email = "";
    int stepsTaken = 0;
    int rotationCounterValue;
    float distanceMeasured = 0f;
    String selectedBorgscaleB4 = "";
    String testConductivityStatus = "";
    int spo2before;
    int hrbefore, hrafter;
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "", bookingTime = "", selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trendanalysis);

        LineChart lineChart = findViewById(R.id.lineChart);
        LineChart spo2lineChart = findViewById(R.id.spo2lineChart);
        LineChart hrlineChart = findViewById(R.id.hrlineChart);

        Intent trendanalysisIntent = getIntent();
        name = trendanalysisIntent.getStringExtra("name");
        email = trendanalysisIntent.getStringExtra("email");
        phoneNumber = trendanalysisIntent.getStringExtra("phoneNumber");
        passport = trendanalysisIntent.getStringExtra("passport");
        weight = trendanalysisIntent.getStringExtra("weight");
        height = trendanalysisIntent.getStringExtra("height");
        age = trendanalysisIntent.getStringExtra("age");
        username = trendanalysisIntent.getStringExtra("username");
        password = trendanalysisIntent.getStringExtra("password");
        address = trendanalysisIntent.getStringExtra("address");
        gender = trendanalysisIntent.getStringExtra("gender");
        selectedClinician = trendanalysisIntent.getStringExtra("selectedClinician");
        bookingMethod = trendanalysisIntent.getStringExtra("consultationMethod");
        condition = trendanalysisIntent.getStringExtra("healthCondition");
        bookingDate  = trendanalysisIntent.getStringExtra("bookingDate");
        bookingTime  = trendanalysisIntent.getStringExtra("bookingTime");
        targetDistance = trendanalysisIntent.getStringExtra("targetDistance");

        Log.d("TREND ANALYSIS", "Username: " + username);
        Log.d("TREND ANALYSIS", "Password: " + password);
        Log.d("TREND ANALYSIS", "phoneNumber: " + phoneNumber);
        Log.d("TREND ANALYSIS", "Passport: " + passport);
        Log.d("TREND ANALYSIS", "weight: " + weight);
        Log.d("TREND ANALYSIS", "Height: " + height);
        Log.d("TREND ANALYSIS", "bookingDate: " + bookingDate);
        Log.d("TREND ANALYSIS", "bookingTime: " + bookingTime);
        Log.d("TREND ANALYSIS", "selectedClinician: " + selectedClinician);
        Log.d("TREND ANALYSIS", "Address: " + address );
        Log.d("TREND ANALYSIS", "Gender: " + gender );
        Log.d("TREND ANALYSIS", "Age: " + age );
        Log.d("TREND ANALYSIS", "targetdistance: " + targetDistance );

        Log.d("TREND ANALYSIS", "Name: " + name);
        Log.d("TREND ANALYSIS", "Email: " + email);

        //button that linked to website
        Button linktodashboard = (Button) findViewById(R.id.linktodashboardButton);
        linktodashboard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                //to access website/dashboard

                Intent rehabtrackdashboard = new Intent(Intent.ACTION_VIEW);
                rehabtrackdashboard.setData(Uri.parse("https://rehab-track-2a816617bc98.herokuapp.com/"));
                startActivity(rehabtrackdashboard);

            }
        });

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        CollectionReference collectionRef = db.collection("6MWT Results");// TODO-IJN DATA COLLECTION: change here to link what database

        collectionRef.orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(10)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot querySnapshot, @Nullable FirebaseFirestoreException e) {
                        if (e != null) {
                            Log.w(TAG, "Listen failed.", e);
                            return;
                        }

                        Description description = new Description();
                        description.setEnabled(false); // Disable the description label
                        lineChart.setDescription(description);

                        ArrayList<Entry> entries = new ArrayList<>();

                        List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                        int totalDocuments = documents.size();
                        int index = 0;

                        for (int i = 0; i < totalDocuments; i++) {
                            DocumentSnapshot document = documents.get(totalDocuments - i - 1);
                            if (document instanceof QueryDocumentSnapshot) {
                                QueryDocumentSnapshot queryDocumentSnapshot = (QueryDocumentSnapshot) document;
                                String distanceString = queryDocumentSnapshot.getString("distanceMeasured");
                                double distance = Double.parseDouble(distanceString);
                                Entry entry = new Entry(index, (float) distance);
                                entries.add(entry);
                                index++;
                            }
                        }

                        // Create a dataset with the entries
                        LineDataSet dataSet = new LineDataSet(entries, "Six Minute Walk Distance (m)");

                        // Customize the dataset appearance (e.g., color, line width, etc.)
                        dataSet.setColor(Color.BLUE);
                        dataSet.setLineWidth(2f);

                        YAxis rightYAxis = lineChart.getAxisRight();
                        rightYAxis.setEnabled(false);

                        String[] xAxisLabels = new String[entries.size()];
                        for (int i = 0; i < entries.size(); i++) {
                            xAxisLabels[i] = String.valueOf(i + 1); // Set your desired labels
                        }

                        XAxis xAxis = lineChart.getXAxis();
                        xAxis.setValueFormatter(new IndexAxisValueFormatter(xAxisLabels)); // Set the labels for the x-axis
                        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
                        xAxis.setDrawGridLines(false);
                        xAxis.setEnabled(false); // Hide x-axis labels and grid lines

                        YAxis leftYAxis = lineChart.getAxisLeft();
                        leftYAxis.setAxisMinimum(0f); // Set the minimum value
                        leftYAxis.setAxisMaximum(900f); // Set the maximum value
                        leftYAxis.setLabelCount(7); // Adjust the number of labels as needed

                        // Add the x-axis label using a TextView
                        String xAxisLabel = "Latest 10 Records";
                        TextView xAxisLabelTextView = findViewById(R.id.xAxisLabelTextView);
                        xAxisLabelTextView.setText(xAxisLabel);

                        // Create a LineData object with the dataset
                        LineData lineData = new LineData(dataSet);

                        // Set the data to the chart
                        lineChart.setData(lineData);

                        // Refresh the chart
                        lineChart.invalidate();
                    }
                });


        //graph for spo2
        collectionRef.orderBy("timestamp", Query.Direction.DESCENDING).limit(10).addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot querySnapshot, @Nullable FirebaseFirestoreException e) {
                if (e != null) {
                    Log.w(TAG, "Listen failed.", e);
                    return;
                }

                ArrayList<Entry> entriesBefore = new ArrayList<>();
                ArrayList<Entry> entriesAfter = new ArrayList<>();

                List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                int totalDocuments = documents.size();
                int index = 0;

                for (int i = 0; i < totalDocuments; i++) {
                    DocumentSnapshot document = documents.get(totalDocuments - i - 1);
                    if (document instanceof QueryDocumentSnapshot) {
                        QueryDocumentSnapshot queryDocumentSnapshot = (QueryDocumentSnapshot) document;

                        long spo2before = queryDocumentSnapshot.getLong("spo2before");
                        Entry entryBefore = new Entry(index, spo2before);
                        entriesBefore.add(entryBefore);


                        long spo2after = queryDocumentSnapshot.getLong("spo2after");
                        Entry entryAfter = new Entry(index, spo2after);
                        entriesAfter.add(entryAfter);

                        index++;
                    }
                }

                // Create datasets with the entries
                //creating line for spo2 before with blue
                LineDataSet dataSetBefore = new LineDataSet(entriesBefore, "Spo2 Before (%)");
                dataSetBefore.setColor(Color.BLUE);
                dataSetBefore.setLineWidth(2f);
                dataSetBefore.setValueFormatter(new ValueFormatter() {
                    @Override
                    public String getFormattedValue(float value) {
                        return String.valueOf((int) value); // Format the value as a whole number
                    }
                });

                //creating line for spo2 after with red
                LineDataSet dataSetAfter = new LineDataSet(entriesAfter, "Spo2 After (%)");
                dataSetAfter.setColor(Color.RED);
                dataSetAfter.setLineWidth(2f);
                dataSetAfter.setValueFormatter(new ValueFormatter() {
                    @Override
                    public String getFormattedValue(float value) {
                        return String.valueOf((int) value); // Format the value as a whole number
                    }
                });

                YAxis rightYAxis = spo2lineChart.getAxisRight();
                rightYAxis.setEnabled(false);

                // Add the x-axis label using a TextView
                String xAxisLabel = "Latest 10 Records";
                TextView xAxisLabelTextViewspo2 = findViewById(R.id.xAxisLabelTextViewspo2);
                xAxisLabelTextViewspo2.setText(xAxisLabel);

                YAxis leftYAxis = spo2lineChart.getAxisLeft();
                leftYAxis.setAxisMinimum(94f); // Set the minimum value
                leftYAxis.setAxisMaximum(100f); // Set the maximum value
                leftYAxis.setValueFormatter(new ValueFormatter() {
                    @Override
                    public String getFormattedValue(float value) {
                        return String.valueOf((int) value); // Format the value as a whole number
                    }
                });

                Description description = new Description();
                description.setEnabled(false); // Disable the description label
                spo2lineChart.setDescription(description);

                // Hide x-axis labels and grid lines
                spo2lineChart.getXAxis().setEnabled(false);

                // Create LineData object with the datasets
                LineData lineData = new LineData(dataSetBefore, dataSetAfter);
                // Set the data to the chart
                spo2lineChart.setData(lineData);

                // Refresh the chart
                spo2lineChart.invalidate();
            }
        });

        //graph for heart rate
        collectionRef.orderBy("timestamp", Query.Direction.DESCENDING).limit(10).addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot querySnapshot, @Nullable FirebaseFirestoreException e) {
                if (e != null) {
                    Log.w(TAG, "Listen failed.", e);
                    return;
                }

                ArrayList<Entry> entriesBefore = new ArrayList<>();
                ArrayList<Entry> entriesAfter = new ArrayList<>();

                List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                int totalDocuments = documents.size();
                int index = 0;

                for (int i = 0; i < totalDocuments; i++) {
                    DocumentSnapshot document = documents.get(totalDocuments - i - 1);
                    if (document instanceof QueryDocumentSnapshot) {
                        QueryDocumentSnapshot queryDocumentSnapshot = (QueryDocumentSnapshot) document;

                        long hrbefore = queryDocumentSnapshot.getLong("hrbefore");
                        Entry entryBefore = new Entry(index, hrbefore);
                        entriesBefore.add(entryBefore);

                        long hrafter = queryDocumentSnapshot.getLong("hrafter");
                        Entry entryAfter = new Entry(index, hrafter);
                        entriesAfter.add(entryAfter);

                        index++;
                    }
                }

                // Create datasets with the entries
                //creating line for spo2 before with blue
                LineDataSet dataSetBefore = new LineDataSet(entriesBefore, "HR Before (bpm)");
                dataSetBefore.setColor(Color.BLUE);
                dataSetBefore.setLineWidth(2f);
                dataSetBefore.setValueFormatter(new ValueFormatter() {
                    @Override
                    public String getFormattedValue(float value) {
                        return String.valueOf((int) value); // Format the value as a whole number
                    }
                });

                //creating line for spo2 after with red
                LineDataSet dataSetAfter = new LineDataSet(entriesAfter, "HR After (bpm)");
                dataSetAfter.setColor(Color.RED);
                dataSetAfter.setLineWidth(2f);
                dataSetAfter.setValueFormatter(new ValueFormatter() {
                    @Override
                    public String getFormattedValue(float value) {
                        return String.valueOf((int) value); // Format the value as a whole number
                    }
                });

                YAxis rightYAxis = hrlineChart.getAxisRight();
                rightYAxis.setEnabled(false);

                // Add the x-axis label using a TextView
                String xAxisLabel = "Latest 10 Records";
                TextView xAxisLabelTextViewhr= findViewById(R.id.xAxisLabelTextViewhr);
                xAxisLabelTextViewhr.setText(xAxisLabel);

                YAxis leftYAxis = hrlineChart.getAxisLeft();
                leftYAxis.setAxisMinimum(40f); // Set the minimum value
                leftYAxis.setAxisMaximum(140f); // Set the maximum value
                leftYAxis.setValueFormatter(new ValueFormatter() {
                    @Override
                    public String getFormattedValue(float value) {
                        return String.valueOf((int) value); // Format the value as a whole number
                    }
                });

                Description description = new Description();
                description.setEnabled(false); // Disable the description label
                hrlineChart.setDescription(description);

                // Hide x-axis labels and grid lines
                hrlineChart.getXAxis().setEnabled(false);

                // Create LineData object with the datasets
                LineData lineData = new LineData(dataSetBefore, dataSetAfter);
                // Set the data to the chart
                hrlineChart.setData(lineData);

                // Refresh the chart
                hrlineChart.invalidate();
            }
        });

    }

    public void backButton(View view) {

        super.onBackPressed();

        Intent dashboardIntent = new Intent( trendanalysis.this, dashboardActivity.class);

        dashboardIntent.putExtra("name", name);
        dashboardIntent.putExtra("email", email);
        dashboardIntent.putExtra("passport", passport);
        dashboardIntent.putExtra("selectedClinician", selectedClinician);
        dashboardIntent.putExtra("consultationMethod", bookingMethod);
        dashboardIntent.putExtra("passport", passport);
        dashboardIntent.putExtra("healthCondition", condition);
        dashboardIntent.putExtra("selectedClinician", selectedClinician);
        dashboardIntent.putExtra("password", password);
        dashboardIntent.putExtra("username", username);
        dashboardIntent.putExtra("weight", weight);
        dashboardIntent.putExtra("height", height);
        dashboardIntent.putExtra("phoneNumber", phoneNumber);
        dashboardIntent.putExtra("age", age);
        dashboardIntent.putExtra("bookingDate", bookingDate);
        dashboardIntent.putExtra("bookingTime", bookingTime);

        dashboardIntent.putExtra("gender", gender);
        dashboardIntent.putExtra("address", address);
        dashboardIntent.putExtra("targetDistance", targetDistance);
        startActivity(dashboardIntent);
        finish();
    }

    public void historyDataButton(View view) {

        Intent historydataIntent = new Intent(getApplicationContext(), historydata.class);

        historydataIntent.putExtra("name", name);
        historydataIntent.putExtra("email", email);
        historydataIntent.putExtra("passport", passport);
        historydataIntent.putExtra("selectedClinician", selectedClinician);
        historydataIntent.putExtra("consultationMethod", bookingMethod);
        historydataIntent.putExtra("healthCondition", condition);
        historydataIntent.putExtra("selectedClinician", selectedClinician);
        historydataIntent.putExtra("password", password);
        historydataIntent.putExtra("username", username);
        historydataIntent.putExtra("phoneNumber", phoneNumber);
        historydataIntent.putExtra("age", age);
        historydataIntent.putExtra("bookingDate", bookingDate);
        historydataIntent.putExtra("bookingTime", bookingTime);
        historydataIntent.putExtra("weight", weight);
        historydataIntent.putExtra("height", height);
        historydataIntent.putExtra("address", address);
        historydataIntent.putExtra("targetDistance", targetDistance);

        startActivity(historydataIntent);

        finish();

    }
}