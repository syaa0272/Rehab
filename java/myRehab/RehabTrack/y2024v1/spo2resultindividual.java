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

public class spo2resultindividual extends AppCompatActivity {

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

    int spo2ind;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spo2resultindividual2);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);

        Date = df.format(today);
        TextView Ro2 = this.findViewById(R.id.o2r);
        Button newSpO2 = this.findViewById(R.id.newmeasureSpo2button);

        FirebaseDatabase.getInstance().setPersistenceEnabled(true);

        Intent measureSpo2indIntent = getIntent();
        name = measureSpo2indIntent.getStringExtra("name");
        email = measureSpo2indIntent.getStringExtra("email");
        phoneNumber = measureSpo2indIntent.getStringExtra("phoneNumber");
        passport = measureSpo2indIntent.getStringExtra("passport");
        weight = measureSpo2indIntent.getStringExtra("weight");
        height = measureSpo2indIntent.getStringExtra("height");
        age = measureSpo2indIntent.getStringExtra("age");
        username = measureSpo2indIntent.getStringExtra("username");
        password = measureSpo2indIntent.getStringExtra("password");
        address = measureSpo2indIntent.getStringExtra("address");
        gender = measureSpo2indIntent.getStringExtra("gender");
        selectedClinician = measureSpo2indIntent.getStringExtra("selectedClinician");
        bookingMethod = measureSpo2indIntent.getStringExtra("consultationMethod");
        condition = measureSpo2indIntent.getStringExtra("healthCondition");
        bookingDate  = measureSpo2indIntent.getStringExtra("bookingDate");
        bookingTime  = measureSpo2indIntent.getStringExtra("bookingTime");
        targetDistance = measureSpo2indIntent.getStringExtra("targetDistance");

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
            spo2ind = bundle.getInt("spo2ind");
            Ro2.setText(String.valueOf(spo2ind) + "%");

            SharedPreferences spo2prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            spo2prefs.edit().putInt("spo2ind",spo2ind).apply();

        }

        firestoreDatabase = new FirestoreDatabase();
        //firestoreDatabase.spo2individual("Spo2 Measurement Individual" ,name, email,spo2ind);

    }

    public void newmeasureSpo2 (View view) {
        Intent measureSpo2indIntent = new Intent(this, instructionsSpO2ind.class);

        name = measureSpo2indIntent.getStringExtra("name");
        email = measureSpo2indIntent.getStringExtra("email");
        phoneNumber = measureSpo2indIntent.getStringExtra("phoneNumber");
        passport = measureSpo2indIntent.getStringExtra("passport");
        weight = measureSpo2indIntent.getStringExtra("weight");
        height = measureSpo2indIntent.getStringExtra("height");
        age = measureSpo2indIntent.getStringExtra("age");
        username = measureSpo2indIntent.getStringExtra("username");
        password = measureSpo2indIntent.getStringExtra("password");
        address = measureSpo2indIntent.getStringExtra("address");
        gender = measureSpo2indIntent.getStringExtra("gender");
        selectedClinician = measureSpo2indIntent.getStringExtra("selectedClinician");
        bookingMethod = measureSpo2indIntent.getStringExtra("consultationMethod");
        condition = measureSpo2indIntent.getStringExtra("healthCondition");
        bookingDate  = measureSpo2indIntent.getStringExtra("bookingDate");
        targetDistance = measureSpo2indIntent.getStringExtra("targetDistance");
        bookingTime  = measureSpo2indIntent.getStringExtra("bookingTime");

        startActivity(measureSpo2indIntent);
    }

    public void backButton(View view) {

        super.onBackPressed();

        Intent measureSpo2Intent = new Intent( spo2resultindividual.this, dashboardActivity.class);
        measureSpo2Intent.putExtra("name", name);
        measureSpo2Intent.putExtra("email", email);
        measureSpo2Intent.putExtra("passport", passport);
        measureSpo2Intent.putExtra("selectedClinician", selectedClinician);
        measureSpo2Intent.putExtra("consultationMethod", bookingMethod);
        measureSpo2Intent.putExtra("healthCondition", condition);
        measureSpo2Intent.putExtra("selectedClinician", selectedClinician);
        measureSpo2Intent.putExtra("password", password);
        measureSpo2Intent.putExtra("username", username);
        measureSpo2Intent.putExtra("phoneNumber", phoneNumber);
        measureSpo2Intent.putExtra("age", age);
        measureSpo2Intent.putExtra("bookingDate", bookingDate);
        measureSpo2Intent.putExtra("bookingTime", bookingTime);
        measureSpo2Intent.putExtra("spo2ind", spo2ind);

        measureSpo2Intent.putExtra("weight", weight);
        measureSpo2Intent.putExtra("height", height);
        measureSpo2Intent.putExtra("address", address);
        measureSpo2Intent.putExtra("targetDistance", targetDistance);

        startActivity(measureSpo2Intent);
        finish();
    }
}
