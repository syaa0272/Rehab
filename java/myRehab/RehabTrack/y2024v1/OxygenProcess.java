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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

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

public class OxygenProcess extends AppCompatActivity {

    public float displaytimebf;
    private String Date2;
    private String Date3;
    private String Date4;
    public File imagesFolderbf;

    DateFormat dfbf = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
    java.util.Date todaybf = Calendar.getInstance().getTime();

    private static final int EXTERNAL_STORAGE_PERMISSION_CODE = 0;


    String name = "";
    String email = "";
    String selectedBorgscaleB4 = "";
    String phoneNumber = "";
    String passport = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", targetDistance ="";
    String bookingDate = "", selectedClinician = "", address = "", gender = "", condition = "", bookingMethod ="", bookingTime ="";
    String sharedTimestamp; // TODO-IJN: Shared timestamp patient data collection is created


    private static final String TAG = "OxygenMeasure";
    private static final AtomicBoolean processing = new AtomicBoolean(false);
    private Camera camera = null;
    private static SurfaceHolder previewHolder = null;
    private SurfaceView preview = null;
    private static WakeLock wakeLock = null;

    private Toast mainToast;

    private ProgressBar ProgO2;
    public int ProgP = 0;
    public int inc = 0;

    private static long startTime = 0;
    private double SamplingFreq;
    private static final double RedBlueRatio = 0;
    double Stdr = 0;
    double Stdg = 0;
    double Stdb = 0;
    double sumred = 0;
    double sumgreen = 0;
    double sumblue = 0;
    public int spo2before = 0;
    public int hrbefore;
    public float variableRbf;

    public ArrayList<Double> RedAvgListbf = new ArrayList<>();
    public ArrayList<Double> GreenAvgListbf = new ArrayList<>();
    public ArrayList<Double> BlueAvgListbf = new ArrayList<>();
    public int counterbf = 0;

    @Override
    //initialise 'SurfaceView' and 'ProgressBar' and set activity layout
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_oxygen_process);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());

       // progressBar = findViewById(R.id.progressBar);

        preview = findViewById(R.id.preview2);
        previewHolder = preview.getHolder();
        previewHolder.addCallback(surfaceCallback);
        previewHolder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);

        ProgO2 = findViewById(R.id.PB2);
        ProgO2.setProgress(0);

        Date2 = dfbf.format(todaybf);
        Date3 = dfbf.format(todaybf);
        Date4 = dfbf.format(todaybf);

        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        //wakeLock = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK, "NOTDIMSCREEN");
        wakeLock = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK, "myapp:notdimscreen");

        createFolderInDownloadDirectory();

        // Getting user information passed from instructionmeasurement.java
        Intent o2processintent = getIntent();

        name = o2processintent.getStringExtra("name");
        email = o2processintent.getStringExtra("email");
        selectedBorgscaleB4 = o2processintent.getStringExtra("selectedBorgscaleB4");
        phoneNumber = o2processintent.getStringExtra("phoneNumber");
        passport = o2processintent.getStringExtra("passport");
        weight = o2processintent.getStringExtra("weight");
        height = o2processintent.getStringExtra("height");
        age = o2processintent.getStringExtra("age");
        username = o2processintent.getStringExtra("username");
        password = o2processintent.getStringExtra("password");
        address = o2processintent.getStringExtra("address");
        gender = o2processintent.getStringExtra("gender");
        selectedClinician = o2processintent.getStringExtra("selectedClinician");
        bookingMethod = o2processintent.getStringExtra("consultationMethod");
        condition = o2processintent.getStringExtra("healthCondition");
        bookingDate  = o2processintent.getStringExtra("bookingDate");
        bookingTime  = o2processintent.getStringExtra("bookingTime");
        targetDistance = o2processintent.getStringExtra("targetDistance");
        sharedTimestamp = o2processintent.getStringExtra("Shared Timestamp"); // TODO-IJN: Shared timestamp patient data collection is created


        Log.d("MEASURING SPO2", "Name: " + name);
        Log.d("MEASURING SPO2", "Email: " + email);
        Log.d("MEASURING SPO2", "Username: " + username);
        Log.d("MEASURING SPO2", "Password: " + password);
        Log.d("MEASURING SPO2", "Passport: " + passport);
        Log.d("MEASURING SPO2", "weight: " + weight);
        Log.d("MEASURING SPO2", "height: " + height);
        Log.d("MEASURING SPO2", "bookingDate: " + bookingDate);
        Log.d("MEASURING SPO2", "selectedClinician: " + selectedClinician);
        Log.d("MEASURING SPO2", "Address: " + address );
        Log.d("MEASURING SPO2", "Gender: " + gender );
        Log.d("MEASURING SPO2", "Age: " + age );
        Log.d("MEASURING SPO2", "targetdistance: " + targetDistance );
        Log.d("MEASURING SPO2", "selectedBorgscaleB4: " + selectedBorgscaleB4 );
        Log.d("MEASURING SPO2", "Shared Timestamp " + sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

    }
    private void createFolderInDownloadDirectory() {
        try {
            // Get the Download directory
            File downloadDirectory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);

            // Check if the directory exists or create it
            if (!downloadDirectory.exists()) {
                if (!downloadDirectory.mkdirs()) {
                    Log.e(TAG, "Failed to create Download directory: " + downloadDirectory.getAbsolutePath());
                    return;
                }
            }

            // Create a unique folder name based on the current timestamp
            String folderTimestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String folderName = "offline_" + folderTimestamp;

            // Create a File object to represent the folder in the Download directory
            imagesFolderbf = new File(downloadDirectory, folderName);
            if (!imagesFolderbf.exists()) {
                if (!imagesFolderbf.mkdirs()) {
                    Log.e(TAG, "Failed to create folder: " + imagesFolderbf.getAbsolutePath());
                } else {
                    Log.d(TAG, "Folder created: " + imagesFolderbf.getAbsolutePath());
                }
            } else {
                Log.d(TAG, "Folder already exists: " + imagesFolderbf.getAbsolutePath());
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
        //try {
        wakeLock.release();
        camera.setPreviewCallback(null);
        camera.stopPreview();
        camera.release();
        camera = null;
        // } catch (Exception e) {

        //}
    }


    //private final Camera.PreviewCallback previewCallback = new Camera.PreviewCallback() {
    private final PreviewCallback previewCallback = new PreviewCallback() {
        @Override
        // Is called for each preview frame received from the camera. It first checks if the data parameter is null and throws a NullPointerException if it is.
        // It then gets the preview size from the camera parameters and throws a NullPointerException if it is null.
        public void onPreviewFrame(byte[] data, Camera cam) {
            if (data == null) {
                throw new NullPointerException("OxygenProcess: Frame data is NULL!");
            }
            Camera.Size size = cam.getParameters().getPreviewSize();
            if (size == null) throw new NullPointerException();
            if (!processing.compareAndSet(false, true)) return;

            int width = size.width;
            int heightcamera = size.height;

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
            double RedAvgbf;
            double GreenAvgbf;
            double BlueAvgbf;

            // returns the average intensity of either the red or blue color channel
            // The sumred and sumblue variables are updated with the current averages, and the averages are added to RedAvgList and BlueAvgList.
            // The counter variable is incremented.
            RedAvgbf = ImageProcessing.colordecoderRGB(data.clone(), heightcamera, width, 1);
            sumred = sumred + RedAvgbf;
            GreenAvgbf = ImageProcessing.colordecoderRGB(data.clone(), heightcamera, width, 2);
            sumgreen =  sumgreen + GreenAvgbf;
            BlueAvgbf = ImageProcessing.colordecoderRGB(data.clone(),heightcamera, width, 3);
            sumblue = sumblue + BlueAvgbf;

//            final boolean[] isAlertDialogShown = {false};
//
//            // Check if the current red average is less than 150
//            if (RedAvgbf < 150 && !isAlertDialogShown[0]) {
//                // Display an alert box to guide the user to place his finger on the camera lens
//                AlertDialog alertDialog = new AlertDialog.Builder(OxygenProcess.this)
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
//            }

            RedAvgListbf.add(RedAvgbf);
            GreenAvgListbf.add(GreenAvgbf);
            BlueAvgListbf.add(BlueAvgbf);
            ++counterbf;

            if (RedAvgbf < 150) {
                inc = 0;
                ProgP = inc;
                ProgO2.setProgress(ProgP);
                processing.set(false);
            }

             //Declare a boolean flag to track if the dialog has been shown
            final boolean[] isAlertDialogShown = {false};

            // Check if the current red average is less than 150
            if (RedAvgbf < 130 && !isAlertDialogShown[0]) {
                runOnUiThread(()->{
                    AlertDialog alertDialog = new AlertDialog.Builder(OxygenProcess.this)
                            .setTitle("Place your finger on the camera lens")
                            .setMessage("Please make sure your finger is covering the camera lens completely.")
                            .setPositiveButton(android.R.string.ok, null)
                            .setIcon(android.R.drawable.ic_dialog_alert)
                            .show();

                    new Handler().postDelayed(() -> {
                        alertDialog.dismiss();
                        isAlertDialogShown[0] = false;
                    }, 2000);
//                    // Display an alert box to guide the user to place his finger on the camera lens
//                    AlertDialog alertDialog = new AlertDialog.Builder(OxygenProcess.this)
//                            .setTitle("Place your finger on the camera lens")
//                            .setMessage("Please make sure your finger is covering the camera lens completely.")
//                            .setPositiveButton(android.R.string.ok, null)
//                            .setIcon(android.R.drawable.ic_dialog_alert)
//                            .show();
//
//                    // Set the flag to true to indicate that the dialog has been shown
//                    isAlertDialogShown[0] = true;
//
//                    // Dismiss the dialog after a delay of 2 seconds
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            alertDialog.dismiss();
//                            isAlertDialogShown[0] = false; // Reset the flag after dismissing the dialog
//                        }
//                    }, 2000); // Adjust the delay time as needed
                });
                isAlertDialogShown[0] = true;
            }

            if (counterbf < 750) {
                Log.w("OxygenProcess", "Not enough samples to calculate SPO2 yet: counterbf = " + counterbf);
            }


            long endTime = System.currentTimeMillis();
            double totalTimeInSecs = (endTime - startTime) / 1000d;
            if (counterbf == 750) {
                Log.d("OxygenProcess", "Starting calculation: counterbf = " + counterbf);
                displaytimebf = (float) totalTimeInSecs;
                startTime = System.currentTimeMillis();
                SamplingFreq = (counterbf / totalTimeInSecs); // the number of frames received divided by the total time elapsed

                storeFile2(getApplicationContext(), BlueAvgListbf);
                storeFile3(getApplicationContext(),GreenAvgListbf);

                Double[] Red = RedAvgListbf.toArray(new Double[RedAvgListbf.size()]);
                Double[] Green = GreenAvgListbf.toArray(new Double[GreenAvgListbf.size()]);
                Double[] Blue = BlueAvgListbf.toArray(new Double[BlueAvgListbf.size()]);


                double HRFreq = Fft.FFT(Red, counterbf, SamplingFreq);
                double bpmoldbefore = (int) ceil(HRFreq * 60);
                hrbefore = (int) bpmoldbefore;

                double meanr = sumred / counterbf;
                double meang = sumgreen / counterbf;
                double meanb = sumblue / counterbf;

                //calculate mean and variance
                for (int i = 0; i < counterbf - 1; i++) {
                    Double bufferg = Green[i];
                    Stdg = Stdg + ((bufferg - meang) * (bufferg - meang));

                    Double bufferr = Red[i];
                    Stdr = Stdr + ((bufferr - meanr) * (bufferr - meanr));

                }
                if (counterbf <= 1) {
                    Log.e("OxygenProcess", "Error: counterbf too small for variance calculation (" + counterbf + ")");
                    processing.set(false);
                    return;
                }

                double varr = sqrt(Stdr / (counterbf - 1));
                double varg = sqrt(Stdg / (counterbf - 1));
                double R = (varr / meanr) / (varg / meang); //the ratio of the variance of the red averages to the mean of the red averages divided by the variance of the blue averages to the mean of the blue averages
                variableRbf = (float) R;
                //double spo2 = 100 - 5 * R;
                //spo2before = (int) (spo2); //result is stored in spo2before

                Log.d("OxygenProcess", "meanr=" + meanr + ", meang=" + meang + ", meanb=" + meanb);
                Log.d("OxygenProcess", "varr=" + varr + ", varg=" + varg);
                Log.d("OxygenProcess", "R=" + R);

                if (meanr > 210.3){
                    double spo2 = 100 - 5 * R;
                    spo2before = (int) (spo2);
                }else{
                    if(meanb <= 47.1){
                        if (meanr > 193.6){
                            if (meanr <=201.7){
                                double spo2 = 97 - 16 * R;
                                spo2before = (int) (spo2);
                            }else {
                                double spo2;
                                if(meanr> 204.2){
                                    spo2 = 97 - 16 * R;
                                }else{
                                    spo2 = 100 - 5 * R;
                                }
                                spo2before = (int) (spo2);
                            }
                        }else{
                            if (meanr >186.3){
                                double spo2 = 100 - 5 * R;
                                spo2before = (int) (spo2);
                            }else{
                                if (meanr >170.3){
                                    double spo2 = 97- 16 * R;
                                    spo2before = (int) (spo2);
                                }else{
                                    double spo2 = 100 - 5 * R;
                                    spo2before = (int) (spo2);
                                }
                            }
                        }
                    }else {
                        if(meanb >57.5){
                            double spo2 = 100 - 5 * R;
                            spo2before = (int) (spo2);

                        }else{
                            if(meang > 9.1){
                                double spo2 = 97 - 16 * R;
                                spo2before = (int) (spo2);
                            }else{
                                if (meanr <=186.5){
                                    double spo2 = 100 - 5 * R;
                                    spo2before = (int) (spo2);
                                }else {
                                    double spo2 = 90 - 76 * R;
                                    spo2before = (int) (spo2);
                                }
                            }
                        }
                    }

                }
                Log.d("OxygenProcess", "SPO2 calculated: " + spo2before);


                storeFile1(getApplicationContext(), RedAvgListbf);

                if ((spo2before < 50 || spo2before > 100) || (hrbefore < 45 || hrbefore > 180)) {
                    inc = 0;
                    ProgP = inc;
                    ProgO2.setProgress(ProgP);
                    //mainToast = Toast.makeText(getApplicationContext(), "Measurement Failure", Toast.LENGTH_SHORT);
                    //mainToast.show();
                    startTime = System.currentTimeMillis();
                    counterbf = 0;
                    processing.set(false);
                    return;
                }
            }

            if (spo2before != 0 && hrbefore !=0) {
                Intent OxygenCalculateIntent = new Intent(OxygenProcess.this, OxygenCalculate.class);

                //send data to oxygencalculate.class
                OxygenCalculateIntent.putExtra("name", name);
                OxygenCalculateIntent.putExtra("email", email);
                OxygenCalculateIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
                OxygenCalculateIntent.putExtra("passport", passport);
                OxygenCalculateIntent.putExtra("healthCondition", condition);
                OxygenCalculateIntent.putExtra("selectedClinician", selectedClinician);
                OxygenCalculateIntent.putExtra("password", password);
                OxygenCalculateIntent.putExtra("username", username);
                OxygenCalculateIntent.putExtra("phoneNumber", phoneNumber);
                OxygenCalculateIntent.putExtra("age", age);
                OxygenCalculateIntent.putExtra("bookingDate", bookingDate);
                OxygenCalculateIntent.putExtra("bookingTime", bookingTime);
                OxygenCalculateIntent.putExtra("height", height);
                OxygenCalculateIntent.putExtra("weight", weight);
                OxygenCalculateIntent.putExtra("gender", gender);
                OxygenCalculateIntent.putExtra("address", address);
                OxygenCalculateIntent.putExtra("targetDistance", targetDistance);
                OxygenCalculateIntent.putExtra("spo2before", spo2before);
                OxygenCalculateIntent.putExtra("hrbefore",hrbefore);

                OxygenCalculateIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

                startActivity(OxygenCalculateIntent);
                finish();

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

            if (RedAvgbf != 0) {
                ProgP = inc++ / 34;
                runOnUiThread(()->{
                    ProgO2.setProgress(ProgP);
                });
            }
            processing.set(false);
        }

        private void saveImageToFile(byte[] dataOff) {
            try {


                if (imagesFolderbf == null || !imagesFolderbf.exists()) {
                    Log.e(TAG, "Images folder does not exist.");
                    return;
                }

                //for(int i=0; i<(int)(SamplingFreq);i++){
                // Create a unique filename based on the current timestamp
                String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                String filename = "image_" + timestamp +".jpg";

                // Create a File object to represent the image file
                File imageFile = new File(imagesFolderbf, filename);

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
                Log.d(TAG, "Using width=" + size.width + " heightcamera=" + size.height);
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

    public void backButton(View view) {
        super.onBackPressed();
        Intent spo2Intent = new Intent(OxygenProcess.this, instructionsmeasurement.class);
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

        File folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);



        String Date2 = new SimpleDateFormat("MM_dd_yyyy_HH_mm_ss", Locale.getDefault()).format(new Date());
        // Storing the data in file
        File file = new File(folder, "CREDfile" + "_" + Date2 + "_"+spo2before+"_"+hrbefore+"_"+displaytimebf+"_"+variableRbf+".txt");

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
        File file = new File(folder, "BLUEfile"+ "_" + Date3 + ".txt");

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
        File file = new File(folder, "GREENfile" + "_" + Date4 + ".txt");

        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"))) {
            for (Double line : arrayList) {
                writer.println(line);
            }
        } catch (IOException e) {

            Toast.makeText(context, "Error saving green", Toast.LENGTH_SHORT).show();
        }



    }

}


