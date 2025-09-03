//package myRehab.RehabTrack.y2024v1.recycle;
//
//import android.annotation.SuppressLint;
//import android.app.Activity;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.content.pm.ActivityInfo;
//import android.content.res.Configuration;
//import android.hardware.Sensor;
//import android.hardware.SensorEvent;
//import android.hardware.SensorEventListener;
//import android.hardware.SensorManager;
//import android.os.Bundle;
//import android.os.CountDownTimer;
//import android.os.Handler;
//import android.preference.PreferenceManager;
//import android.text.InputType;
//import android.util.DisplayMetrics;
//import android.util.Log;
//import android.view.View;
//import android.view.WindowManager;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import myRehab.RehabTrack.y2024v1.R;
//import myRehab.RehabTrack.y2024v1.analysisActivity;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class sixMinuteTestActivity extends Activity implements SensorEventListener {
//
//    // TABLE OF CONTENTS:
//    //
//    // 0.0) VARIABLES DECLARATION
//    // 0.1) TIME VARIABLES
//    // 0.2) FUNCTIONAL FLAGS
//    // 0.3) SENSOR FRAMEWORK VARIABLES
//    // 0.4) BUILT-IN SENSORS VARIABLES
//    // 0.4.1) SENSOR ACCELEROMETER AND MAGNETOMETER
//    // 0.4.2) SENSOR ROTATION AND ORIENTATION VARIABLES
//    // 0.4.3) SENSOR FLAGS
//    // 0.5) AZIMUTH VARIABLES
//    // 0.5.1) TIMER VARIABLE FOR AZIMUTH DELAY FUNCTION, INITIALLY AT 0
//    // 0.5.2) AZIMUTH DELAY
//    // 0.6) ROTATION VARIABLES
//    // 0.7) SHARED PREFERENCES RESETTING STEP COUNTER GLOBAL VARIABLES
//    // 0.8) STEP COUNTER VARIABLES
//    // 0.9) LEAP & DISTANCE VARIABLES
//    //
//    // Latest Version
//
//
//    // 0.0) VARIABLES DECLARATION
//    // 0.1) TIME VARIABLES
//    CountDownTimer countDownTimer;
//    Button startButton;
//    boolean counterIsActive = false;
//    boolean resetCounterFlag = false;
//    long timeRemaining = 359000 + 100;          // 6 minutes -1 sec = 359000 ms,
//                                                // must be less than initial time by 1 sec
//    long initialTime = timeRemaining + 1000 ;   // just to update when app opens, 6 min = 360000 ms
//    String secondsString;
//    String minutesString;
//
//    TextView counterTextView;
//    TextView distanceTextView;
//
//    // 0.2) FUNCTIONAL FLAGS
//    Boolean updateUIFlag = false;
//    Boolean startFlag;
//
//    // 0.3) SENSOR FRAMEWORK
//    private SensorManager mSensorManager;
//    private Sensor mAccelerometerSensor, mMagnetometerSensor,
//            mOrientationSensor, mStepCounter;
//
//    // 0.4) BUILT-IN SENSORS VARIABLES
//    // 0.4.1) SENSOR ACCELEROMETER AND MAGNETOMETER
//    private float[] mLastAccelerometer = new float[3];
//    private float[] mLastMagnetometer = new float[3];
//
//    // 0.4.2) SENSOR ROTATION AND ORIENTATION VARIABLES
//    private float[] mRotationMatrix = new float[9];
//    private float[] mOrientation = new float[3];
//
//    // 0.4.3) SENSOR FLAGS
//    private boolean mLastAccelerometerSet = false;
//    private boolean mLastMagnetometerSet = false;
//    private boolean useOrientationAPI = false;
//    private boolean mStepCounterPresent = false;
//
//    // 0.5) AZIMUTH VARIABLES
//    // 0.5.1) TIMER VARIABLE FOR AZIMUTH DELAY FUNCTION, INITIALLY AT 0
//    private long lastUpdateTime = 0;
//
//    // 0.5.2) AZIMUTH DELAY
//    float azimuthInDegress = 0;     // real-time azimuth value
//    float delayedAzimuth = 0;       // delayed azimuth value
//    float[] azimuthArray = new float[2];    // angle array
//
//    // 0.6) ROTATION VARIABLES
//    int rotationCounterValue = 0;
//    TextView rotationCounter;
//    TextView stepsTaken;
//
//    // Setting up timer variable for the rotation detector, initially as 0
//    private  long rotationUpdateTime = 0;
//
//    // 0.7) SHARED PREFERENCES RESETTING STEP COUNTER GLOBAL VARIABLES
//    String Initial_Count_Key;
//    SharedPreferences prefs;
//
//    // 0.8) STEP COUNTER VARIABLES
//    int stepCount = 0;
//    int stepCounterEvent;
//
//    // 0.9) LEAP & DISTANCE VARIABLES
//    EditText editTextLeapDistance;
//    TextView leapDistanceValue;
//    float leapDistance;
//    Button submitLeapDistanceButton;
//
//    // Distance Taken Variables
//    int finalRotationCounterValue = 0;
//    int index = 0;
//    int finalStepCount = 0;
//    float distanceMeasured = 0.0f;
//    float distancePerStep  = 0.0f;
//    List<Integer> stepsArray;
//
//
//    final Boolean[] holdRotationValueFlag = {true};
//    int totalStepsAfterTest;
//    int debuggerCounter = 0;
//    int totalPreviousSteps = 0;
//
//    String name = "";
//    String email = "";
//
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_six_minute_test);
//
////        // Setting the SharedPreferences
////        SharedPreferences sharedPreferences =
////                this.getSharedPreferences("myRehab.RehabTrack.y2024v1", Context.MODE_PRIVATE);
////        String fullName = sharedPreferences.getString("name", "");
//
//        Intent intent = getIntent();
//        name = intent.getStringExtra("name");
//        email = intent.getStringExtra("email");
//
//        // Initializing
//        counterTextView = findViewById(R.id.counterTextView);
//        startButton = findViewById(R.id.startButton);
//        startButton.setClickable(false);
//        startButton.setVisibility(View.INVISIBLE);
//
//        submitLeapDistanceButton = findViewById(R.id.submitCorridorDistance);
//        submitLeapDistanceButton.setVisibility(View.VISIBLE);
//
//        rotationCounter = findViewById(R.id.leapTextView);
//        stepsTaken = findViewById(R.id.stepsTextView);
//
//        editTextLeapDistance = findViewById(R.id.editTextLeapDistance);
//        editTextLeapDistance.setInputType(  InputType.TYPE_CLASS_NUMBER |
//                                            InputType.TYPE_NUMBER_FLAG_DECIMAL);
//
//        leapDistanceValue = findViewById(R.id.leapDistanceValue);
//        distanceTextView = findViewById(R.id.distanceTextView);
//
//        stepsArray = new ArrayList<Integer>();
//        stepsArray.clear();
//
//        totalStepsAfterTest = 0;
//        totalPreviousSteps = 0;
//
//        // Creating an instance for the sensor manager
//        mSensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
//
//
//        Initial_Count_Key = "FootStepInitialCount";
//
//        prefs = PreferenceManager
//                .getDefaultSharedPreferences(getApplicationContext());
//
//        // This function will be called to force screen to be vertical
//        initActivityScreenOrientPortrait();
//
//        // This function is for updating the timer
//        updateTimer((int) (initialTime / 1000));
//
//        // Checking the availability of sensors and setting a boolean flag
//        if ( (mSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null)
//                || (mSensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null)) {
//            mAccelerometerSensor = mSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
//            mMagnetometerSensor = mSensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
//
//            // Setting up the orientation API (accelerometer and magnetometer) sensors to true
//            // Using both sensors for processing
//            useOrientationAPI = true;
//        } else {
//            // Using the Orientation sensor
//            mOrientationSensor = mSensorManager.getDefaultSensor(Sensor.TYPE_ORIENTATION);
//
//            // Setting up the orientation API (accelerometer and magnetometer) sensors to false
//            // Using orientation sensor for processing
//            useOrientationAPI = false;
//        }
//
//        if (mSensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null){
//            mStepCounter = mSensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
//            mStepCounterPresent = true;
//        }
//    }
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//
//        // Registering sensors based on their availability
//        if (useOrientationAPI) {
//            mSensorManager.registerListener(this, mAccelerometerSensor,
//                    SensorManager.SENSOR_DELAY_GAME); // SENSOR_DELAY_NORMAL SENSOR_DELAY_FASTEST
//            mSensorManager.registerListener(this, mMagnetometerSensor,
//                    SensorManager.SENSOR_DELAY_GAME);
//        } else {
//            mSensorManager.registerListener(this, mOrientationSensor,
//                    SensorManager.SENSOR_DELAY_UI);
//        }
//
//        if (mStepCounterPresent){
//            mSensorManager.registerListener(this, mStepCounter,
//                    SensorManager.SENSOR_DELAY_UI);
//        }
//    }
//
//    @Override
//    protected void onPause() {
//        super.onPause();
//
//        // Un-registering orientation sensors based on their availability
//        if (useOrientationAPI) {
//            mSensorManager.unregisterListener(this, mAccelerometerSensor);
//            mSensorManager.unregisterListener(this, mMagnetometerSensor);
//        } else {
//            mSensorManager.unregisterListener(this, mOrientationSensor);
//        }
//
//        // Unregistering the step counter sensor and saving data
//        if (mStepCounterPresent){
//            mSensorManager.unregisterListener(this, mStepCounter);
//
//            // Saving the current values of the step counter to the Shared Preferences
//            SharedPreferences.Editor editor = prefs.edit();
//            editor.putInt(Initial_Count_Key, stepCounterEvent);
//            editor.commit();
//        }
//    }
//
//    @Override
//    public void onSensorChanged(SensorEvent event) {
//
//        // Depending on  the sensor availability, send the sensor events to its function
//        if (useOrientationAPI) {
//            // Using accelerometer and magnetometer for processing
//            rotateUsingOrientationAPI(event);
//        } else {
//            // Using orientation sensor for processing
//            rotateUsingOrientationSensor(event);
//        }
//    }
//
//    @Override
//    public void onAccuracyChanged(Sensor sensor, int accuracy) {
//        // Do something here if sensor accuracy changes.
//    }
//
//    // Function to return back to the dashboard
////    public void backButton(View view){
////        // finish this activity and go back to dashboard
////        finish();
////    }
//
//    public void submitLeapDistance(View view){
//        String leapValue = "";
//        leapValue = editTextLeapDistance.getText().toString();
//        if (leapValue.matches("")
//            || leapValue.matches("0")
//            || leapValue.matches("0.0")){
//            // Add condition to check if input < 0
//
//            Toast.makeText(this, "You need to enter the pathway distance first in order to start the test"
//                    , Toast.LENGTH_LONG).show();
//            startButton.setClickable(false);
//            leapDistanceValue.setText(Double.toString(0.0));
//        }else {
//            leapDistance = Float.parseFloat(leapValue);
//            leapDistanceValue.setText( Float.toString(leapDistance));
//// DEV            Toast.makeText(this, leapValue, Toast.LENGTH_SHORT).show();
//            startButton.setClickable(true);
//            startButton.setVisibility(View.VISIBLE);
//            submitLeapDistanceButton.setVisibility(View.INVISIBLE);
//            editTextLeapDistance.setVisibility(View.INVISIBLE);
//        }
//    }
//
//    /**
//     *    *******************  ****     ***      ***   **************   *****************
//     *    *******************  ****     ****    ****   **************   *******************
//     *           ****                   *****  *****   ****             ****             ***
//     *           ****          ****     ************   ****             ****            ***
//     *           ****          ****     ************   **************   ******************
//     *           ****          ****     ***      ***   **************   *****************
//     *           ****          ****     ***      ***   ****             ****         ****
//     *           ****          ****     ***      ***   ****             ****          ****
//     *           ****          ****     ***      ***   **************   ****           ****
//     * */
//
//    // Function for start 6MWT button
//    public void startButton (View view) {
//        updateTimer((int) timeRemaining / 1000);
//
//        if (counterIsActive) {
//            resetTimer();
//        } else {
//            counterIsActive = true;
//            startButton.setText("STOP");
//            resetCounterFlag = true;
//            totalPreviousSteps = 0;
//
//            SharedPreferences.Editor editor = prefs.edit();
//            editor.putInt(Initial_Count_Key, stepCounterEvent);
//            editor.commit();
//
//            // Function that will create the count down
//            countDownTimer = new CountDownTimer(timeRemaining, 1000) {
//                @Override
//                public void onTick(long millisUntilFinished) {
//                    updateTimer((int) millisUntilFinished / 1000);
//                }
//
//                @Override
//                public void onFinish() {
//                    resetTimer();
//
//                    SharedPreferences.Editor editor = prefs.edit();
//                    editor.putInt(Initial_Count_Key, stepCounterEvent);
//                    editor.commit();
//                }
//            }.start();
//        }
//    }
//
//    // update timer function
//    public void updateTimer(int secondsLeft){
//        int minutes = secondsLeft / 60;
//        int seconds = secondsLeft - (minutes * 60);
//
//        // to prevent single '0'
//        secondsString = Integer.toString(seconds);
//        minutesString = Integer.toString(minutes);
//
//        if(seconds <= 9){
//            secondsString = "0" + secondsString;
//        }
//        if(minutes <= 9){
//            minutesString = "0" + minutesString;
//        }
//        counterTextView.setText(minutesString + ":" +secondsString);
//    }
//
//    // reset timer function
//    public void resetTimer(){
//        updateUIFlag = false;
//        int timeRemainingString = (int) initialTime;
//        updateTimer(timeRemainingString / 1000);        // update back the text view
//
//
//        // Resetting timer and functionality
//        countDownTimer.cancel();
//        counterIsActive = false;
//        resetCounterFlag = true;
//
//        residualDistanceCalculatorFunction();
//
//        Intent analysisIntent = new Intent(getApplicationContext(), analysisActivity.class);
////        analysisIntent.putExtra("stepsTaken", stepCount);
////        analysisIntent.putExtra("distanceMeasured", distanceMeasured);
//        analysisIntent.putExtra("name", name);
//        analysisIntent.putExtra("email", email);
//
//        SharedPreferences.Editor firstTimeKeyeditor =
//                getSharedPreferences("firstTimeKey", MODE_PRIVATE).edit();
//        firstTimeKeyeditor.putInt("firstTimeKey", 1);
//        firstTimeKeyeditor.commit();
//
//        SharedPreferences.Editor testHistory =
//                getSharedPreferences("testHistory", MODE_PRIVATE).edit();
//        testHistory.putInt("stepCount", stepCount);
//        testHistory.putFloat("distanceMeasured", distanceMeasured);
//        testHistory.putInt("rotationCounterValue", rotationCounterValue);
//        testHistory.commit();
//
//
//        // Resetting Steps
////*        stepsTaken.setText(Integer.toString(0));
//        startButton.setText("Start");
//
//        // Resetting Rotation/Leap
//        rotationCounterValue = 0;
////*        rotationCounter.setText(Integer.toString(0));
//        finalRotationCounterValue = 0;
//
//        // Resetting Distance Taken
//        distanceMeasured = 0.0f;
//        distancePerStep  = 0.0f;
////*        distanceTextView.setText(Float.toString(distanceMeasured));
//        index = 0;
//
//        holdRotationValueFlag[0] = true;
//
//        totalStepsAfterTest = 0;
//        stepsArray.clear();
//        totalPreviousSteps = 0;
//        debuggerCounter = 0;
//
//
//        SharedPreferences.Editor editor =
//                getSharedPreferences("analysisStatusKey", MODE_PRIVATE).edit();
//        editor.putInt("analysisStatusKey", 2);
//        editor.apply();
//        startActivity(analysisIntent);
//        finish();
//
//    }
//
//    /**
//     *
//     *       ******
//     *     **********
//     *    ***
//     *    ***
//     *     ***
//     *      **********
//     *               ***
//     *               ***
//     *              ***
//     *      *********
//     *        *****
//     *
//     */
//
//    // Orientation sensor function -> Orientation sensor seems to be deprecated in most of the cases
//    // thus the algorithm is developed using both accelerometer and magnetometer.
//    // The rotateUsingOrientationSensor() function is not integrated in the algorithm flow, however
//    // it is kept for the purpose of any need of future development.
//    public void rotateUsingOrientationSensor(SensorEvent event) {
//        if (System.currentTimeMillis() - lastUpdateTime > 500) {
//            float angleInDegress = event.values[0];
//            lastUpdateTime = System.currentTimeMillis();
//        }
//    }
//
//    // Accelerometer and magnetometer sensors function
//    public void rotateUsingOrientationAPI(SensorEvent event) {
//
//        // Checking the source of the data
//        // Copies an array from the specified source array, beginning at the specified position,
//        // to the specified position of the destination array.
//        if (event.sensor == mAccelerometerSensor) {
//            System.arraycopy(event.values, 0, mLastAccelerometer, 0,
//                    event.values.length);
//            mLastAccelerometerSet = true;
//        } else if (event.sensor == mMagnetometerSensor) {
//            System.arraycopy(event.values, 0, mLastMagnetometer, 0,
//                    event.values.length);
//            mLastMagnetometerSet = true;
//        } else if (event.sensor == mStepCounter){
//            // This flag is true every time the timer is running.
//            if(counterIsActive){
//                updateUIFlag = true;
//                startFlag = true;
//
//                // Passing the values to the step counter function.
//                stepCounter(event);
//            }
//        }
//
//        // Computing the azimuth angle from both sensor readings.
//        if (mLastAccelerometerSet && mLastMagnetometerSet) {
//
//            SensorManager.getRotationMatrix(mRotationMatrix, null,
//                    mLastAccelerometer, mLastMagnetometer);
//            // "mRotationMatrix" now has up-to-date information.
//
//            SensorManager.getOrientation(mRotationMatrix, mOrientation);
//            // "mOrientationAngles" now has up-to-date information.
//
//            // Getting the azimuth angle in radian
//            float azimuthInRadians = mOrientation[0];
//
////            Log.i("Azimuth Radian: ", String.valueOf(azimuthInRadians));
//
//            // converting the azimuth angle to degree
//            azimuthInDegress = (float) (Math.toDegrees(azimuthInRadians) + 360) % 360;
//            // Log.d("this is my azimuthInDegrees First", "Value: " + String.valueOf(azimuthInDegress));
////            Log.i("Azimuth Degree: ", String.valueOf(azimuthInDegress));
//
//
//            // Setting up an azimuth array that will store the real-time angle and delayed angle
//            azimuthArray = new float[]{azimuthInDegress, delayedAzimuth};
////            Log.d("this is my azimuthArray Array", "Value: " + Arrays.toString(azimuthArray));
//
//            // Calling this function to calculate delay 3000ms to the real-time azimuth angle
//            delayedAzimuthDegree(azimuthInDegress);
//            // Log.d("this is my delayedAzimuth", "Value: " + String.valueOf(delayedAzimuth));
//
//            if(counterIsActive){
//                // Calling this function for rotation detection once the counter is active
//                rotationCounterFunction();
//            }
//        }
//    }
//
//    public void stepCounter(SensorEvent event){
//
//        stepCounterEvent = (int) event.values[0];
//
//        // Initialize if it is the first time use
//        if(!prefs.contains(Initial_Count_Key)){
//            SharedPreferences.Editor editor = prefs.edit();
//            editor.putInt(Initial_Count_Key, (int) event.values[0]);
//            editor.commit();
//        }
//
//        // update UI
//        if (updateUIFlag) {
//            updateUI();
//        }
//    }
//
//    public void updateUI(){
//        if (startFlag) {
//
//            // reset the counter shared preferences to 0
//            if (resetCounterFlag) {
//                SharedPreferences.Editor editor = prefs.edit();
//                editor.putInt(Initial_Count_Key, stepCounterEvent);
//                editor.commit();
//                resetCounterFlag = false;
//            }
//
//            // return -1 if it is not initialize
//            int startingStepCount = prefs.getInt(Initial_Count_Key, -1);
//            stepCount = stepCounterEvent - startingStepCount + 1;
//            stepsTaken.setText(Integer.toString(stepCount));
//        }
//    }
//
//    // This function will calculate the delayed azimuth
//    private void delayedAzimuthDegree(float azimuthInDegress) {
//        // Will calculate approximately every 500ms
//        if ( (System.currentTimeMillis() - lastUpdateTime) > 3000){ // was 880 ->1280 -> 3280
//            delayedAzimuth = azimuthInDegress;
//            Log.i("debug update time", String.valueOf(System.currentTimeMillis() - lastUpdateTime));
//            lastUpdateTime = System.currentTimeMillis();
//        }
//    }
//
//    // This function is for testing the rotation process
//    public void rotationCounterFunction(){
//        float finalValue = 0;
//
//        while (System.currentTimeMillis() - rotationUpdateTime > 25){ // 1100 -> 366 -> 100 -> 50
//            finalValue = azimuthInDegress;
//            Log.i("finalValue float", String.valueOf(finalValue));
//            rotationUpdateTime = System.currentTimeMillis();
//        }
//
//        /**                      Unexpected Behaviour
//         * Test here multiple times for the rotation degree difference '100'
//         * There should be no conflict with walking, check the walking and
//         * rotating thresholds, and test by increasing the angle difference.
//         *
//         * Tested 01: Value 100 Showed no conflict with walking and rotation
//         * with minor rotation value difference, phone was held in hand tight
//         * close to the leg, in pocket location. (Phone must be held in a
//         * tight pocket).
//         *
//         * Tested 02: Value 100 showed huge conflict while phone was in pocket
//         * upside down.
//         *
//         * Tested 03: Value 100 showed same conflict as it 02, proposed solution
//         * is to make the azimuth difference higher > 100, reduce the comparison
//         * time between the real azimuth and delayed so that it detects fast rotation.
//         *
//         *Tested 03: Distance variable doesn't update from the second time you run the test.
//         *
//         * Try: Make the full delay as 1 second ++ and the final value must be in the middle of two
//         * delayed flags, make it as the same current ratio, and test again + read online paper on
//         * the best value for the threshold of the difference (120) and keep testing
//         *
//         * 3280, 50, 150, 5000 showed good results
//         * 3000, 25, 150, 4000 showed good results
//         * */
//
//        if (holdRotationValueFlag[0]){
//            if ( finalValue - delayedAzimuth > 150 ){ //110,366, 100: 100; 50:100, 50:150, 50:200;, 50:170:4000sec
//                holdRotationValueFlag[0] = false;
//                Log.i("counter updated", Integer.toString(rotationCounterValue) );
//                finalValue = 0;
//
//                // TODO: add the difference time logic between the first leap duration and next leap duration. read paper
//                if (stepCount != 0){
//                    rotationCounterValue ++;
//                    rotationCounter.setText(Integer.toString(rotationCounterValue));
//                }
//
//// DEV                Toast.makeText(this, "B4 the handler", Toast.LENGTH_SHORT).show();
//                Handler handler = new Handler();
//                handler.postDelayed(new Runnable() {
//                    public void run(){
//                        holdRotationValueFlag[0] = true;
////                        Toast.makeText(algorithm.this, "Inside the handler", Toast.LENGTH_SHORT).show();
//                    }
//                }, 4000);   //5 seconds
//
//            }
//        }
//
//        // checking if there is a rotation made by the user
//        if (rotationCounterValue != 0){
//            if (rotationCounterValue > finalRotationCounterValue){
//                distanceMeasured += leapDistance;
//                distanceTextView.setText(Float.toString(distanceMeasured));
//
//                residualStepsCalculationFunction();
//                finalRotationCounterValue = rotationCounterValue;
//            }
//
//        }
//    }
//
//    // This function calculates the steps covered after finishing one full path from one side to another
//    // to calculate the average residual distance if the user didn't finish at the end of the test distance
//    public void residualStepsCalculationFunction(){
//        // UNWANTED BEHAVIOR HERE - get the steps per each leap and store them into a List
//        if (index == 0){
//            stepsArray.clear();
//            stepsArray.add(index, stepCount);
//            debuggerCounter = stepsArray.get(index);
//// DEV            Toast.makeText(this, "debuggerCounter/index[0]: " + debuggerCounter , Toast.LENGTH_SHORT).show();
//        }else{
//            for (Integer i: stepsArray){ totalPreviousSteps += i;}
//            // must be step count minus all previous values, not only the last indexed value
//            // stepsArray.add(index, (stepCount - stepsArray.get((index - 1))));
//            stepsArray.add(index, (stepCount - totalPreviousSteps));
//// DEV            Toast.makeText(this, "index: " + index + "value: " + stepsArray.get(index) , Toast.LENGTH_SHORT).show();
//            debuggerCounter += stepsArray.get(index);
//        }
//
//// DEV        Toast.makeText(this, "debugger counter must be same as steps counter " + Integer.toString(debuggerCounter) , Toast.LENGTH_SHORT).show();
//        totalPreviousSteps = 0;
//        index++;
//    }
//
//    @SuppressLint("SetTextI18n")
//    public void residualDistanceCalculatorFunction(){
//        if (stepCount != 0){
//            totalStepsAfterTest = 0;
//
//            // Looping through all of the steps gathered from each time the user made a rotation.
//            for(Integer str : stepsArray){totalStepsAfterTest += str;}
//// DEV            Toast.makeText(this, "totalStepsAfterTest after timer " + Float.toString(totalStepsAfterTest), Toast.LENGTH_SHORT).show();
//
//            // add a condition to check if the rotation is equal to 0, if it is, calculate based on
//            // an average distance per step value from google/user
//
//            if ((counterIsActive == false) && (stepCount > totalStepsAfterTest)){
//// DEV                Toast.makeText(this, "Inside the if statement", Toast.LENGTH_SHORT).show();
//                int remainingSteps = stepCount - totalStepsAfterTest;
//
//                // Calculating the average distance per step covered, from the total distance covered divided by the total steps
//                // covered, excluding those residual steps that didn't count for the distance. This is necessary to calculate the
//                // distance covered if the user did not finish his final pathway
//                float distancePerStep = distanceMeasured / (float) totalStepsAfterTest;
//                float remainingDistance = (float) remainingSteps * distancePerStep;
//
//                if(Double.isNaN((double) distanceMeasured)){
//                    distanceTextView.setText("0");
//                }else{
//                    distanceMeasured += remainingDistance;
//// DEV                Toast.makeText(this, "distanceMeasured = " + Float.toString(distanceMeasured), Toast.LENGTH_SHORT).show();
////                    distanceTextView.setText(Float.toString(distanceMeasured));
//                    distanceTextView.setText(String.format("%.2f", distanceMeasured));
//                }
//            }
//        }
//    }
//
//    // This function will force this activity to always be in vertical view
//    private void initActivityScreenOrientPortrait(){
//        // Avoid screen rotations (use the manifests android:screenOrientation setting)
//        // Set this to nosensor or potrait
//
//        // Set window fullscreen
//        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN
//                , WindowManager.LayoutParams.FLAG_FULLSCREEN);
//
//        DisplayMetrics metrics = new DisplayMetrics();
//        getWindowManager().getDefaultDisplay().getMetrics(metrics);
//
//        // Test if it is VISUAL in portrait mode by simply checking it's size
//        boolean bIsVisualPortrait = ( metrics.heightPixels >= metrics.widthPixels );
//
//        if( !bIsVisualPortrait )
//        {
//            // Swap the orientation to match the VISUAL portrait mode
//            if( getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT)
//            { setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE); }
//            else { setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT ); }
//        }
//        else { setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_NOSENSOR); }
//    }
//}