package myRehab.RehabTrack.y2024v1;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;

public class PermissionHelper {

    // Method to handle the result of permission requests
    public static void handlePermissionResult(int requestCode, int[] grantResults, Activity activity) {
        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // If permission is granted, proceed with the call
                proceedWithCall(activity);
            } else {
                // If permission is denied, show a message to the user
                Toast.makeText(activity, "Permission denied! Cannot make the call.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Method to request permission for making calls
    public static void requestCallPermission(Activity activity) {
        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.CALL_PHONE}, 1);
        } else {
            proceedWithCall(activity); // If permission is already granted
        }
    }

    // Proceed with making the call (if permission is granted)
    public static void proceedWithCall(Activity activity) {
        // Logic to initiate the emergency call
        Toast.makeText(activity, "Permission granted! Proceeding with call.", Toast.LENGTH_SHORT).show();
        // Here, you can perform the call-related action (start the intent, etc.)
    }
}
