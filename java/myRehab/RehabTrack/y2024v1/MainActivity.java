package myRehab.RehabTrack.y2024v1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.content.pm.PackageManager;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;

import myRehab.RehabTrack.y2024v1.dashboardActivity;
import myRehab.RehabTrack.y2024v1.logInActivity;
import myRehab.RehabTrack.y2024v1.mainSupportActivity;
import myRehab.RehabTrack.y2024v1.signUpActivity;

//import com.amplifyframework.AmplifyException;
//import com.amplifyframework.auth.cognito.AWSCognitoAuthPlugin;
//import com.amplifyframework.core.Amplify;
//import com.amplifyframework.core.AmplifyConfiguration;



public class MainActivity extends AppCompatActivity {



    ImageView supportButton;
    Button loginButton;
    Button signupButton;

    FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;

    private static final int PERMISSION_REQUEST_ACTIVITY_RECOGNITION = 1;
    private static final int PERMISSION_REQUEST_CAMERA = 2;
    private static final int PERMISSION_REQUEST_PHONE = 3;
    private static final int PERMISSION_REQUEST_EXTERNAL_STORAGE = 4;


    public void supportButton(View view){
        // Ths function takes the user to the Support Activity
        Intent supportIntent = new Intent(getApplicationContext(), mainSupportActivity.class);
        startActivity(supportIntent);
    }

    public void logInButton(View view){
        Intent loginActivity = new Intent(getApplicationContext(), logInActivity.class);
        startActivity(loginActivity);
        finish();
    }


    public void signUpButton(View view){
        Intent loginActivity = new Intent(getApplicationContext(), signUpActivity.class);
        startActivity(loginActivity);
        finish();
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        // Ask for permission to access physical activity data
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
            // Permission not granted, request it
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACTIVITY_RECOGNITION}, PERMISSION_REQUEST_ACTIVITY_RECOGNITION);
        } else  {
            // Permission already granted or not needed
            // Proceed to check and request camera permission
            checkAndRequestCameraPermission();
        }

        SharedPreferences isSignedIn = this.getSharedPreferences("com.example.myrehab", Context.MODE_PRIVATE);

//        supportButton = findViewById(R.id.supportButton);
        loginButton = findViewById(R.id.loginButton);
        signupButton = findViewById(R.id.signUpButton);
        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();


        if (firebaseAuth.getCurrentUser() != null) {
            Toast.makeText(this, "You are already logged in", Toast.LENGTH_SHORT).show();

            final String TAG = "FirestoreDatabase";

            // Toast.makeText(this, "email: " + firebaseAuth.getCurrentUser().getEmail(), Toast.LENGTH_SHORT).show();

            FirebaseFirestore db = FirebaseFirestore.getInstance();
            DocumentReference docRef = db.collection("authAccounts").document(firebaseAuth.getCurrentUser().getEmail());
            docRef.get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                @Override
                public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();

                        // user data: to be passed to the db class for sending to db
                        String name = document.getString("name");
                        String email = document.getString("email");
                        String phoneNumber = document.getString("phoneNumber");
                        String passport = document.getString("passport");
                        String selectedClinician = document.getString("selectedClinician");
                        String bookingMethod = document.getString("consultationMethod");
                        String condition = document.getString("healthCondition");
                        String password = document.getString("password");
                        String username = document.getString("username");
                        String age = document.getString("age");
                        String gender = document.getString("gender");
                        String weight = document.getString("weight");
                        String height = document.getString("height");
                        String bookingDate = document.getString("bookingDate");
                        String bookingTime = document.getString("bookingTime");

                        String address = document.getString("address");
                        String targetDistance = document.getString("targetDistance");

                        Intent dashboardIntent = new Intent(getApplicationContext(), dashboardActivity.class);
                        dashboardIntent.putExtra("name", name);
                        dashboardIntent.putExtra("email", email);
                        dashboardIntent.putExtra("phoneNumber", phoneNumber);
                        dashboardIntent.putExtra("passport", passport);
                        dashboardIntent.putExtra("selectedClinician", selectedClinician);
                        dashboardIntent.putExtra("consultationMethod", bookingMethod);
                        dashboardIntent.putExtra("healthCondition", condition);
                        dashboardIntent.putExtra("password", password);
                        dashboardIntent.putExtra("username", username);
                        dashboardIntent.putExtra("age", age);
                        dashboardIntent.putExtra("bookingDate", bookingDate);
                        dashboardIntent.putExtra("bookingTime", bookingTime);
                        dashboardIntent.putExtra("gender", gender);
                        dashboardIntent.putExtra("weight", weight);
                        dashboardIntent.putExtra("height", height);
                        dashboardIntent.putExtra("address", address);
                        dashboardIntent.putExtra("targetDistance", targetDistance);
                        startActivity(dashboardIntent);
                        finish();

                    } else {
                        Log.d(TAG, "get failed with ", task.getException());
                    }
                }
            });


        }


    }



    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_ACTIVITY_RECOGNITION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Activity recognition permission granted
                checkAndRequestCameraPermission();
            } else {
                // Activity recognition permission denied
                // Handle accordingly
            }
        } else if (requestCode == PERMISSION_REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Camera permission granted
                checkAndRequestPhonePermission();
            } else {
                // Camera permission denied
                // Handle accordingly
            }
        } else if (requestCode == PERMISSION_REQUEST_PHONE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Phone call permission granted
                checkAndRequestExternalStoragePermission();
            } else {
                // Phone call permission denied
                // Handle accordingly
            }
        }
    }



    // Method to check and request camera permission
    private void checkAndRequestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            // Permission not granted, request it
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CAMERA);
        } else {
            // Permission already granted or not needed
            // Proceed to check and request phone call permission
            checkAndRequestPhonePermission();
        }
    }

    // Method to check and request phone call permission
    private void checkAndRequestPhonePermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            // Permission not granted, request it
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_PHONE_STATE}, PERMISSION_REQUEST_PHONE);
        } else {
            // Permission already granted or not needed
            // Proceed to next step or start the main functionality
        }
    }

    // Check and request external storage permission
    private void checkAndRequestExternalStoragePermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            // Request permission if not granted
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSION_REQUEST_EXTERNAL_STORAGE);
        } else {
            // Permission already granted
            Toast.makeText(this, "External storage permission granted!", Toast.LENGTH_SHORT).show();
        }
    }


}