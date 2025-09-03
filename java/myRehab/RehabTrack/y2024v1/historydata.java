package myRehab.RehabTrack.y2024v1;

import static android.content.ContentValues.TAG;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class historydata extends AppCompatActivity {

    String name = "";
    String email = "";
    int stepsTaken = 0;
    int rotationCounterValue;
    float distanceMeasured = 0f;
    String selectedBorgscaleB4 = "", selectedBorgscaleAfter = "";
    String testConductivityStatus = "";
    int spo2before, spo2after;
    int hrbefore, hrafter;
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight = "";
    String height = "";
    String password = "", age = "", targetDistance = "";
    String bookingDate = "", bookingTime = "", selectedClinician = "", address = "", gender = "", condition = "", bookingMethod = "";

    TextView nameTextView;
    TextView stepsTakenTextView;
    TextView distanceMeasuredTextView;
    TextView conductivityStatusTextView;
    TextView borgscaleB4TextView;
    TextView borgscaleAfterTextView;
    TextView spo2B4TextView;
    TextView spo2AfterTextView;
    TextView heartrateB4TextView;
    TextView heartrateAfterTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historydata);

        Intent historydataIntent = getIntent();

        name = historydataIntent.getStringExtra("name");
        email = historydataIntent.getStringExtra("email");
        phoneNumber = historydataIntent.getStringExtra("phoneNumber");
        passport = historydataIntent.getStringExtra("passport");
        weight = historydataIntent.getStringExtra("weight");
        height = historydataIntent.getStringExtra("height");
        age = historydataIntent.getStringExtra("age");
        username = historydataIntent.getStringExtra("username");
        password = historydataIntent.getStringExtra("password");
        address = historydataIntent.getStringExtra("address");
        gender = historydataIntent.getStringExtra("gender");
        selectedClinician = historydataIntent.getStringExtra("selectedClinician");
        bookingMethod = historydataIntent.getStringExtra("consultationMethod");
        condition = historydataIntent.getStringExtra("healthCondition");
        bookingDate = historydataIntent.getStringExtra("bookingDate");
        bookingTime = historydataIntent.getStringExtra("bookingTime");
        targetDistance = historydataIntent.getStringExtra("targetDistance");

        Log.d("HISTORY ANALYSIS", "Username: " + username);
        Log.d("HISTORY ANALYSIS", "Password: " + password);
        Log.d("HISTORY ANALYSIS", "phoneNumber: " + phoneNumber);
        Log.d("HISTORY ANALYSIS", "Passport: " + passport);
        Log.d("HISTORY ANALYSIS", "weight: " + weight);
        Log.d("HISTORY ANALYSIS", "Height: " + height);
        Log.d("HISTORY ANALYSIS", "bookingDate: " + bookingDate);
        Log.d("HISTORY ANALYSIS", "selectedClinician: " + selectedClinician);
        Log.d("HISTORY ANALYSIS", "Address: " + address);
        Log.d("HISTORY ANALYSIS", "Gender: " + gender);
        Log.d("HISTORY ANALYSIS", "Age: " + age);
        Log.d("HISTORY ANALYSIS", "targetdistance: " + targetDistance);
        Log.d("HISTORY ANALYSIS", "Name: " + name);
        Log.d("HISTORY ANALYSIS", "Email: " + email);

        nameTextView = findViewById(R.id.nameTextView);
        stepsTakenTextView = findViewById(R.id.stepsTakenTextView);
        distanceMeasuredTextView = findViewById(R.id.distanceMeasuredTextView);
        conductivityStatusTextView = findViewById(R.id.conductivityStatusTextView);
        spo2B4TextView = findViewById(R.id.spo2B4TextView);
        borgscaleB4TextView = findViewById(R.id.borgscaleB4TextView);
        heartrateB4TextView = findViewById(R.id.heartrateB4TextView);
        spo2AfterTextView = findViewById(R.id.spo2AfterTextView);
        borgscaleAfterTextView = findViewById(R.id.borgscaleAfterTextView);
        heartrateAfterTextView = findViewById(R.id.heartrateAfterTextView);

        Spinner timeSpinner = findViewById(R.id.timeSpinner);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        //get from 6minute walk test result
        CollectionReference collectionRef = db.collection("6MWT Results");
        //todo: filter based on email
        collectionRef.orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot querySnapshot, @Nullable FirebaseFirestoreException e) {
                        if (e != null) {
                            Log.w(TAG, "Listen failed.", e);
                            return;
                        }

                        List<String> timeList = new ArrayList<>();

                        for (DocumentSnapshot document : querySnapshot.getDocuments()) {
                            // Assuming there is a "timestamp" field in the document
                            Timestamp timestamp = document.getTimestamp("timestamp");
                            if (timestamp != null) {
                                // Convert the timestamp to the desired time format
                                Date date = timestamp.toDate();
                                DateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault());
                                String time = timeFormat.format(date);

                                timeList.add(time);
                            }
                        }

                        // Create an ArrayAdapter and set it to the Spinner
                        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(historydata.this, android.R.layout.simple_spinner_item, timeList);
                        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        timeSpinner.setAdapter(spinnerAdapter);

                        // Set the spinner selection listener to update the table accordingly
                        timeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                String selectedTime = parent.getItemAtPosition(position).toString();
                                // Parse the selected time back to a Date object
                                DateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault());
                                Date selectedDate;
                                try {
                                    selectedDate = timeFormat.parse(selectedTime);
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                    return;
                                }

                                // Query the Firestore collection using a range condition on the timestamp field
                                /*Query query = collectionRef
                                        .whereEqualTo("timestamp", selectedDate)
                                        .orderBy("timestamp", Query.Direction.DESCENDING)
                                        .limit(1); */


                                // Query the Firestore collection using a range condition on the timestamp field
                                Query query = collectionRef
                                        .whereLessThanOrEqualTo("timestamp", selectedDate)
                                        .orderBy("timestamp", Query.Direction.DESCENDING)
                                        .limit(1);

                                query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                        if (task.isSuccessful()) {
                                            QuerySnapshot snapshot = task.getResult();
                                            if (snapshot != null && !snapshot.isEmpty()) {
                                                DocumentSnapshot document = snapshot.getDocuments().get(0); // Assuming only one document matches the selected time

                                                String name = document.getString("name");
                                                int stepsTaken = document.getLong("steps").intValue();
                                                String distanceString =  document.getString("distanceMeasured");
                                                double distanceMeasured = Double.parseDouble(distanceString);
                                                String testConductivityStatus = document.getString("testConductivityStatus");
                                                String selectedBorgscaleB4 = document.getString("selectedBorgscaleB4");
                                                String selectedBorgscaleAfter = document.getString("selectedBorgscaleAfter");

                                                Long spo2BeforeLong = document.getLong("spo2before");
                                                int spo2before = spo2BeforeLong != null ? spo2BeforeLong.intValue() : 0;

                                                Long hrBeforeLong = document.getLong("hrbefore");
                                                int hrbefore = hrBeforeLong != null ? hrBeforeLong.intValue() : 0;

                                                Long spo2AfterLong = document.getLong("spo2after");
                                                int spo2after = spo2AfterLong != null ? spo2AfterLong.intValue() : 0;

                                                Long hrAfterLong = document.getLong("hrafter");
                                                int hrafter = hrAfterLong != null ? hrAfterLong.intValue() : 0;

                                                // Update the TextViews or table cells with the retrieved data
                                                nameTextView.setText("Name: " + name);
                                                stepsTakenTextView.setText(String.valueOf(stepsTaken));
                                                distanceMeasuredTextView.setText(String.format("%.2f", distanceMeasured));
                                                conductivityStatusTextView.setText(testConductivityStatus);
                                                borgscaleB4TextView.setText(selectedBorgscaleB4);
                                                spo2B4TextView.setText(String.valueOf(spo2before));
                                                heartrateB4TextView.setText(String.valueOf(hrbefore));
                                                borgscaleAfterTextView.setText(selectedBorgscaleAfter);
                                                spo2AfterTextView.setText(String.valueOf(spo2after));
                                                heartrateAfterTextView.setText(String.valueOf(hrafter));
                                            }

                                        } else {
                                            Log.d(TAG, "Error getting documents: ", task.getException());
                                        }
                                    }
                                });
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> parent) {
                                // Handle when nothing is selected
                            }
                        });
                    }
                });
    }


        public void backButton (View view){

            super.onBackPressed();

            Intent trendanalysisIntent = new Intent(historydata.this, trendanalysis.class);

            trendanalysisIntent.putExtra("name", name);
            trendanalysisIntent.putExtra("email", email);
            trendanalysisIntent.putExtra("passport", passport);
            trendanalysisIntent.putExtra("selectedClinician", selectedClinician);
            trendanalysisIntent.putExtra("consultationMethod", bookingMethod);
            trendanalysisIntent.putExtra("passport", passport);
            trendanalysisIntent.putExtra("healthCondition", condition);
            trendanalysisIntent.putExtra("selectedClinician", selectedClinician);
            trendanalysisIntent.putExtra("password", password);
            trendanalysisIntent.putExtra("username", username);
            trendanalysisIntent.putExtra("weight", weight);
            trendanalysisIntent.putExtra("height", height);
            trendanalysisIntent.putExtra("phoneNumber", phoneNumber);
            trendanalysisIntent.putExtra("age", age);
            trendanalysisIntent.putExtra("bookingDate", bookingDate);
            trendanalysisIntent.putExtra("bookingTime", bookingTime);

            trendanalysisIntent.putExtra("gender", gender);
            trendanalysisIntent.putExtra("address", address);
            trendanalysisIntent.putExtra("targetDistance", targetDistance);
            startActivity(trendanalysisIntent);
            finish();
        }
    }
