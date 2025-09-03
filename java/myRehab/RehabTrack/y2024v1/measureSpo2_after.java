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

public class measureSpo2_after extends AppCompatActivity {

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

    private static final String TAG = "measureSpo2_after";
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

    public ArrayList<Double> RedAvgList = new ArrayList<Double>();
    public ArrayList<Double> BlueAvgList = new ArrayList<Double>();
    public ArrayList<Double> GreenAvgList = new ArrayList<>();

    public int counter = 0;

    @Override
    //initialise 'SurfaceView' and 'ProgressBar' and set activity layout
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_measure_spo2_after);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        Log.d(TAG, "Current Activity: " +getClass().getSimpleName());

        // progressBar = findViewById(R.id.progressBar);

        preview = findViewById(R.id.preview);
        previewHolder = preview.getHolder();
        previewHolder.addCallback(surfaceCallback);
        previewHolder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);

        ProgO2 = findViewById(R.id.O2PB);
        ProgO2.setProgress(0);

        Date2 = df.format(today);
        Date3 = df.format(today);
        Date4 = df.format(today);

        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        //wakeLock = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK, "NOTDIMSCREEN");
        wakeLock = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK, "myapp:notdimscreen");

        createFolderInDownloadDirectory();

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

        Log.d("Measure Spo2 After", "Username: " + username);
        Log.d("Measure Spo2 After", "Password: " + password);
        Log.d("Measure Spo2 Aftert", "phoneNumber: " + phoneNumber);
        Log.d("Measure Spo2 After", "Passport: " + passport);
        Log.d("Measure Spo2 After", "weight: " + weight);
        Log.d("Measure Spo2 After", "height: " + height);
        Log.d("Measure Spo2 After", "bookingDate: " + bookingDate);
        Log.d("Measure Spo2 After", "bookingTime: " + bookingTime);
        Log.d("Measure Spo2 After", "selectedClinician: " + selectedClinician);
        Log.d("Measure Spo2 After", "Address: " + address );
        Log.d("Measure Spo2 After", "Gender: " + gender );
        Log.d("Measure Spo2 After", "Age: " + age );
        Log.d("Measure Spo2 After", "targetdistance: " + targetDistance );

        Log.d("Measure Spo2 After", "Name: " + name);
        Log.d("Measure Spo2 After", "Email: " + email);
        Log.d("Measure Spo2 After", "Borg scale B4: " + selectedBorgscaleB4);
        Log.d("Measure Spo2 After", "Borg scale After: " + selectedBorgscaleAfter);
        Log.d("Measure Spo2 After", "spo2before: " + spo2before);
        Log.d("Measure Spo2 After", "hrbefore: " + hrbefore);
        Log.d("Measure Spo2 After", "Distance: " + distanceMeasured );
        Log.d("Measure Spo2 After", "Total Steps Taken: " + stepsTaken);
        Log.d("Measure Spo2 After", "Test Conductivity Status: " + testConductivityStatus);
        Log.d("Measure Spo2 After", "Turn count: " + turncount);
        Log.d("Measure Spo2 After", "Shared Timestamp " + sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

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
            imagesFolder = new File(downloadDirectory, folderName);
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
                throw new NullPointerException("measureSpo2_after: Frame data is NULL!");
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
            //Log.d(TAG,"Width Camera: " + width );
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

            // Check if the current red average is less than 150 // TODO: this Red average is < 100 or 130 or 150?
            if (RedAvg < 100 && !isAlertDialogShown[0]) {
                runOnUiThread(()->{
                    AlertDialog alertDialog = new AlertDialog.Builder(measureSpo2_after.this)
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
                Log.w(TAG, "Not enough samples to calculate SPO2 yet: counterbf = " + counter);
            }

            long endTime = System.currentTimeMillis();
            double totalTimeInSecs = (endTime - startTime) / 1000d;
            if (counter ==750) {
                Log.d("measureSpo2_after", "Starting calculation: counter = " + counter);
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
                    Log.e("measureSpo2_after", "Error: counter too small for variance calculation (" + counter + ")");
                    processing.set(false);
                    return;
                }
                double varr = sqrt(Stdr / (counter - 1));
                double varg = sqrt(Stdg / (counter - 1));
                double R = (varr / meanr) / (varg/ meang); //the ratio of the variance of the red averages to the mean of the red averages divided by the variance of the blue averages to the mean of the blue averages
                variableR = (float) R;
                //double spo2 = 100 - 5 * R;
                //spo2before = (int) (spo2); //result is stored in spo2before

                Log.d("measureSpo2_after", "meanr=" + meanr + ", meang=" + meang + ", meanb=" + meanb);
                Log.d("measureSpo2_after", "varr=" + varr + ", varg=" + varg);
                Log.d("measureSpo2_after", "R=" + R);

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
                Log.d("measureSpo2_after", "SPO2 calculated: " + spo2after);

                storeFile1(getApplicationContext(), RedAvgList);

                if ((spo2after < 50 || spo2after > 100) || (hrafter < 45 || hrafter >180)) {
                    inc = 0;
                    ProgP = inc;
                    ProgO2.setProgress(ProgP);
                    //mainToast = Toast.makeText(getApplicationContext(), "Measurement Failure", Toast.LENGTH_SHORT);
                    //mainToast.show();
                    startTime = System.currentTimeMillis();
                    counter = 0;
                    processing.set(false);
                    return;
                }
            }

            if (spo2after != 0 && hrafter != 0) {

                Intent Spo2AfterIntent = new Intent(measureSpo2_after.this, resultSpo2_after.class);
                //send data to resultSpo2_after.class
                Spo2AfterIntent.putExtra("name", name);
                Spo2AfterIntent.putExtra("email", email);
                Spo2AfterIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
                Spo2AfterIntent.putExtra("selectedBorgscaleAfter", selectedBorgscaleAfter);
                Spo2AfterIntent.putExtra("spo2before", spo2before);
                Spo2AfterIntent.putExtra("hrbefore", hrbefore);
                Spo2AfterIntent.putExtra("distanceMeasured", distanceMeasured);
                Spo2AfterIntent.putExtra("Test Conductivity Status", testConductivityStatus);
                Spo2AfterIntent.putExtra("stepCount", stepsTaken);
                Spo2AfterIntent.putExtra("passport", passport);
                Spo2AfterIntent.putExtra("selectedClinician", selectedClinician);
                Spo2AfterIntent.putExtra("consultationMethod", bookingMethod);
                Spo2AfterIntent.putExtra("healthCondition", condition);
                Spo2AfterIntent.putExtra("selectedClinician", selectedClinician);
                Spo2AfterIntent.putExtra("password", password);
                Spo2AfterIntent.putExtra("username", username);
                Spo2AfterIntent.putExtra("phoneNumber", phoneNumber);
                Spo2AfterIntent.putExtra("age", age);
                Spo2AfterIntent.putExtra("bookingDate", bookingDate);
                Spo2AfterIntent.putExtra("bookingTime", bookingTime);

                Spo2AfterIntent.putExtra("weight", weight);
                Spo2AfterIntent.putExtra("height", height);
                Spo2AfterIntent.putExtra("address", address);
                Spo2AfterIntent.putExtra("targetDistance", targetDistance);
                Spo2AfterIntent.putExtra("spo2after", spo2after);
                Spo2AfterIntent.putExtra("hrafter", hrafter);
                Spo2AfterIntent.putExtra("Turn count", turncount);
                Spo2AfterIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created

                startActivity(Spo2AfterIntent);
                finish();

            }

            if (RedAvg != 0) {
                ProgP = inc++ / 34;
                runOnUiThread(()->{
                    ProgO2.setProgress(ProgP);
                });
            }
            processing.set(false);
        }

        private void saveImageToFile(byte[] dataOff) {
            try {


                if (imagesFolder == null || !imagesFolder.exists()) {
                    Log.e(TAG, "Images folder does not exist.");
                    return;
                }

                //for(int i=0; i<(int)(SamplingFreq);i++){
                // Create a unique filename based on the current timestamp
                String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                String filename = "image_" + timestamp +".jpg";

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


    public void backButton(View view) {
        super.onBackPressed();
        Intent InstructionSpo2AfterIntent = new Intent(measureSpo2_after.this, instructionSpo2_after.class);
        InstructionSpo2AfterIntent.putExtra("name", name);
        InstructionSpo2AfterIntent.putExtra("email", email);
        InstructionSpo2AfterIntent.putExtra("selectedBorgscaleB4", selectedBorgscaleB4);
        InstructionSpo2AfterIntent.putExtra("spo2before", spo2before);
        InstructionSpo2AfterIntent.putExtra("hrbefore", hrbefore);
        InstructionSpo2AfterIntent.putExtra("distanceMeasured", distanceMeasured);
        InstructionSpo2AfterIntent.putExtra("Test Conductivity Status", testConductivityStatus);
        InstructionSpo2AfterIntent.putExtra("stepCount", stepsTaken);
        InstructionSpo2AfterIntent.putExtra("passport", passport);
        InstructionSpo2AfterIntent.putExtra("selectedClinician", selectedClinician);
        InstructionSpo2AfterIntent.putExtra("consultationMethod", bookingMethod);
        InstructionSpo2AfterIntent.putExtra("healthCondition", condition);
        InstructionSpo2AfterIntent.putExtra("selectedClinician", selectedClinician);
        InstructionSpo2AfterIntent.putExtra("password", password);
        InstructionSpo2AfterIntent.putExtra("username", username);
        InstructionSpo2AfterIntent.putExtra("phoneNumber", phoneNumber);
        InstructionSpo2AfterIntent.putExtra("age", age);
        InstructionSpo2AfterIntent.putExtra("bookingDate", bookingDate);
        InstructionSpo2AfterIntent.putExtra("bookingTime", bookingTime);
        InstructionSpo2AfterIntent.putExtra("weight", weight);
        InstructionSpo2AfterIntent.putExtra("height", height);
        InstructionSpo2AfterIntent.putExtra("address", address);
        InstructionSpo2AfterIntent.putExtra("targetDistance", targetDistance);
        InstructionSpo2AfterIntent.putExtra("Shared Timestamp", sharedTimestamp); // TODO-IJN: Shared timestamp patient data collection is created
        startActivity(InstructionSpo2AfterIntent);
        finish();
    }

    void storeFile1(Context context, ArrayList<Double> arrayList) {

        // Requesting Permission to access External Storage

        ActivityCompat.requestPermissions(this, new String[]{String.valueOf(Manifest.permission.READ_EXTERNAL_STORAGE)}, EXTERNAL_STORAGE_PERMISSION_CODE);

        File folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);



        String Date2 = new SimpleDateFormat("MM_dd_yyyy_HH_mm_ss", Locale.getDefault()).format(new Date());
        // Storing the data in file
        File file = new File(folder, "CREDfile" + "_" + Date2 + "_"+spo2after+"_"+hrafter+"_"+displaytime+"_"+variableR+".txt");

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




