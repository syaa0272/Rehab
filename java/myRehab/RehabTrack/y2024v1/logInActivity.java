package myRehab.RehabTrack.y2024v1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

//import com.amplifyframework.core.Amplify;
//import com.parse.FindCallback;
//import com.parse.ParseException;
//import com.parse.ParseObject;
//import com.parse.ParseQuery;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// The main activity is the sign in activity for myRehab
public class logInActivity extends AppCompatActivity {


    // Progress bar
    ProgressBar progressBar;

    // Auth by email
    Button logInButtonEmail;
    EditText editTextTextUsername, editTextTextPassword;

    String name, email, phoneNumber, passport, username, weight, height, password, selectedClinician, gender, age, address;

    GoogleSignInOptions googleSignInOptions;
    GoogleSignInClient googleSignInClient;

    public static final int GOOGLE_SIGN_IN_CODE = 10005;

    FirebaseAuth firebaseAuth;
    FirebaseFirestore db;
    String TAG;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        SharedPreferences isSignedIn = this.getSharedPreferences("com.example.myrehab", Context.MODE_PRIVATE);

        progressBar = findViewById(R.id.progressBar);
        logInButtonEmail = findViewById(R.id.logInButtonEmail);
        editTextTextUsername = findViewById(R.id.editTextTextUsername);
        editTextTextPassword = findViewById(R.id.editTextTextPassword);

        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        TAG = "FirestoreDatabase";

        googleSignInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken("789107443870-j9ikkj1jp98588oshdgmo6asl2h5n8s5.apps.googleusercontent.com")
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, googleSignInOptions);


        // Auth by email
        logInButtonEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                final String email = editTextTextUsername.getText().toString().trim();
                String password = editTextTextPassword.getText().toString().trim();
                boolean hasUppercase = !password.equals(password.toLowerCase());


                name = "";
//                email = "";
                phoneNumber = "";
                passport = "";

                if (TextUtils.isEmpty(email)){
                    // if it is true, user have not entered any value
                    editTextTextUsername.setError("Username is required");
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
                progressBar.setVisibility(View.VISIBLE);

                // Start dashboard activity and pass user data
                Intent dashboardIntent = new Intent(logInActivity.this, dashboardActivity.class);
                dashboardIntent.putExtra("name", name);
                dashboardIntent.putExtra("email", email);
                dashboardIntent.putExtra("phoneNumber", phoneNumber);
                dashboardIntent.putExtra("passport", passport);
                dashboardIntent.putExtra("username",username);
                dashboardIntent.putExtra("password",password);
                dashboardIntent.putExtra("weight",weight);
                dashboardIntent.putExtra("height",height);
                dashboardIntent.putExtra("selectedClinician",selectedClinician);
                dashboardIntent.putExtra("age",age);
                dashboardIntent.putExtra("address",address);
                dashboardIntent.putExtra("gender",gender);

                startActivity(dashboardIntent);
                finish();


                // Authenticate the user
                firebaseAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(new OnCompleteListener<AuthResult>() {

                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()){
                            Toast.makeText(logInActivity.this,
                                    "Your account is now connected", Toast.LENGTH_SHORT).show();

                            getUserData(email);

                            // Start dashboard activity and pass user data
                            Intent dashboardIntent = new Intent(logInActivity.this, dashboardActivity.class);
                            dashboardIntent.putExtra("name", name);
                            dashboardIntent.putExtra("email", email);
                            dashboardIntent.putExtra("phoneNumber", phoneNumber);
                            dashboardIntent.putExtra("passport", passport);
                            dashboardIntent.putExtra("username",username);
                            dashboardIntent.putExtra("password",password);
                            dashboardIntent.putExtra("weight",weight);
                            dashboardIntent.putExtra("height",height);
                            dashboardIntent.putExtra("selectedClinician",selectedClinician);
                            dashboardIntent.putExtra("age",age);
                            dashboardIntent.putExtra("address",address);
                            dashboardIntent.putExtra("gender",gender);

                            startActivity(dashboardIntent);
                            finish();

//                            startActivity(new Intent(getApplicationContext(), dashboardActivity.class));
//                            finish();
                        }else{
                            Toast.makeText(logInActivity.this, task.getException().getMessage()
                                    , Toast.LENGTH_SHORT).show();
                            progressBar.setVisibility(View.INVISIBLE);
                        }
                    }
                });
            }
        });
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (haveNetwork()) {
//            Toast.makeText(this, "Network connection is available", Toast.LENGTH_SHORT).show();

            if (requestCode == GOOGLE_SIGN_IN_CODE) {
                Task<GoogleSignInAccount> signInAccountTask
                        = GoogleSignIn.getSignedInAccountFromIntent(data);

                try {
                    GoogleSignInAccount signInAccount = signInAccountTask.getResult(ApiException.class);
                    AuthCredential authCredential = GoogleAuthProvider
                            .getCredential(signInAccount.getIdToken(), null);

                    firebaseAuth.signInWithCredential(authCredential)
                            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {

                                    Toast.makeText(getApplicationContext(),
                                            "Your account is now connected.", Toast.LENGTH_SHORT).show();

                                    addAuthDatatoDB();

                                }
                            }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {

                        }
                    });

                } catch (ApiException e) {
                    e.printStackTrace();
                }

            }
        }else if (!haveNetwork()) {
            Toast.makeText(this, "Network connection is not available" + "\n" + "You need to have a wifi connection", Toast.LENGTH_SHORT).show();
        }
    }


    public void getUserData(String email){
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

                    /*Intent dashboardIntent = new Intent(getApplicationContext(), dashboardActivity.class);
                    dashboardIntent.putExtra("name", name);
                    dashboardIntent.putExtra("email", email);
                    dashboardIntent.putExtra("phoneNumber", phoneNumber);
                    dashboardIntent.putExtra("passport", passport);
                    dashboardIntent.putExtra("username",username);
                    dashboardIntent.putExtra("password",password);
                    dashboardIntent.putExtra("weight",weight);
                    dashboardIntent.putExtra("height",height);
                    dashboardIntent.putExtra("selectedClinician",selectedClinician);
                    dashboardIntent.putExtra("age",age);
                    dashboardIntent.putExtra("address",address);
                    dashboardIntent.putExtra("gender",gender);

                    startActivity(dashboardIntent); */

                    } else {
                        Log.d(TAG, "No such document");
                    }

                } else {
                    Log.d(TAG, "get failed with ", task.getException());
                }
            }
        });
    }

    public void addAuthDatatoDB(){
        // adding data to db
        final FirebaseFirestore db = FirebaseFirestore.getInstance();
        final String TAG = "FirestoreDatabase";
        final String email = firebaseAuth.getCurrentUser().getEmail();

        final Map<String, Object> user = new HashMap<>();
        // handle null objects by if statement, if null set to N/A
        user.put("name", firebaseAuth.getCurrentUser().getDisplayName());
        user.put("email", email);
        user.put("phoneNumber", firebaseAuth.getCurrentUser().getPhoneNumber());

        db.collection("authAccounts").document(email)
                .get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        // Document exist on db
                        getUserData(email);

                    } else {
                        // Document doesn't exist on db, add it there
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
                        getUserData(email);
                    }
                } else {
                    Log.d(TAG, "Failed with: ", task.getException());
                }
            }
        });
    }


    private boolean haveNetwork(){
        boolean have_WIFI= false;
        boolean have_MobileData = false;
        ConnectivityManager connectivityManager = (ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
        NetworkInfo[] networkInfos = connectivityManager.getAllNetworkInfo();
        for(NetworkInfo info:networkInfos){
            if (info.getTypeName().equalsIgnoreCase("WIFI"))if (info.isConnected())have_WIFI=true;
            if (info.getTypeName().equalsIgnoreCase("MOBILE DATA"))if (info.isConnected())have_MobileData=true;
        }
        return have_WIFI||have_MobileData;
    }
}