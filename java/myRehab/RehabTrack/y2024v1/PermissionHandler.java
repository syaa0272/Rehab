package myRehab.RehabTrack.y2024v1;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class PermissionHandler {

    private static final String TAG = "PermissionHandler";

    // Define permission request codes
    public static final int PERMISSION_REQUEST_CODE = 100;

    private final Activity activity;

    public PermissionHandler(Activity activity) {
        this.activity = activity;
    }

    // Method to check and request all necessary permissions
    public void checkAndRequestPermissions() {
        Log.d(TAG, "Checking all necessary permissions...");

        // Check if the necessary permissions are granted
        boolean cameraGranted = ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
        boolean readMediaImagesGranted = ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;
        boolean readMediaVideoGranted = ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED;
        boolean readMediaAudioGranted = ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED;
        boolean fineLocationGranted = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarseLocationGranted = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean callPhoneGranted = ContextCompat.checkSelfPermission(activity, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED;
        boolean readPhoneStateGranted = ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED;
        boolean activityRecognitionGranted = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED;
        boolean bluetoothConnectGranted = ContextCompat.checkSelfPermission(activity, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
        boolean bluetoothScanGranted = ContextCompat.checkSelfPermission(activity, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED;

        // Log permission statuses
        Log.d(TAG, "--- Permission Status ---");
        Log.d(TAG, "Camera: " + cameraGranted);
        Log.d(TAG, "Read Media Images: " + readMediaImagesGranted);
        Log.d(TAG, "Read Media Video: " + readMediaVideoGranted);
        Log.d(TAG, "Read Media Audio: " + readMediaAudioGranted);
        Log.d(TAG, "Fine Location: " + fineLocationGranted);
        Log.d(TAG, "Coarse Location: " + coarseLocationGranted);
        Log.d(TAG, "Call Phone: " + callPhoneGranted);
        Log.d(TAG, "Read Phone State: " + readPhoneStateGranted);
        Log.d(TAG, "Activity Recognition: " + activityRecognitionGranted);
        Log.d(TAG, "Bluetooth Connect: " + bluetoothConnectGranted);
        Log.d(TAG, "Bluetooth Scan: " + bluetoothScanGranted);

        // Build the permissions array for the ones that are not granted
        String[] permissionsToRequest = buildPermissionsArray(
                cameraGranted,
                readMediaImagesGranted,
                readMediaVideoGranted,
                readMediaAudioGranted,
                fineLocationGranted,
                coarseLocationGranted,
                callPhoneGranted,
                readPhoneStateGranted,
                activityRecognitionGranted,
                bluetoothConnectGranted,
                bluetoothScanGranted
        );

        if (permissionsToRequest.length > 0) {
            Log.d(TAG, "Requesting the following permissions:");
            for (String permission : permissionsToRequest) {
                Log.d(TAG, permission);
            }
            ActivityCompat.requestPermissions(activity, permissionsToRequest, PERMISSION_REQUEST_CODE);
        } else {
            Log.d(TAG, "All permissions granted. Proceeding to main functionality...");
            startMainFunctionality();
        }
    }

    // Helper method to dynamically build the permissions array based on what is missing
    private String[] buildPermissionsArray(boolean... permissionsGranted) {
        String[] allPermissions = new String[] {
                Manifest.permission.CAMERA,
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.CALL_PHONE,
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.ACTIVITY_RECOGNITION,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN
        };

        int missingCount = 0;
        for (boolean granted : permissionsGranted) {
            if (!granted) missingCount++;
        }

        String[] missingPermissions = new String[missingCount];
        int index = 0;
        for (int i = 0; i < permissionsGranted.length; i++) {
            if (!permissionsGranted[i]) {
                missingPermissions[index++] = allPermissions[i];
            }
        }
        return missingPermissions;
    }

    // Handle the permission result after user grants or denies permissions
    public void handlePermissionResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        Log.d(TAG, "Processing permission results...");
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                Log.i(TAG, "All requested permissions granted. Proceeding to functionality.");
                startMainFunctionality();
            } else {
                Log.w(TAG, "Some permissions denied. Showing permission required dialog.");
                showPermissionDialog();
            }
        }
    }

    // Show a dialog if the user needs to grant permissions manually
    private void showPermissionDialog() {
        String permissionMessage = "Required permissions are not granted. Please enable them in settings.";

        new AlertDialog.Builder(activity)
                .setTitle("Permission Required")
                .setMessage(permissionMessage)
                .setPositiveButton("OK", (dialog, which) -> openAppSettings())
                .setNegativeButton("Cancel", (dialog, which) -> {
                    Log.d(TAG, "User cancelled permission dialog. Exiting the app.");
                    new AlertDialog.Builder(activity)
                            .setTitle("App Cannot Function")
                            .setMessage("The app cannot function without the required permissions. The app will now exit.")
                            .setPositiveButton("OK", (dialog1, which1) -> activity.finish())
                            .setCancelable(false)
                            .show();
                })
                .show();
    }

    // Open app settings for the user to manually enable permissions
    private void openAppSettings() {
        Log.d(TAG, "Opening app settings for manual permission enabling.");
        activity.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", activity.getPackageName(), null)));
    }

    // Proceed to main functionality once permissions are granted
    private void startMainFunctionality() {
        Log.d(TAG, "Proceeding to main functionality...");
        // Your logic to start the main activity or enable app interaction
    }
}
