package myRehab.RehabTrack.y2024v1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.SurfaceTexture;
import android.os.Bundle;
import com.google.android.material.snackbar.Snackbar;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class instructionsmeasurement extends AppCompatActivity {
    private static final String TAG = "InstructionHRspo2Before";

    String name = "";
    String email = "";
    String selectedBorgscaleB4 = "";
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    int spo2before = 0;
    int hrbefore = 0;
    String height = "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "", bookingTime = "", selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="";
    String sharedTimestamp; // TODO-IJN: Shared timestamp patient data collection is created


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.instructionmeasurement);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());



        Button actionWrk = this.findViewById(R.id.StartVS);

        // Getting user information passed from borgscale.java

        Intent spo2Intent = getIntent();
        name = spo2Intent.getStringExtra("name");
        email = spo2Intent.getStringExtra("email");
        selectedBorgscaleB4 = spo2Intent.getStringExtra("selectedBorgscaleB4");
        phoneNumber = spo2Intent.getStringExtra("phoneNumber");
        passport = spo2Intent.getStringExtra("passport");
        weight = spo2Intent.getStringExtra("weight");
        height = spo2Intent.getStringExtra("height");
        age = spo2Intent.getStringExtra("age");
        username = spo2Intent.getStringExtra("username");
        password = spo2Intent.getStringExtra("password");
        address = spo2Intent.getStringExtra("address");
        gender = spo2Intent.getStringExtra("gender");
        selectedClinician = spo2Intent.getStringExtra("selectedClinician");
        bookingMethod = spo2Intent.getStringExtra("consultationMethod");
        condition = spo2Intent.getStringExtra("healthCondition");
        bookingDate  = spo2Intent.getStringExtra("bookingDate");
        bookingTime  = spo2Intent.getStringExtra("bookingTime");
        targetDistance = spo2Intent.getStringExtra("targetDistance");
        sharedTimestamp = spo2Intent.getStringExtra("Shared Timestamp"); // TODO-IJN: Shared timestamp patient data collection is created


        Log.d("InstSpo2B4", "Name: " + name);
        Log.d("InstSpo2B4", "Email: " + email);
        Log.d("InstSpo2B4", "Username: " + username);
        Log.d("InstSpo2B4", "Password: " + password);
        Log.d("InstSpo2B4", "phoneNumber: " + phoneNumber);
        Log.d("InstSpo2B4", "Passport: " + passport);
        Log.d("InstSpo2B4", "weight: " + weight);
        Log.d("InstSpo2B4", "Height: " + height);
        Log.d("InstSpo2B4", "bookingDate: " + bookingDate);
        Log.d("InstSpo2B4", "bookingTime: " + bookingTime);
        Log.d("InstSpo2B4", "selectedClinician: " + selectedClinician);
        Log.d("InstSpo2B4", "Address: " + address );
        Log.d("InstSpo2B4", "Gender: " + gender );
        Log.d("InstSpo2B4", "Age: " + age );
        Log.d("InstSpo2B4", "targetdistance: " + targetDistance );
        Log.d("InstSpo2B4", "selectedBorgscaleB4: " + selectedBorgscaleB4 );
        Log.d("InstSpo2B4", "Shared Timestamp " + sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created


        actionWrk.setOnClickListener( v-> {

            Intent o2processintent = new Intent(v.getContext(), VitalSignProcessBefore.class);

            //send name and email to OxygenProcess.class
            o2processintent.putExtra("name", name);
            o2processintent.putExtra("email", email);
            o2processintent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
            o2processintent.putExtra("passport", passport);
            o2processintent.putExtra("selectedClinician", selectedClinician);
            o2processintent.putExtra("healthCondition", condition);
            o2processintent.putExtra("selectedClinician", selectedClinician);
            o2processintent.putExtra("password", password);
            o2processintent.putExtra("username", username);
            o2processintent.putExtra("phoneNumber", phoneNumber);
            o2processintent.putExtra("age", age);
            o2processintent.putExtra("bookingDate", bookingDate);
            o2processintent.putExtra("bookingTime", bookingTime);
            o2processintent.putExtra("weight", weight);
            o2processintent.putExtra("height", height);
            o2processintent.putExtra("gender", gender);
            o2processintent.putExtra("address", address);
            o2processintent.putExtra("targetDistance", targetDistance);

            o2processintent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

            startActivity(o2processintent);
            finish();
        });
    }

    public void startHRButtonIns(View view){
//

        Intent SixMWTIntent = new Intent(getApplicationContext(), algorithm.class); // TODO: replace updated 6MWT algorithm.class here (if need)

        SixMWTIntent.putExtra("name", name);
        SixMWTIntent.putExtra("email", email);
        SixMWTIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        SixMWTIntent.putExtra("spo2before", spo2before);
        SixMWTIntent.putExtra("hrbefore",hrbefore);
        SixMWTIntent.putExtra("passport", passport);
        SixMWTIntent.putExtra("healthCondition", condition);
        SixMWTIntent.putExtra("selectedClinician", selectedClinician);
        SixMWTIntent.putExtra("username", username);
        SixMWTIntent.putExtra("phoneNumber", phoneNumber);
        SixMWTIntent.putExtra("age", age);
        SixMWTIntent.putExtra("bookingDate", bookingDate);
        SixMWTIntent.putExtra("bookingTime", bookingTime);
        SixMWTIntent.putExtra("height", height);
        SixMWTIntent.putExtra("weight", weight);
        SixMWTIntent.putExtra("gender", gender);
        SixMWTIntent.putExtra("address", address);
        SixMWTIntent.putExtra("targetDistance", targetDistance);
        SixMWTIntent.putExtra("bookingMethod", bookingMethod);
        SixMWTIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        startActivity(SixMWTIntent);
        finish();

    }

    //public void backButton(View view) {

    @Override
    public void onBackPressed() {
        super.onBackPressed();

    Intent borgscaleintent = new Intent(this, borgscale.class);
        borgscaleintent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);


        //send name and email to borgscale.class
        borgscaleintent.putExtra("name", name);
        borgscaleintent.putExtra("email", email);
        borgscaleintent.putExtra("passport", passport);
        borgscaleintent.putExtra("healthCondition", condition);
        borgscaleintent.putExtra("selectedClinician", selectedClinician);
        borgscaleintent.putExtra("password", password);
        borgscaleintent.putExtra("username", username);
        borgscaleintent.putExtra("phoneNumber", phoneNumber);
        borgscaleintent.putExtra("age", age);
        borgscaleintent.putExtra("bookingDate", bookingDate);
        borgscaleintent.putExtra("bookingTime", bookingTime);
        borgscaleintent.putExtra("height", height);
        borgscaleintent.putExtra("gender", gender);
        borgscaleintent.putExtra("address", address);
        borgscaleintent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        borgscaleintent.putExtra("targetDistance", targetDistance);
        borgscaleintent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created
        startActivity(borgscaleintent);
        finish();
    }
}

