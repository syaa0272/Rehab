package myRehab.RehabTrack.y2024v1;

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

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import myRehab.RehabTrack.y2024v1.dashboardActivity;
import myRehab.RehabTrack.y2024v1.logInActivity;

//import com.amplifyframework.auth.AuthUserAttributeKey;
//import com.amplifyframework.auth.options.AuthSignUpOptions;
//import com.amplifyframework.core.Amplify;


public class signUpActivity extends AppCompatActivity {

    //declare variables
    TextView logInButton;
    EditText editTextFullName, editTextTextEmail, editTextTextPassword, editTextTargetDistance, editTextPhone, editTextUsername, editTextPassport, editTextWeight, editTextHeight, editTextAge, editTextAddress ;
    Button continueButton;
    ProgressBar progressBar;
    String gender = "";

    FirebaseAuth firebaseAuth;

    //Jump to logIn page after clicking login button
    public void logInButton (View view){
        Intent loginActivityIntent = new Intent(getApplicationContext(), logInActivity.class);
        startActivity(loginActivityIntent);
        finish();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        // EditTexts
        editTextFullName = findViewById(R.id.editTextFullName2);
        editTextTextEmail = findViewById(R.id.editTextTextUsername);
        editTextTextPassword = findViewById(R.id.editTextTextPassword);
        editTextPhone = findViewById(R.id.editTextPhone);
        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassport = findViewById(R.id.editTextPassport);
        editTextHeight = findViewById(R.id.editTextHeight);
        editTextWeight = findViewById(R.id.editTextWeight);
        editTextAddress = findViewById(R.id.editTextAddress);
        editTextAge = findViewById(R.id.editTextAge);
        editTextTargetDistance = findViewById(R.id.editTextTargetDistance);

        // Buttons
        continueButton = findViewById(R.id.continueButton);
        logInButton = findViewById(R.id.loginPath2TextView);

        // Progress bar
        progressBar = findViewById(R.id.progressBar);

        // Firebase
        firebaseAuth = FirebaseAuth.getInstance();

        //declaration for dropdown menu/spinner for choosing clinician option
        Spinner clinicianSpinner = findViewById(R.id.clinician_spinner);

        //dropdown menu for choosing clinician

        String[] clinicianArray = {"Dr. Hau Yuan Wen", "Dr. Leong Ming Chern", "Dr. Soo Kok Wai" }; // Names of clinicians
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, clinicianArray);
        clinicianSpinner.setAdapter(adapter);


        //Pressed continue button to sign up
        //data declared, saved and uploaded to google firebase
        continueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String email          = editTextTextEmail.getText().toString().trim();
                final String password       = editTextTextPassword.getText().toString().trim();
                final String name           = editTextFullName.getText().toString().trim();
                final String phoneNumber    = editTextPhone.getText().toString().trim();
                final String username       = editTextUsername.getText().toString().trim();
                final String passport       = editTextPassport.getText().toString().trim();
                final String height         = editTextHeight.getText().toString().trim();
                final String weight         = editTextWeight.getText().toString().trim();
                final String age            = editTextAge.getText().toString().trim();
                final String address        = editTextAddress.getText().toString().trim();
                final String targetDistance = editTextTargetDistance.getText().toString().trim();


                boolean hasUppercase = !password.equals(password.toLowerCase());

                //upload the selected clinician
                String selectedClinician = clinicianSpinner.getSelectedItem().toString();

                // Check if a value has been selected
                if (selectedClinician.isEmpty()) {
                    // Show an error message and return
                    Toast.makeText(signUpActivity.this, "Please select a clinician", Toast.LENGTH_SHORT).show();
                    return;
                }

                // validating the data
                if (TextUtils.isEmpty(name)){
                    // if it is true, user have not entered any value
                    editTextFullName.setError("Full name is required");
                    return;
                }
                if (TextUtils.isEmpty(username)){
                    // if it is true, user have not entered any value
                    editTextUsername.setError("Username is required");
                    return;
                }
                if (TextUtils.isEmpty(email)){
                    // if it is true, user have not entered any value
                    editTextTextEmail.setError("Email is required");
                    return;
                }
                if (TextUtils.isEmpty(passport)){
                    // if it is true, user have not entered any value
                    editTextPassport.setError("Passport/IC No. is required");
                    return;
                }
                if (TextUtils.isEmpty(age)){
                    // if it is true, user have not entered any value
                    editTextAge.setError("Age is required");
                    return;
                }
                if (TextUtils.isEmpty(weight)){
                    // if it is true, user have not entered any value
                    editTextWeight.setError("Weight is required");
                    return;
                }
                if (TextUtils.isEmpty(targetDistance)){
                    // if it is true, user have not entered any value
                    editTextTargetDistance.setError("Target Distance is required");
                    return;
                }
                if (TextUtils.isEmpty(height)){
                    // if it is true, user have not entered any value
                    editTextHeight.setError("Height is required");
                    return;
                }
                if (TextUtils.isEmpty(address)){
                    // if it is true, user have not entered any value
                    editTextAddress.setError("Address is required");
                    return;
                }
                if (TextUtils.isEmpty(password)){
                    // if it is true, user have not entered any value
                    editTextTextPassword.setError("Password is required");
                    return;
                }
                if (password.length() < 8){
                    editTextTextPassword.setError("Password must be at least 8 characters");
                    return;
                }
                if (!hasUppercase){
                    editTextTextPassword.setError("Must be combination of uppercase and lowercase characters");
                    return;
                }
                if (gender == "" || gender == null){
                    // if it is true, user have not entered any value
                    Toast.makeText(signUpActivity.this, "A gender option is required.", Toast.LENGTH_SHORT).show();                    return;
                }

                progressBar.setVisibility(View.VISIBLE);

                // register the user
                firebaseAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()){

                                    // adding data to db
                                    FirebaseFirestore db = FirebaseFirestore.getInstance();
                                    final String TAG = "FirestoreDatabase";

                                    Map<String, Object> user = new HashMap<>();
                                    user.put("name", name);
                                    user.put("email", email);
                                    user.put("phoneNumber",phoneNumber);
                                    user.put("passport",passport);
                                    user.put("password",password);
                                    user.put("username",username);
                                    user.put("weight",weight);
                                    user.put("height",height);
                                    user.put("age",age);
                                    user.put("address",address);
                                    user.put("selectedClinician",selectedClinician);
                                    user.put("gender",gender);
                                    user.put("targetDistance",targetDistance);

                                    db.collection("authAccounts").document(email)
                                            .set(user)
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void aVoid) {
                                                    Log.d(TAG, "DocumentSnapshot successfully written!");
                                                }
                                            })
                                            .addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    Log.w(TAG, "Error writing document", e);
                                                }
                                            });

                                    //after successful signed up
                                    Toast.makeText(signUpActivity.this,
                                            "Account has been created successfully",
                                            Toast.LENGTH_SHORT).show();

                                    //jump to main dashboard interface
                                    Intent dashboardIntent = new Intent(getApplicationContext(), dashboardActivity.class);

                                    //upload data that keyed in into dashboard
                                    dashboardIntent.putExtra("name", name);
                                    dashboardIntent.putExtra("email", email);
                                    dashboardIntent.putExtra("phoneNumber", phoneNumber);
                                    dashboardIntent.putExtra("passport",passport);
                                    dashboardIntent.putExtra("username",username);
                                    dashboardIntent.putExtra("password",password);
                                    dashboardIntent.putExtra("weight",weight);
                                    dashboardIntent.putExtra("height",height);
                                    dashboardIntent.putExtra("age",age);
                                    dashboardIntent.putExtra("address",address);
                                    dashboardIntent.putExtra("gender",gender);
                                    dashboardIntent.putExtra("selectedClinician",selectedClinician);
                                    dashboardIntent.putExtra("targetDistance",targetDistance);
                                    startActivity(dashboardIntent);


                                    Log.d("SIGN_UP", "Name: " + name);
                                    Log.d("SIGN_UP", "Email: " + email);
                                    Log.d("SIGN_UP", "Username: " + username);
                                    Log.d("SIGN_UP", "Password: " + password);

                                    finish();

                                }else {
                                    Toast.makeText(signUpActivity.this, task.getException().getMessage(),
                                            Toast.LENGTH_SHORT).show();
                                    progressBar.setVisibility(View.VISIBLE);
                                }
                            }
                        });

            }
        });

    }

    public void chooseGender(View view){

        RelativeLayout linearLayoutM = findViewById(R.id.gender_male);
        RelativeLayout linearLayoutF = findViewById(R.id.gender_female);

        switch (view.getId()){
            case R.id.gender_male:
                gender = "Male";
                linearLayoutM.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.customborder_chosen));
                linearLayoutF.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_text_field));

                break;
            case R.id.gender_female:
                gender = "Female";
                linearLayoutF.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.customborder_chosen));
                linearLayoutM.setBackground(ContextCompat.getDrawable(getApplicationContext(), R.drawable.custom_text_field));

                break;
        }
    }
}