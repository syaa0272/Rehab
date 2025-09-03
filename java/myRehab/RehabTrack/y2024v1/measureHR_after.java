//package myRehab.RehabTrack.y2024v1;
//
//import android.Manifest;
//import android.annotation.SuppressLint;
//import android.app.Activity;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.content.pm.PackageManager;
//import android.graphics.SurfaceTexture;
//import android.os.Bundle;
//
//import androidx.annotation.NonNull;
//import androidx.core.app.ActivityCompat;
//import android.widget.ProgressBar;
//import android.os.Handler;
//import android.os.Looper;
//import android.os.Message;
//import android.util.Log;
//import android.view.MenuItem;
//import android.view.TextureView;
//import android.view.Surface;
//import android.view.View;
//import android.widget.EditText;
//import android.widget.TextView;
//
//
//import com.google.android.material.snackbar.Snackbar;
//
//import java.util.Date;
//import java.text.SimpleDateFormat;
//import java.util.Locale;
//
//public class measureHR_after<heartShape> extends Activity implements ActivityCompat.OnRequestPermissionsResultCallback {
//
//    // Progress bar
//    ProgressBar progressBar;
//
//    private OutputAnalyzer3 analyzer;
//
//    String name = "";
//    String email = "";
//    int stepsTaken = 0;
//    int rotationCounterValue;
//    float distanceMeasured = 0f;
//    String selectedBorgscaleB4 = "";
//    String selectedBorgscaleAfter = "";
//    String testConductivityStatus = "";
//    int spo2before;
//    int spo2after;
//    int hrbefore;
//    int hrafter;
//    String phoneNumber = "";
//    String passport = "";
//    String username = "";
//    String weight= "";
//    String height = "";
//    String password = "", age = "", targetDistance ="";
//    String bookingDate = "", bookingTime = "",selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="";
//
//    FirestoreDatabase firestoreDatabase;
//
//    private final int REQUEST_CODE_CAMERA = 0;
//    public static final int MESSAGE_UPDATE_REALTIME = 1;
//    public static final int MESSAGE_UPDATE_FINAL = 2;
//    public static final int MESSAGE_CAMERA_NOT_AVAILABLE = 3;
//
//    public enum VIEW_STATE {
//        MEASUREMENT,
//        SHOW_RESULTS
//    }
//
//    private boolean justShared = false;
//
//    @SuppressLint("HandlerLeak")
//    private final Handler mainHandler = new Handler(Looper.getMainLooper()) {
//        @Override
//        public void handleMessage(@NonNull Message msg) {
//            super.handleMessage(msg);
//
//            if (msg.what ==  MESSAGE_UPDATE_REALTIME) {
//                ((TextView) findViewById(R.id.HRresult)).setText(msg.obj.toString());
//            }
//
//            if (msg.what == MESSAGE_UPDATE_FINAL) {
//                ((EditText) findViewById(R.id.editText)).setText(msg.obj.toString());
//
//                // make sure menu items are enabled when it opens
//                // Menu appMenu = ((Toolbar) findViewById(R.id.toolbar)).getMenu();
//
//                setViewState(VIEW_STATE.SHOW_RESULTS);
//
//                String hrString = ((TextView) findViewById(R.id.HRresult)).getText().toString();
//                String hrNumericString = hrString.replaceAll("\\D+","");
//                hrafter= Integer.parseInt(hrNumericString);
//
//                // firestoreDatabase = new FirestoreDatabase();
//                //firestoreDatabase.saveToDatabase("users" ,name, email, stepsTaken, String.format("%.2f", distanceMeasured), testConductivityStatus, spo2before, selectedBorgscaleB4, hrbefore);
//            }
//
//
//            if (msg.what == MESSAGE_CAMERA_NOT_AVAILABLE) {
//                Log.println(Log.WARN, "camera", msg.obj.toString());
//
//                ((TextView) findViewById(R.id.HRresult)).setText(
//                        R.string.camera_not_found
//                );
//                analyzer.stop();
//            }
//        }
//    };
//
//    private final CameraService cameraService = new CameraService(this, mainHandler);
//
//    @Override
//    protected void onResume() {
//        super.onResume(); //// Perform tasks that need to be done each time the activity is resumed
//
//        analyzer = new OutputAnalyzer3(this, mainHandler);
//
//        TextureView cameraTextureView = findViewById(R.id.camerascreen);
//        SurfaceTexture previewSurfaceTexture = cameraTextureView.getSurfaceTexture();
//
//        // justShared is set if one clicks the share button.
//        if ((previewSurfaceTexture != null) && !justShared) {
//            // this first appears when we close the application and switch back
//            // - TextureView isn't quite ready at the first onResume.
//            Surface previewSurface = new Surface(previewSurfaceTexture);
//
//            // show warning when there is no flash
//            if (!this.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)) {
//                Snackbar.make(
//                        findViewById(R.id.linearLayout),
//                        getString(R.string.noFlashWarning),
//                        Snackbar.LENGTH_LONG
//                ).show();
//            }
//
//            // hide the new measurement item while another one is in progress in order to wait
//            // for the previous one to finish
//
//            cameraService.start(previewSurface);
//            analyzer.measurePulse(cameraTextureView, cameraService);
//        }
//    }
//
//    @Override
//    protected void onPause() {
//        super.onPause();
//        cameraService.stop();
//        if (analyzer != null) analyzer.stop();
//        analyzer = new OutputAnalyzer3 (this, mainHandler);
//    }
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_measure_hr_after);
//
//        progressBar = findViewById(R.id.progressBar);
//
//        ActivityCompat.requestPermissions(this,
//                new String[]{Manifest.permission.CAMERA},
//                REQUEST_CODE_CAMERA);
//
//        // Getting user information passed from instructionHR_after.java
//        Intent measureHRAfterIntent = getIntent();
//
//        name = measureHRAfterIntent.getStringExtra("name");
//        email = measureHRAfterIntent.getStringExtra("email");
//        selectedBorgscaleB4 = measureHRAfterIntent.getStringExtra("selectedBorgscaleB4");
//        selectedBorgscaleAfter = measureHRAfterIntent.getStringExtra("selectedBorgscaleAfter");
//        spo2before = measureHRAfterIntent.getIntExtra("spo2before", 0); // 0 is the default value if "spo2before" key does not exist
//        spo2after = measureHRAfterIntent.getIntExtra("spo2after", 0);
//        hrbefore = measureHRAfterIntent.getIntExtra("hrbefore", 0); // 0 is the default value if "spo2before" key does not exist
//        distanceMeasured  = measureHRAfterIntent.getFloatExtra("distanceMeasured", 0);
//        stepsTaken = measureHRAfterIntent.getIntExtra("stepCount", 0);
//        testConductivityStatus = measureHRAfterIntent.getStringExtra("Test Conductivity Status");
//
//        phoneNumber = measureHRAfterIntent.getStringExtra("phoneNumber");
//        passport = measureHRAfterIntent.getStringExtra("passport");
//        weight = measureHRAfterIntent.getStringExtra("weight");
//        height = measureHRAfterIntent.getStringExtra("height");
//        age = measureHRAfterIntent.getStringExtra("age");
//        username = measureHRAfterIntent.getStringExtra("username");
//        password = measureHRAfterIntent.getStringExtra("password");
//        address = measureHRAfterIntent.getStringExtra("address");
//        gender = measureHRAfterIntent.getStringExtra("gender");
//        selectedClinician = measureHRAfterIntent.getStringExtra("selectedClinician");
//        bookingMethod = measureHRAfterIntent.getStringExtra("consultationMethod");
//        condition = measureHRAfterIntent.getStringExtra("healthCondition");
//        bookingDate  = measureHRAfterIntent.getStringExtra("bookingDate");
//        targetDistance = measureHRAfterIntent.getStringExtra("targetDistance");
//        bookingTime = measureHRAfterIntent.getStringExtra("bookingTime");
//
//        Log.d("Measure. HR After", "Username: " + username);
//        Log.d("Measure. HR  After", "Password: " + password);
//        Log.d("Measure. HR  Aftert", "phoneNumber: " + phoneNumber);
//        Log.d("Measure. HR  After", "Passport: " + passport);
//        Log.d("Measure. HR  After", "weight: " + weight);
//        Log.d("Measure. HR  After", "Height: " + height);
//        Log.d("Measure. HR  After", "bookingDate: " + bookingDate);
//        Log.d("Measure. HR  After", "selectedClinician: " + selectedClinician);
//        Log.d("Measure. HR  After", "Address: " + address );
//        Log.d("Measure. HR  After", "Gender: " + gender );
//        Log.d("Measure. HR  After", "Age: " + age );
//        Log.d("Measure. HR  After", "targetdistance: " + targetDistance );
//
//        Log.d("Measure HR After", "Name: " + name);
//        Log.d("Measure HR After", "Email: " + email);
//        Log.d("Measure HR After", "Borg scale B4: " + selectedBorgscaleB4);
//        Log.d("Measure HR After", "Borg scale After: " + selectedBorgscaleAfter);
//        Log.d("Measure HR After", "spo2before: " + spo2before);
//        Log.d("Measure HR After", "spo2after: " + spo2after);
//        Log.d("Measure HR After", "hrbefore: " + hrbefore);
//        Log.d("Measure HR After", "Distance: " + distanceMeasured );
//        Log.d("Measure HR After", "Total Steps Taken: " + stepsTaken);
//        Log.d("Measure HR After", "Test Conductivity Status: " + testConductivityStatus);
//
//        // Use the existing SharedPreferences object to update the value of hrafter
//        SharedPreferences sharedPreferences = getSharedPreferences("hrafter", 0);
//        hrafter = sharedPreferences.getInt("hrafter", 0);
//
//
//    }
//
//    @Override
//    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
//        if (requestCode == REQUEST_CODE_CAMERA) {
//            if (!(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
//                Snackbar.make(
//                        findViewById(R.id.linearLayout),
//                        getString(R.string.cameraPermissionRequired),
//                        Snackbar.LENGTH_LONG
//                ).show();
//            }
//        }
//    }
//
//    public void setViewState(VIEW_STATE state) {
//        //Menu appMenu = ((Toolbar) findViewById(R.id.toolbar)).getMenu();
//        switch (state) {
//            case MEASUREMENT:
//                //  appMenu.getItem(MENU_INDEX_NEW_MEASUREMENT).setVisible(false);
//                // appMenu.getItem(MENU_INDEX_EXPORT_RESULT).setVisible(false);
//                // appMenu.getItem(MENU_INDEX_EXPORT_DETAILS).setVisible(false);
//                findViewById(R.id.floatingActionButton).setVisibility(View.INVISIBLE);
//                findViewById(R.id.editText).setVisibility(View.VISIBLE);
//                findViewById(R.id.HRresult).setVisibility(View.INVISIBLE);
//                findViewById(R.id.camerascreen).setVisibility(View.VISIBLE);
//                findViewById(R.id.EndTestButton).setVisibility(View.INVISIBLE);
//                findViewById(R.id.hrpic).setVisibility(View.INVISIBLE);
//                progressBar.setVisibility(View.VISIBLE);
//                break;
//
//            case SHOW_RESULTS:
//                findViewById(R.id.floatingActionButton).setVisibility(View.VISIBLE);
//                findViewById(R.id.EndTestButton).setVisibility(View.VISIBLE);
//                findViewById(R.id.HRresult).setVisibility(View.VISIBLE);
//                findViewById(R.id.editText).setVisibility(View.INVISIBLE);
//                findViewById(R.id.camerascreen).setVisibility(View.INVISIBLE);
//                progressBar.setVisibility(View.INVISIBLE);
//                findViewById(R.id.hrpic).setVisibility(View.VISIBLE);
//                // appMenu.getItem(MENU_INDEX_EXPORT_RESULT).setVisible(true);
//                // appMenu.getItem(MENU_INDEX_EXPORT_DETAILS).setVisible(true);
//                //appMenu.getItem(MENU_INDEX_NEW_MEASUREMENT).setVisible(true);
//                break;
//        }
//    }
//
//    public void onClickNewMeasurement(MenuItem item) {
//        onClickNewMeasurement();
//    }
//
//    public void onClickNewMeasurement(View view) {
//        onClickNewMeasurement();
//    }
//
//    public void onClickNewMeasurement() {
//
//        analyzer = new OutputAnalyzer3(this, mainHandler);
//
//        // clear prior results
//        char[] empty = new char[0];
//        ((EditText) findViewById(R.id.editText)).setText(empty, 0, 0);
//        ((TextView) findViewById(R.id.HRresult)).setText(empty, 0, 0);
//
//        // hide the new measurement item while another one is in progress in order to wait
//        // for the previous one to finish
//        // Exporting results cannot be done, either, as it would read from the already cleared UI.
//        setViewState(VIEW_STATE.MEASUREMENT);
//
//        TextureView cameraTextureView = findViewById(R.id.camerascreen);
//        SurfaceTexture previewSurfaceTexture = cameraTextureView.getSurfaceTexture();
//
//        if (previewSurfaceTexture != null) {
//            // this first appears when we close the application and switch back
//            // - TextureView isn't quite ready at the first onResume.
//            Surface previewSurface = new Surface(previewSurfaceTexture);
//            cameraService.start(previewSurface);
//            analyzer.measurePulse(cameraTextureView, cameraService);
//        }
//    }
//
//    public void onClickExportResult(MenuItem item) {
//        final Intent intent = getTextIntent((String) ((TextView) findViewById(R.id.HRresult)).getText());
//        justShared = true;
//        startActivity(Intent.createChooser(intent, getString(R.string.send_output_to)));
//    }
//
//    public void onClickExportDetails(MenuItem item) {
//        final Intent intent = getTextIntent(((EditText) findViewById(R.id.editText)).getText().toString());
//        justShared = true;
//        startActivity(Intent.createChooser(intent, getString(R.string.send_output_to)));
//    }
//
//
//    private Intent getTextIntent(String intentText) {
//        final Intent intent = new Intent(Intent.ACTION_SEND);
//        intent.setType("text/plain");
//        intent.putExtra(
//                Intent.EXTRA_SUBJECT,
//                String.format(
//                        getString(R.string.output_header_template),
//                        new SimpleDateFormat(
//                                getString(R.string.dateFormat),
//                                Locale.getDefault()
//                        ).format(new Date())
//                ));
//        intent.putExtra(Intent.EXTRA_TEXT, intentText);
//        return intent;
//    }
//
//    public void EndTestButton(View view){
//
//        Intent EndTestIntent = new Intent(getApplicationContext(), analysis2.class);
//
//        EndTestIntent.putExtra("name", name);
//        EndTestIntent.putExtra("email", email);
//        EndTestIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
//        EndTestIntent.putExtra("selectedBorgscaleAfter", selectedBorgscaleAfter);
//        EndTestIntent.putExtra("spo2before", spo2before);
//        EndTestIntent.putExtra("spo2after", spo2after);
//        EndTestIntent.putExtra("hrbefore",hrbefore);
//        EndTestIntent.putExtra("hrafter",hrafter);
//        EndTestIntent.putExtra("distanceMeasured", distanceMeasured);
//        EndTestIntent.putExtra("Test Conductivity Status", testConductivityStatus);
//        EndTestIntent.putExtra("stepCount", stepsTaken);
//        EndTestIntent.putExtra("passport", passport);
//        EndTestIntent.putExtra("selectedClinician", selectedClinician);
//        EndTestIntent.putExtra("consultationMethod", bookingMethod);
//        EndTestIntent.putExtra("healthCondition", condition);
//        EndTestIntent.putExtra("selectedClinician", selectedClinician);
//        EndTestIntent.putExtra("password", password);
//        EndTestIntent.putExtra("username", username);
//        EndTestIntent.putExtra("phoneNumber", phoneNumber);
//        EndTestIntent.putExtra("age", age);
//        EndTestIntent.putExtra("bookingDate", bookingDate);
//        EndTestIntent.putExtra("bookingTime", bookingTime);
//        EndTestIntent.putExtra("weight", weight);
//        EndTestIntent.putExtra("height", height);
//        EndTestIntent.putExtra("address", address);
//        EndTestIntent.putExtra("targetDistance", targetDistance);
//
//        startActivity(EndTestIntent);
//        finish();
//
//    }
//
//    public void backButton(View view) {
//
//        Intent resultSpo2AfterIntent = new Intent(measureHR_after.this, instructionHR_after.class);
//
//        resultSpo2AfterIntent.putExtra("name", name);
//        resultSpo2AfterIntent.putExtra("email", email);
//        resultSpo2AfterIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
//        resultSpo2AfterIntent.putExtra("selectedBorgscaleAfter", selectedBorgscaleAfter);
//        resultSpo2AfterIntent.putExtra("spo2before", spo2before);
//        resultSpo2AfterIntent.putExtra("spo2after", spo2after);
//        resultSpo2AfterIntent.putExtra("hrbefore",hrbefore);
//        resultSpo2AfterIntent.putExtra("hrafter",hrafter);
//        resultSpo2AfterIntent.putExtra("distanceMeasured", distanceMeasured);
//        resultSpo2AfterIntent.putExtra("Test Conductivity Status", testConductivityStatus);
//        resultSpo2AfterIntent.putExtra("stepCount", stepsTaken);
//        resultSpo2AfterIntent.putExtra("passport", passport);
//        resultSpo2AfterIntent.putExtra("selectedClinician", selectedClinician);
//        resultSpo2AfterIntent.putExtra("consultationMethod", bookingMethod);
//        resultSpo2AfterIntent.putExtra("healthCondition", condition);
//        resultSpo2AfterIntent.putExtra("selectedClinician", selectedClinician);
//        resultSpo2AfterIntent.putExtra("password", password);
//        resultSpo2AfterIntent.putExtra("username", username);
//        resultSpo2AfterIntent.putExtra("phoneNumber", phoneNumber);
//        resultSpo2AfterIntent.putExtra("age", age);
//        resultSpo2AfterIntent.putExtra("bookingDate", bookingDate);
//        resultSpo2AfterIntent.putExtra("bookingTime", bookingTime);
//
//        resultSpo2AfterIntent.putExtra("weight", weight);
//        resultSpo2AfterIntent.putExtra("height", height);
//        resultSpo2AfterIntent.putExtra("address", address);
//        resultSpo2AfterIntent.putExtra("targetDistance", targetDistance);
//        startActivity(resultSpo2AfterIntent);
//        finish();
//    }
//
//}
//
//
