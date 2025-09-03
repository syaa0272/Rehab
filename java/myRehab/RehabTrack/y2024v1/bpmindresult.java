package myRehab.RehabTrack.y2024v1;

import androidx.appcompat.app.AppCompatActivity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;


import android.os.Bundle;

import com.google.firebase.database.FirebaseDatabase;

public class bpmindresult extends AppCompatActivity {

    FirestoreDatabase firestoreDatabase;

    String name = "";
    String email = "";
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "", selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="", bookingTime ="";

    private String Date;
    DateFormat df = new SimpleDateFormat ( "MM/dd/yyyy HH:mm:ss");
    java.util.Date today = Calendar.getInstance().getTime();

    int bpmInd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bpmresultindividual2);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);

        Date = df.format(today);
        TextView Rbpmind = this.findViewById(R.id.o2r);
        Button newSpO2 = this.findViewById(R.id.newmeasureSpo2button);

        FirebaseDatabase.getInstance().setPersistenceEnabled(true);

        Intent measurebpmindIntent = getIntent();
        name = measurebpmindIntent.getStringExtra("name");
        email = measurebpmindIntent.getStringExtra("email");
        phoneNumber = measurebpmindIntent.getStringExtra("phoneNumber");
        passport = measurebpmindIntent.getStringExtra("passport");
        weight = measurebpmindIntent.getStringExtra("weight");
        height = measurebpmindIntent.getStringExtra("height");
        age = measurebpmindIntent.getStringExtra("age");
        username = measurebpmindIntent.getStringExtra("username");
        password = measurebpmindIntent.getStringExtra("password");
        address = measurebpmindIntent.getStringExtra("address");
        gender = measurebpmindIntent.getStringExtra("gender");
        selectedClinician = measurebpmindIntent.getStringExtra("selectedClinician");
        bookingMethod = measurebpmindIntent.getStringExtra("consultationMethod");
        condition = measurebpmindIntent.getStringExtra("healthCondition");
        bookingDate  = measurebpmindIntent.getStringExtra("bookingDate");
        bookingTime  = measurebpmindIntent.getStringExtra("bookingTime");
        targetDistance = measurebpmindIntent.getStringExtra("targetDistance");
        bpmInd = measurebpmindIntent.getIntExtra("bpmInd",0);

        Log.d("SPO2 IND RESULT", "Username: " + username);
        Log.d("SPO2 IND RESULT", "Password: " + password);
        Log.d("SPO2 IND RESULT", "phoneNumber: " + phoneNumber);
        Log.d("SPO2 IND RESULT", "Passport: " + passport);
        Log.d("SPO2 IND RESULT", "weight: " + weight);
        Log.d("SPO2 IND RESULT", "Height: " + height);
        Log.d("SPO2 IND RESULT", "bookingDate: " + bookingDate);
        Log.d("SPO2 IND RESULT", "selectedClinician: " + selectedClinician);
        Log.d("SPO2 IND RESULT", "Address: " + address );
        Log.d("SPO2 IND RESULT", "Gender: " + gender );
        Log.d("SPO2 IND RESULT", "Age: " + age );
        Log.d("SPO2 IND RESULT", "targetdistance: " + targetDistance );

        Log.d("SPO2 IND RESULT", "Name: " + name);
        Log.d("SPO2 IND RESULT", "Email: " + email);


        Bundle bundle = getIntent().getExtras();
        if(bundle!=null) //result will come from processing
        {
            bpmInd = bundle.getInt("bpmInd");
            Rbpmind.setText(String.valueOf(bpmInd));

            SharedPreferences spo2prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            spo2prefs.edit().putInt("bpmInd",bpmInd).apply();

        }

        firestoreDatabase = new FirestoreDatabase();
        //firestoreDatabase.spo2individual("Spo2 Measurement Individual" ,name, email,bpmInd);

    }

    public void newmeasureSpo2 (View view) {
        Intent measurebpmindIntent = new Intent(this, instructionHR_ind.class);

        name = measurebpmindIntent.getStringExtra("name");
        email = measurebpmindIntent.getStringExtra("email");
        phoneNumber = measurebpmindIntent.getStringExtra("phoneNumber");
        passport = measurebpmindIntent.getStringExtra("passport");
        weight = measurebpmindIntent.getStringExtra("weight");
        height = measurebpmindIntent.getStringExtra("height");
        age = measurebpmindIntent.getStringExtra("age");
        username = measurebpmindIntent.getStringExtra("username");
        password = measurebpmindIntent.getStringExtra("password");
        address = measurebpmindIntent.getStringExtra("address");
        gender = measurebpmindIntent.getStringExtra("gender");
        selectedClinician = measurebpmindIntent.getStringExtra("selectedClinician");
        bookingMethod = measurebpmindIntent.getStringExtra("consultationMethod");
        condition = measurebpmindIntent.getStringExtra("healthCondition");
        bookingDate  = measurebpmindIntent.getStringExtra("bookingDate");
        targetDistance = measurebpmindIntent.getStringExtra("targetDistance");
        bookingTime  = measurebpmindIntent.getStringExtra("bookingTime");

        startActivity(measurebpmindIntent);
    }

    public void backButton(View view) {

        super.onBackPressed();

        Intent measureHRIntent = new Intent( bpmindresult.this, instructionHR_ind.class);
        measureHRIntent.putExtra("name", name);
        measureHRIntent.putExtra("email", email);
        measureHRIntent.putExtra("passport", passport);
        measureHRIntent.putExtra("selectedClinician", selectedClinician);
        measureHRIntent.putExtra("consultationMethod", bookingMethod);
        measureHRIntent.putExtra("healthCondition", condition);
        measureHRIntent.putExtra("selectedClinician", selectedClinician);
        measureHRIntent.putExtra("password", password);
        measureHRIntent.putExtra("username", username);
        measureHRIntent.putExtra("phoneNumber", phoneNumber);
        measureHRIntent.putExtra("age", age);
        measureHRIntent.putExtra("bookingDate", bookingDate);
        measureHRIntent.putExtra("bookingTime", bookingTime);

        measureHRIntent.putExtra("weight", weight);
        measureHRIntent.putExtra("height", height);
        measureHRIntent.putExtra("address", address);
        measureHRIntent.putExtra("targetDistance", targetDistance);
        measureHRIntent.putExtra("targetDistance", targetDistance);

        startActivity(measureHRIntent);
        finish();
    }
}


