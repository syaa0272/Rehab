package myRehab.RehabTrack.y2024v1;

import static java.lang.Math.ceil;
import static java.lang.Math.sqrt;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.ImageFormat;
import android.graphics.Rect;
import android.graphics.YuvImage;
import android.hardware.Camera;
import android.hardware.Camera.PreviewCallback;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.WindowManager;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import org.checkerframework.checker.units.qual.A;

import myRehab.RehabTrack.y2024v1.Math.Fft;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public class VitalSignProcessAfter extends AppCompatActivity {
    // Log TAG
    private final String TAG = "VitalSignProcessAfter";
    public File vitalSignDirectory; // a folder that stores current user data
    helper_ZipUtil zipUtil = new helper_ZipUtil();
    FirestoreDatabase firestoreDB = new FirestoreDatabase();

    public float displaytime;
    private String Date2;
    private String Date3;
    private String Date4;
    DateFormat df = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
    java.util.Date today = Calendar.getInstance().getTime();
    String name = "";
    String email = "";
    String selectedBorgscaleB4 = "";
    String selectedBorgscaleAfter = "";
    int stepsTaken = 0;
    int rotationCounterValue;
    float distanceMeasured = 0f;
    String testConductivityStatus = "";
    int spo2before;
    int hrbefore;
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "", selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="", bookingTime ="";
    String sharedTimestamp, turncount; // TODO-IJN: Shared timestamp patient data collection is created

    private static final AtomicBoolean processing = new AtomicBoolean(false);
    private static final int EXTERNAL_STORAGE_PERMISSION_CODE = 0;
    private Camera camera = null;
    private static SurfaceHolder previewHolder = null;
    private SurfaceView preview = null;
    private static WakeLock wakeLock = null;

    private Toast mainToast;

    private ProgressBar ProgO2;
    public File imagesFolder;
    public int ProgP = 0;
    public int inc = 0;
    TextView measuringStatus;
     float sample_counter_percentage = 0;

    private static long startTime = 0;
    private double SamplingFreq;
    private static final double RedBlueRatio = 0;
    double Stdr = 0;
    double Stdb = 0;
    double Stdg = 0;
    double sumred = 0;
    double sumblue = 0;
    double sumgreen = 0;
    public int spo2after = 0;
    public int hrafter;
    public float variableR;

    public ArrayList<Double> RedAvgList = new  ArrayList<>();
    public ArrayList<Double> BlueAvgList = new  ArrayList<>();
    public ArrayList<Double> GreenAvgList = new  ArrayList<>();

    public int counter = 0;
   // public boolean resetAll = false;

    @Override
    //initialise 'SurfaceView' and 'ProgressBar' and set activity layout
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vital_sign_process);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());


        // progressBar = findViewById(R.id.progressBar);

        preview = findViewById(R.id.preview2);
        previewHolder = preview.getHolder();
        previewHolder.addCallback(surfaceCallback);
        previewHolder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);
        measuringStatus = findViewById(R.id.measurementInProgressText);

        ProgO2 = findViewById(R.id.PB2);
        ProgO2.setProgress(0);

        Date2 = df.format(today);
        Date3 = df.format(today);
        Date4 = df.format(today);

        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        //wakeLock = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK, "NOTDIMSCREEN");
        wakeLock = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK, "myapp:notdimscreen");


        // Getting user information passed from instructionSpo2_after.java
        Intent measureSpo2AfterIntent = getIntent();
        name = measureSpo2AfterIntent.getStringExtra("name");
        email = measureSpo2AfterIntent.getStringExtra("email");
        selectedBorgscaleB4 = measureSpo2AfterIntent.getStringExtra("selectedBorgscaleB4");
        selectedBorgscaleAfter = measureSpo2AfterIntent.getStringExtra("selectedBorgscaleAfter");
        spo2before = measureSpo2AfterIntent.getIntExtra("spo2before", 0); // 0 is the default value if "spo2before" key does not exist
        hrbefore = measureSpo2AfterIntent.getIntExtra("hrbefore", 0); // 0 is the default value if "spo2before" key does not exist
        distanceMeasured  = measureSpo2AfterIntent.getFloatExtra("distanceMeasured", 0);
        stepsTaken = measureSpo2AfterIntent.getIntExtra("stepCount", 0);
        testConductivityStatus = measureSpo2AfterIntent.getStringExtra("Test Conductivity Status");
        phoneNumber = measureSpo2AfterIntent.getStringExtra("phoneNumber");
        passport = measureSpo2AfterIntent.getStringExtra("passport");
        weight = measureSpo2AfterIntent.getStringExtra("weight");
        height = measureSpo2AfterIntent.getStringExtra("height");
        age = measureSpo2AfterIntent.getStringExtra("age");
        username = measureSpo2AfterIntent.getStringExtra("username");
        password = measureSpo2AfterIntent.getStringExtra("password");
        address = measureSpo2AfterIntent.getStringExtra("address");
        gender = measureSpo2AfterIntent.getStringExtra("gender");
        selectedClinician = measureSpo2AfterIntent.getStringExtra("selectedClinician");
        bookingMethod = measureSpo2AfterIntent.getStringExtra("consultationMethod");
        condition = measureSpo2AfterIntent.getStringExtra("healthCondition");
        bookingDate  = measureSpo2AfterIntent.getStringExtra("bookingDate");
        bookingTime  = measureSpo2AfterIntent.getStringExtra("bookingTime");
        targetDistance = measureSpo2AfterIntent.getStringExtra("targetDistance");
        turncount = measureSpo2AfterIntent.getStringExtra("Turn count");
        sharedTimestamp = measureSpo2AfterIntent.getStringExtra("Shared Timestamp"); // TODO-IJN: Shared timestamp patient data collection is created

        Log.d(TAG, "Username: " + username);
        Log.d(TAG, "Password: " + password);
        Log.d("Measure Spo2 Aftert", "phoneNumber: " + phoneNumber);
        Log.d(TAG, "Passport: " + passport);
        Log.d(TAG, "weight: " + weight);
        Log.d(TAG, "height: " + height);
        Log.d(TAG, "bookingDate: " + bookingDate);
        Log.d(TAG, "bookingTime: " + bookingTime);
        Log.d(TAG, "selectedClinician: " + selectedClinician);
        Log.d(TAG, "Address: " + address );
        Log.d(TAG, "Gender: " + gender );
        Log.d(TAG, "Age: " + age );
        Log.d(TAG, "targetdistance: " + targetDistance );

        Log.d(TAG, "Name: " + name);
        Log.d(TAG, "Email: " + email);
        Log.d(TAG, "Borg scale B4: " + selectedBorgscaleB4);
        Log.d(TAG, "Borg scale After: " + selectedBorgscaleAfter);
        Log.d(TAG, "spo2before: " + spo2before);
        Log.d(TAG, "hrbefore: " + hrbefore);
        Log.d(TAG, "Distance: " + distanceMeasured );
        Log.d(TAG, "Total Steps Taken: " + stepsTaken);
        Log.d(TAG, "Test Conductivity Status: " + testConductivityStatus);
        Log.d(TAG, "Turn count: " + turncount);
        Log.d(TAG, "Shared Timestamp " + sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created
        createFolderInDownloadDirectory();

    }
    private void createFolderInDownloadDirectory() {
        try {
            // Create a unique folder name based on the current timestamp
            String folderTimestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String folderName = name  +"_" +folderTimestamp + "_post"; // TODO-IJN data collection: here "name" refer to patient ID

            // Get the Download directory, group the R,G,B txt files and image folder into one folder
            File downloadDirectory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            String patientDir = downloadDirectory +"/RehabTrack/"+name;
            vitalSignDirectory = new File(patientDir, folderName);
            Log.e(TAG, "Created directory: " + vitalSignDirectory.getAbsolutePath());


            // Check if the directory exists or create it
            if (!vitalSignDirectory.exists()) {
                if (!vitalSignDirectory.mkdirs()) {
                    Log.e(TAG, "Failed to create directory: " + vitalSignDirectory.getAbsolutePath());
                    return;
                }
            }

            // Create a File object to represent the folder in the Download directory
            String imageFolderName = "images_" + folderTimestamp;
            imagesFolder = new File(vitalSignDirectory, imageFolderName);
            if (!imagesFolder.exists()) {
                if (!imagesFolder.mkdirs()) {
                    Log.e(TAG, "Failed to create folder: " + imagesFolder.getAbsolutePath());
                } else {
                    Log.d(TAG, "Folder created: " + imagesFolder.getAbsolutePath());
                }
            } else {
                Log.d(TAG, "Folder already exists: " + imagesFolder.getAbsolutePath());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }


    @Override
    //the camera is opened and set to display orientation 90
    public void onResume() {
        super.onResume();
//        if (wakeLock != null && !wakeLock.isHeld()) {
//            wakeLock.acquire();
//        }
//        try {
//            if (camera == null) {
//                camera = Camera.open();
//                camera.setDisplayOrientation(90);
//                startTime = System.currentTimeMillis();
//                // camera.setPreviewDisplay(preview.getHolder()); // setup SurfaceView here if needed
//                // camera.setPreviewCallback(previewCallback);
//                // camera.startPreview();
//            }
//        } catch (Exception e) {
//            Log.e("CameraError", "Failed to open or configure camera: " + e.getMessage());
//            e.printStackTrace();
//        }
        //try {
        wakeLock.acquire();
        camera = Camera.open();
        //camera.setPreviewDisplay(preview.getHolder()); // assign SurfaceView object to setPreviewDisplay
        camera.setDisplayOrientation(90);
        startTime = System.currentTimeMillis();
        // camera.setPreviewCallback(previewCallback); //start camera preview
        //camera.startPreview();
        // } catch (Exception e) {

        //}
    }

    @Override
    //camera preview callback is set to null, the preview is stopped, and the camera is released
    public void onPause() {
        super.onPause();
//        try {
//            if (camera == null) {
//                camera = Camera.open();
//                camera.setDisplayOrientation(90);
//                startTime = System.currentTimeMillis();
//                // camera.setPreviewDisplay(preview.getHolder()); // setup SurfaceView here if needed
//                // camera.setPreviewCallback(previewCallback);
//                // camera.startPreview();
//            }
//        } catch (Exception e) {
//            Log.e("CameraError", "Failed to open or configure camera: " + e.getMessage());
//            e.printStackTrace();
//        }
        try {
            if (camera != null) {
                wakeLock.release();
                camera.setPreviewCallback(null);
                camera.stopPreview();
                camera.release();
                camera = null;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error releasing camera: " + e.getMessage());
        }
    }

    //private final Camera.PreviewCallback previewCallback = new Camera.PreviewCallback() {
    private final PreviewCallback previewCallback = new PreviewCallback() {
        @Override
        // Is called for each preview frame received from the camera. It first checks if the data parameter is null and throws a NullPointerException if it is.
        // It then gets the preview size from the camera parameters and throws a NullPointerException if it is null.
        public void onPreviewFrame(byte[] data, Camera cam) {
            if (data == null) {
                throw new NullPointerException(TAG + "Frame data is NULL!");
            }
            Camera.Size size = cam.getParameters().getPreviewSize();
            if (size == null) throw new NullPointerException();
            if (!processing.compareAndSet(false, true)) return;

            int width = size.width;
            int heightcamera = size.height;
            double RedAvg;
            double BlueAvg;
            double GreenAvg;

            // Convert preview frame data to YuvImage for saving as an image file
            YuvImage yuvImage = new YuvImage(data, ImageFormat.NV21, width, heightcamera, null);

            // Create a Rect object to define the area of the YuvImage to capture
            Rect rect = new Rect(0, 0, width, heightcamera);

            // Create a ByteArrayOutputStream to hold the image data
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

            // Compress the YuvImage data to JPEG format with a specified quality (100 in this case)
            yuvImage.compressToJpeg(rect, 100, byteArrayOutputStream);

            // Convert the ByteArrayOutputStream to a byte array
            byte[] jpegData = byteArrayOutputStream.toByteArray();

            saveImageToFile(jpegData);

            //Log.d(TAG,"Width Camera: " +width );
            //Log.d(TAG,"Height Camera: " + heightcamera);

            // returns the average intensity of either the red or blue color channel
            // The sumred and sumblue variables are updated with the current averages, and the averages are added to RedAvgList and BlueAvgList.
            // The counter variable is incremented.
            RedAvg = ImageProcessing.colordecoderRGB(data.clone(), heightcamera, width, 1);
            sumred += RedAvg;
            GreenAvg = ImageProcessing.colordecoderRGB(data.clone(), heightcamera, width,2);
            sumgreen += GreenAvg;
            BlueAvg = ImageProcessing.colordecoderRGB(data.clone(), heightcamera, width, 3);
            sumblue += BlueAvg;

            RedAvgList.add(RedAvg);
            BlueAvgList.add(BlueAvg);
            GreenAvgList.add(GreenAvg);
            ++counter;

            if (RedAvg < 150) {
                inc = 0;
                ProgP = inc;
                ProgO2.setProgress(ProgP);
                processing.set(false);
            }

            //Declare a boolean flag to track if the dialog has been shown
            final boolean[] isAlertDialogShown = {false};

            // Check if the current red average is less than 150 (logic for checking finger is placed correctly)
            if (RedAvg < 130 && !isAlertDialogShown[0]) {

                runOnUiThread(()->{
                    AlertDialog alertDialog = new AlertDialog.Builder(VitalSignProcessAfter.this)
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
//                AlertDialog alertDialog = new AlertDialog.Builder(measureSpo2_after.this)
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
            }

            if (counter < 750) {
                sample_counter_percentage = (counter / 750.0f) * 100;
                measuringStatus.setText("Data processing: "+String.format("%.1f", sample_counter_percentage)+ "%");
                Log.d(TAG, "Counter progres: " + sample_counter_percentage);
                Log.w(TAG, "Not enough samples to calculate SPO2 yet: counterbf = " + counter);
            }

            long endTime = System.currentTimeMillis();
            double totalTimeInSecs = (endTime - startTime) / 1000d;

            if (counter == 750) {
                sample_counter_percentage = 0;
                measuringStatus.setText("Measuring End.");
                Log.d(TAG, "Starting calculation: counterbf = " + counter);
                displaytime = (float) totalTimeInSecs;
                startTime = System.currentTimeMillis();
                SamplingFreq = (counter / totalTimeInSecs); // the number of frames received divided by the total time elapsed

                storeFile2(getApplicationContext(), BlueAvgList);
                storeFile3(getApplicationContext(),GreenAvgList);

                Double[] Red = RedAvgList.toArray(new Double[RedAvgList.size()]);
                Double[] Blue = BlueAvgList.toArray(new Double[BlueAvgList.size()]);
                Double[] Green = GreenAvgList.toArray(new Double[GreenAvgList.size()]);

                double HRFreq = Fft.FFT(Red, counter, SamplingFreq);
                double bpmoldafter = (int) ceil(HRFreq * 60);
                hrafter = (int) bpmoldafter;

                double meanr = sumred / counter;
                double meang = sumgreen / counter;
                double meanb = sumblue / counter;

                //calculate mean and variance
                for (int i = 0; i < counter - 1; i++) {
                    Double bufferg = Green[i];
                    Stdg = Stdg + ((bufferg - meang) * (bufferg - meang));

                    Double bufferr = Red[i];
                    Stdr = Stdr + ((bufferr - meanr) * (bufferr - meanr));

                }
                if (counter <= 1) {
                    Log.e(TAG, "Error: counter too small for variance calculation (" + counter + ")");
                    processing.set(false);
                    return;
                }

                double varr = sqrt(Stdr / (counter - 1));
                double varg = sqrt(Stdg / (counter - 1));
                double R = (varr / meanr) / (varg/ meang); //the ratio of the variance of the red averages to the mean of the red averages divided by the variance of the blue averages to the mean of the blue averages
                variableR = (float) R;
                //double spo2 = 100 - 5 * R;
                //spo2before = (int) (spo2); //result is stored in spo2before

                Log.d(TAG, "meanr=" + meanr + ", meang=" + meang + ", meanb=" + meanb);
                Log.d(TAG, "varr=" + varr + ", varg=" + varg);
                Log.d(TAG, "R=" + R);

                if (meanr > 210.3){
                    double spo2 = 100 - 5 * R;
                    spo2after= (int) (spo2);
                }else{
                    if(meanb <= 47.1){
                        if (meanr > 193.6){
                            if (meanr <=201.7){
                                double spo2 = 97 - 16 * R;
                                spo2after = (int) (spo2);
                            }else {
                                double spo2;
                                if(meanr> 204.2){
                                    spo2 = 97 - 16 * R;
                                }else{
                                    spo2 = 100 - 5 * R;
                                }
                                spo2after = (int) (spo2);
                            }
                        }else{
                            if (meanr >186.3){
                                double spo2 = 100 - 5 * R;
                                spo2after = (int) (spo2);
                            }else{
                                if (meanr >170.3){
                                    double spo2 = 97- 16 * R;
                                    spo2after = (int) (spo2);
                                }else{
                                    double spo2 = 100 - 5 * R;
                                    spo2after = (int) (spo2);
                                }
                            }
                        }
                    }else {
                        if(meanb >57.5){
                            double spo2 = 100 - 5 * R;
                            spo2after = (int) (spo2);

                        }else{
                            if(meang > 9.1){
                                double spo2 = 97 - 16 * R;
                                spo2after = (int) (spo2);
                            }else{
                                if (meanr <=186.5){
                                    double spo2 = 100 - 5 * R;
                                    spo2after = (int) (spo2);
                                }else {
                                    double spo2 = 90 - 76 * R;
                                    spo2after = (int) (spo2);
                                }
                            }
                        }
                    }

                }
                Log.d(TAG, "Calculation complete - SPO2: " + spo2after + ", HR: " + hrafter);


                // store R,G,B files local
                storeFile1(getApplicationContext(), RedAvgList);
                // After all images are saved, zip the image folder
//                try {
//
//                    // Create zip file in the same parent folder
//                    String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
//                    File zipFile = new File(imagesFolder.getParent(), "images_" + timestamp + ".zip");
//
//                    // Zip the entire images folder
//                    zipUtil.zipFolder(imagesFolder, zipFile);
//
//                    Log.d(TAG, "Zipped folder created: " + zipFile.getAbsolutePath());
//                } catch (IOException e) {
//                    Log.e(TAG, "Error creating zip file: " + e.getMessage(), e);
//                }

                // Store R,G,B values with HR/SpO2 result to cloud
                String resultTime = new SimpleDateFormat("MM_dd_yyyy_HH_mm_ss", Locale.getDefault()).format(new Date());
                String redString = listToString(RedAvgList);
                String greenString = listToString(GreenAvgList);
                String blueString = listToString(BlueAvgList);
                String rgb_calculated_infoString = "secondsTaken" + totalTimeInSecs + "," + meanr + "," + "Mean_Green"+ meang + "," +  "Mean_Blue"+ meanb + "," +
                        "Variance_Red"+ varr + "," +  "Varience_Green"+ varg + "," + "R_value"+ R  + "," + "HRafter"+ hrafter + "," + "spo2after"+ spo2after;
                String rgbString = rgb_calculated_infoString + "\n" + "Red," + redString + "\n" + "Green," +  greenString + "\n" + "Blue," +  blueString;
                firestoreDB.saveRGB(sharedTimestamp, resultTime, rgbString, 1);// 0: pre-measurement, 1: post-measurement

                // store R,G,B files local
                storeFile2(getApplicationContext(), BlueAvgList);
                storeFile3(getApplicationContext(),GreenAvgList);


//                if ((spo2before < 50 || spo2before > 100) || (hrbefore < 45 || hrbefore > 180 )) {
//                    inc = 0;
//                    ProgP = inc;
//                    ProgO2.setProgress(ProgP);
//                    //mainToast = Toast.makeText(getApplicationContext(), "Measurement Failure", Toast.LENGTH_SHORT);
//                    //mainToast.show();
//                    startTime = System.currentTimeMillis();
//                    counterbf = 0;
//                    processing.set(false);
//                    return;
//                }
//
//            }
//
//            if (spo2before != 0 && hrbefore !=0) {
//                Log.d(TAG, "Navigation conditions met - starting Next Activity");
//                processing.set(false); // Reset before navigation
//                runOnUiThread(() -> {
                if (spo2after != 0 && hrafter != 0 &&
                        spo2after >= 50 && spo2after <= 100 &&
                        hrafter >= 45 && hrafter <= 180) {

                    processing.set(false); // Reset processing flag

                    runOnUiThread(() -> {
                        try {
                            Intent resultVitalSignProcessAfter= new Intent(VitalSignProcessAfter.this, resultSpo2_after.class);

                            resultVitalSignProcessAfter.putExtra("name", name);
                            resultVitalSignProcessAfter.putExtra("email", email);
                            resultVitalSignProcessAfter.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
                            resultVitalSignProcessAfter.putExtra("selectedBorgscaleAfter", selectedBorgscaleAfter);
                            resultVitalSignProcessAfter.putExtra("spo2before", spo2before);
                            resultVitalSignProcessAfter.putExtra("spo2after", spo2after);
                            resultVitalSignProcessAfter.putExtra("hrbefore", hrbefore);
                            resultVitalSignProcessAfter.putExtra("hrafter",hrafter);
                            resultVitalSignProcessAfter.putExtra("distanceMeasured", distanceMeasured);
                            resultVitalSignProcessAfter.putExtra("Test Conductivity Status", testConductivityStatus);
                            resultVitalSignProcessAfter.putExtra("stepCount", stepsTaken);
                            resultVitalSignProcessAfter.putExtra("passport", passport);
                            resultVitalSignProcessAfter.putExtra("selectedClinician", selectedClinician);
                            resultVitalSignProcessAfter.putExtra("consultationMethod", bookingMethod);
                            resultVitalSignProcessAfter.putExtra("healthCondition", condition);
                            resultVitalSignProcessAfter.putExtra("selectedClinician", selectedClinician);
                            resultVitalSignProcessAfter.putExtra("password", password);
                            resultVitalSignProcessAfter.putExtra("username", username);
                            resultVitalSignProcessAfter.putExtra("phoneNumber", phoneNumber);
                            resultVitalSignProcessAfter.putExtra("age", age);
                            resultVitalSignProcessAfter.putExtra("bookingDate", bookingDate);
                            resultVitalSignProcessAfter.putExtra("bookingTime", bookingTime);
                            resultVitalSignProcessAfter.putExtra("weight", weight);
                            resultVitalSignProcessAfter.putExtra("height", height);
                            resultVitalSignProcessAfter.putExtra("address", address);
                            resultVitalSignProcessAfter.putExtra("targetDistance", targetDistance);
                            resultVitalSignProcessAfter.putExtra("Turn count", turncount);
                            resultVitalSignProcessAfter.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

                            startActivity(resultVitalSignProcessAfter);
                            finish();
                        } catch (Exception e) {
                            Log.e(TAG, "Error starting next activity: " + e.getMessage());
                        }
                    });
                    return;

                } else {
                    // Handle measurement error case
                    Log.e(TAG, "Invalid measurements - SPO2: " + spo2after + ", HR: " + hrafter);

                    // Immediate cleanup - stop processing first
                    processing.set(false);

                    // Stop camera preview immediately to prevent further processing
                    if (camera != null) {
                        try {
                            camera.setPreviewCallback(null);
                        } catch (Exception e) {
                            Log.e(TAG, "Error stopping camera preview: " + e.getMessage());
                        }
                    }

                    runOnUiThread(() -> {
                        // Reset progress bar immediately
                        ProgO2.setProgress(0);
                        measuringStatus.setText("Error detected. Returning to instructions...");

                        // Show error dialog with specific error message
                        String errorMessage;
                        if (spo2before == 0 || hrbefore == 0) {
                            errorMessage = "Unable to get valid readings. Please ensure your finger is properly placed on the camera lens.";
                        } else if (hrbefore > 180) {
                            errorMessage = String.format("Heart rate too high (%d bpm). Please stay calm and try again.", hrbefore);
                        } else if (hrbefore < 45) {
                            errorMessage = String.format("Heart rate too low (%d bpm). Please try again.", hrbefore);
                        } else {
                            errorMessage = String.format("Invalid readings detected (SPO2: %d%%, HR: %d bpm). Please try again.", spo2before, hrbefore);
                        }

                        // Shorter auto-dismiss time since we want to get back quickly
                        new Handler().postDelayed(() -> {
                            try {
                                navigateBackToInstructions();
                            } catch (Exception e) {
                                Log.e(TAG, "Error in auto-dismiss: " + e.getMessage());
                                // Fallback - just finish the activity
                                finish();
                            }
                        }, 3000); // 3 seconds instead of 4
                    });
                }

//                if (spo2before + 5 > 100) {
//
//                    OxygenCalculateIntent.putExtra("name", name);
//                    OxygenCalculateIntent.putExtra("email", email);
//                    OxygenCalculateIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
//                    OxygenCalculateIntent.putExtra("passport", passport);
//                    OxygenCalculateIntent.putExtra("healthCondition", condition);
//                    OxygenCalculateIntent.putExtra("selectedClinician", selectedClinician);
//                    OxygenCalculateIntent.putExtra("password", password);
//                    OxygenCalculateIntent.putExtra("username", username);
//                    OxygenCalculateIntent.putExtra("phoneNumber", phoneNumber);
//                    OxygenCalculateIntent.putExtra("age", age);
//                    OxygenCalculateIntent.putExtra("bookingDate", bookingDate);
//                    OxygenCalculateIntent.putExtra("bookingTime", bookingTime);
//                    OxygenCalculateIntent.putExtra("height", height);
//                    OxygenCalculateIntent.putExtra("gender", gender);
//                    OxygenCalculateIntent.putExtra("address", address);
//                    OxygenCalculateIntent.putExtra("targetDistance", targetDistance);
//
//                } else {
//                    OxygenCalculateIntent.putExtra("spo2before", spo2before + 5);
//                    OxygenCalculateIntent.putExtra("name", name);
//                    OxygenCalculateIntent.putExtra("email", email);
//                    OxygenCalculateIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
//                    OxygenCalculateIntent.putExtra("passport", passport);
//                    OxygenCalculateIntent.putExtra("healthCondition", condition);
//                    OxygenCalculateIntent.putExtra("selectedClinician", selectedClinician);
//                    OxygenCalculateIntent.putExtra("password", password);
//                    OxygenCalculateIntent.putExtra("username", username);
//                    OxygenCalculateIntent.putExtra("phoneNumber", phoneNumber);
//                    OxygenCalculateIntent.putExtra("age", age);
//                    OxygenCalculateIntent.putExtra("bookingDate", bookingDate);
//                    OxygenCalculateIntent.putExtra("bookingTime", bookingTime);
//                    OxygenCalculateIntent.putExtra("height", height);
//                    OxygenCalculateIntent.putExtra("gender", gender);
//                    OxygenCalculateIntent.putExtra("address", address);
//                    OxygenCalculateIntent.putExtra("targetDistance", targetDistance);
//                    startActivity(OxygenCalculateIntent);
//                    finish();
//                }


            }

            if (RedAvg != 0) {
                ProgP = inc++ / 34;
                runOnUiThread(()->{
                    ProgO2.setProgress(ProgP);
                });
            }
            processing.set(false);
        }
        // Convert list of Doubles to comma-separated string
        private String listToString(ArrayList<Double> list) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < list.size(); i++) {
                sb.append(list.get(i));
                if (i < list.size() - 1) {
                    sb.append(","); // delimiter
                }
            }
            return sb.toString();
        }

        // Reset all measurement data
//        private void resetMeasurementData() {
//            resetAll = false;
//            // Reset timer
//            startTime = System.currentTimeMillis();
//
//            // Reset counters
//            counter = 0;
//            inc = 0;
//            ProgP = 0;
//
//            // Reset progress bar on UI thread
//            runOnUiThread(() -> {
//                ProgO2.setProgress(0);
//            });
//
//
//            // Reset sum variables
//            sumred = 0;
//            sumgreen = 0;
//            sumblue = 0;
//
//            // Reset standard deviation variables
//            Stdr = 0;
//            Stdg = 0;
//            Stdb = 0;
//
//            // Clear data arrays
//            RedAvgList.clear();
//            GreenAvgList.clear();
//            BlueAvgList.clear();
//
//            // Reset results
//            spo2after = 0;
//            hrafter = 0;
//            variableR = 0;
//
//            Log.d(TAG,"Measurement data reset - restarting collection");
//        }

        private void saveImageToFile(byte[] dataOff) {
            try {

                if (imagesFolder == null || !imagesFolder.exists()) {
                    Log.e(TAG, "Images folder does not exist.");
                    return;
                }

                //for(int i=0; i<(int)(SamplingFreq);i++){
                // Create a unique filename based on the current timestamp
                String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                String filename = name + "_" + timestamp + "_frame" + String.format("%03d", counter) + ".jpg";

                // Create a File object to represent the image file
                File imageFile = new File(imagesFolder, filename);

                // Create a FileOutputStream to write the image data to the file
                FileOutputStream fileOutputStream = new FileOutputStream(imageFile);

                // Write the image data to the file
                fileOutputStream.write(dataOff);

                // Close the FileOutputStream
                fileOutputStream.close();

                // Optionally, you can broadcast a media scanner intent to make the image file visible in the gallery
                //sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(imageFile)));

                // Log the saved image file path
                //Log.d(TAG, "Saved image: " + imageFile.getAbsolutePath());


            } catch (IOException e) {
                e.printStackTrace();
                Log.e(TAG, "Error saving image: " + e.getMessage());

            }

        }

    };

    private void navigateBackToInstructions() {
        try {
            // Stop processing first
            processing.set(false);

            // Stop and cleanup camera resources completely
            if (camera != null) {
                try {
                    camera.setPreviewCallback(null);
                    camera.stopPreview();
                    camera.release();
                    camera = null;
                } catch (Exception e) {
                    Log.e(TAG, "Error releasing camera: " + e.getMessage());
                }
            }

            // Release wake lock if held
            if (wakeLock != null && wakeLock.isHeld()) {
                try {
                    wakeLock.release();
                } catch (Exception e) {
                    Log.e(TAG, "Error releasing wake lock: " + e.getMessage());
                }
            }

            // Clear all data arrays to free memory
            if (RedAvgList != null) RedAvgList.clear();
            if (GreenAvgList != null) GreenAvgList.clear();
            if (BlueAvgList != null) BlueAvgList.clear();

            // Create intent with FLAG_CLEAR_TOP to prevent multiple instances
            Intent backToInstructionsIntent = new Intent(VitalSignProcessAfter.this, instructionSpo2_after.class);
            backToInstructionsIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

            // Pass all the required data back
            backToInstructionsIntent.putExtra("name", name);
            backToInstructionsIntent.putExtra("email", email);
            backToInstructionsIntent.putExtra("distanceMeasured", distanceMeasured);
            backToInstructionsIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
            backToInstructionsIntent.putExtra("selectedBorgscaleAfter", selectedBorgscaleAfter);
            backToInstructionsIntent.putExtra("spo2before", spo2before);
            backToInstructionsIntent.putExtra("hrbefore", hrbefore);
            backToInstructionsIntent.putExtra("passport", passport);
            backToInstructionsIntent.putExtra("healthCondition", condition);
            backToInstructionsIntent.putExtra("selectedClinician", selectedClinician);
            backToInstructionsIntent.putExtra("password", password);
            backToInstructionsIntent.putExtra("username", username);
            backToInstructionsIntent.putExtra("phoneNumber", phoneNumber);
            backToInstructionsIntent.putExtra("age", age);
            backToInstructionsIntent.putExtra("bookingDate", bookingDate);
            backToInstructionsIntent.putExtra("bookingTime", bookingTime);
            backToInstructionsIntent.putExtra("height", height);
            backToInstructionsIntent.putExtra("weight", weight);
            backToInstructionsIntent.putExtra("gender", gender);
            backToInstructionsIntent.putExtra("address", address);
            backToInstructionsIntent.putExtra("targetDistance", targetDistance);
            backToInstructionsIntent.putExtra("stepCount", stepsTaken);
            backToInstructionsIntent.putExtra("Turn count", turncount);
            backToInstructionsIntent.putExtra("Shared Timestamp", sharedTimestamp);

            // Add error flag and details
            backToInstructionsIntent.putExtra("measurementError", true);
            backToInstructionsIntent.putExtra("errorMessage", "Measurement failed. Please try again.");

            Log.d(TAG, "Navigating back to instructions with cleanup");

            startActivity(backToInstructionsIntent);

            // Finish current activity immediately
            finish();

            // Force garbage collection to clean up resources
            System.gc();

        } catch (Exception e) {
            Log.e(TAG, "Error navigating back to instructions: " + e.getMessage());
            // Emergency finish if navigation fails
            try {
                finish();
            } catch (Exception finishError) {
                Log.e(TAG, "Error finishing activity: " + finishError.getMessage());
            }
        }
    }

    private final SurfaceHolder.Callback surfaceCallback = new SurfaceHolder.Callback() {
        @Override
        public void surfaceCreated(@NonNull SurfaceHolder holder) {
            try {
                camera.setPreviewDisplay(previewHolder);
                camera.setPreviewCallback(previewCallback);
            } catch (Throwable t) {

                Log.d(TAG, "SurfaceCreated: ", t);
            }
        }

        @Override
        public void surfaceChanged(SurfaceHolder holder, int format, int width, int heightcamera) {
            Camera.Parameters parameters = camera.getParameters();
            parameters.setFlashMode(Camera.Parameters.FLASH_MODE_TORCH);
            Camera.Size size = getSmallestPreviewSize(width, heightcamera, parameters);

            if (size != null) {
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

    private Camera.Size getSmallestPreviewSize(int width, int heightcamera, Camera.Parameters parameters) {

        Camera.Size result = null;
        for (Camera.Size size : parameters.getSupportedPreviewSizes()) {
            if (size.width <= width && size.height <= heightcamera) {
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

    @Override
    protected void onDestroy() {
        super.onDestroy();

    }


    public void backButton(View view) {
        super.onBackPressed();
        Intent spo2Intent = new Intent(VitalSignProcessAfter.this, instructionsmeasurement.class);
        spo2Intent.putExtra("name", name);
        spo2Intent.putExtra("email", email);
        spo2Intent.putExtra("passport", passport);
        spo2Intent.putExtra("healthCondition", condition);
        spo2Intent.putExtra("selectedClinician", selectedClinician);
        spo2Intent.putExtra("password", password);
        spo2Intent.putExtra("username", username);
        spo2Intent.putExtra("phoneNumber", phoneNumber);
        spo2Intent.putExtra("age", age);
        spo2Intent.putExtra("bookingDate", bookingDate);
        spo2Intent.putExtra("bookingTime", bookingTime);
        spo2Intent.putExtra("height", height);
        spo2Intent.putExtra("weight", weight);
        spo2Intent.putExtra("gender", gender);
        spo2Intent.putExtra("address", address);
        spo2Intent.putExtra("targetDistance", targetDistance);
        spo2Intent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created
        startActivity(spo2Intent);
        finish();
    }

    void storeFile1(Context context, ArrayList<Double> arrayList) {

        // Requesting Permission to access External Storage

        ActivityCompat.requestPermissions(this, new String[]{String.valueOf(Manifest.permission.READ_EXTERNAL_STORAGE)}, EXTERNAL_STORAGE_PERMISSION_CODE);

        String Date2 = new SimpleDateFormat("MM_dd_yyyy_HH_mm_ss", Locale.getDefault()).format(new Date());
        // Storing the data in file
        File file = new File(vitalSignDirectory, "CREDfile" + "_" + Date2 + "_"+spo2after+"_"+hrafter+"_"+displaytime+"s_"+variableR+".txt");

        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"))) {
            for (Double line : arrayList) {
                writer.println(line);
            }
        } catch (IOException e) {

            Toast.makeText(context, "Error saving red", Toast.LENGTH_SHORT).show();
        }

    }

    //@RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    void storeFile2(Context context, ArrayList<Double> arrayList2) {

        // Requesting Permission to access External Storage

        ActivityCompat.requestPermissions(this, new String[]{String.valueOf(Manifest.permission.READ_EXTERNAL_STORAGE)}, EXTERNAL_STORAGE_PERMISSION_CODE);

        File folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);

        String Date3 = new SimpleDateFormat("MM_dd_yyyy_HH_mm_ss", Locale.getDefault()).format(new Date());

        // Storing the data in file
        File file = new File(vitalSignDirectory, "BLUEfile"+ "_" + Date3 + ".txt");

        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"))) {
            for (Double line : arrayList2) {
                writer.println(line);
            }
        } catch (IOException e) {

            Toast.makeText(context, "Error saving blue", Toast.LENGTH_SHORT).show();
        }

//        try {
//            FileOutputStream fileOutputStream = new FileOutputStream(file);
//            ObjectOutputStream out = new ObjectOutputStream(fileOutputStream);
//            out.writeObject(arrayList);
//            out.close();
//            fileOutputStream.close();
//
//            Toast.makeText(context, "sb ho gaya...", Toast.LENGTH_SHORT).show();
//        } catch (IOException e) {
//            e.printStackTrace();
//            Toast.makeText(context, "kuch nahi hua...", Toast.LENGTH_SHORT).show();
//        }
    }

    //@RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    void storeFile3(Context context, ArrayList<Double> arrayList) {

        // Requesting Permission to access External Storage

        ActivityCompat.requestPermissions(this, new String[]{String.valueOf(Manifest.permission.READ_EXTERNAL_STORAGE)}, EXTERNAL_STORAGE_PERMISSION_CODE);

        File folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);



        String Date4 = new SimpleDateFormat("MM_dd_yyyy_HH_mm_ss", Locale.getDefault()).format(new Date());
        // Storing the data in file
        File file = new File(vitalSignDirectory, "GREENfile" + "_" + Date4 + ".txt");

        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"))) {
            for (Double line : arrayList) {
                writer.println(line);
            }
        } catch (IOException e) {

            Toast.makeText(context, "Error saving green", Toast.LENGTH_SHORT).show();
        }



    }

}


