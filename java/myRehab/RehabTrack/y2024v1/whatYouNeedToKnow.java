package myRehab.RehabTrack.y2024v1;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class whatYouNeedToKnow extends AppCompatActivity {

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

        Intent HealthInfoIntent = new Intent( whatYouNeedToKnow.this, HealthInfo.class);

        HealthInfoIntent.putExtra("name", name);
        HealthInfoIntent.putExtra("email", email);
        HealthInfoIntent.putExtra("passport", passport);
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
        setContentView(R.layout.activity_what_you_need_to_know);

        Intent whatYouNeedToKnowIntent = getIntent();
        name = whatYouNeedToKnowIntent.getStringExtra("name");
        email = whatYouNeedToKnowIntent.getStringExtra("email");
        phoneNumber = whatYouNeedToKnowIntent.getStringExtra("phoneNumber");
        passport = whatYouNeedToKnowIntent.getStringExtra("passport");
        weight = whatYouNeedToKnowIntent.getStringExtra("weight");
        height = whatYouNeedToKnowIntent.getStringExtra("height");
        age = whatYouNeedToKnowIntent.getStringExtra("age");
        username = whatYouNeedToKnowIntent.getStringExtra("username");
        password = whatYouNeedToKnowIntent.getStringExtra("password");
        address = whatYouNeedToKnowIntent.getStringExtra("address");
        gender = whatYouNeedToKnowIntent.getStringExtra("gender");
        selectedClinician = whatYouNeedToKnowIntent.getStringExtra("selectedClinician");
        bookingMethod = whatYouNeedToKnowIntent.getStringExtra("consultationMethod");
        condition = whatYouNeedToKnowIntent.getStringExtra("healthCondition");
        bookingDate  = whatYouNeedToKnowIntent.getStringExtra("bookingDate");
        bookingTime  = whatYouNeedToKnowIntent.getStringExtra("bookingTime");
        targetDistance  = whatYouNeedToKnowIntent.getStringExtra("targetDistance");

        Log.d("SpO2info", "Name: " + name);
        Log.d("SpO2info", "Email: " + email);
        Log.d("SpO2info", "Username: " + username);
        Log.d("SpO2info", "Password: " + password);
        Log.d("SpO2info", "phoneNumber: " + phoneNumber);
        Log.d("SpO2info", "Passport: " + passport);
        Log.d("SpO2info", "weight: " + weight);
        Log.d("SpO2info", "Height: " + height);
        Log.d("SpO2info", "bookingDate: " + bookingDate);
        Log.d("SpO2info", "bookingTime: " + bookingTime);
        Log.d("SpO2info", "selectedClinician: " + selectedClinician);
        Log.d("SpO2info", "Address: " + address );
        Log.d("SpO2info", "Gender: " + gender );
        Log.d("SpO2info", "Age: " + age );
        Log.d("SpO2info", "targetDistance: " + targetDistance );
    }
}