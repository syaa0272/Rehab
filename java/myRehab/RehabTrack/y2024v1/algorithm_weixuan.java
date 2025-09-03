package myRehab.RehabTrack.y2024v1;

import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;
// android.os is a package
import android.Manifest;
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
import java.util.Date;
import java.util.List;
import java.util.Locale;

// An activity is a single, focused thing that the user can do.
public class algorithm_weixuan extends Activity implements SensorEventListener {

    // Todo-hy: Wei Xuan's fragment 1: variable declaration
    private boolean isInitialAzimuthSet = false;
    private final List<Float> initialAzimuthValues = new ArrayList<>();
    private float initialAverageAzimuth = 0;
    private long bufferStartTime = 0;
    private float thresholdCompareUsed = 0;
    // 0.0) VARIABLES DECLARATION
    // 0.1) TIME VARIABLES
    CountDownTimer countDownTimer;
    Button startButton;
    Button dialEmergencyContact;

    boolean counterIsActive = false; // counter not active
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

    /*
     * onCreate method will be the first method to be called when the activity is starting.
     * Here we initialize variables, views, and check sensors
     * */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // activity_six_minute_test
        setContentView(R.layout.activity_6mwt);

        // This function will be called to initialize the activity views
        InitializingViews(); //means findViewById

        // This function will be called to force screen to be vertical
        initActivityScreenOrientPortrait();

        // Setting up Text to speech for audio instructions from AudioInstructions class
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

        // Log.d for debug
        Log.d("ALGORITHM", "Username: " + username);
        Log.d("ALGORITHM", "Password: " + password);
        Log.d("ALGORITHM", "Passport: " + passport);
        Log.d("ALGORITHM", "weight: " + weight);
        Log.d("ALGORITHM", "bookingDate: " + bookingDate);
        Log.d("HR RESULT", "bookingTime: " + bookingTime);
        Log.d("HR RESULT", "selectedClinician: " + selectedClinician);
        Log.d("HR RESULT", "Address: " + address );
        Log.d("HR RESULT", "Gender: " + gender );
        Log.d("HR RESULT", "Age: " + age );
        Log.d("HR RESULT", "targetdistance: " + targetDistance );
        Log.d("HR RESULT", "selectedBorgscaleB4: " + selectedBorgscaleB4 );
        Log.d("HR RESULT", "spo2before: " + spo2before);
        Log.d("HR RESULT","hrbefore" + hrbefore);
        Log.d("ALGORITHM", "Consulation method: " + bookingMethod);
        Log.d("ALGORITHM", "Name: " + name);
        Log.d("ALGORITHM", "Email: " + email);
        Log.d("ALGORITHM", "selectedBorgscaleB4: " + selectedBorgscaleB4);
        Log.d("ALGORITHM", "spo2before: " + spo2before);
        Log.d("ALGORITHM", "hrbefore: " + hrbefore);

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


        // Checking the existance of both Accelerometer and Magnetometer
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
            Toast.makeText(this, "Sensors not available", Toast.LENGTH_SHORT).show();
        }


        if (mSensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null){
            mStepCounter = mSensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
            // Sensor Exists
            mStepCounterPresent = true;
        }else {
            // Sensors don't exist
        }
    }


    // Class level declaration to be access by creatfile(), savefile(), stopSavefile()
    // Declare class-level variables
    private FileWriter azimuthCSV_writer; // FileWriter object for writing azimuth data to file

    // Declare class-level variable for the file name template (will be updated dynamically with the timestamp)
    private String fileName;
    String fileTimestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());


    // This method creates a new CSV file for each 6MWT conducted
    private void createAzimuthCSV(String name) {
        try {
            // Generate a timestamp for the filename (ensures a unique filename each time)
            fileName = "azimuthSignal_" + fileTimestamp + "_" + name+".csv"; // File name for azimuth data file

            // Get the Downloads directory on the device
            File downloadDirectory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);

            // Create the 'azimuth_signal' folder inside the Downloads directory
            File azimuthFolder = new File(downloadDirectory, "RehabTrackData/azimuth_signal");
            if (!azimuthFolder.exists()) {
                if (!azimuthFolder.mkdirs()) {
                    Toast.makeText(this, "Failed to create 'azimuth_signal' folder", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // Create the new CSV file inside the 'azimuth_signal' folder
            File azimuthFile = new File(azimuthFolder, fileName);

            // Initialize FileWriter for the newly created file
            azimuthCSV_writer = new FileWriter(azimuthFile);

            // Log the success or failure of file creation
            Toast.makeText(this, "CSV file created: " + fileName, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error creating  " + fileName, Toast.LENGTH_SHORT).show();
        }
    }

    // This method writes azimuth data to the created CSV file
    private void saveAzimuthDataToCSV(float azimuthData) {
        String Timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        try {
            if (azimuthCSV_writer != null) {
                if(isInitialAzimuthSet){// save azimuth signal of continuous monitor after averaged the initial azimuth set
                    azimuthCSV_writer.append(String.valueOf(azimuthData));
                    String averagedAzimuth_Threshold = "," + initialAverageAzimuth + "_" + thresholdCompareUsed + "," + Timestamp;
                    azimuthCSV_writer.append(averagedAzimuth_Threshold+"\n");
                }
                else{// save azimuth signal to csv for the complete collected first 20 samples
                    // Convert the float data to a String and write it to the file
                    azimuthCSV_writer.append(String.valueOf(azimuthData));
                    azimuthCSV_writer.append(", initial azimuth\n");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error writing data to CSV file", Toast.LENGTH_SHORT).show();
        }
    }


    // This method stops the file writing when the 6MWT is completed
    private void stopSaveAzimuthCSV() {
        try {
            if (azimuthCSV_writer != null) {
                azimuthCSV_writer.flush(); // Flush the data to the file
                azimuthCSV_writer.close(); // Close the writer
                Toast.makeText(this, "Data saved to " + fileName, Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving CSV file", Toast.LENGTH_SHORT).show();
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
        editTextLeapDistance = findViewById(R.id.editTextLeapDistance);
        // leapDistanceValue = findViewById(R.id.leapDistanceValue);
        distanceTextView = findViewById(R.id.distanceTextView);
        prefs = PreferenceManager
                .getDefaultSharedPreferences(getApplicationContext());
        rotationCounter = findViewById(R.id.leapTextView);
        stepsTaken = findViewById(R.id.stepsTextView);
        mSensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        usernameTextView = findViewById(R.id.usernameTextView);
        previousDistance = findViewById(R.id.previousDistance);
        dialEmergencyContact = findViewById(R.id.dialEmergencyContact);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Registering Sensors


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
            countDownTimer.cancel();
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        // Send sensor data to be processed only if counter is active, means when the test starts
        if (counterIsActive){
            // Using accelerometer and magnetometer for processing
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
            // leapDistanceValue.setText(Double.toString(0.0));
        }else {
            // Allow to perform test and change show button
            leapDistance = Float.parseFloat(leapValue);
            // leapDistanceValue.setText( Float.toString(leapDistance));
            startButton.setClickable(true);
            startButton.setVisibility(VISIBLE);
            //editing 1
            //dialEmergencyContact.setOnClickListener();
            //dialEmergencyContact.setClickable(true);
            dialEmergencyContact.setVisibility(VISIBLE);
            submitCorridorDistanceButton.setVisibility(INVISIBLE);
            submitCorridorInstruction.setVisibility(INVISIBLE);
            editTextLeapDistance.setVisibility(INVISIBLE);
        }
    }

    /*
     * Function for start/stop the 6MWT
     * Will be called when the user clicks on start/stop the test
     * */
    public void startButton (View view) {
        // Considering that the timer may not be set to 6 minutes, always reset at the beginning
        updateTimer((int) timeRemaining / 1000);

        /*
         * As this button is called when start or stop, a condition is required to control the result
         * either to reset the timer and finish the test, or start the test.
         */
        if (counterIsActive) {
            // Reset the timer and finish the test
            resetTimer();
            stopSaveAzimuthCSV(); // Todo-hy: stop writing and close csv when counter active

        } else {
            createAzimuthCSV(name); // Todo-hy: Create csv after start button on
            // Start the 6MWT
            counterIsActive = true;
            startButton.setText("STOP");
            //  editing 2
            //dialEmergencyContact.setClickable(true);
            dialEmergencyContact.setVisibility(VISIBLE);

            resetCounterFlag = true;
            totalPreviousSteps = 0;


            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt(Initial_Count_Key, stepCounterEvent);
            editor.commit();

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
    }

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
        counterTextView.setText(minutesString + ":" +secondsString);

        /*
         * Audible Instructions
         * Proved by prev. researchers that it increases the distance covered and good for
         * encouragement.
         * */

        if (minutes == 5 && seconds == 0){
            Toast.makeText(this, "5:00", Toast.LENGTH_SHORT).show();
            audioInstructions.generateAudio("You are doing well. You have 5 minutes to go.");
        }

        if(minutes == 4 && seconds == 0){
            Toast.makeText(this, "4:00", Toast.LENGTH_SHORT).show();
            audioInstructions.generateAudio("Keep up the good work. You have 4 minutes to go.");
        }

        if(minutes == 3 && seconds == 0){
            Toast.makeText(this, "3:00", Toast.LENGTH_SHORT).show();
            audioInstructions.generateAudio("You are doing well. You are halfway done.");
        }

        if(minutes == 2 && seconds == 0){
            Toast.makeText(this, "2:00", Toast.LENGTH_SHORT).show();
            audioInstructions.generateAudio("Keep up the good work. You have only 2 minutes left.");
        }

        if(minutes == 1 && seconds == 0){
            Toast.makeText(this, "1:00", Toast.LENGTH_SHORT).show();
            audioInstructions.generateAudio("You are doing well. You have only 1 minute to go.");
        }

        if(minutes == 0 && seconds == 1){
            Toast.makeText(this, "DONE", Toast.LENGTH_SHORT).show();
            audioInstructions.generateAudio("Done 6 Minute Walk Test. Congratulations");
        }
    }

    /*
     * Function is called to reset the timer and finish the 6MWT
     * */
    public void resetTimer(){
        updateUIFlag = false;
        int timeRemainingString = (int) initialTime;
        updateTimer(timeRemainingString / 1000);        // update back the text view


        // Resetting timer and functionality
        countDownTimer.cancel();
        counterIsActive = false;
        resetCounterFlag = true;

        residualDistanceCalculatorFunction();

        Intent analysisIntent = new Intent(getApplicationContext(), myRehab.RehabTrack.y2024v1.analysisActivity.class);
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

    // Accelerometer and magnetometer sensors function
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
            azimuthInDegress = (float) (Math.toDegrees(azimuthInRadians) + 360) % 360; // Normalized and converted the azimuth (radian) to azimuth (degree)

            /* TODO-HY(REMARK): Temporary disabled, for Wei xuan's app integration
            // Calling this function to calculate delay 3000ms to the real-time azimuth angle
            delayedAzimuth = delayedAzimuthDegree(azimuthInDegress);
            */

            // Setting up an azimuth array that will store the real-time angle and delayed angle
            // TODO: DELETE azimuthArray? ~ Not used in logic
            // azimuthArray = new float[]{azimuthInDegress, delayedAzimuth};


            if(counterIsActive){
                // Calling this function for rotation detection once the counter is active
                rotationCounterFunction(azimuthInDegress);
                saveAzimuthDataToCSV(azimuthInDegress); // Todo-hy: write csv when counter active

            }
        }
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

/* TODO-hy(remark): Temporary disable to implement WeiXuan's code

    // This function will calculate the delayed azimuth
    private float delayedAzimuthDegree(float azimuthInDegress) {

        // Will calculate approximately every 3s
        if ( (System.currentTimeMillis() - lastUpdateTime) > 3000){ // was 880 ->1280 -> 3280
            delayedValue = azimuthInDegress;
            lastUpdateTime = System.currentTimeMillis();
        }
        return delayedValue;
    }
*/

    // This function is for testing the rotation process
    public void rotationCounterFunction(float azimuth) { // passing in azimuth values in degree

        // Todo-hy: Wei Xuan's fragment 2 (handleAzimuth: azimuth in degree): taking initial set (20 azimuth values) to get initial averaged azimuth signal
        if (initialAzimuthValues.size() <= 20) { // Todo: will be Edited by HuiYeen, (Weixua: <20) to (<=20), collecting the 20 samples
            initialAzimuthValues.add(azimuth);
            if (initialAzimuthValues.size() == 20) {
                float sum = 0;
                for (float val : initialAzimuthValues) {
                    sum += val;
                }
                initialAverageAzimuth = (float)(Math.toDegrees((sum / initialAzimuthValues.size())+ 360) % 360); // Todo-hy (Remark): averaging normalizing and converting to degree for azimuth
                isInitialAzimuthSet = true;
            }
        } else {
            if (System.currentTimeMillis() - bufferStartTime < 2000) {
                return;
            }
            float azimuthChange = calculateAzimuthChange(initialAverageAzimuth, azimuth); // Calling calculate azimuth change function
            if (detectTurn(azimuthChange)) { // Todo-hy: Wei Xuan's fragment 4: turn count++ based on azimuth changed
                // Rotation Detected !
                rotationCounterValue++;
                rotationCounter.setText(Integer.toString(rotationCounterValue)); // Todo-hy: rotation counter user interface upate
                initialAverageAzimuth = azimuth;
                initialAzimuthValues.clear();
                bufferStartTime = System.currentTimeMillis();
            }
        }

            // checking if there is a rotation made by the user
            if (rotationCounterValue != 0) {
                if (rotationCounterValue > finalRotationCounterValue) {
                    distanceMeasured += leapDistance;
                    distanceTextView.setText(Float.toString(distanceMeasured));

                    residualStepsCalculationFunction();
                    finalRotationCounterValue = rotationCounterValue;
                }
            }
        }

    private boolean detectTurn(float azimuthChange) {  // Todo-hy: Wei Xuan's fragment 3b: returning respective threshold based on even/odd turn count

        float threshold = (rotationCounterValue % 2 == 0) ? 140 : 170;  // (Condition ? value_if_true : value_if_false) See is odd/ even (eg: 4 % 2 =0, is even, so it will go (true: 140)
        thresholdCompareUsed = threshold; // save the threshold of compare into global to record into csv
        return Math.abs(azimuthChange) >= threshold;
    }


    private float calculateAzimuthChange(float initial, float current) {
        // Todo-hy: Wei Xuan's fragment 3a: calculate the Azimuth value change with different equation (either initialAverageAzimuth >= 180 or < 180)
        // Hui Yeen [26/11/2024]: Here maybe can use this to apply for different phone position?
        if (initial >= 180) {
            return (360 - initial) + current;
        } else {
            return current - initial;
        }
    }

/* Todo-hy: Usama's original code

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
            if (rotationCounterValue != 0) {
                if (rotationCounterValue > finalRotationCounterValue) {
                    distanceMeasured += leapDistance;
                    distanceTextView.setText(Float.toString(distanceMeasured));

                    residualStepsCalculationFunction();
                    finalRotationCounterValue = rotationCounterValue;
                }
            }

        }
    }*/

    //dial 999 for emergency

    public void dialEmergency(View view) {

        String number = "01155795058";
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel: " + number));
        //resetTimer();
        //startActivity(intent);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)!= PackageManager.PERMISSION_GRANTED) {

            return;
        }

        resetTimer();
        startActivity(intent);

    }


/* Todo-hy: Usama original code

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
    }*/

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

    //    @SuppressLint("SetTextI18n")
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