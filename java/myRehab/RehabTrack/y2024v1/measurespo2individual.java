package myRehab.RehabTrack.y2024v1;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import static java.lang.Math.ceil;
import static java.lang.Math.sqrt;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.hardware.Camera;
import android.hardware.Camera.PreviewCallback;
import android.os.Bundle;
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
import androidx.appcompat.app.AppCompatActivity;

import myRehab.RehabTrack.y2024v1.Math.Fft;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import android.os.Bundle;

public class measurespo2individual extends AppCompatActivity {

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
    private static final String TAG = "OxygenMeasure";
    // object
    private static final AtomicBoolean processing = new AtomicBoolean(false);
    //is the camera a variable
    private Camera camera = null;
    private static SurfaceHolder previewHolder = null;
    // SurfaceView - to present a live camera preview to the user
    private SurfaceView preview = null;
    private static WakeLock wakeLock = null;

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
    public int spo2ind;
    // arraylist - resizable array
    public ArrayList<Double> RedAvgList = new ArrayList<Double>();
    public ArrayList<Double> GreenAvgList = new ArrayList<Double>();
    public ArrayList<Double> BlueAvgList = new ArrayList<>();
    public int counter = 0;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // show the layout design
        setContentView(R.layout.activity_measurespo2individual);
        //set full screen
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        preview = findViewById(R.id.preview);

        //Todo: offline
        previewHolder = preview.getHolder();
        //where the surface callback be defined
        //interface SurfaceHolder.Callback - to receive information about changes to surface
        previewHolder.addCallback(surfaceCallback);
        previewHolder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);

        ProgO2 = findViewById(R.id.O2PB);
        ProgO2.setProgress(0);

        // is the pm a variable
        // POWER_SERVICE - to control power management, including Wakelock
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        //wakeLock = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK, "NOTDIMSCREEN");
        //can see description of newWakeLock
        wakeLock = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK, "myapp:notdimscreen");

        //intent is used to pass data in same application or different application
        Intent instrucspo2indIntent = getIntent();
        name = instrucspo2indIntent.getStringExtra("name");
        email = instrucspo2indIntent.getStringExtra("email");
        phoneNumber = instrucspo2indIntent.getStringExtra("phoneNumber");
        passport = instrucspo2indIntent.getStringExtra("passport");
        weight = instrucspo2indIntent.getStringExtra("weight");
        height = instrucspo2indIntent.getStringExtra("height");
        age = instrucspo2indIntent.getStringExtra("age");
        username = instrucspo2indIntent.getStringExtra("username");
        password = instrucspo2indIntent.getStringExtra("password");
        address = instrucspo2indIntent.getStringExtra("address");
        gender = instrucspo2indIntent.getStringExtra("gender");
        selectedClinician = instrucspo2indIntent.getStringExtra("selectedClinician");
        bookingMethod = instrucspo2indIntent.getStringExtra("consultationMethod");
        condition = instrucspo2indIntent.getStringExtra("healthCondition");
        bookingDate  = instrucspo2indIntent.getStringExtra("bookingDate");
        bookingTime  = instrucspo2indIntent.getStringExtra("bookingTime");
        targetDistance = instrucspo2indIntent.getStringExtra("targetDistance");

        Log.d("SPO2 IND MEASURING", "Username: " + username); // debug??
        Log.d("SPO2 IND MEASURING", "Password: " + password);
        Log.d("SPO2 IND MEASURING", "phoneNumber: " + phoneNumber);
        Log.d("SPO2 IND MEASURING", "Passport: " + passport);
        Log.d("SPO2 IND MEASURING", "weight: " + weight);
        Log.d("SPO2 IND MEASURING", "Height: " + height);
        Log.d("SPO2 IND MEASURING", "bookingDate: " + bookingDate);
        Log.d("SPO2 IND MEASURING", "bookingTime: " + bookingTime);
        Log.d("SPO2 IND MEASURING", "selectedClinician: " + selectedClinician);
        Log.d("SPO2 IND MEASURING", "Address: " + address );
        Log.d("SPO2 IND MEASURING", "Gender: " + gender );
        Log.d("SPO2 IND MEASURING", "Age: " + age );
        Log.d("SPO2 IND MEASURING", "targetdistance: " + targetDistance );
        Log.d("SPO2 IND MEASURING", "Name: " + name);
        Log.d("SPO2 IND MEASURING", "Email: " + email);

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
    private final PreviewCallback previewCallback = new PreviewCallback() {
       //Todo: most probably offline
        @Override
        // Is called for each preview frame received from the camera. It first checks if the data parameter is null and throws a NullPointerException if it is.
        // It then gets the preview size from the camera parameters and throws a NullPointerException if it is null.
       // https://developer.android.com/reference/android/hardware/Camera.PreviewCallback#onPreviewFrame(byte[],%20android.hardware.Camera)
        public void onPreviewFrame(byte[] data, Camera cam) {
            if (data == null) throw new NullPointerException();
            //Camera.Size - Image size (width and height dimensions).
            //see definition of getParameters and getPreviewSize
            Camera.Size size = cam.getParameters().getPreviewSize();
            if (size == null) throw new NullPointerException();
            // processing (object) - from atomic boolean class
            // see compareAndSet meaning
            //btw what thus this mean, which condition need to return?
            // From internet, returns a boolean value which gives us an idea if the update was done or not.
            if (!processing.compareAndSet(false, true)) return;

            int width = size.width;
            int height = size.height;
            double RedAvg = 0;
            double GreenAvg;
            double BlueAvg;


            // returns the average intensity of either the red or green color channel
            // The sumred and sumbgreen variables are updated with the current averages, and the averages are added to RedAvgList and GreenAvgList.
            // The counter variable is incremented.

            double RedAvgCheck = ImageProcessing.colordecoderRGB(data.clone(), height, width, 1);


            final boolean[] isAlertDialogShown = {false};

//            if (RedAvgCheck < 150 && !isAlertDialogShown[0]) {
//                // Display an alert box to guide the user to place his finger on the camera lens
//                AlertDialog alertDialog = new AlertDialog.Builder(measurespo2individual.this)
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
//            } else {

                RedAvg = ImageProcessing.colordecoderRGB(data.clone(), height, width, 1);
                sumred = sumred + RedAvg;
                System.out.println("Red value is " + RedAvg);
                GreenAvg = ImageProcessing.colordecoderRGB(data.clone(), height, width, 3);
                sumgreen = sumgreen + GreenAvg;
                BlueAvg = ImageProcessing.colordecoderRGB(data.clone(), height, width, 2);
                sumblue = sumblue + BlueAvg;
                RedAvgList.add(RedAvg); //arraylist
                GreenAvgList.add(GreenAvg);
                //initially, counter = 0
                ++counter;

                // Declare a boolean flag to track if the dialog has been shown, and set it as false
                //final boolean[] isAlertDialogShown = {false};

                //Todo: can change here to detect low spo2?
                // Check if the current red average is less than 150
            if (RedAvg < 130 && !isAlertDialogShown[0]) {
                // Display an alert box to guide the user to place his finger on the camera lens
                AlertDialog alertDialog = new AlertDialog.Builder(measurespo2individual.this)
                        .setTitle("Place your finger on the camera lens")
                        .setMessage("Please make sure your finger is covering the camera lens completely.")
                        .setPositiveButton(android.R.string.ok, null)
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .show();

                // Set the flag to true to indicate that the dialog has been shown
                isAlertDialogShown[0] = true;

                // Dismiss the dialog after a delay of 2 seconds
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        alertDialog.dismiss();
                        isAlertDialogShown[0] = false; // Reset the flag after dismissing the dialog
                    }
                }, 2000); // Adjust the delay time as needed
            }

                if (RedAvg < 150) {
                    inc = 0;
                    ProgP = inc;
                    ProgO2.setProgress(ProgP);
                    processing.set(false);
                }

                long endTime = System.currentTimeMillis();
                double totalTimeInSecs = (endTime - startTime) / 1000d;
                //can edit
                if (counter == 750) {
                    startTime = System.currentTimeMillis();
                    SamplingFreq = (counter / totalTimeInSecs); // the number of frames received divided by the total time elapsed
                    Double[] Red = RedAvgList.toArray(new Double[RedAvgList.size()]);
                    Double[] Green = GreenAvgList.toArray(new Double[GreenAvgList.size()]);

                    double HRFreq = Fft.FFT(Red, counter, SamplingFreq);
                    //Todo: HR
                    double bpm = (int) ceil(HRFreq * 60);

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

                    double varr = sqrt(Stdr / (counter - 1));
                    double varg = sqrt(Stdg / (counter - 1));
                    double R = (varr / meanr) / (varg / meang); //the ratio of the variance of the red averages to the mean of the red averages divided by the variance of the blue averages to the mean of the blue averages
                    //double spo2 = 100 - 5 * R;
                    //spo2ind = (int) (spo2); //result is stored in o2

                    if (meanr > 210.3) {
                        double spo2 = 100 - 5 * R;
                        spo2ind = (int) (spo2);
                    } else {
                        if (meanb <= 47.1) {
                            if (meanr > 193.6) {
                                if (meanr <= 201.7) {
                                    double spo2 = 97 - 16 * R;
                                    spo2ind = (int) (spo2);
                                } else {
                                    double spo2;
                                    if (meanr > 204.2) {
                                        spo2 = 97 - 16 * R;
                                    } else {
                                        spo2 = 100 - 5 * R;
                                    }
                                    spo2ind = (int) (spo2);
                                }
                            } else {
                                if (meanr > 186.3) {
                                    double spo2 = 100 - 5 * R;
                                    spo2ind = (int) (spo2);
                                } else {
                                    if (meanr > 170.3) {
                                        double spo2 = 97 - 16 * R;
                                        spo2ind = (int) (spo2);
                                    } else {
                                        double spo2 = 100 - 5 * R;
                                        spo2ind = (int) (spo2);
                                    }
                                }
                            }
                        } else {
                            if (meanb > 57.5) {
                                double spo2 = 100 - 5 * R;
                                spo2ind = (int) (spo2);

                            } else {
                                if (meang > 9.1) {
                                    double spo2 = 97 - 16 * R;
                                    spo2ind = (int) (spo2);
                                } else {
                                    if (meanr <= 186.5) {
                                        double spo2 = 100 - 5 * R;
                                        spo2ind = (int) (spo2);
                                    } else {
                                        double spo2 = 90 - 76 * R;
                                        spo2ind = (int) (spo2);
                                    }
                                }
                            }
                        }

                    }


                    //Todo: can edit
                    // to restart the measurement for abnormal value
                    if ((spo2ind < 50) || (spo2ind > 100)) {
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


            if (spo2ind != 0) {

                // to pass the result to spo2resultindividual (next screen)
                Intent measureSpo2indIntent = new Intent(measurespo2individual.this, spo2resultindividual.class);
                //can edit
                //why if and else statement same?

                    // means like pass the value to next activity ?
                    measureSpo2indIntent.putExtra("spo2ind", spo2ind);
                    measureSpo2indIntent.putExtra("name", name);
                    measureSpo2indIntent.putExtra("email", email);
                    measureSpo2indIntent.putExtra("passport", passport);
                    measureSpo2indIntent.putExtra("selectedClinician", selectedClinician);
                    measureSpo2indIntent.putExtra("consultationMethod", bookingMethod);
                    measureSpo2indIntent.putExtra("healthCondition", condition);
                    measureSpo2indIntent.putExtra("selectedClinician", selectedClinician);
                    measureSpo2indIntent.putExtra("password", password);
                    measureSpo2indIntent.putExtra("username", username);
                    measureSpo2indIntent.putExtra("phoneNumber", phoneNumber);
                    measureSpo2indIntent.putExtra("age", age);
                    measureSpo2indIntent.putExtra("bookingDate", bookingDate);
                    measureSpo2indIntent.putExtra("bookingTime", bookingTime);
                    measureSpo2indIntent.putExtra("height", height);
                    measureSpo2indIntent.putExtra("weight", weight);
                    measureSpo2indIntent.putExtra("address", address);
                    measureSpo2indIntent.putExtra("targetDistance", targetDistance);
                    measureSpo2indIntent.putExtra("gender", gender);

                    //via the startActivity() method you can define that the intent should be used to start an activity.
                    // but is the intent new activity
                    //https://www.vogella.com/tutorials/AndroidIntent/article.html#:~:text=For%20example%2C%20via%20the%20startActivity,a%20concept%20known%20as%20task.
                    startActivity(measureSpo2indIntent);
                    finish();



            }
            //can edit
            //what is this section for, is it during the cal process
            if (RedAvg != 0) {
                ProgP = inc++ / 34;
                ProgO2.setProgress(ProgP);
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

        super.onBackPressed(); //press of back key
        // back to previous activity, that is instructionsspo2ind
        Intent measureSpo2Intent = new Intent( measurespo2individual.this, instructionsSpO2ind.class);
        measureSpo2Intent.putExtra("name", name);
        measureSpo2Intent.putExtra("email", email);
        measureSpo2Intent.putExtra("passport", passport);
        measureSpo2Intent.putExtra("selectedClinician", selectedClinician);
        measureSpo2Intent.putExtra("consultationMethod", bookingMethod);
        measureSpo2Intent.putExtra("healthCondition", condition);
        measureSpo2Intent.putExtra("selectedClinician", selectedClinician);
        measureSpo2Intent.putExtra("password", password);
        measureSpo2Intent.putExtra("username", username);
        measureSpo2Intent.putExtra("phoneNumber", phoneNumber);
        measureSpo2Intent.putExtra("age", age);
        measureSpo2Intent.putExtra("bookingDate", bookingDate);
        measureSpo2Intent.putExtra("bookingTime", bookingTime);

        measureSpo2Intent.putExtra("weight", weight);
        measureSpo2Intent.putExtra("height", height);
        measureSpo2Intent.putExtra("address", address);
        measureSpo2Intent.putExtra("targetDistance", targetDistance);
        startActivity(measureSpo2Intent);
        finish();
    }

}

