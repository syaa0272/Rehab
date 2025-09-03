
package myRehab.RehabTrack.y2024v1;

import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.Manifest;
import androidx.annotation.NonNull;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.preference.PreferenceManager;
import android.text.InputType;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

// An activity is a single, focused thing that the user can do.
public class algorithm extends Activity implements SensorEventListener {
    // TODO-hy: 5 seconds delay before 6mwt start, attempt start command to wearable
    private CountDownTimer preStartCountdownTimer;
    private static final int PRE_START_DELAY_MS = 6000;
    private long timeRemainingToWearable = 0;
    private boolean commandSent = false;
    boolean preStartCountdownFinished = false;  // declare this at class level
    private float lastSavedAzimuth = Float.NaN;
    private static final long AZIMUTH_SAVE_INTERVAL_MS = 1000;
    private long lastAzimuthSaveTime = 0;
    private int countdownRemainingSeconds = 0;


    private static final int REQUEST_CALL_PERMISSION = 1;
    private boolean isPageActive = false;

    private static final String TAG = "ALGORITHM";// LOGGING
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final SimpleDateFormat timestampFormat = new SimpleDateFormat("yyyyMMdd_HHmmssSSS", Locale.getDefault());

    // 0.0) VARIABLES DECLARATION
    // 0.0) VARIABLES DECLARATION
    // 0.1) TIME VARIABLES
    CountDownTimer countDownTimer;
    Button startButton;
    Button dialEmergencyContact;

    boolean counterIsActive = false;
    boolean resetCounterFlag = false;
    // why need to + 100
    long timeRemaining = 359000 + 100;          // 6 minutes -1 sec = 359000 ms,
    // must be less than initial time by 1 sec
    long initialTime = timeRemaining + 1000 ;   // just to update when app opens, 6 min = 360000 ms
    String secondsString;
    String minutesString;
    String testConductivityStatus = "";

    int minutes;
    int seconds;
    int delayOptimization;
    int tempSeconds;

    TextView counterTextView;
    TextView distanceTextView;

    // 0.2) FUNCTIONAL FLAGS
    Boolean updateUIFlag = false;
    Boolean startFlag;

    // 0.3) SENSOR FRAMEWORK
    private SensorManager mSensorManager;
    private Sensor mAccelerometerSensor, mMagnetometerSensor,
            mOrientationSensor, mStepCounter;

    // 0.4) BUILT-IN SENSORS VARIABLES
    // 0.4.1) SENSOR ACCELEROMETER AND MAGNETOMETER
    private float[] mLastAccelerometer = new float[3];
    private float[] mLastMagnetometer = new float[3];

    // 0.4.2) SENSOR ROTATION AND ORIENTATION VARIABLES
    private float[] mRotationMatrix = new float[9];
    private float[] mOrientation = new float[3];

    // 0.4.3) SENSOR FLAGS
    private boolean mLastAccelerometerSet = false;
    private boolean mLastMagnetometerSet = false;
    private boolean useOrientationAPI = false;
    private boolean mStepCounterPresent = false;

    // 0.5) AZIMUTH VARIABLES
    // 0.5.1) TIMER VARIABLE FOR AZIMUTH DELAY FUNCTION, INITIALLY AT 0
    private long lastUpdateTime = 0;

    // 0.5.2) AZIMUTH DELAY
    float azimuthInDegress = 0;     // real-time azimuth value
    float[] azimuthArray = new float[2];    // angle array
    float delayedAzimuth = 0;       // delayed azimuth value

    float delayedValue = 0;

    // 0.6) ROTATION VARIABLES
    int rotationCounterValue = 0;
    TextView rotationCounter;
    TextView stepsTaken;

    // Setting up timer variable for the rotation detector, initially as 0
    private  long rotationUpdateTime = 0;

    // 0.7) SHARED PREFERENCES RESETTING STEP COUNTER GLOBAL VARIABLES
    String Initial_Count_Key;
    SharedPreferences prefs;

    // 0.8) STEP COUNTER VARIABLES
    int stepCount = 0;
    int stepCounterEvent;

    // 0.9) LEAP & DISTANCE VARIABLES
    EditText editTextLeapDistance;
    TextView leapDistanceValue;
    float leapDistance;
    Button submitCorridorDistanceButton;
    TextView submitCorridorInstruction;
    TextView pathwayTextview;

    // Distance Taken Variables
    int finalRotationCounterValue = 0;
    int index = 0;
    int finalStepCount = 0;
    float distanceMeasured = 0.0f;
    float distancePerStep  = 0.0f;
    List<Integer> stepsArray;


    Boolean holdRotationValueFlag = true;
    float finalValue = 0;

    int totalStepsAfterTest;
    int debuggerCounter = 0;
    int totalPreviousSteps = 0;
    // why need to put here
    String name = "";
    String email = "";
    String selectedBorgscaleB4 = "";
    int spo2before;
    int hrbefore;
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "", bookingTime = "", selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="";

    TextView usernameTextView, previousDistance;
    float distanceMeasuredHistory = 0f;

    AudioInstructions audioInstructions = new AudioInstructions();

    // updated declaration
    private boolean isRecording = false;
    private boolean isInitialAzimuthSet = false;
    private List<String> recordedAzimuths = new ArrayList<>();
    private List<Float> initialAzimuthValues = new ArrayList<>();
    private float initialAverageAzimuth;
    private long bufferStartTime;
    private float thresholdCompared;
    // Todo-hy: File & timestamp
    private boolean isCsvSaved = false;
    private final List<Map<String, Object>> azimuthData = Collections.synchronizedList(new ArrayList<>());
    private final Object fileLock = new Object();

    private File csvFile;
    private final StringBuilder azimuthCsvCompactString = new StringBuilder();
    private final StringBuilder azimuthCsvString = new StringBuilder();
    private long sessionStartTime = 0;
    String sharedTimestamp; // TODO-IJN: Shared timestamp patient data collection is created
    private long lastAzimuthTimestamp = 0;
    private long lastAzimuthLogTime = 0;
    private int azimuthSampleCounter = 0;
    private FirestoreDatabase db;


    /*
     * onCreate method will be the first method to be called when the activity is starting.
     * Here we initialize variables, views, and check sensors
     * */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // activity_six_minute_test
        setContentView(R.layout.activity_6mwt_1);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());
        db = new FirestoreDatabase(); // initialize FirestoreDatabase helper class

        // This function will be called to initialize the activity views
        InitializingViews(); //means findViewById

        // This function will be called to force screen to be vertical
        initActivityScreenOrientPortrait();


        // Setting up Text to speech for audio instructions from audioInstructions class
        // WHERE IS THE GETApplicationContext
        audioInstructions.setTextToSpeech(getApplicationContext());

        // Getting user information passed from previous intent
        // where SixMWTIntent defined

        Intent SixMWTIntent = getIntent();
        name = SixMWTIntent.getStringExtra("name");
        email = SixMWTIntent.getStringExtra("email");
        selectedBorgscaleB4 = SixMWTIntent.getStringExtra("selectedBorgscaleB4");
        spo2before = SixMWTIntent.getIntExtra("spo2before", 0); // 0 is the default value if "spo2before" key does not exist
        hrbefore = SixMWTIntent.getIntExtra("hrbefore", 0); // 0 is the default value if "spo2before" key does not exist
        phoneNumber = SixMWTIntent.getStringExtra("phoneNumber");
        passport = SixMWTIntent.getStringExtra("passport");
        weight = SixMWTIntent.getStringExtra("weight");
        height = SixMWTIntent.getStringExtra("height");
        age = SixMWTIntent.getStringExtra("age");
        username = SixMWTIntent.getStringExtra("username");
        password = SixMWTIntent.getStringExtra("password");
        address = SixMWTIntent.getStringExtra("address");
        gender = SixMWTIntent.getStringExtra("gender");
        selectedClinician = SixMWTIntent.getStringExtra("selectedClinician");
        condition = SixMWTIntent.getStringExtra("healthCondition");
        bookingDate  = SixMWTIntent.getStringExtra("bookingDate");
        bookingTime  = SixMWTIntent.getStringExtra("bookingTime");
        targetDistance = SixMWTIntent.getStringExtra("targetDistance");
        bookingMethod = SixMWTIntent.getStringExtra("consultationMethod");
        sharedTimestamp = SixMWTIntent.getStringExtra("Shared Timestamp"); // zTODO-IJN: Shared timestamp patient data collection is created


        // Log.d for debug

        Log.d("ALGORITHM", "Username: " + username);
        Log.d("ALGORITHM", "Password: " + password);
        Log.d("ALGORITHM", "Passport: " + passport);
        Log.d("ALGORITHM", "weight: " + weight);
        Log.d("ALGORITHM", "height: " + height);
        Log.d("ALGORITHM", "bookingDate: " + bookingDate);
        Log.d("ALGORITHM", "bookingTime: " + bookingTime);
        Log.d("ALGORITHM", "selectedClinician: " + selectedClinician);
        Log.d("ALGORITHM", "Address: " + address );
        Log.d("ALGORITHM", "Gender: " + gender );
        Log.d("ALGORITHM", "Age: " + age );
        Log.d("ALGORITHM", "targetdistance: " + targetDistance );
        Log.d("ALGORITHM", "selectedBorgscaleB4: " + selectedBorgscaleB4 );
        Log.d("ALGORITHM", "spo2before: " + spo2before);
        Log.d("ALGORITHM","hrbefore: " + hrbefore);
        Log.d("ALGORITHM", "Consulation method: " + bookingMethod);
        Log.d("ALGORITHM", "Name: " + name);
        Log.d("ALGORITHM", "Email: " + email);
        Log.d("ALGORITHM", "selectedBorgscaleB4: " + selectedBorgscaleB4);
        Log.d("ALGORITHM", "spo2before: " + spo2before);
        Log.d("ALGORITHM", "hrbefore: " + hrbefore);
        Log.d("ALGORITHM", "Shared Timestamp "+ sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created


        // Initializing
        startButton.setClickable(false);
        startButton.setVisibility(INVISIBLE);
        dialEmergencyContact.setVisibility(INVISIBLE);
        submitCorridorDistanceButton.setVisibility(VISIBLE);
        submitCorridorInstruction.setVisibility(VISIBLE);
        editTextLeapDistance.setInputType(  InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL); // to specify input type is number and decimal point is allowed
        // for edit text
        stepsArray = new ArrayList<Integer>();
        stepsArray.clear();
        totalStepsAfterTest = 0;
        totalPreviousSteps = 0;
        Initial_Count_Key = "FootStepInitialCount";

        usernameTextView.setText("Hello, " + name + ".");

        SharedPreferences testHistory = getSharedPreferences("testHistory", MODE_PRIVATE);
        distanceMeasuredHistory = testHistory.getFloat("distanceMeasured", 0);
        previousDistance.setText(String.format("%.2f", distanceMeasuredHistory) + "m");

        // This function is for updating the timer to 6-minute period.
        updateTimer((int) (initialTime / 1000));

        // Get the SharedPreferences object
        SharedPreferences sharedPreferences = getSharedPreferences("myPrefs", MODE_PRIVATE);

        // Retrieve the values from the SharedPreferences object
        int hrbefore = sharedPreferences.getInt("hrbefore", 0);
        int spo2before = sharedPreferences.getInt("spo2before", 0);
        String email = sharedPreferences.getString("email", "");
        String selectedBorgscaleB4 = sharedPreferences.getString("selectedBorgscaleB4", "");

        /*
         * Checking the availability of sensors and setting a boolean flag
         * The default sensor matching the requested type if one exists and the application has the
         * necessary permissions, or null otherwise
         * https://developer.android.com/reference/android/hardware/SensorManager#getDefaultSensor(int)
         * */
        if ( (mSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null)
                && (mSensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null)) {
            // Both sensors exists
            mAccelerometerSensor = mSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            mMagnetometerSensor = mSensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

            // Setting up the orientation API (accelerometer and magnetometer) sensors to true
            // Using both sensors for processing
            useOrientationAPI = true;
        }else {
            // Sensors don't exist
        }


        if (mSensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null){
            mStepCounter = mSensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
            // Sensor Exists
            mStepCounterPresent = true;
        }else {
            // Sensors don't exist
        }
    }

    /*
     * Function called to initialize views for the activity.
     * Called in onCreate Method
     */
    private void InitializingViews(){
        counterTextView = findViewById(R.id.counterTextView);
        startButton = findViewById(R.id.startButton);
        submitCorridorDistanceButton = findViewById(R.id.submitCorridorDistance);
        submitCorridorInstruction = findViewById(R.id.submitCorridorInstruction);
        pathwayTextview = findViewById(R.id.pathwayTextView);
        editTextLeapDistance = findViewById(R.id.editTextLeapDistance);
        // leapDistanceValue = findViewById(R.id.leapDistanceValue);
        // leapDistanceValue = findViewById(R.id.leapDistanceValue);
        distanceTextView = findViewById(R.id.distanceTextView);
        prefs = PreferenceManager
                .getDefaultSharedPreferences(getApplicationContext());
        rotationCounter = findViewById(R.id.leapTextView);
        stepsTaken = findViewById(R.id.stepsTakenTextView);
        mSensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        usernameTextView = findViewById(R.id.usernameTextView);
        previousDistance = findViewById(R.id.previousDistance);
        dialEmergencyContact = findViewById(R.id.dialEmergencyContact);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Registering Sensors
        isPageActive = true;
        mSensorManager.registerListener(this, mAccelerometerSensor,
                SensorManager.SENSOR_DELAY_GAME);
        mSensorManager.registerListener(this, mMagnetometerSensor,
                SensorManager.SENSOR_DELAY_GAME);
        mSensorManager.registerListener(this, mStepCounter,
                SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d("LIFECYCLE", "onPause triggered. Cleaning up sensors and timers.");

        // Cancel timer if still active
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
            Log.d("TIMER", "CountDownTimer canceled in onPause.");
        }
        if (audioInstructions != null) {
            audioInstructions.stopAudio();  // You need to implement this method to stop currently playing audio
        }

        // Un-registering orientation sensors
        mSensorManager.unregisterListener(this, mAccelerometerSensor);
        mSensorManager.unregisterListener(this, mMagnetometerSensor);

        // Unregistering the step counter sensor and saving data
        if (mStepCounterPresent){
            mSensorManager.unregisterListener(this, mStepCounter);

            // Saving the current values of the step counter to the Shared Preferences
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt(Initial_Count_Key, stepCounterEvent);
            editor.commit();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        /*
         * OnDestroy is called when the Activity is being destroyed either by the system, or by the
         * user, say by hitting back, until the app exits.
         * */
        if(counterIsActive){
            if (countDownTimer != null) {
                countDownTimer.cancel();
                countDownTimer = null;
            }


            CommandSenderHelper.sendStopCommand(new CommandSenderHelper.CommandCallback() {
                @Override
                public void onSuccess() {
                    Log.d("MainActivity", "Stop command sent successfully");
                }

                @Override
                public void onFailure() {
                    Log.e("MainActivity", "Failed to send stop command");
                }
            });
        }
        executor.shutdown();  // Initiate graceful shutdown

        try {
            if (!executor.awaitTermination(1, TimeUnit.SECONDS)) {
                executor.shutdownNow();  // Force shutdown if not finished
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        // Send sensor data to be processed only if counter is active, means when the test starts
        if (preStartCountdownFinished && counterIsActive) {
            rotateUsingOrientationAPI(event);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Do something here if sensor accuracy changes.
        // Currently nothing here
    }

    /*
     * This function is triggered by the submit corridor/pathway distance button on the test activity
     * To take the corridor distance value as an input for 6MWT distance calculation
     * */
    public void submitCorridorDistance(View view){
        String leapValue = "";
        leapValue = editTextLeapDistance.getText().toString();
        if (leapValue.matches("")
                || leapValue.matches("0")
                || leapValue.matches("0.0")){
            // Add condition to check if input < 0

            Toast.makeText(this, "You need to enter the pathway distance first in order to start the test"
                    , Toast.LENGTH_LONG).show(); // length_long - about 5 seconds
            startButton.setClickable(false);
            pathwayTextview.setText("0");
            // leapDistanceValue.setText(Double.toString(0.0));
        }else {
            // Allow to perform test and change show button
            leapDistance = Float.parseFloat(leapValue);
            // leapDistanceValue.setText( Float.toString(leapDistance));
            startButton.setClickable(true);
            pathwayTextview.setText(Float.toString(leapDistance));
            startButton.setVisibility(VISIBLE);
            //editing 1
            //dialEmergencyContact.setOnClickListener();
            //dialEmergencyContact.setClickable(true);
            //dialEmergencyContact.setVisibility(VISIBLE);
            submitCorridorDistanceButton.setVisibility(INVISIBLE);
            submitCorridorInstruction.setVisibility(INVISIBLE);
            editTextLeapDistance.setVisibility(INVISIBLE);
        }
    }

    /*
     * Function for start/stop the 6MWT
     * Will be called when the user clicks on start/stop the test
     * */
    public void startButton(View view) {
        updateTimer((int) timeRemaining / 1000);

        if (counterIsActive) {// 6MWT stop

            // STOP: User pressed stop during countdown or active test
            if (countDownTimer != null) countDownTimer.cancel();
            if (preStartCountdownTimer != null) preStartCountdownTimer.cancel();

            counterIsActive = false;
            preStartCountdownFinished = false;
            commandSent = false;

            resetTimer();

            // Unregister sensors
            mSensorManager.unregisterListener(this, mAccelerometerSensor);
            mSensorManager.unregisterListener(this, mMagnetometerSensor);
            if (mStepCounterPresent) {
                mSensorManager.unregisterListener(this, mStepCounter);
            }

            // Send stop command to middleware
            CommandSenderHelper.sendStopCommand(new CommandSenderHelper.CommandCallback() {
                @Override
                public void onSuccess() {
                    Log.d("MainActivity", "Stop command sent successfully");
                }

                @Override
                public void onFailure() {
                    Log.e("MainActivity", "Failed to send stop command");
                }
            });

            return;
        }

        // START: User pressed start to begin test
        counterIsActive = true;
        preStartCountdownFinished = false;
        commandSent = false;

        rotationCounterValue = 0;
        initialAzimuthValues.clear();
        isInitialAzimuthSet = false;

        startButton.setText("STOP");
        //dialEmergencyContact.setClickable(true);
        //dialEmergencyContact.setVisibility(VISIBLE);

        resetCounterFlag = true;
        totalPreviousSteps = 0;

        // Store initial step count
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(Initial_Count_Key, stepCounterEvent);
        editor.apply();

        timeRemainingToWearable = PRE_START_DELAY_MS;

        // Pre-start countdown begins
        preStartCountdownTimer = new CountDownTimer(PRE_START_DELAY_MS, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemainingToWearable = millisUntilFinished;
                long secondsRemaining = millisUntilFinished / 1000;

                Log.d(TAG, "Pre-start countdown: " + secondsRemaining + "s");

                if (secondsRemaining > 0 && secondsRemaining <= 5) {
                    audioInstructions.generateAudio(String.valueOf(secondsRemaining));
                } else if (secondsRemaining == 0) {
                    audioInstructions.generateAudio("Start test");
                }

                // Only send once
                if (!commandSent) {
                    int countdownRemainingSeconds = (int) secondsRemaining;
                    CommandSenderHelper.sendStartCommand(countdownRemainingSeconds, new CommandSenderHelper.CommandCallback() {
                        @Override
                        public void onSuccess() {
                            Log.d(TAG, "Start command sent with countdown " + countdownRemainingSeconds + "s");
                            commandSent = true; //  mark as sent
                        }

                        @Override
                        public void onFailure() {
                            Log.e(TAG, "Failed to send start command");
                        }
                    });
                }
            }

            @Override
            public void onFinish() {
                Log.d(TAG, "Pre-start countdown finished. Starting main timer...");
                preStartCountdownFinished = true;

                // Start main timer
                countDownTimer = new CountDownTimer(timeRemaining, 1000) {
                    @Override
                    public void onTick(long millisUntilFinished) {
                        updateTimer((int) (millisUntilFinished / 1000));
                    }

                    @Override
                    public void onFinish() {
                        resetTimer();
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putInt(Initial_Count_Key, stepCounterEvent);
                        editor.apply();
                    }
                }.start();
            }
        }.start();
    }



//            // upload to firebase
//            if (!azimuthData.isEmpty()) {
//                FirestoreDatabase uploader = new FirestoreDatabase();
//                uploader.saveToIJNazimuthSession(sharedTimestamp, azimuthData, sessionStartTime);
//
//                Log.d(TAG, "Uploaded to Firestore (" + azimuthData.size() + " points)");
//                azimuthData.clear();  // clear after successful upload
//            }

/* TODO-HY:  DISABLE FOR PRE-TIMER TO TEST

            // Function that will create the count down for the test (6-minute)
            countDownTimer = new CountDownTimer(timeRemaining, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    // Called to update the timer as the countdown goes..
                    updateTimer((int) millisUntilFinished / 1000);
                }

                @Override
                public void onFinish() {
                    // Called when the timer is finished and test ends
                    resetTimer();

                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putInt(Initial_Count_Key, stepCounterEvent);
                    editor.commit();
                }
            }.start();



    }
    */

    /*
     * Function is called to update the timer value on the activity.
     * */
    public void updateTimer(int secondsLeft){
        minutes = secondsLeft / 60;
        seconds = secondsLeft - (minutes * 60);

        // to prevent single '0'
        secondsString = Integer.toString(seconds);
        minutesString = Integer.toString(minutes);

        if(seconds <= 9){
            secondsString = "0" + secondsString;
        }
        if(minutes <= 9){
            minutesString = "0" + minutesString;
        }
        counterTextView.setText(minutesString + ":" + secondsString);

        if (!isPageActive) {
            return;  // Don't play audio or show Toast if page not active
        }

        // Audible Instructions
        if (minutes == 5 && seconds == 0){
            Toast.makeText(this, "5:00", Toast.LENGTH_SHORT).show();
            audioInstructions.generateAudio("You are doing well. You have 5 minutes to go.");
        }
        else if(minutes == 4 && seconds == 0){
            Toast.makeText(this, "4:00", Toast.LENGTH_SHORT).show();
            audioInstructions.generateAudio("Keep up the good work. You have 4 minutes to go.");
        }
        else if(minutes == 3 && seconds == 0){
            Toast.makeText(this, "3:00", Toast.LENGTH_SHORT).show();
            audioInstructions.generateAudio("You are doing well. You are halfway done.");
        }
        else if(minutes == 2 && seconds == 0){
            Toast.makeText(this, "2:00", Toast.LENGTH_SHORT).show();
            audioInstructions.generateAudio("Keep up the good work. You have only 2 minutes left.");
        }
        else if(minutes == 1 && seconds == 0){
            Toast.makeText(this, "1:00", Toast.LENGTH_SHORT).show();
            audioInstructions.generateAudio("You are doing well. You have only 1 minute to go.");
        }
        else if(minutes == 0 && seconds == 1){
            Toast.makeText(this, "DONE", Toast.LENGTH_SHORT).show();
            audioInstructions.generateAudio("Done 6 Minute Walk Test. Congratulations");
        }
    }


    /*
     * Function is called to reset the timer and finish the 6MWT
     * */
    public void resetTimer(){
        updateUIFlag = false;
        int timeRemainingString = (int) timeRemaining;
        updateTimer(timeRemainingString / 1000);  // update back the text view

        // Resetting timer and functionality
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        counterIsActive = false;
        resetCounterFlag = true;

        residualDistanceCalculatorFunction();
        // Trim trailing semicolon
        String compactData = azimuthCsvCompactString.toString();
        if (compactData.endsWith(";")) {
            compactData = compactData.substring(0, compactData.length() - 1);
        }
        // Then push to Firestore
        db.saveToIJNazimuthSession(sharedTimestamp, compactData);

        Intent analysisIntent = new Intent(getApplicationContext(), analysisActivity.class);

        analysisIntent.putExtra("stepCount", stepCount);
        analysisIntent.putExtra("distanceMeasured", distanceMeasured);
        analysisIntent.putExtra("Test Conductivity Status", testConductivityStatus);
        analysisIntent.putExtra("name", name);
        analysisIntent.putExtra("email", email);
        analysisIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);

        analysisIntent.putExtra("spo2before", spo2before);
        analysisIntent.putExtra("hrbefore", hrbefore);
        analysisIntent.putExtra("passport", passport);
        analysisIntent.putExtra("healthCondition", condition);
        analysisIntent.putExtra("selectedClinician", selectedClinician);
        analysisIntent.putExtra("username", username);
        analysisIntent.putExtra("phoneNumber", phoneNumber);
        analysisIntent.putExtra("age", age);
        analysisIntent.putExtra("bookingDate", bookingDate);
        analysisIntent.putExtra("bookingTime", bookingTime);
        analysisIntent.putExtra("gender", gender);
        analysisIntent.putExtra("address", address);
        analysisIntent.putExtra("targetDistance", targetDistance);
        analysisIntent.putExtra("bookingMethod", bookingMethod);
        analysisIntent.putExtra("height", height);
        analysisIntent.putExtra("weight", weight);
        analysisIntent.putExtra("Turn count", Integer.toString(rotationCounterValue));
        analysisIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

        SharedPreferences.Editor firstTimeKeyeditor =
                getSharedPreferences("firstTimeKey", MODE_PRIVATE).edit();
        firstTimeKeyeditor.putInt("firstTimeKey", 1);
        firstTimeKeyeditor.commit();

        SharedPreferences.Editor testHistory =
                getSharedPreferences("testHistory", MODE_PRIVATE).edit();
        testHistory.putInt("stepCount", stepCount);
        testHistory.putFloat("distanceMeasured", distanceMeasured);
        testHistory.putInt("rotationCounterValue", rotationCounterValue);
        testHistory.putString("conductivityStatus", testConductivityStatus);

        testHistory.commit();

        // Resetting Steps
//*        stepsTaken.setText(Integer.toString(0));
        startButton.setText("Start");

        // Resetting Rotation/Leap
        rotationCounterValue = 0;
//*        rotationCounter.setText(Integer.toString(0));
        finalRotationCounterValue = 0;

        // Resetting Distance Taken
        distanceMeasured = 0.0f;
        distancePerStep  = 0.0f;
//*        distanceTextView.setText(Float.toString(distanceMeasured));
        index = 0;

        holdRotationValueFlag = true;

        totalStepsAfterTest = 0;
        stepsArray.clear();
        totalPreviousSteps = 0;
        debuggerCounter = 0;


        SharedPreferences.Editor editor =
                getSharedPreferences("analysisStatusKey", MODE_PRIVATE).edit();
        editor.putInt("analysisStatusKey", 2);
        editor.apply();
        startActivity(analysisIntent);
        finish();

    }

    // Accelerometer and magn5etometer sensors function
    public void rotateUsingOrientationAPI(SensorEvent event) {
        // Checking the source of the data
        // Copies an array from the specified source array, beginning at the specified position,
        // to the specified position of the destination array.
        if (event.sensor == mAccelerometerSensor) {
            System.arraycopy(event.values, 0, mLastAccelerometer, 0,
                    event.values.length);
            mLastAccelerometerSet = true;
        } else if (event.sensor == mMagnetometerSensor) {
            System.arraycopy(event.values, 0, mLastMagnetometer, 0,
                    event.values.length);
            mLastMagnetometerSet = true;
        } else if (event.sensor == mStepCounter){
            // This flag is true every time the timer is running.
            if(counterIsActive){
                updateUIFlag = true;
                startFlag = true;

                // Passing the values to the step counter function.
                stepCounter(event);
            }
        }

        // Computing the azimuth angle from both sensor readings.
        if (mLastAccelerometerSet && mLastMagnetometerSet) {

            SensorManager.getRotationMatrix(mRotationMatrix, null,
                    mLastAccelerometer, mLastMagnetometer);
            // "mRotationMatrix" now has up-to-date information.

            SensorManager.getOrientation(mRotationMatrix, mOrientation);
            // "mOrientationAngles" now has up-to-date information.

            /*
             * Getting the azimuth angle in radian:
             * https://developer.android.com/reference/android/hardware/SensorManager#getOrientation(float[],%20float[])
             *
             * values[0]: Azimuth, angle of rotation about the -z axis. This value represents the
             * angle between the device's y axis and the magnetic north pole. When facing north,
             * this angle is 0, when facing south, this angle is π. Likewise, when facing east,
             * this angle is π/2, and when facing west, this angle is -π/2. The range of values is
             * -π to π.
             * */
            float azimuthInRadians = mOrientation[0];

            // converting the azimuth angle to degree
            azimuthInDegress = (float) (Math.toDegrees(azimuthInRadians) + 360) % 360;

            // Calling this function to calculate delay 3000ms to the real-time azimuth angle
            delayedAzimuth = delayedAzimuthDegree(azimuthInDegress);

            if (counterIsActive && preStartCountdownFinished) {
                String timestamp = timestampFormat.format(new Date());
                rotationCounterFunction(azimuthInDegress);
                executor.execute(() -> saveAzimuthCsvLocally(timestamp, azimuthInDegress));

//                long now = System.currentTimeMillis(); // get current system time is milliseconds, to enforce time-based throtling (eg: log once per second)
//                float delta = Math.abs(azimuthInDegress - lastSavedAzimuth); // calculate absolute difference between the current azimuth and last saved azimuth, to prevent duplicate or very similar values
//                //Log.d("AZIMUTH_DEBUG", "Delta: " + delta + ", Time since last save: " + (now - lastAzimuthSaveTime));
//
//                if ((now - lastAzimuthSaveTime >= AZIMUTH_SAVE_INTERVAL_MS)) {// Ensures at least AZIMUTH_SAVE_INTERVAL_MS milliseconds (e.g., 1000 ms) have passed since the last save., Ensures the azimuth has changed significantly (≥ 0.5°) before saving.)
//                    lastAzimuthSaveTime = now;
//                    lastSavedAzimuth = azimuthInDegress;
//
//
//                }
            }


        }
    }
    // Save azimuth data locally as CSV (already implemented)

    private void saveAzimuthCsvLocally(String timestamp, float azimuthInDegrees) {
        synchronized (fileLock) {
            // Add to Firestore upload list
            Map<String, Object> entry = new HashMap<>();
            entry.put("timestamp", timestamp);
            entry.put("azimuth", azimuthInDegrees);
            azimuthData.add(entry);

            try {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File rehabAzimuthDir = new File(downloadsDir, "RehabTrack/"+name);

                if (!rehabAzimuthDir.exists() && !rehabAzimuthDir.mkdirs()) {
                    Log.e("AZIMUTH_CSV", "Failed to create directory: " + rehabAzimuthDir.getAbsolutePath());
                    return;
                }

                // Reuse same file per session (by timestamp + passport)
                if (csvFile == null || !csvFile.exists()) {
                    csvFile = new File(rehabAzimuthDir, timestamp + "-" + name + ".csv");
                    Log.d("AZIMUTH_CSV", "CSV file created: " + csvFile.getAbsolutePath());
                }

                boolean writeHeader = csvFile.length() == 0;

                try (FileWriter writer = new FileWriter(csvFile, true)) {
                    if (writeHeader) {
                        String header = "timestamp,azimuth\n";
                        writer.write(header);
                        azimuthCsvString.append(header); // for offline copy
                    }

                    String dataLine = timestamp + "," + azimuthInDegrees + "\n";
                    writer.write(dataLine);
                    azimuthCsvString.append(dataLine);

                    // Append to compact online string with semicolon
                    azimuthCsvCompactString.append(timestamp).append(",").append(azimuthInDegrees).append(";");

                    Log.d("AZIMUTH_CSV", "Data saved: " + dataLine.trim());
                }

            } catch (IOException e) {
                Log.e("AZIMUTH_CSV", "Error saving azimuth data", e);
            }
        }
    }



    private float calculateAzimuthChange(float initial, float current) {
        if (initial >= 180) {
            return (360 - initial) + current;
        } else {
            return current - initial;
        }
    }

    private boolean detectTurn(float azimuthChange) {
        float threshold = (rotationCounterValue % 2 == 0) ? 140 : 170;
        thresholdCompared = threshold;
        return Math.abs(azimuthChange) >= threshold;
    }
    public void stepCounter(SensorEvent event){

        stepCounterEvent = (int) event.values[0];

        // Initialize if it is the first time use
        if(!prefs.contains(Initial_Count_Key)){
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt(Initial_Count_Key, (int) event.values[0]);
            editor.commit();
        }

        // update UI
        if (updateUIFlag) {
            updateUI();
        }
    }

    public void updateUI(){
        if (startFlag) {

            // reset the counter shared preferences to 0
            if (resetCounterFlag) {
                SharedPreferences.Editor editor = prefs.edit();
                editor.putInt(Initial_Count_Key, stepCounterEvent);
                editor.commit();
                resetCounterFlag = false;
            }

            // return -1 if it is not initialize
            int startingStepCount = prefs.getInt(Initial_Count_Key, -1);
            stepCount = stepCounterEvent - startingStepCount + 1;
            stepsTaken.setText(Integer.toString(stepCount));
        }
    }


    // This function will calculate the delayed azimuth
    private float delayedAzimuthDegree(float azimuthInDegress) {

        // Will calculate approximately every 3s
        if ( (System.currentTimeMillis() - lastUpdateTime) > 3000){ // was 880 ->1280 -> 3280
            delayedValue = azimuthInDegress;
            lastUpdateTime = System.currentTimeMillis();
        }
        return delayedValue;
    }

    // This function is for testing the rotation process
    public void rotationCounterFunction(float azimuth) {

        // Taking samples from the azimuth degree values every 25ms
        while (System.currentTimeMillis() - rotationUpdateTime > 25){ // 1100 -> 366 -> 100 -> 50
            finalValue = azimuth;
            rotationUpdateTime = System.currentTimeMillis();
        }


        if (holdRotationValueFlag){
//            if (stepCount != 0){
//            finalValue - delayedAzimuth > 130
            if ( Math.abs(finalValue - delayedAzimuth) > 130 ){ //110,366, 100: 100; 50:100, 50:150, 50:200;, 50:170:4000sec, 150

                // Hold rotation flag to stop false triggering and introduce the optimization
                // delay
                holdRotationValueFlag = false;
                finalValue = 0;

                // Rotation Detected !
                rotationCounterValue ++;
                rotationCounter.setText(Integer.toString(rotationCounterValue));

                // Start the delay in a new thread other than the main thread.
                delayThread delayer = new delayThread();
                delayer.start();

            }
//            }
        }

        // checking if there is a rotation made by the user
        if (rotationCounterValue != 0){
            if (rotationCounterValue > finalRotationCounterValue){
                distanceMeasured += leapDistance;
                distanceTextView.setText(Float.toString(distanceMeasured));

                residualStepsCalculationFunction();
                finalRotationCounterValue = rotationCounterValue;
            }
        }
    }

    //dial 999 for emergency

    public void dialEmergency(View view) {
        CommandSenderHelper.sendStopCommand(new CommandSenderHelper.CommandCallback() {
            @Override
            public void onSuccess() {
                Log.d("MainActivity", "Stop command sent successfully");
            }

            @Override
            public void onFailure() {
                Log.e("MainActivity", "Failed to send stop command");
            }
        });
        String number = "0108603681";
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + number)); // No space here

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_PERMISSION);
            return;
        }

        resetTimer();
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CALL_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                dialEmergency(null);
            } else {
                Toast.makeText(this, "Permission denied to make calls", Toast.LENGTH_SHORT).show();
            }
        }
    }



    class delayThread extends Thread {
        @Override
        public void run() {
            int secondsDelayed = optimizeDelay();

            Log.d("Timer: " , "Before " + secondsDelayed +" secs");

            try {
                TimeUnit.SECONDS.sleep(secondsDelayed);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }

            Log.d("Timer: " , "After" + secondsDelayed +" secs");

            holdRotationValueFlag = true;
        }
    }

    public int optimizeDelay(){
        // Calculating the time in seconds from the start of the test
        int timerSeconds = ((5 - minutes) * 60) + (60 - seconds);

        if (rotationCounterValue == 1){
            // When the rotationCounterValue = 1, this means user made only one rotation starting from
            // the test. The calculated delay is the time from the beginning of test in seconds

            delayOptimization = timerSeconds;
            // [R:1] 0  --> 30 {timerSeconds: 30, delayOptimization: 30, tempSeconds: 30, return: 30}
        }else{
            // Calculating time between two rotations.

            delayOptimization = timerSeconds - tempSeconds;
            // [R:2] 50 <-- 30 {timerSeconds: 50, delayOptimization: 20, tempSeconds: 50, return 20}
            // [R:3] 50 --> 70 {timerSeconds: 70, delayOptimization: 20, tempSeconds: 70, return 20}
            // [R:4] 75 <-- 70 {timerSeconds: 75, delayOptimization:  5, tempSeconds: 70, return  5}
        }
        // tempSeconds = delayOptimization;
        tempSeconds = timerSeconds;

//        if (delayOptimization > 20){
//            return 12;
//        }

        // return 80% of the delay value ->> return (int) Math.round(delayOptimization * 0.8);
        // Updated to return 60% of the delay value
        return (int) Math.round(delayOptimization * 0.6);
    }

    // This function calculates the steps covered after finishing one full path from one side to another
    // to calculate the average residual distance if the user didn't finish at the end of the test distance
    public void residualStepsCalculationFunction(){
        // UNWANTED BEHAVIOR HERE - get the steps per each leap and store them into a List
        if (index == 0){
            stepsArray.clear();
            stepsArray.add(index, stepCount);
            debuggerCounter = stepsArray.get(index);
        }else{
            for (Integer i: stepsArray){ totalPreviousSteps += i;}
            // must be step count minus all previous values, not only the last indexed value
            // stepsArray.add(index, (stepCount - stepsArray.get((index - 1))));
            stepsArray.add(index, (stepCount - totalPreviousSteps));
            debuggerCounter += stepsArray.get(index);
        }

        totalPreviousSteps = 0;
        index++;
    }

    @SuppressLint("SetTextI18n")
    public void residualDistanceCalculatorFunction(){
        if (stepCount != 0){
            totalStepsAfterTest = 0;

            // Looping through all of the steps gathered from each time the user made a rotation.
            for(Integer str : stepsArray){totalStepsAfterTest += str;}

            // add a condition to check if the rotation is equal to 0, if it is, calculate based on
            // an average distance per step value from google/user

            if ((counterIsActive == false) && (stepCount > totalStepsAfterTest)){
                int remainingSteps = stepCount - totalStepsAfterTest;

                // Calculating the average distance per step covered, from the total distance covered divided by the total steps
                // covered, excluding those residual steps that didn't count for the distance. This is necessary to calculate the
                // distance covered if the user did not finish his final pathway
                float distancePerStep = distanceMeasured / (float) totalStepsAfterTest;
                float remainingDistance = (float) remainingSteps * distancePerStep;

                if(Double.isNaN((double) distanceMeasured)){
                    distanceTextView.setText("0");
                }else{
                    distanceMeasured += remainingDistance;
                    distanceTextView.setText(String.format("%.2f", distanceMeasured));
                }
            }
        }
    }

//     //File management //
//     //Saves structured continuous data
//
//
//
//    public void saveContinuousData(float azimuth, float value, String type, String description) {
//        SimpleDateFormat timestampFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
//        String timestamp = timestampFormat.format(new Date());
//
//        String dataEntry = timestamp + "," + azimuth + "," + value + "," + type + "," + description + "\n";
//        // Logging the continuous data being saved
//        Log.d(TAG, dataEntry);
//
//        writeToFile(dataEntry); // always save locally
//
//    }
//
//    // Writes data to a file
//    private void writeToFile(String data) {
//        try {
//            if (writer != null) {
//                writer.append(data);
//                writer.flush();
//            } else {
//                System.out.println("Error: File writer not initialized.");
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//            System.out.println("Error writing data to file.");
//        }
//    }
//
//    // File Management
//    public void createFile(String parentFolderName, String childFolderName, String timestamp) {
//        String fileName = timestamp + ".csv";
//
//        try {
//            File parentFolder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), parentFolderName);
//            if (!parentFolder.exists() && !parentFolder.mkdirs()) {
//                System.out.println("Failed to create parent folder.");
//                return;
//            }
//
//            File childFolder = new File(parentFolder, childFolderName);
//            if (!childFolder.exists() && !childFolder.mkdirs()) {
//                System.out.println("Failed to create child folder.");
//                return;
//            }
//
//            file = new File(childFolder, fileName);
//            fileOutputStream = new FileOutputStream(file, true);
//            writer = new OutputStreamWriter(fileOutputStream);
//
//            System.out.println("File created: " + file.getAbsolutePath());
//        } catch (IOException e) {
//            e.printStackTrace();
//            System.out.println("Error creating file.");
//        }
//    }
//
//    public void closeFile() {
//        try {
//            if (writer != null) {
//                writer.close();
//                fileOutputStream.close();
//                System.out.println("File closed.");
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//            System.out.println("Error closing file.");
//        }
//    }


    // This function will force this activity to always be in vertical view
    private void initActivityScreenOrientPortrait(){
        // Avoid screen rotations (use the manifests android:screenOrientation setting)
        // Set this to nosensor or potrait

        // Set window fullscreen
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN
                , WindowManager.LayoutParams.FLAG_FULLSCREEN);

        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);

        // Test if it is VISUAL in portrait mode by simply checking it's size
        boolean bIsVisualPortrait = ( metrics.heightPixels >= metrics.widthPixels );

        if( !bIsVisualPortrait )
        {
            // Swap the orientation to match the VISUAL portrait mode
            if( getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT)
            { setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE); }
            else { setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT ); }
        }
        else { setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_NOSENSOR); }
    }
}

