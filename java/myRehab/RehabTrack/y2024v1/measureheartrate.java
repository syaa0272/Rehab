//package myRehab.RehabTrack.y2024v1;
//
//import android.Manifest;
//import android.annotation.SuppressLint;
//import android.app.Activity;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.content.pm.PackageManager;
//import android.graphics.SurfaceTexture;
//import android.net.Uri;
//import android.os.Bundle;
//
//import androidx.annotation.NonNull;
//import androidx.appcompat.widget.Toolbar;
//import androidx.core.app.ActivityCompat;
//
//import android.provider.MediaStore;
//import android.widget.ProgressBar;
//import android.os.Handler;
//import android.os.Looper;
//import android.os.Message;
//import android.util.Log;
//import android.view.Menu;
//import android.view.MenuInflater;
//import android.view.MenuItem;
//import android.view.TextureView;
//import android.view.Surface;
//import android.view.View;
//import android.widget.EditText;
//import android.widget.TextView;
//
//
//import com.google.android.material.snackbar.Snackbar;
//// no import com.google.firebase.database.FirestoreDatabase ?
//
//import java.util.Date;
//import java.text.SimpleDateFormat;
//import java.util.Locale;
//
//public class measureheartrate <heartShape> extends Activity implements ActivityCompat.OnRequestPermissionsResultCallback {
//
//    // Progress bar
//    ProgressBar progressBar;
//
//    private OutputAnalyzer analyzer;
//
//    String name = "";
//    String email = "";
//    int stepsTaken = 0;
//    int rotationCounterValue;
//    float distanceMeasured = 0f;
//    String selectedBorgscaleB4 = "";
//    String testConductivityStatus = "";
//    int spo2before;
//    int hrbefore;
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
//    //otw
//    //private static int VIDEO_RECORD_CODE = 4;
////    private Uri videoPath;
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
//                hrbefore = Integer.parseInt(hrNumericString);
//
//                //firestoreDatabase = new FirestoreDatabase();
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
//        analyzer = new OutputAnalyzer(this, mainHandler);
//
//        TextureView cameraTextureView = findViewById(R.id.camerascreen);
//        SurfaceTexture previewSurfaceTexture = cameraTextureView.getSurfaceTexture();
//
//        // justShared is set if one clicks the share button.
//        if ((previewSurfaceTexture != null) && !justShared) {
//            // this first appears when we close the application and switch back
//            // - TextureView isn't quite ready at the first onResume.
//            Surface previewSurface = new Surface(previewSurfaceTexture);
//            //otw
////            recordVideo();
//            //offline try
//            //Surface record = new byte [previewSurface];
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
//        analyzer = new OutputAnalyzer(this, mainHandler);
//    }
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.heartratemeasurement);
//
//        progressBar = findViewById(R.id.progressBar);
//
//        ActivityCompat.requestPermissions(this,
//                new String[]{Manifest.permission.CAMERA},
//                REQUEST_CODE_CAMERA);
//
//        // Getting user information passed from previous intent
//        Intent HRIntent = getIntent();
//        name = HRIntent.getStringExtra("name");
//        email = HRIntent.getStringExtra("email");
//        selectedBorgscaleB4 = HRIntent.getStringExtra("selectedBorgscaleB4");
//        spo2before = HRIntent.getIntExtra("spo2before", 0);
//        phoneNumber = HRIntent.getStringExtra("phoneNumber");
//        passport = HRIntent.getStringExtra("passport");
//        weight = HRIntent.getStringExtra("weight");
//        height = HRIntent.getStringExtra("height");
//        age = HRIntent.getStringExtra("age");
//        username = HRIntent.getStringExtra("username");
//        password = HRIntent.getStringExtra("password");
//        address = HRIntent.getStringExtra("address");
//        gender = HRIntent.getStringExtra("gender");
//        selectedClinician = HRIntent.getStringExtra("selectedClinician");
//        condition = HRIntent.getStringExtra("healthCondition");
//        bookingDate  = HRIntent.getStringExtra("bookingDate");
//        targetDistance = HRIntent.getStringExtra("targetDistance");
//        bookingMethod = HRIntent.getStringExtra("consultationMethod");
//        bookingTime = HRIntent.getStringExtra("bookingTime");
//
//        Log.d("HR RESULT", "Username: " + username);
//        Log.d("HR RESULT", "Password: " + password);
//        Log.d("HR RESULT", "Passport: " + passport);
//        Log.d("HR RESULT", "weight: " + weight);
//        Log.d("HR RESULT", "bookingDate: " + bookingDate);
//        Log.d("HR RESULT", "selectedClinician: " + selectedClinician);
//        Log.d("HR RESULT", "Address: " + address );
//        Log.d("HR RESULT", "Gender: " + gender );
//        Log.d("HR RESULT", "Age: " + age );
//        Log.d("HR RESULT", "targetdistance: " + targetDistance );
//        Log.d("HR RESULT", "selectedBorgscaleB4: " + selectedBorgscaleB4 );
//        Log.d("HR RESULT", "spo2before: " + spo2before);
//        Log.d("HR RESULT", "bookingTime: " + bookingTime);
//        Log.d("HR RESULT", "Consulation method: " + bookingMethod);
//
//        Log.d("HR RESULT", "Name: " + name);
//        Log.d("HR RESULT", "Email: " + email);
//        Log.d("HR RESULT", "spo2before: " + spo2before);
//
//       // Use the existing SharedPreferences object to update the value of hrbefore
//       SharedPreferences sharedPreferences = getSharedPreferences("hrbeforeprefs", 0);
//        hrbefore = sharedPreferences.getInt("hrbefore", 0);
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
//              //  appMenu.getItem(MENU_INDEX_NEW_MEASUREMENT).setVisible(false);
//               // appMenu.getItem(MENU_INDEX_EXPORT_RESULT).setVisible(false);
//               // appMenu.getItem(MENU_INDEX_EXPORT_DETAILS).setVisible(false);
//                findViewById(R.id.floatingActionButton).setVisibility(View.INVISIBLE);
//                findViewById(R.id.editText).setVisibility(View.VISIBLE);
//                findViewById(R.id.HRresult).setVisibility(View.INVISIBLE);
//                findViewById(R.id.camerascreen).setVisibility(View.VISIBLE);
//                findViewById(R.id.start6MWTButton).setVisibility(View.INVISIBLE);
//                findViewById(R.id.hrpic).setVisibility(View.INVISIBLE);
//                progressBar.setVisibility(View.VISIBLE);
//                break;
//
//            case SHOW_RESULTS:
//                findViewById(R.id.floatingActionButton).setVisibility(View.VISIBLE);
//                findViewById(R.id.start6MWTButton).setVisibility(View.VISIBLE);
//                findViewById(R.id.HRresult).setVisibility(View.VISIBLE);
//                findViewById(R.id.editText).setVisibility(View.INVISIBLE);
//                findViewById(R.id.camerascreen).setVisibility(View.INVISIBLE);
//                progressBar.setVisibility(View.INVISIBLE);
//                findViewById(R.id.hrpic).setVisibility(View.VISIBLE);
//               // appMenu.getItem(MENU_INDEX_EXPORT_RESULT).setVisible(true);
//               // appMenu.getItem(MENU_INDEX_EXPORT_DETAILS).setVisible(true);
//                //appMenu.getItem(MENU_INDEX_NEW_MEASUREMENT).setVisible(true);
//                break;
//        }
//    }
//
//    public void onClickNewMeasurement(View view) {
//        onClickNewMeasurement();
//    }
//
//    public void onClickNewMeasurement() {
//        analyzer = new OutputAnalyzer(this, mainHandler);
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
//    public void get_permission(){
//    }
//    //otw
////    private void recordVideo(){
////        Intent videoIntent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
////        startActivityForResult(videoIntent, VIDEO_RECORD_CODE);
////    }
//
////    @Override
////    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
////        super.onActivityResult(requestCode, resultCode, data);
////
////        if(requestCode == VIDEO_RECORD_CODE){
////            videoPath = data.getData();
////            Log.i("VIDEODONE", "Location of Video:"+videoPath);
////
////     }
////    }
//
//    public void start6MWTButton(View view){
//        Intent SixMWTIntent = new Intent(getApplicationContext(), algorithm.class);
//        SixMWTIntent.putExtra("name", name);
//        SixMWTIntent.putExtra("email", email);
//        SixMWTIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
//        SixMWTIntent.putExtra("spo2before", spo2before);
//        SixMWTIntent.putExtra("hrbefore",hrbefore);
//        SixMWTIntent.putExtra("passport", passport);
//        SixMWTIntent.putExtra("healthCondition", condition);
//        SixMWTIntent.putExtra("selectedClinician", selectedClinician);
//        SixMWTIntent.putExtra("username", username);
//        SixMWTIntent.putExtra("phoneNumber", phoneNumber);
//        SixMWTIntent.putExtra("age", age);
//        SixMWTIntent.putExtra("bookingDate", bookingDate);
//        SixMWTIntent.putExtra("bookingTime", bookingTime);
//        SixMWTIntent.putExtra("height", height);
//        SixMWTIntent.putExtra("gender", gender);
//        SixMWTIntent.putExtra("address", address);
//        SixMWTIntent.putExtra("targetDistance", targetDistance);
//        SixMWTIntent.putExtra("bookingMethod", bookingMethod);
//
//        startActivity(SixMWTIntent);
//        finish();
//
//    }
//
//    public void backButton(View view) {
//
//        super.onBackPressed();
//
//        Intent instructionsmeasurement2Intent = new Intent( measureheartrate.this, instructionmeasurement2.class);
//        instructionsmeasurement2Intent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
//        instructionsmeasurement2Intent.putExtra("email", email);
//        instructionsmeasurement2Intent.putExtra("passport", passport);
//        instructionsmeasurement2Intent.putExtra("healthCondition", condition);
//        instructionsmeasurement2Intent.putExtra("selectedClinician", selectedClinician);
//        instructionsmeasurement2Intent.putExtra("username", username);
//        instructionsmeasurement2Intent.putExtra("phoneNumber", phoneNumber);
//        instructionsmeasurement2Intent.putExtra("age", age);
//        instructionsmeasurement2Intent.putExtra("bookingDate", bookingDate);
//        instructionsmeasurement2Intent.putExtra("bookingTime", bookingTime);
//
//        instructionsmeasurement2Intent.putExtra("gender", gender);
//        instructionsmeasurement2Intent.putExtra("address", address);
//        instructionsmeasurement2Intent.putExtra("targetDistance", targetDistance);
//        instructionsmeasurement2Intent.putExtra("spo2before", spo2before);
//        instructionsmeasurement2Intent.putExtra("bookingMethod", bookingMethod);
//        startActivity(instructionsmeasurement2Intent);
//        finish();
//    }
//
//}
//
//
