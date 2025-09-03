package myRehab.RehabTrack.y2024v1;

import static java.lang.Math.ceil;

import android.annotation.SuppressLint;
import androidx.appcompat.app.AlertDialog;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.hardware.Camera;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.PowerManager;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.WindowManager;
import android.widget.ProgressBar;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Toast;


import myRehab.RehabTrack.y2024v1.Math.Fft;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

public class measureheartrate_ind extends AppCompatActivity {

    String name = "";
    String email = "";
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String height = "";
    String weight= "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "", selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="", bookingTime ="";

    // variable = field = attribute
    // the TAG is used for ?
    private static final String TAG = "OxygenMeasureInd";
    // object
    private static final AtomicBoolean processing = new AtomicBoolean(false);
    //is the camera a variable
    private Camera camera = null;
    public int bpmInd;
    private static SurfaceHolder previewHolder = null;
    // SurfaceView - to present a live camera preview to the user
    private SurfaceView preview = null;
    private static PowerManager.WakeLock wakeLock = null;

    private Toast mainToast;

    private ProgressBar ProgO2;
    public int ProgP = 0;
    public int inc = 0;

    private static long startTime = 0;
    private double SamplingFreq;
    private static final double RedGreenRatio = 0;
    double Stdr = 0;
    double Stdg = 0;

    double sumred = 0;
    double sumgreen = 0;
    double sumblue = 0;
    public int spo2ind = 0;
    // arraylist - resizable array
    public ArrayList<Double> RedAvgList = new ArrayList<Double>();
    public ArrayList<Double> GreenAvgList = new ArrayList<Double>();
    public ArrayList<Double> BlueAvgList = new ArrayList<>();
    public int counter = 0;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hrind);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());

        preview = findViewById(R.id.preview);

        //Todo: offline
        previewHolder = preview.getHolder();
        //where the surface callback be defined
        //interface SurfaceHolder.Callback - to receive information about changes to surface
        previewHolder.addCallback(surfaceCallback);
        previewHolder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);

        ProgO2 = findViewById(R.id.ind);
        ProgO2.setProgress(0);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        // is the pm a variable
        // POWER_SERVICE - to control power management, including Wakelock
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        //wakeLock = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK, "NOTDIMSCREEN");
        //can see description of newWakeLock
        wakeLock = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK, "myapp:notdimscreen");

        FirestoreDatabase firestoreDatabase;

        //TODO: FIRESTORE
        //  By setting this value to `true`, the data will be persisted to on-device (disk) storage
        //  and will thus be available again when the app is restarted (even when there is no network connectivity at that time).
        //  Note that this method must be called before creating your first Database reference and only needs to be called once per application.
        //FirebaseDatabase.getInstance().setPersistenceEnabled(true);

        // Getting user information passed from previous intent (SAME NAME AS IN instructionHR_ind.javaFS)
        Intent instrucHRindIntent= getIntent();
        name = instrucHRindIntent.getStringExtra("name");
        email = instrucHRindIntent.getStringExtra("email");
        phoneNumber = instrucHRindIntent.getStringExtra("phoneNumber");
        passport = instrucHRindIntent.getStringExtra("passport");
        weight = instrucHRindIntent.getStringExtra("weight");
        height = instrucHRindIntent.getStringExtra("height");
        age = instrucHRindIntent.getStringExtra("age");
        username = instrucHRindIntent.getStringExtra("username");
        password = instrucHRindIntent.getStringExtra("password");
        address = instrucHRindIntent.getStringExtra("address");
        gender = instrucHRindIntent.getStringExtra("gender");
        selectedClinician = instrucHRindIntent.getStringExtra("selectedClinician");
        bookingMethod = instrucHRindIntent.getStringExtra("consultationMethod");
        condition = instrucHRindIntent.getStringExtra("healthCondition");
        bookingDate  = instrucHRindIntent.getStringExtra("bookingDate");
        bookingTime  = instrucHRindIntent.getStringExtra("bookingTime");
        targetDistance = instrucHRindIntent.getStringExtra("targetDistance");

        Log.d("HR IND MEASURING", "Username: " + username);
        Log.d("HR IND MEASURING", "Password: " + password);
        Log.d("HR IND MEASURING", "phoneNumber: " + phoneNumber);
        Log.d("HR IND MEASURING", "Passport: " + passport);
        Log.d("HR IND MEASURING", "weight: " + weight);
        Log.d("HR IND MEASURING", "Height: " + height);
        Log.d("HR IND MEASURING", "bookingDate: " + bookingDate);
        Log.d("HR IND MEASURING", "bookingTime: " + bookingTime);
        Log.d("HR IND MEASURING", "selectedClinician: " + selectedClinician);
        Log.d("HR IND MEASURING", "Address: " + address );
        Log.d("HR IND MEASURING", "Gender: " + gender );
        Log.d("HR IND MEASURING", "Age: " + age );
        Log.d("HR IND MEASURING", "targetdistance: " + targetDistance );

        Log.d("HR IND MEASURING", "Name: " + name);
        Log.d("HR IND MEASURING", "Email: " + email);

    }
    // Configuration change due to ex: rotating the device
    // https://developer.android.com/guide/topics/resources/runtime-changes
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    //the camera is opened and set to display orientation 90
    //onResume() - activity become active and ready to receive input
    public void onResume() {
        super.onResume();
        //try {
        wakeLock.acquire();
        //to access the primary camera
        camera = Camera.open();
        //camera.setPreviewDisplay(preview.getHolder()); // assign SurfaceView object to setPreviewDisplay
        camera.setDisplayOrientation(90); //https://developer.android.com/training/camera2/camera-preview
        startTime = System.currentTimeMillis();
        // camera.setPreviewCallback(previewCallback); //start camera preview
        //camera.startPreview();
        // } catch (Exception e) {

        //}
    }

    //Todo: offline
    @Override
    //camera preview callback is set to null, the preview is stopped, and the camera is released
    //onPause - counterpart to onResume();
    public void onPause() {
        super.onPause();
        //try {
        wakeLock.release();
        camera.setPreviewCallback(null);
        // see the meaning of stopPreview
        camera.stopPreview();
        camera.release();
        camera = null;
        // } catch (Exception e) {

        //}
    }


    //private final Camera.PreviewCallback previewCallback = new Camera.PreviewCallback() {
    // Todo: after callback, can used to store?
    //https://developer.android.com/reference/android/hardware/Camera#setPreviewCallback(android.hardware.Camera.PreviewCallback)
    private final Camera.PreviewCallback previewCallback = new Camera.PreviewCallback() {
        //Todo: most probably offline
        @Override
        // Is called for each preview frame received from the camera. It first checks if the data parameter is null and throws a NullPointerException if it is.
        // It then gets the preview size from the camera parameters and throws a NullPointerException if it is null.
        // https://developer.android.com/reference/android/hardware/Camera.PreviewCallback#onPreviewFrame(byte[],%20android.hardware.Camera)
        public void onPreviewFrame(byte[] data, Camera cam) {
            if (data == null) throw new NullPointerException();
            //Camera.Size - Image size (width and heightcamera dimensions).
            //see definition of getParameters and getPreviewSize
            Camera.Size size = cam.getParameters().getPreviewSize();
            if (size == null) throw new NullPointerException();
            // processing (object) - from atomic boolean class
            // see compareAndSet meaning
            //btw what thus this mean, which condition need to return?
            // From internet, returns a boolean value which gives us an idea if the update was done or not.
            if (!processing.compareAndSet(false, true)) return;

            int width = size.width;
            int heightcamera = size.height;
            double RedAvg;
            double GreenAvg;
            double BlueAvg;

            // returns the average intensity of either the red or green color channel
            // The sumred and sumbgreen variables are updated with the current averages, and the averages are added to RedAvgList and GreenAvgList.
            // The counter variable is incremented.

            RedAvg = ImageProcessing.colordecoderRGB(data.clone(), heightcamera, width, 1);
            sumred = sumred + RedAvg;
            GreenAvg = ImageProcessing.colordecoderRGB(data.clone(), heightcamera, width, 3);
            sumgreen =  sumgreen + GreenAvg;
            BlueAvg = ImageProcessing.colordecoderRGB(data.clone(), heightcamera, width, 2);
            sumblue =  sumblue + BlueAvg;

            RedAvgList.add(RedAvg); //arraylist
            GreenAvgList.add(GreenAvg);
            //initially, counter = 0
            ++counter;


            // Declare a boolean flag to track if the dialog has been shown, and set it as false
            final boolean[] isAlertDialogShown = {false};

            //Todo: can change here to detect low spo2?
            // Check if the current red average is less than 150
            if (RedAvg < 130 && !isAlertDialogShown[0]) {
                runOnUiThread(()->{
                    AlertDialog alertDialog = new AlertDialog.Builder(measureheartrate_ind.this)
                            .setTitle("Place your finger on the camera lens")
                            .setMessage("Please make sure your finger is covering the camera lens completely.")
                            .setPositiveButton(android.R.string.ok, null)
                            .setIcon(android.R.drawable.ic_dialog_alert)
                            .show();

                    new Handler().postDelayed(() -> {
                        alertDialog.dismiss();
                        isAlertDialogShown[0] = false;
                    }, 2000);
//                // Display an alert box to guide the user to place his finger on the camera lens
//                AlertDialog alertDialog = new AlertDialog.Builder(measureheartrate_ind.this)
//                        .setTitle("Place your finger on the camera lens")
//                        .setMessage("Please make sure your finger is covering the camera lens completely.")
//                        .setPositiveButton(android.R.string.ok, null)
//                        .setIcon(android.R.drawable.ic_dialog_alert)
//                        .show();
//
//                // Set the flag to true to indicate that the dialog has been shown
//                isAlertDialogShown[0] = true;
//
//                // Dismiss the dialog after a delay of 2 seconds
//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        alertDialog.dismiss();
//                        isAlertDialogShown[0] = false; // Reset the flag after dismissing the dialog
//                    }
//                }, 2000); // Adjust the delay time as needed
                });
                isAlertDialogShown[0] = true;
                inc = 0;
                ProgP = inc;
                ProgO2.setProgress(ProgP);
                processing.set(false);
            }

//            if (RedAvg < 150) {
//                inc = 0;
//                ProgP = inc;
//                ProgO2.setProgress(ProgP);
//                processing.set(false);
//            }

            long endTime = System.currentTimeMillis();
            double totalTimeInSecs = (endTime - startTime) / 1000d;
            //can edit
            if (counter == 750) {
                Log.d("measureSpo2_after", "Starting calculation: counter = " + counter);
                startTime = System.currentTimeMillis();
                SamplingFreq = (counter / totalTimeInSecs); // the number of frames received divided by the total time elapsed
                Double[] Red = RedAvgList.toArray(new Double[RedAvgList.size()]);
                Double[] Green = GreenAvgList.toArray(new Double[GreenAvgList.size()]);

                double HRFreq = Fft.FFT(Red, counter, SamplingFreq);
                //Todo: HR
                double bpmoldInd = (int) ceil(HRFreq * 60);
                bpmInd = (int) bpmoldInd;

                //Todo: can edit
                // to restart the measurement for abnormal value
                if ((bpmInd < 45) || (bpmInd > 180)) {
                    inc = 0;
                    ProgP = inc;
                    ProgO2.setProgress(ProgP);
                    mainToast = Toast.makeText(getApplicationContext(), "Measurement Failure", Toast.LENGTH_SHORT);
                    mainToast.show();
                    startTime = System.currentTimeMillis();
                    counter = 0;
                    processing.set(false);
                    return;
                }
            }
            Log.d(TAG, "HR calculated: " + bpmInd);

            if (bpmInd != 0) {

                // to pass the result to spo2resultindividual (next screen)
                Intent measurebpmindIntent = new Intent(measureheartrate_ind.this, bpmindresult.class);
                //can edit
                //why if and else statement same?

                // means like pass the value to next activity ?
                measurebpmindIntent.putExtra("bpmInd", bpmInd);
                measurebpmindIntent.putExtra("name", name);
                measurebpmindIntent.putExtra("email", email);
                measurebpmindIntent.putExtra("passport", passport);
                measurebpmindIntent.putExtra("selectedClinician", selectedClinician);
                measurebpmindIntent.putExtra("consultationMethod", bookingMethod);
                measurebpmindIntent.putExtra("healthCondition", condition);
                measurebpmindIntent.putExtra("selectedClinician", selectedClinician);
                measurebpmindIntent.putExtra("password", password);
                measurebpmindIntent.putExtra("username", username);
                measurebpmindIntent.putExtra("phoneNumber", phoneNumber);
                measurebpmindIntent.putExtra("age", age);
                measurebpmindIntent.putExtra("bookingDate", bookingDate);
                measurebpmindIntent.putExtra("bookingTime", bookingTime);
                measurebpmindIntent.putExtra("height", height);
                measurebpmindIntent.putExtra("weight", weight);
                measurebpmindIntent.putExtra("address", address);
                measurebpmindIntent.putExtra("targetDistance", targetDistance);
                measurebpmindIntent.putExtra("gender", gender);

                //via the startActivity() method you can define that the intent should be used to start an activity.
                // but is the intent new activity
                //https://www.vogella.com/tutorials/AndroidIntent/article.html#:~:text=For%20example%2C%20via%20the%20startActivity,a%20concept%20known%20as%20task.
                startActivity(measurebpmindIntent);
                finish();



            }
            //can edit
            //what is this section for, is it during the cal process
            if (RedAvg != 0) {
                ProgP = inc++ / 34;
                runOnUiThread(()->{
                    ProgO2.setProgress(ProgP);
                });
            }
            processing.set(false);
        }

    };
    //interface SurfaceHolder.Callback - to receive information about changes to surface
    //Todo: offline

    private final SurfaceHolder.Callback surfaceCallback = new SurfaceHolder.Callback() {
        // see this link for surfaceCreated, surfaceChanged and surfaceDestroyed
        //https://developer.android.com/reference/android/view/SurfaceHolder.Callback#surfaceDestroyed(android.view.SurfaceHolder)
        @Override
        public void surfaceCreated(@NonNull SurfaceHolder holder) {

            // The try statement allows you to define a block of code to be tested for errors while it is being executed.
            // The catch statement allows you to define a block of code to be executed, if an error occurs in the try block.
            try {
                camera.setPreviewDisplay(previewHolder);
                //see meaning of set preview callback
                camera.setPreviewCallback(previewCallback);
            } catch (Throwable t) {

                Log.d(TAG, "SurfaceCreated: ", t);
            }
        }

        @Override
        public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            //camera service setting
            Camera.Parameters parameters = camera.getParameters();
            //on flash light
            parameters.setFlashMode(Camera.Parameters.FLASH_MODE_TORCH);
            //call method getSmallestPreviewSize()
            Camera.Size size = getSmallestPreviewSize(width, height, parameters);

            if (size != null) {
                //set the dimension for preview pictures
                //If the preview has already started, applications should stop the preview first before changing preview size.
                // The sides of width and height are based on camera orientation. That is, the preview size is the size before it is rotated by display orientation.
                parameters.setPreviewSize(size.width, size.height);
                Log.d(TAG, "Using width=" + size.width + " height=" + size.height);
            }

            camera.setParameters(parameters);
            camera.startPreview();
        }

        @Override
        public void surfaceDestroyed(SurfaceHolder holder) {

        }
    };
    // getSmallestPreviewSize is a method?
    //Todo: offline
    // the result stand for what? image size? i think so
    private Camera.Size getSmallestPreviewSize(int width, int height, Camera.Parameters parameters) {

        Camera.Size result = null;
        //for-each loop
        //"for-each" loop, which is used exclusively to loop through elements in an array
        for (Camera.Size size : parameters.getSupportedPreviewSizes()) {
            if (size.width <= width && size.height <= height) {
                if (result == null) {
                    result = size;
                } else {

                    int resultArea = result.width * result.height;
                    int newArea = size.width * size.height;
                    if (newArea < resultArea) result = size;
                }
            }
        }
        return result;
    }

    public void backButton(View view) {

        super.onBackPressed();

        Intent measureHRIntent = new Intent( measureheartrate_ind.this, instructionHR_ind.class);
        measureHRIntent.putExtra("name", name);
        measureHRIntent.putExtra("email", email);
        measureHRIntent.putExtra("passport", passport);
        measureHRIntent.putExtra("selectedClinician", selectedClinician);
        measureHRIntent.putExtra("consultationMethod", bookingMethod);
        measureHRIntent.putExtra("healthCondition", condition);
        measureHRIntent.putExtra("selectedClinician", selectedClinician);
        measureHRIntent.putExtra("password", password);
        measureHRIntent.putExtra("username", username);
        measureHRIntent.putExtra("phoneNumber", phoneNumber);
        measureHRIntent.putExtra("age", age);
        measureHRIntent.putExtra("bookingDate", bookingDate);
        measureHRIntent.putExtra("bookingTime", bookingTime);

        measureHRIntent.putExtra("weight", weight);
        measureHRIntent.putExtra("height", height);
        measureHRIntent.putExtra("address", address);
        measureHRIntent.putExtra("targetDistance", targetDistance);
        startActivity(measureHRIntent);
        finish();
    }

}


