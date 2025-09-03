package myRehab.RehabTrack.y2024v1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.auth.User;

public class UserProfile extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;
    Button editProfileButton;


    FirebaseAuth firebaseAuth;
    FirebaseFirestore db;
    String TAG;

    //declare variables for editing profile
    TextView profileName, profileEmail, profileUsername, profileTargetDistance;
    String name = "", email = "", bookingDate = "", bookingTime = ""
            , bookingMethod = "", passport = "", selectedClinician = "", condition = "" ;

    String phoneNumber = "";
    String username = "";
    String weight= "";
    String targetDistance= "";
    String height = "";
    String password = "", age = "";
    String address = "", gender = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        //declare for variables of editing profile

        profileName = findViewById(R.id.profileName);
        profileEmail = findViewById(R.id.profileEmail);
        profileUsername = findViewById(R.id.profileUsername);
        profileTargetDistance = findViewById(R.id.profileTargetDistance);
        editProfileButton = findViewById(R.id.editProfileButton);

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        TAG = "FirestoreDatabase";

        Intent userprofileIntent = getIntent();

        name = userprofileIntent.getStringExtra("name");
        email = userprofileIntent.getStringExtra("email");
        phoneNumber = userprofileIntent.getStringExtra("phoneNumber");
        passport = userprofileIntent.getStringExtra("passport");
        weight = userprofileIntent.getStringExtra("weight");
        height = userprofileIntent.getStringExtra("height");
        age = userprofileIntent.getStringExtra("age");
        username = userprofileIntent.getStringExtra("username");
        password = userprofileIntent.getStringExtra("password");
        address = userprofileIntent.getStringExtra("address");
        gender = userprofileIntent.getStringExtra("gender");
        selectedClinician = userprofileIntent.getStringExtra("selectedClinician");
        bookingMethod = userprofileIntent.getStringExtra("consultationMethod");
        condition = userprofileIntent.getStringExtra("healthCondition");
        bookingDate = userprofileIntent.getStringExtra("bookingDate");
        bookingTime = userprofileIntent.getStringExtra("bookingTime");

        targetDistance = userprofileIntent.getStringExtra("targetDistance");

        Log.d("USER PROFILE", "Name: " + name);
        Log.d("USER PROFILE", "Email: " + email);
        Log.d("USER PROFILE", "Username: " + username);
        Log.d("USER PROFILE", "Password: " + password);
        Log.d("USER PROFILE", "phoneNumber: " + phoneNumber);
        Log.d("USER PROFILE", "Passport: " + passport);
        Log.d("USER PROFILE", "weight: " + weight);
        Log.d("USER PROFILE", "Height: " + height);
        Log.d("USER PROFILE", "bookingDate: " + bookingDate);
        Log.d("USER PROFILE", "bookingTime: " + bookingTime);

        Log.d("USER PROFILE", "selectedClinician: " + selectedClinician);
        Log.d("USER PROFILE", "Address: " + address);
        Log.d("USER PROFILE", "Gender: " + gender);
        Log.d("USER PROFILE", "Age: " + age);
        Log.d("USER PROFILE", "targetDistance: " + targetDistance);

        // Show user data
        showUserData();

        editProfileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                passUserData(email);

            }

        });

        //declare for variables of bottom navigation view
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.userprofile);

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {

            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                switch (item.getItemId()) {
                    case R.id.userprofile:

                        return true;

                    case R.id.newhome:

                        // pass data to intent
                        Intent dashboardIntent = new Intent(getApplicationContext(), dashboardActivity.class);
                        dashboardIntent.putExtra("name", name);
                        dashboardIntent.putExtra("email", email);
                        dashboardIntent.putExtra("passport", passport);
                        dashboardIntent.putExtra("bookingDate", bookingDate);
                        dashboardIntent.putExtra("selectedClinician", selectedClinician);
                        dashboardIntent.putExtra("consultationMethod", bookingMethod);
                        dashboardIntent.putExtra("healthCondition", condition);
                        dashboardIntent.putExtra("password", password);
                        dashboardIntent.putExtra("username", username);
                        dashboardIntent.putExtra("phoneNumber", phoneNumber);
                        dashboardIntent.putExtra("age", age);
                        dashboardIntent.putExtra("bookingTime", bookingTime);
                        dashboardIntent.putExtra("gender", gender);
                        dashboardIntent.putExtra("weight", weight);
                        dashboardIntent.putExtra("height", height);
                        dashboardIntent.putExtra("address", address);
                        dashboardIntent.putExtra("targetDistance", targetDistance);


                        startActivity(dashboardIntent);
                        overridePendingTransition(0, 0);
                        return true;

                    case R.id.appointment:

                        Intent NewAppointmentIntent = new Intent(getApplicationContext(), NewAppointment.class);
                        NewAppointmentIntent.putExtra("name", name);
                        NewAppointmentIntent.putExtra("email", email);
                        NewAppointmentIntent.putExtra("passport", passport);
                        NewAppointmentIntent.putExtra("bookingDate", bookingDate);
                        NewAppointmentIntent.putExtra("selectedClinician", selectedClinician);
                        NewAppointmentIntent.putExtra("consultationMethod", bookingMethod);
                        NewAppointmentIntent.putExtra("passport", passport);
                        NewAppointmentIntent.putExtra("healthCondition", condition);
                        NewAppointmentIntent.putExtra("selectedClinician", selectedClinician);
                        NewAppointmentIntent.putExtra("password", password);
                        NewAppointmentIntent.putExtra("username", username);
                        NewAppointmentIntent.putExtra("phoneNumber", phoneNumber);
                        NewAppointmentIntent.putExtra("age", age);
                        NewAppointmentIntent.putExtra("bookingDate", bookingDate);
                        NewAppointmentIntent.putExtra("bookingTime", bookingTime);

                        NewAppointmentIntent.putExtra("gender", gender);
                        NewAppointmentIntent.putExtra("weight", weight);
                        NewAppointmentIntent.putExtra("height", height);
                        NewAppointmentIntent.putExtra("address", address);
                        NewAppointmentIntent.putExtra("targetDistance", targetDistance);

                        startActivity(NewAppointmentIntent);

                        overridePendingTransition(0, 0);
                        return true;

                    case R.id.healthinfo:

                        Intent HealthInfoIntent = new Intent(getApplicationContext(), HealthInfo.class);
                        HealthInfoIntent.putExtra("name", name);
                        HealthInfoIntent.putExtra("email", email);
                        HealthInfoIntent.putExtra("passport", passport);
                        HealthInfoIntent.putExtra("selectedClinician", selectedClinician);
                        HealthInfoIntent.putExtra("weight", weight);
                        HealthInfoIntent.putExtra("height", height);
                        HealthInfoIntent.putExtra("consultationMethod", bookingMethod);
                        HealthInfoIntent.putExtra("passport", passport);
                        HealthInfoIntent.putExtra("healthCondition", condition);
                        HealthInfoIntent.putExtra("selectedClinician", selectedClinician);
                        HealthInfoIntent.putExtra("password", password);
                        HealthInfoIntent.putExtra("username", username);
                        HealthInfoIntent.putExtra("phoneNumber", phoneNumber);
                        HealthInfoIntent.putExtra("age", age);
                        HealthInfoIntent.putExtra("bookingDate", bookingDate);
                        HealthInfoIntent.putExtra("bookingTime", bookingTime);
                        HealthInfoIntent.putExtra("gender", gender);
                        HealthInfoIntent.putExtra("address", address);
                        HealthInfoIntent.putExtra("weight", weight);
                        HealthInfoIntent.putExtra("height", height);
                        HealthInfoIntent.putExtra("targetDistance", targetDistance);

                        startActivity(HealthInfoIntent);
                        overridePendingTransition(0, 0);
                        return true;
                }
                return false;
            }
        });
    }

    public void showUserData() {


        profileName.setText(name);
        profileEmail.setText(email);
        profileUsername.setText(username);
        profileTargetDistance.setText(targetDistance);

        Log.d("USER_PROFILE", "Name: " + name);
        Log.d("USER_PROFILE", "Email: " + email);
        Log.d("USER_PROFILE", "Username: " + username);
        Log.d("USER_PROFILE", "Password: " + password);


    }


    public void signout(View view) {

        // Signing out
        FirebaseAuth.getInstance().signOut();

        // Deleting History from db
        SharedPreferences testHistory
                = getSharedPreferences("testHistory", Context.MODE_PRIVATE);
        testHistory.edit().remove("stepCount").apply();
        testHistory.edit().remove("distanceMeasured").apply();
        testHistory.edit().remove("rotationCounterValue").apply();

        SharedPreferences.Editor firstTimeKeyeditor =
                getSharedPreferences("firstTimeKey", MODE_PRIVATE).edit();
        firstTimeKeyeditor.remove("firstTimeKey").apply();

        // Moving to Main Activity
        startActivity(new Intent(getApplicationContext(), MainActivity.class));
        finish();
        Toast.makeText(UserProfile.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
    }

    public void passUserData(String email){

        // Change this line to reference the 'db' object instead of 'reference'
        // Query checkUserDatabase = db.collection("authAccounts").whereEqualTo("email", email);

        DocumentReference docRef = db.collection("authAccounts").document(email);
        docRef.get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();

                    if (document.exists()) {
                        // Get user data

                        // user data: to be passed to the db class for sending to db
                        String name = document.getString("name");
                        String email = document.getString("email");
                        String phoneNumber = document.getString("phoneNumber");
                        String passport = document.getString("passport");
                        String username = document.getString("username");
                        String password = document.getString("password");
                        String weight = document.getString("weight");
                        String height = document.getString("height");
                        String address = document.getString("address");
                        String age = document.getString("age");
                        String gender = document.getString("gender");
                        String selectedClinician = document.getString("selectedClinician");
                        String targetDistance = document.getString("targetDistance");

                        Intent intent = new Intent(UserProfile.this, edituserprofile.class);

                        // Pass user data to the new activity using intent extras
                        intent.putExtra("name", name);
                        intent.putExtra("email", email);
                        intent.putExtra("phoneNumber", phoneNumber);
                        intent.putExtra("passport", passport);
                        intent.putExtra("username", username);
                        intent.putExtra("password", password);
                        intent.putExtra("weight", weight);
                        intent.putExtra("height", height);
                        intent.putExtra("address", address);
                        intent.putExtra("age", age);
                        intent.putExtra("gender", gender);
                        intent.putExtra("targetDistance", targetDistance);
                        intent.putExtra("selectedClinician", selectedClinician);

                        startActivity(intent);

                    } else {
                        Log.d(TAG, "No such document");
                    }
                } else {
                    Log.d(TAG, "get failed with ", task.getException());
                }
            }
        });
    }

}




