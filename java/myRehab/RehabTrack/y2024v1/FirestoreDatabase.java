package myRehab.RehabTrack.y2024v1;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Date;


public class FirestoreDatabase {

    // rf: https://www.youtube.com/watch?v=fGiIUi3FqfQ

    // Table of Contents
    //      0.0     Variables Declaration
    //      1.0     Save to Database Function
    //      1.0.1   Initializing a Map
    //      1.0.2   Sending User Data to Collection

    //      0.0     Variables Declaration
    // Creating a reference for the database
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static final String TAG = "FirestoreDatabase";
    private static final String IJN = "IJN18AUG2025";
    

    // IJN data collection
    // 1.0 Data Profile Create
    public void saveToIJNData(String IJNpatientName, String email, String contactNo, String passportIC, String height_m,
                              String weight_kg, String residentAddress, String birthday, String age, String gender, String createdOn) {

        // Create a map to hold patient data
        Map<String, Object> patientData = new HashMap<>();
        patientData.put("patientName", IJNpatientName);
        patientData.put("email", email);
        patientData.put("contactNo", contactNo);
        patientData.put("passportIC", passportIC);
        patientData.put("height", height_m);
        patientData.put("weight", weight_kg);
        patientData.put("address", residentAddress);
        patientData.put("birthday", birthday);
        patientData.put("age", age);
        patientData.put("gender", gender);
        patientData.put("Created On", createdOn);
        patientData.put("timestamp", new Date());

        // Sending User Data to Collection
        db.collection(IJN)
                .document(createdOn)
                .set(patientData)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d(TAG + "_DataCollection", "Document successfully written " + createdOn);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.d(TAG + "_DataCollection", "Error adding document", e);
                    }
                });
    }
    public void saveToIJNazimuthSession(String sharedTimestamp, String compactCsv) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference azimuthDoc = db.collection(IJN)
                .document(sharedTimestamp)
                .collection("6MWT RESULTS")
                .document("Azimuth");

        Map<String, Object> data = new HashMap<>();
        data.put("azimuthSignals", compactCsv);

        Log.d("AZIMUTH_FIRESTORE", "Uploading compact CSV string with length: " + compactCsv.length());

        azimuthDoc.set(data, SetOptions.merge())
                .addOnSuccessListener(aVoid -> Log.d("AZIMUTH_FIRESTORE", "Compact CSV uploaded"))
                .addOnFailureListener(e -> Log.e("AZIMUTH_FIRESTORE", "Failed to upload compact CSV", e));
    }

    // Save R, G, B raw data
    public void saveRGB(String sharedTimestamp, String resultTime, String rgbString, int preORpost){ // 0: pre-measurement, 1: post-measurement

        // Validate inputs to avoid null document names
        if (sharedTimestamp == null || sharedTimestamp.trim().isEmpty()) {
            Log.e(TAG, "sharedTimestamp is null or empty, cannot write to Firestore.");
            return;
        }
        if (resultTime == null || resultTime.trim().isEmpty()) {
            Log.e(TAG, "resultTime is null or empty, cannot write to Firestore.");
            return;
        }
        if (preORpost < 0 || preORpost > 1) {
            Log.e(TAG, "Invalid preORpost value: " + preORpost + ". Must be 0 (pre) or 1 (post)");
            return;
        }
        // Determine measurement type
        String measurementType = (preORpost == 0) ? "pre_measurement" : "post_measurement";


        // Prepare data
        Map<String, Object> rgbData = new HashMap<>();
        rgbData.put("RGB Info", rgbString);
        rgbData.put("timestamp", FieldValue.serverTimestamp());

        // IJN DATA COLLECTION > sharedTimestamp > 6MWT RESULTS > rgb_samples > resultTime
        DocumentReference docRef = db.collection(IJN)
                .document(sharedTimestamp)
                .collection("6MWT RESULTS")
                .document("Vital Sign")
                .collection(measurementType)
                .document("resultTime_"+resultTime);

        // Save data
        docRef.set(rgbData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "RGB data successfully uploaded for: "
                            + sharedTimestamp + " / " + resultTime);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error uploading RGB data", e);
                });
    }


    // 1.2 Save 6MWT Results for IJN Data collection
    public void saveToIJN6MWT(String sharedTimestamp, int steps, String distance, String testConductivityStatus, int spo2before, String borgBefore, int hrbefore, int spo2after, String borgAfter, int hrafter, String turncount){
        Map<String, Object> patientData = new HashMap<>();
        patientData.put("steps", steps);
        patientData.put("distanceMeasured", distance);
        patientData.put("testConductivityStatus", testConductivityStatus);
        patientData.put("spo2before", spo2before);
        patientData.put("selectedBorgscaleB4", borgBefore);
        patientData.put("hrbefore", hrbefore);
        patientData.put("spo2after", spo2after);
        patientData.put("selectedBorgscaleAfter", borgAfter);
        patientData.put("hrafter", hrafter);
        patientData.put("lapTaken", turncount);
        patientData.put("timestamp", new Date());

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        DocumentReference resultDocRef = db.collection(IJN)
                .document(sharedTimestamp)
                .collection("6MWT RESULTS")
                .document("result"); // fixed document ID to overwrite or create

        // This will create or overwrite the document "result" in the subcollection
        resultDocRef.set(patientData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "6MWT RESULTS document saved/updated successfully");

                    // Only update lapTaken if you need to overwrite it separately
                    resultDocRef.update("lapTaken", turncount)
                            .addOnSuccessListener(aVoid2 -> Log.d(TAG, "lapTaken updated successfully"))
                            .addOnFailureListener(e -> Log.w(TAG, "Error updating lapTaken", e));
                })
                .addOnFailureListener(e -> Log.w(TAG, "Error saving 6MWT RESULTS document", e));


    }

    //      1.0     Save to Database Function
    public void saveToDatabase(String collection , String name, String email, int steps, String distance, String testConductivityStatus, int spo2before, String selectedItem, int hrbefore, int spo2after, String selectedItemAfter, int hrafter){

        //      1.0.1   Initializing a Map
        Map<String, Object> user = new HashMap<>();
        user.put("name", name);
        user.put("steps", steps);
        user.put("distanceMeasured", distance);
        user.put("email", email);
        user.put("testConductivityStatus", testConductivityStatus);
        user.put("spo2before", spo2before);
        user.put("selectedBorgscaleB4", selectedItem);
        user.put("hrbefore", hrbefore);
        user.put("spo2after", spo2after);
        user.put("selectedBorgscaleAfter", selectedItemAfter);
        user.put("hrafter", hrafter);
        user.put("timestamp", new Date());


        //      1.0.2   Sending User Data to Collection
        db.collection(collection)
                .add(user)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        Log.d(TAG, "DocumentSnapshot added with ID: " + documentReference.getId());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error adding document", e);
                    }
                });
    }



    public void saveAppointmentToDatabase(String collection , String name, String email,String BookingDate, String BookingMethod,  String Passport, String HealthCondition, String selectedClinician, String BookingTime){

        //      1.0.1   Initializing a Map
        Map<String, Object> user = new HashMap<>();
        user.put("Name", name);
        user.put("Email", email);
        user.put("BookingDate", BookingDate);
        user.put("BookingMethod", BookingMethod);
        user.put("Passport", Passport);
        user.put("HealthCondition", HealthCondition);
        user.put("selectedClinician", selectedClinician);
        user.put("BookingTime", BookingTime);
        user.put("timestamp", new Date());

        UUID uuid = UUID.randomUUID();
        String randomUUIDString = uuid.toString();

        //      1.0.2   Sending User Data to Collection
        db.collection(collection)
                .document(randomUUIDString)
//                .collection("appointment")
                .set(user)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d(TAG, "DocumentSnapshot successfully written!");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error adding document", e);
                    }
                });
    }


    public void spo2individual (String collection , String name, String email, int spo2ind){

        //      1.0.1   Initializing a Map
        Map<String, Object> user = new HashMap<>();
        user.put("Name", name);
        user.put("Email", email);
        user.put("spo2ind", spo2ind);
        user.put("timestamp", new Date());

        UUID uuid = UUID.randomUUID();
        String randomUUIDString = uuid.toString();

        //      1.0.2   Sending User Data to Collection
        db.collection(collection)
                .document(randomUUIDString)
//                .collection("appointment")
                .set(user)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d(TAG, "DocumentSnapshot successfully written!");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error adding document", e);
                    }
                });
    }


    public void hrindividual (String collection , String name, String email, int hrind){

        //      1.0.1   Initializing a Map
        Map<String, Object> user = new HashMap<>();
        user.put("Name", name);
        user.put("Email", email);
        user.put("hrind", hrind);
        user.put("timestamp", new Date());

        UUID uuid = UUID.randomUUID();
        String randomUUIDString = uuid.toString();

        //      1.0.2   Sending User Data to Collection
        db.collection(collection)
                .document(randomUUIDString)
//                .collection("appointment")
                .set(user)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d(TAG, "DocumentSnapshot successfully written!");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error adding document", e);
                    }
                });
    }



}