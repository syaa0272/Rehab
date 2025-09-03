package myRehab.RehabTrack.y2024v1;

import android.hardware.Sensor;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.util.Log;

public class SensorData {

    private static String logTag = "SensorData";  // Default log tag for debugging/logging

    // Arrays to store sensor data
    private float[] lastAccelerometer = new float[3];  // Holds the latest accelerometer data
    private float[] lastMagnetometer = new float[3];   // Holds the latest magnetometer data
    private float[] rotationMatrix = new float[9];     // Matrix for rotation calculation (used for orientation)
    private float[] orientation = new float[3];        // Orientation values (azimuth, pitch, roll)

    // Flags to track sensor availability and data state
    private boolean lastAccelerometerSet = false;  // Flag to check if accelerometer data is available
    private boolean lastMagnetometerSet = false;   // Flag to check if magnetometer data is available
    private boolean useOrientationAPI = false;     // Flag to check if orientation API is enabled
    private boolean stepCounterAvailable = false;  // Flag for step counter sensor availability

    // Azimuth values (in radians and degrees)
    private float azimuthInRadians = 0;    // Azimuth value in radians
    private float azimuthInDegrees = 0;    // Azimuth value in degrees

    // Default Constructor
    public SensorData() {
        // Arrays for sensor data (accelerometer, magnetometer) are already initialized here
    }

    // Constructor to set custom log tag (for advanced debugging purposes)
    public SensorData(String logTag) {
        SensorData.logTag = logTag;  // Set custom log tag for logging
    }

    // Getter and Setter for Step Counter Availability (whether the sensor is present)
    public boolean isStepCounterAvailable() {
        return stepCounterAvailable;  // Return the current state of the step counter availability
    }

    public void setStepCounterAvailable(boolean stepCounterAvailable) {
        this.stepCounterAvailable = stepCounterAvailable;  // Set the availability of the step counter sensor
    }

    // Getter and Setter methods for storing and retrieving sensor data
    public float[] getLastAccelerometer() {
        return lastAccelerometer;  // Return the latest accelerometer data
    }

    public void setLastAccelerometer(float[] lastAccelerometer) {
        this.lastAccelerometer = lastAccelerometer;  // Store the latest accelerometer data
    }

    public float[] getLastMagnetometer() {
        return lastMagnetometer;  // Return the latest magnetometer data
    }

    public void setLastMagnetometer(float[] lastMagnetometer) {
        this.lastMagnetometer = lastMagnetometer;  // Store the latest magnetometer data
    }

    public float[] getRotationMatrix() {
        return rotationMatrix;  // Return the rotation matrix used for orientation calculations
    }

    public void setRotationMatrix(float[] rotationMatrix) {
        this.rotationMatrix = rotationMatrix;  // Store the rotation matrix
    }

    public float[] getOrientation() {
        return orientation;  // Return the orientation data (azimuth, pitch, roll)
    }

    public void setOrientation(float[] orientation) {
        this.orientation = orientation;  // Store the orientation values
    }

    // Getter and Setter for flags indicating if the sensor data is available
    public boolean isLastAccelerometerSet() {
        return lastAccelerometerSet;  // Return whether the accelerometer data is available
    }

    public void setLastAccelerometerSet(boolean lastAccelerometerSet) {
        this.lastAccelerometerSet = lastAccelerometerSet;  // Set the flag indicating if accelerometer data is available
    }

    public boolean isLastMagnetometerSet() {
        return lastMagnetometerSet;  // Return whether the magnetometer data is available
    }

    public void setLastMagnetometerSet(boolean lastMagnetometerSet) {
        this.lastMagnetometerSet = lastMagnetometerSet;  // Set the flag indicating if magnetometer data is available
    }

    public boolean isUseOrientationAPI() {
        return useOrientationAPI;  // Return whether the orientation API is enabled
    }

    public void setUseOrientationAPI(boolean useOrientationAPI) {
        this.useOrientationAPI = useOrientationAPI;  // Enable or disable the orientation API
    }

    // Process the accelerometer and magnetometer data and calculate orientation (azimuth)
    public void processSensorData(float[] accelerometerData, float[] magnetometerData) {
        // Update the sensor data
        setLastAccelerometer(accelerometerData);  // Store accelerometer data
        setLastMagnetometer(magnetometerData);    // Store magnetometer data

        // If the orientation API is enabled, calculate the orientation (azimuth)
        if (isUseOrientationAPI()) {
            calculateOrientation(accelerometerData, magnetometerData);  // Calculate orientation (azimuth, pitch, roll)
        }
    }

    // Calculate orientation based on accelerometer and magnetometer data
    private void calculateOrientation(float[] accelerometerData, float[] magnetometerData) {
        // Calculate the rotation matrix from accelerometer and magnetometer data
        SensorManager.getRotationMatrix(rotationMatrix, null, accelerometerData, magnetometerData);

        // Calculate the orientation (azimuth, pitch, roll) from the rotation matrix
        SensorManager.getOrientation(rotationMatrix, orientation);

        // Azimuth is stored in orientation[0] in radians
        azimuthInRadians = orientation[0];

        // Convert azimuth from radians to degrees
        azimuthInDegrees = (float) Math.toDegrees(azimuthInRadians);

        // Normalize azimuth to the range [0, 360] degrees
        azimuthInDegrees = (azimuthInDegrees + 360) % 360;

        // Log the calculated orientation for debugging purposes
        logOrientation();
    }

    // Log the orientation data (azimuth, pitch, roll) for debugging purposes
    private void logOrientation() {
        Log.d(logTag, "Orientation: Azimuth=" + azimuthInDegrees + " Pitch=" + orientation[1] + " Roll=" + orientation[2]);
    }

    // Update sensor status based on the availability of data from accelerometer and magnetometer
    public void updateSensorStatus() {
        // If both accelerometer and magnetometer data are available, set the flags
        if (lastAccelerometer != null && lastMagnetometer != null) {
            setLastAccelerometerSet(true);  // Indicate that accelerometer data is available
            setLastMagnetometerSet(true);   // Indicate that magnetometer data is available
        }
    }

    // Check if sensors are available and register listeners accordingly
    public void checkAndInitializeSensors(SensorManager sensorManager, SensorEventListener listener) {
        // Check for accelerometer sensor availability
        if (sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null) {
            setLastAccelerometerSet(true);  // Mark accelerometer data as available
            Log.d(logTag, "Accelerometer available.");
            // Register the accelerometer sensor listener
            sensorManager.registerListener(listener, sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_UI);
        } else {
            Log.e(logTag, "Accelerometer not available.");
        }

        // Check for magnetometer sensor availability
        if (sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null) {
            setLastMagnetometerSet(true);  // Mark magnetometer data as available
            Log.d(logTag, "Magnetometer available.");
            // Register the magnetometer sensor listener
            sensorManager.registerListener(listener, sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD), SensorManager.SENSOR_DELAY_UI);
        } else {
            Log.e(logTag, "Magnetometer not available.");
        }

        // Check for step counter sensor availability
        if (sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null) {
            setStepCounterAvailable(true);  // Mark step counter as available
            Log.d(logTag, "Step Counter available.");
            // Register the step counter sensor listener
            sensorManager.registerListener(listener, sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER), SensorManager.SENSOR_DELAY_UI);
        } else {
            setStepCounterAvailable(false);  // Mark step counter as unavailable
            Log.e(logTag, "Step Counter not available.");
        }
    }

    // Getter method for azimuth in degrees (after processing)
    public float getAzimuthInDegrees() {
        return azimuthInDegrees;  // Return azimuth in degrees
    }

    // Getter method for azimuth in radians (if needed)
    public float getAzimuthInRadians() {
        return azimuthInRadians;  // Return azimuth in radians
    }
}
