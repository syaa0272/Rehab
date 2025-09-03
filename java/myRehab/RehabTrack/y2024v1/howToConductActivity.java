package myRehab.RehabTrack.y2024v1;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class howToConductActivity extends AppCompatActivity {

    String name = "", email = "", bookingDate = "", bookingTime =""
            , bookingMethod = "", passport = "", selectedClinician = "", condition = "" ;

    String phoneNumber = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "";
    String address = "", gender = "", targetDistance ="";
    String sharedTimestamp; // TODO-IJN: Shared timestamp patient data collection is created


    public void backButton(View view) {

        super.onBackPressed();

        Intent HealthInfoIntent = new Intent( howToConductActivity.this, HealthInfo.class);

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
        HealthInfoIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        startActivity(HealthInfoIntent);
        finish();
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_how_to_conduct);

        Intent howToIntent = getIntent();
        name = howToIntent.getStringExtra("name");
        email = howToIntent.getStringExtra("email");
        phoneNumber = howToIntent.getStringExtra("phoneNumber");
        passport = howToIntent.getStringExtra("passport");
        weight = howToIntent.getStringExtra("weight");
        height = howToIntent.getStringExtra("height");
        age = howToIntent.getStringExtra("age");
        username = howToIntent.getStringExtra("username");
        password = howToIntent.getStringExtra("password");
        address = howToIntent.getStringExtra("address");
        gender = howToIntent.getStringExtra("gender");
        selectedClinician = howToIntent.getStringExtra("selectedClinician");
        bookingMethod = howToIntent.getStringExtra("consultationMethod");
        condition = howToIntent.getStringExtra("healthCondition");
        bookingDate  = howToIntent.getStringExtra("bookingDate");
        bookingTime  = howToIntent.getStringExtra("bookingTime");
        targetDistance  = howToIntent.getStringExtra("targetDistance");
        sharedTimestamp = howToIntent.getStringExtra("Shared Timestamp"); // TODO-IJN: Shared timestamp patient data collection is created



        Log.d("6mwtInfo", "Name: " + name);
        Log.d("6mwtInfo", "Email: " + email);
        Log.d("6mwtInfo", "Username: " + username);
        Log.d("6mwtInfo", "Password: " + password);
        Log.d("6mwtInfo", "phoneNumber: " + phoneNumber);
        Log.d("6mwtInfo", "Passport: " + passport);
        Log.d("6mwtInfo", "weight: " + weight);
        Log.d("6mwtInfo", "Height: " + height);
        Log.d("6mwtInfo", "bookingDate: " + bookingDate);
        Log.d("6mwtInfo", "bookingTime: " + bookingTime);
        Log.d("6mwtInfo", "selectedClinician: " + selectedClinician);
        Log.d("6mwtInfo", "Address: " + address );
        Log.d("6mwtInfo", "Gender: " + gender );
        Log.d("6mwtInfo", "Age: " + age );
        Log.d("6mwtInfo", "targetDistance: " + targetDistance );
        Log.d("6mwtInfo", "Shared Timestamp: " + sharedTimestamp );
    }
}