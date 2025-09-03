package myRehab.RehabTrack.y2024v1;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import myRehab.RehabTrack.y2024v1.appointments.PatientHealthDetails;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

//import com.amplifyframework.auth.AuthUserAttributeKey;
//import com.amplifyframework.auth.options.AuthSignUpOptions;
//import com.amplifyframework.core.Amplify;


public class edituserprofile extends AppCompatActivity {

//    protected void onResume() {
//        super.onResume();
//
//        Calendar expirationDate = Calendar.getInstance();
//        expirationDate.set(2024, 10, 13);  //hardcoded expiration date
//        Calendar t = Calendar.getInstance();  //Calendar with current time/date
//        if (t.compareTo(expirationDate) == 1)
//            finish();
//    }
    //declare variables
    EditText editTextFullName, editTextClinician, editTextTextEmail, editTextTextPassword, editTextPhone, editTextUsername, editTextPassport, editTextTargetDistance,editTextWeight, editTextHeight, editTextAge, editTextAddress ;
    Button saveButton;
    ProgressBar progressBar;
    String gender = "";
    String name = "", email = "", bookingDate = "", bookingTime = ""
            , bookingMethod = "", passport = "", selectedClinician = "", condition = "" ;
    String currentDateString = "";
    String phoneNumber = "";
    String username = "";
    String weight= "";
    String targetDistance = "";
    String height = "";
    String password = "", age = "";
    String address = "";
    String TAG;

    FirebaseAuth firebaseAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edituserprofile);

        // EditTexts
        editTextFullName = findViewById(R.id.editTextFullName2);
        editTextTextPassword = findViewById(R.id.editTextTextPassword);
        editTextPhone = findViewById(R.id.editTextPhone);
        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassport = findViewById(R.id.editTextPassport);
        editTextHeight = findViewById(R.id.editTextHeight);
        editTextWeight = findViewById(R.id.editTextWeight);
        editTextAddress = findViewById(R.id.editTextAddress);
        editTextAge = findViewById(R.id.editTextAge);
        editTextClinician = findViewById(R.id.editTextClinician);
        editTextTextEmail = findViewById(R.id.editTextTextEmail);
        editTextTargetDistance = findViewById(R.id.editTextTargetDistance);

        // Buttons
        saveButton = findViewById(R.id.saveButton);

        // Progress bar
        progressBar = findViewById(R.id.progressBar);

        // Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        TAG = "FirestoreDatabase";

        // Get the data from the Intent extras
        Intent intent = getIntent();

        name = intent.getStringExtra("name");
        email = intent.getStringExtra("email");
        phoneNumber = intent.getStringExtra("phoneNumber");
        passport = intent.getStringExtra("passport");
        weight = intent.getStringExtra("weight");
        height = intent.getStringExtra("height");
        age = intent.getStringExtra("age");
        username = intent.getStringExtra("username");
        password = intent.getStringExtra("password");
        address = intent.getStringExtra("address");
        gender = intent.getStringExtra("gender");
        selectedClinician = intent.getStringExtra("selectedClinician");
        bookingMethod = intent.getStringExtra("consultationMethod");
        condition = intent.getStringExtra("healthCondition");
        targetDistance = intent.getStringExtra("targetDistance");
        bookingDate = intent.getStringExtra("bookingDate");
        bookingTime = intent.getStringExtra("bookingTime");

        Log.d("EditPROFILE", "Name: " + name);
        Log.d("EditPROFILE", "Email: " + email);
        Log.d("EditPROFILE", "Username: " + username);
        Log.d("EditPROFILE", "Password: " + password);
        Log.d("EditPROFILE", "phoneNumber: " + phoneNumber);
        Log.d("EditPROFILE", "Passport: " + passport);
        Log.d("EditPROFILE", "weight: " + weight);
        Log.d("EditPROFILE", "Height: " + height);
        Log.d("EditPROFILE", "bookingDate: " + bookingDate);
        Log.d("EditPROFILE", "selectedClinician: " + selectedClinician);
        Log.d("EditPROFILE", "Address: " + address);
        Log.d("EditPROFILE", "Gender: " + gender);
        Log.d("EditPROFILE", "Age: " + age);
        Log.d("EditPROFILE", "bookingDate: " + currentDateString);

        // Retrieve the user data from the Intent extras and populate the fields
        editTextFullName.setText(getIntent().getStringExtra("name"));
        editTextTextPassword.setText(getIntent().getStringExtra("password"));
        editTextPhone.setText(getIntent().getStringExtra("phoneNumber"));
        editTextUsername.setText(getIntent().getStringExtra("username"));
        editTextPassport.setText(getIntent().getStringExtra("passport"));
        editTextHeight.setText(getIntent().getStringExtra("height"));
        editTextWeight.setText(getIntent().getStringExtra("weight"));
        editTextAddress.setText(getIntent().getStringExtra("address"));
        editTextAge.setText(getIntent().getStringExtra("age"));
        editTextClinician.setText(getIntent().getStringExtra("selectedClinician"));
        editTextTargetDistance.setText(getIntent().getStringExtra("targetDistance"));
        editTextTextEmail.setText(getIntent().getStringExtra("email"));

        //Pressed save button to edit profile
        //data declared, saved and uploaded to google firebase
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (isNameChanged() || isWeightChanged() || isHeightChanged() || isTargetedDistanceChanged() || isSelectedClinicianChanged() || isPasswordChanged() || isUsernameChanged() || isphoneNumberChanged() || isAgeChanged() || isAddressChanged()) {
                    Toast.makeText(edituserprofile.this, "Saved", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(edituserprofile.this, "No Changes Found", Toast.LENGTH_SHORT).show();

                    Intent userprofileIntent = new Intent(getApplicationContext(), UserProfile.class);

                    userprofileIntent.putExtra("name", name);
                    userprofileIntent.putExtra("email", email);
                    userprofileIntent.putExtra("passport", passport);
                    userprofileIntent.putExtra("selectedClinician", selectedClinician);
                    userprofileIntent.putExtra("bookingDate", currentDateString);
                    userprofileIntent.putExtra("consultationMethod", bookingMethod);
                    userprofileIntent.putExtra("passport", passport);
                    userprofileIntent.putExtra("healthCondition", condition);
                    userprofileIntent.putExtra("selectedClinician", selectedClinician);
                    userprofileIntent.putExtra("password", password);
                    userprofileIntent.putExtra("username", username);
                    userprofileIntent.putExtra("phoneNumber", phoneNumber);
                    userprofileIntent.putExtra("age", age);
                    userprofileIntent.putExtra("bookingDate", bookingDate);
                    userprofileIntent.putExtra("bookingTime", bookingTime);
                    userprofileIntent.putExtra("gender", gender);
                    userprofileIntent.putExtra("address", address);
                    userprofileIntent.putExtra("weight", weight);
                    userprofileIntent.putExtra("height", height);
                    userprofileIntent.putExtra("targetDistance", targetDistance);

                    startActivity(userprofileIntent);

                    boolean hasUppercase = !password.equals(password.toLowerCase());

                    // Check if a value has been selected

                    if (TextUtils.isEmpty(name)) {
                        // if it is true, user have not entered any value
                        editTextClinician.setError("Clinician is required");
                        return;
                    }
                    // validating the data
                    if (TextUtils.isEmpty(selectedClinician)) {
                        // if it is true, user have not entered any value
                        editTextClinician.setError("Full name is required");
                        return;
                    }
                    if (TextUtils.isEmpty(email)) {
                        // if it is true, user have not entered any value
                        editTextTextEmail.setError("Email is required");
                        return;
                    }
                    if (TextUtils.isEmpty(username)) {
                        // if it is true, user have not entered any value
                        editTextUsername.setError("Username is required");
                        return;
                    }
                    if (TextUtils.isEmpty(passport)) {
                        // if it is true, user have not entered any value
                        editTextPassport.setError("Passport/IC No. is required");
                        return;
                    }
                    if (TextUtils.isEmpty(age)) {
                        // if it is true, user have not entered any value
                        editTextAge.setError("Age is required");
                        return;
                    }
                    if (TextUtils.isEmpty(weight)) {
                        // if it is true, user have not entered any value
                        editTextWeight.setError("Weight is required");
                        return;
                    }
                    if (TextUtils.isEmpty(height)) {
                        // if it is true, user have not entered any value
                        editTextHeight.setError("Height is required");
                        return;
                    }
                    if (TextUtils.isEmpty(address)) {
                        // if it is true, user have not entered any value
                        editTextAddress.setError("Address is required");
                        return;
                    }
                    if (TextUtils.isEmpty(password)) {
                        // if it is true, user have not entered any value
                        editTextTextPassword.setError("Password is required");
                        return;
                    }
                    if (password.length() < 8) {
                        editTextTextPassword.setError("Password must be at least 8 characters");
                        return;
                    }
                    if (!hasUppercase) {
                        editTextTextPassword.setError("Must be combination of uppercase and lowercase characters");
                        return;
                    }

                    progressBar.setVisibility(View.VISIBLE);


                }
            }
                public boolean isNameChanged(){
                    String newName = editTextFullName.getText().toString();
                    if (!name.equals(newName)) {
                        DocumentReference userRef = db.collection("authAccounts").document(email);
                        userRef.update("name", newName);
                        name = newName;
                        return true;
                    } else {
                        return false;
                    }
                }

                public boolean isPasswordChanged() {
                    String newPassword = editTextTextPassword.getText().toString();
                    if (!password.equals(newPassword)) {
                        DocumentReference userRef = db.collection("authAccounts").document(email);
                        userRef.update("password", newPassword);
                        password = newPassword;
                        return true;
                    } else {
                        return false;
                    }
                }

                public boolean isUsernameChanged() {
                    String newUsername = editTextUsername.getText().toString();
                    if (!username.equals(newUsername)) {
                        DocumentReference userRef = db.collection("authAccounts").document(email);
                        userRef.update("username", username);
                        username = newUsername;
                        return true;
                    } else {
                        return false;
                    }
                }

                public boolean isphoneNumberChanged(){
                    String newphoneNumber = editTextPhone.getText().toString();
                    if (!phoneNumber.equals(newphoneNumber)) {
                        DocumentReference userRef = db.collection("authAccounts").document(email);
                        userRef.update("phoneNumber", newphoneNumber);
                        phoneNumber = newphoneNumber;
                        return true;
                    } else {
                        return false;
                    }
                }

                public boolean isWeightChanged () {
                    String newWeight = editTextWeight.getText().toString();
                    if (!weight.equals(newWeight)) {
                        DocumentReference userRef = db.collection("authAccounts").document(email);
                        userRef.update("weight", newWeight);
                        weight = newWeight;
                        return true;
                    } else {
                        return false;
                    }
                }

                public boolean isHeightChanged () {
                    String newHeight = editTextHeight.getText().toString();
                    if (!height.equals(newHeight)) {
                        DocumentReference userRef = db.collection("authAccounts").document(email);
                        userRef.update("height", newHeight);
                        height = newHeight;
                        return true;
                    } else {
                        return false;
                    }
                }

                public boolean isAddressChanged () {
                    String newAddress = editTextAddress.getText().toString();
                    if (!address.equals(newAddress)) {
                        DocumentReference userRef = db.collection("authAccounts").document(email);
                        userRef.update("address", newAddress);
                        address = newAddress;
                        return true;
                    } else {
                        return false;
                    }
                }

                public boolean isPassportChanged () {
                    String newPassport = editTextPassport.getText().toString();
                    if (!passport.equals(newPassport)) {
                        DocumentReference userRef = db.collection("authAccounts").document(email);
                        userRef.update("passport", newPassport);
                        passport = newPassport;
                        return true;
                    } else {
                        return false;
                    }
                }

                public boolean isAgeChanged () {
                    String newAge = editTextAge.getText().toString();
                    if (!age.equals(newAge)) {
                        DocumentReference userRef = db.collection("authAccounts").document(email);
                        userRef.update("age", newAge);
                        age = newAge;
                        return true;
                    } else {
                        return false;
                    }
                }

                public boolean isSelectedClinicianChanged () {
                    String newSelectedClinician = editTextClinician.getText().toString();
                    if (!selectedClinician.equals(newSelectedClinician)) {
                        DocumentReference userRef = db.collection("authAccounts").document(email);
                        userRef.update("selectedClinician", newSelectedClinician);
                        selectedClinician = newSelectedClinician;
                        return true;
                    } else {
                        return false;
                    }
                }

                public boolean isTargetedDistanceChanged () {
                    String newTargetDistance = editTextTargetDistance.getText().toString();
                    if (!targetDistance.equals(newTargetDistance)) {
                        DocumentReference userRef = db.collection("authAccounts").document(email);
                        userRef.update("targetDistance", newTargetDistance);
                        targetDistance = newTargetDistance;
                        return true;
                    } else {
                        return false;
                    }
                }
            });}}