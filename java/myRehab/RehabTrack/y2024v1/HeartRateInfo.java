package myRehab.RehabTrack.y2024v1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

public class HeartRateInfo extends AppCompatActivity {

    String name = "", email = "", bookingDate = "", bookingTime =""
            , bookingMethod = "", passport = "", selectedClinician = "", condition = "" ;

    String phoneNumber = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "";
    String address = "", gender = "", targetDistance ="";

    public void backButton(View view) {

        super.onBackPressed();

        Intent HealthInfoIntent = new Intent( HeartRateInfo.this, HealthInfo.class);

        HealthInfoIntent.putExtra("name", name);
        HealthInfoIntent.putExtra("email", email);
        HealthInfoIntent.putExtra("selectedClinician", selectedClinician);
        HealthInfoIntent.putExtra("consultationMethod", bookingMethod);
        HealthInfoIntent.putExtra("passport", passport);
        HealthInfoIntent.putExtra("healthCondition", condition);
        HealthInfoIntent.putExtra("selectedClinician", selectedClinician);
        HealthInfoIntent.putExtra("password", password);
        HealthInfoIntent.putExtra("username", username);
        HealthInfoIntent.putExtra("phoneNumber", phoneNumber);
        HealthInfoIntent.putExtra("age", age);
        HealthInfoIntent.putExtra("bookingDate", bookingDate);
        HealthInfoIntent.putExtra("gender", gender);
        HealthInfoIntent.putExtra("address", address);
        HealthInfoIntent.putExtra("weight", weight);
        HealthInfoIntent.putExtra("height", height);
        HealthInfoIntent.putExtra("targetDistance", targetDistance);
        HealthInfoIntent.putExtra("bookingTime", bookingTime);

        startActivity(HealthInfoIntent);
        finish();
    }



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_heart_rate_info);

        Intent heartrateInfoIntent = getIntent();
        name = heartrateInfoIntent.getStringExtra("name");
        email = heartrateInfoIntent.getStringExtra("email");
        phoneNumber = heartrateInfoIntent.getStringExtra("phoneNumber");
        passport = heartrateInfoIntent.getStringExtra("passport");
        weight = heartrateInfoIntent.getStringExtra("weight");
        height = heartrateInfoIntent.getStringExtra("height");
        age = heartrateInfoIntent.getStringExtra("age");
        username = heartrateInfoIntent.getStringExtra("username");
        password = heartrateInfoIntent.getStringExtra("password");
        address = heartrateInfoIntent.getStringExtra("address");
        gender = heartrateInfoIntent.getStringExtra("gender");
        selectedClinician = heartrateInfoIntent.getStringExtra("selectedClinician");
        bookingMethod = heartrateInfoIntent.getStringExtra("consultationMethod");
        condition = heartrateInfoIntent.getStringExtra("healthCondition");
        bookingDate  = heartrateInfoIntent.getStringExtra("bookingDate");
        bookingTime  = heartrateInfoIntent.getStringExtra("bookingTime");
        targetDistance  = heartrateInfoIntent.getStringExtra("targetDistance");

        Log.d("HRInfo", "Name: " + name);
        Log.d("HRInfo", "Email: " + email);
        Log.d("HRInfo", "Username: " + username);
        Log.d("HRInfo", "Password: " + password);
        Log.d("HRInfo", "phoneNumber: " + phoneNumber);
        Log.d("HRInfo", "Passport: " + passport);
        Log.d("HRInfo", "weight: " + weight);
        Log.d("HRInfo", "Height: " + height);
        Log.d("HRInfo", "bookingDate: " + bookingDate);
        Log.d("HRInfo", "bookingTime: " + bookingTime);
        Log.d("HRInfo", "selectedClinician: " + selectedClinician);
        Log.d("HRInfo", "Address: " + address );
        Log.d("HRInfo", "Gender: " + gender );
        Log.d("HRInfo", "Age: " + age );
        Log.d("HRInfo", "targetDistance: " + targetDistance );
    }
}