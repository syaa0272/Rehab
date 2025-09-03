package myRehab.RehabTrack.y2024v1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

//import com.amplifyframework.core.Amplify;
import com.chaos.view.PinView;
//import com.parse.ParseException;
//import com.parse.ParseObject;
//import com.parse.SaveCallback;

public class OTPVerificationSignup extends AppCompatActivity {

    private Button completeButton;
    private PinView pinView;
    private EditText editTextUsername;
    String username = "", name = "", phoneNumber= "", email = "", passport = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verification);

        SharedPreferences isSignedIn = this.getSharedPreferences("com.example.myrehab", Context.MODE_PRIVATE);


        completeButton = findViewById(R.id.completeButton);
        pinView = findViewById(R.id.pinView);
        editTextUsername = findViewById(R.id.editTextUsername);

        Intent intent = getIntent();
        username = intent.getStringExtra("username");
        name = intent.getStringExtra("name");
        email = intent.getStringExtra("email");
        phoneNumber = intent.getStringExtra("phoneNumber");
        passport = intent.getStringExtra("passport");


        editTextUsername.setText(username);

        completeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               final String otp = pinView.getText().toString().trim();

               if (otp.length() < 6){
                    Toast.makeText(OTPVerificationSignup.this, "OTP must be at least 6 characters", Toast.LENGTH_SHORT).show();
                    return;
                }

//                Amplify.Auth.confirmSignUp(
//                        username,
//                        otp,
//                        result -> {
//                            if (result.isSignUpComplete()){
//                                Log.i("AuthQuickstart", result.isSignUpComplete() ? "Confirm signUp succeeded" : "Confirm sign up not complete");
//
//                                //  Save User to Parse db
//                                ParseObject objectAuth = new ParseObject("AuthDB");
//                                objectAuth.put("username",username);
//                                objectAuth.put("email", email);
//                                objectAuth.put("PhoneNumber", phoneNumber);
//                                objectAuth.put("Name", name);
//                                objectAuth.put("Passport", passport);
//                                objectAuth.saveInBackground(new SaveCallback() {
//                                    @Override
//                                    public void done(ParseException e) {
//                                        if (e == null){
//                                            // OK
//                                        }else {
//                                            e.printStackTrace();
//                                        }
//                                    }
//                                });
//
//                                // Save name, email, ph in isSignedIn shared Preferences
//
//                                isSignedIn.edit().putString("name", name).apply();
//                                isSignedIn.edit().putString("email", email).apply();
//                                isSignedIn.edit().putString("phoneNumber", phoneNumber).apply();
//                                isSignedIn.edit().putString("passport", passport).apply();
//
//                                Intent dashboardIntent = new Intent(getApplicationContext(), dashboardActivity.class);
//                                dashboardIntent.putExtra("email", email);
//                                dashboardIntent.putExtra("phoneNumber", phoneNumber);
//                                dashboardIntent.putExtra("name", name);
//                                dashboardIntent.putExtra("passport", passport);
//                                startActivity(dashboardIntent);
//                                finish();
//                            }
//                            },
//                        error -> {
//                            Log.e("AuthQuickstart", error.toString());
//                        }
//                );

            }
        });

    }
}