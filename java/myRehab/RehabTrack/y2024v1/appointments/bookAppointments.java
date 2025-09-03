package myRehab.RehabTrack.y2024v1.appointments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import myRehab.RehabTrack.y2024v1.NewAppointment;
import myRehab.RehabTrack.y2024v1.R;

public class bookAppointments extends AppCompatActivity {

    String method = "", name = "", email = "", passport = "", phoneNumber = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "", currentDateString="";
    String bookingDate = "", selectedClinician = "", address = "", gender = "", targetDistance=" " ;

    // Flow
    // 1. How would you like to speak to the doctor?
    // 1.1 Text Chat (Get your medical questions answered by our qualified doctors.)
    // 1.2 Video call ( get a full online video call consultation with experienced doctors.)
    // 2. Patient health details
    // 2.1 Full name, email address, NRIC or passport, DOB, gender,
    // 2.2 Tell us about your symptoms / conditions
    // 2.3 Add Attachment (if Any): Upload any reports or images to help the doctor advise you better.
    // 3. Choose Consultation date and time (refer to babylon)
    // 4. Confirmation (view all details + random id for room id in the dashboard)

    public void backButton(View view) {

        super.onBackPressed();

        Intent NewAppointmentIntent = new Intent( bookAppointments.this, NewAppointment.class);
        NewAppointmentIntent.putExtra("name", name);
        NewAppointmentIntent.putExtra("email", email);
        NewAppointmentIntent.putExtra("passport", passport);
        NewAppointmentIntent.putExtra("selectedClinician", selectedClinician);
        NewAppointmentIntent.putExtra("selectedClinician", selectedClinician);
        NewAppointmentIntent.putExtra("password", password);
        NewAppointmentIntent.putExtra("username", username);
        NewAppointmentIntent.putExtra("phoneNumber", phoneNumber);
        NewAppointmentIntent.putExtra("age", age);
        NewAppointmentIntent.putExtra("bookingDate", bookingDate);
        NewAppointmentIntent.putExtra("weight", weight);
        NewAppointmentIntent.putExtra("height", height);
        NewAppointmentIntent.putExtra("address", address);
        NewAppointmentIntent.putExtra("targetDistance", targetDistance);
        startActivity(NewAppointmentIntent);
        finish();
    }

    public void chooseMethod(View view){
        switch (view.getId()){
            case R.id.video_call:
                    method = "Video Call Appointment";
                break;
//            case R.id.text_chat:
//                    method = "Text Chat Appointment";
//                break;
        }

        Intent patientHealthDetailsIntent = new Intent(bookAppointments.this, PatientHealthDetails.class);
        patientHealthDetailsIntent.putExtra("method", method);
        patientHealthDetailsIntent.putExtra("name", name);
        patientHealthDetailsIntent.putExtra("email", email);
        patientHealthDetailsIntent.putExtra("passport", passport);
        patientHealthDetailsIntent.putExtra("password", password);
        patientHealthDetailsIntent.putExtra("username", username);
        patientHealthDetailsIntent.putExtra("phoneNumber", phoneNumber);
        patientHealthDetailsIntent.putExtra("age", age);
        patientHealthDetailsIntent.putExtra("weight", weight);
        patientHealthDetailsIntent.putExtra("height", height);
        patientHealthDetailsIntent.putExtra("bookingDate", currentDateString);
        patientHealthDetailsIntent.putExtra("gender", gender);
        patientHealthDetailsIntent.putExtra("address", address);
        patientHealthDetailsIntent.putExtra("selectedClinician", selectedClinician);
        patientHealthDetailsIntent.putExtra("targetDistance", targetDistance);

        startActivity(patientHealthDetailsIntent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_appointments);

        Intent bookAppointmentIntent = getIntent();
        name = bookAppointmentIntent.getStringExtra("name");
        email = bookAppointmentIntent.getStringExtra("email");
        passport = bookAppointmentIntent.getStringExtra("passport");
        phoneNumber = bookAppointmentIntent.getStringExtra("phoneNumber");
        selectedClinician = bookAppointmentIntent.getStringExtra("selectedClinician");
        currentDateString = bookAppointmentIntent.getStringExtra("bookingDate");
        weight = bookAppointmentIntent.getStringExtra("weight");
        height = bookAppointmentIntent.getStringExtra("height");
        age = bookAppointmentIntent.getStringExtra("age");
        username = bookAppointmentIntent.getStringExtra("username");
        password = bookAppointmentIntent.getStringExtra("password");
        address = bookAppointmentIntent.getStringExtra("address");
        gender = bookAppointmentIntent.getStringExtra("gender");
        targetDistance = bookAppointmentIntent.getStringExtra("targetDistance");

        Log.d("Book Appointment Receive", "Name: " + name);
        Log.d("Book Appointment Receive", "Email: " + email);
        Log.d("Book Appointment Receive", "Username: " + username);
        Log.d("Book Appointment Receive", "Password: " + password);
        Log.d("Book Appointment Receive", "phoneNumber: " + phoneNumber);
        Log.d("Book Appointment Receive", "Passport: " + passport);
        Log.d("Book Appointment Receive", "weight: " + weight);
        Log.d("Book Appointment Receive", "Height: " + height);
        Log.d("Book Appointment Receive", "bookingDate: " + currentDateString);
        Log.d("Book Appointment Receive", "selectedClinician: " + selectedClinician);
        Log.d("Book Appointment Receive", "Address: " + address );
        Log.d("Book Appointment Receive", "Gender: " + gender );
        Log.d("Book Appointment Receive", "targetDistance: " + targetDistance );


    }
}