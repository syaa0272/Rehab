package myRehab.RehabTrack.y2024v1.appointments;

import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentManager;

import myRehab.RehabTrack.y2024v1.dashboardActivity;
import myRehab.RehabTrack.y2024v1.FirestoreDatabase;
import myRehab.RehabTrack.y2024v1.R;
import myRehab.RehabTrack.y2024v1.appointmentFragment;
//import com.parse.ParseException;
//import com.parse.ParseObject;
//import com.parse.SaveCallback;

public class summaryDetailsConfirmation extends AppCompatActivity {

    String name = "", email = "", bookingDate = ""
            , bookingTime = "",bookingMethod = "", passport = "", healthCondition = "", selectedClinician = "" ;
    TextView healthConditionTextView, appointmentDateTextView, appointmentTimeTextView, appointmentMethodTextView, selectedClinicianTextView;
    String phoneNumber = "";
    String username = "";
    String weight= "";
    String height = "";
    String password = "", age = "";
    String address = "", gender = "", targetDistance = "";

    Button confirmAppointment;
    FirestoreDatabase firestoreDatabase;

    public void closeConsultation(View view){
        startActivity(new Intent(getApplicationContext(), dashboardActivity.class));
        finish();
    }

    public void backButton(View view) {

        super.onBackPressed();

        Intent patientHealthDetailsIntent = new Intent( summaryDetailsConfirmation.this, PatientHealthDetails.class);
        patientHealthDetailsIntent.putExtra("name", name);
        patientHealthDetailsIntent.putExtra("email", email);
        patientHealthDetailsIntent.putExtra("passport", passport);
        patientHealthDetailsIntent.putExtra("selectedClinician", selectedClinician);
        patientHealthDetailsIntent.putExtra("username", username);
        patientHealthDetailsIntent.putExtra("phoneNumber", phoneNumber);
        patientHealthDetailsIntent.putExtra("age", age);
        patientHealthDetailsIntent.putExtra("bookingDate", bookingDate);
        patientHealthDetailsIntent.putExtra("weight", weight);
        patientHealthDetailsIntent.putExtra("height", height);
        patientHealthDetailsIntent.putExtra("address", address);
        patientHealthDetailsIntent.putExtra("targetDistance", targetDistance);
        patientHealthDetailsIntent.putExtra("bookingTime", bookingTime);


        startActivity(patientHealthDetailsIntent);
        finish();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary_details_confirmation);

        healthConditionTextView = findViewById(R.id.healthCondition);
        appointmentDateTextView = findViewById(R.id.appointmentDate);
        appointmentTimeTextView = findViewById(R.id.appointmentTime);
        appointmentMethodTextView = findViewById(R.id.appointmentMethod);
        confirmAppointment = findViewById(R.id.confirmAppointment);
        selectedClinicianTextView = findViewById(R.id.selectedClinician);

        Intent summaryDetailsIntent = getIntent();
        name = summaryDetailsIntent.getStringExtra("name");
        email = summaryDetailsIntent.getStringExtra("email");
        bookingDate = summaryDetailsIntent.getStringExtra("bookingDate");
        bookingTime = summaryDetailsIntent.getStringExtra("bookingTime");
        bookingMethod = summaryDetailsIntent.getStringExtra("consultationMethod");
        passport = summaryDetailsIntent.getStringExtra("passport");
        healthCondition = summaryDetailsIntent.getStringExtra("healthCondition");
        selectedClinician = summaryDetailsIntent.getStringExtra("selectedClinician");
        phoneNumber = summaryDetailsIntent.getStringExtra("phoneNumber");
        weight = summaryDetailsIntent.getStringExtra("weight");
        height = summaryDetailsIntent.getStringExtra("height");
        age = summaryDetailsIntent.getStringExtra("age");
        username = summaryDetailsIntent.getStringExtra("username");
        password = summaryDetailsIntent.getStringExtra("password");
        address = summaryDetailsIntent.getStringExtra("address");
        gender = summaryDetailsIntent.getStringExtra("gender");
        targetDistance = summaryDetailsIntent.getStringExtra("targetDistance");


        Log.d("Summary", "Name: " + name);
        Log.d("Summary", "Email: " + email);
        Log.d("Summary", "Username: " + username);
        Log.d("Summary", "Password: " + password);
        Log.d("Summary", "phoneNumber: " + phoneNumber);
        Log.d("Summary", "Passport: " + passport);
        Log.d("Summary", "weight: " + weight);
        Log.d("Summary", "Height: " + height);
        Log.d("Summary", "bookingDate: " + bookingDate);
        Log.d("Summary", "bookingTime: " + bookingTime);
        Log.d("Summary", "booking method: " + bookingMethod);
        Log.d("Summary", "selectedClinician: " + selectedClinician);
        Log.d("Summary", "Address: " + address );
        Log.d("Summary", "Gender: " + gender );
        Log.d("Summary", "healthCondition: " + healthCondition );
        Log.d("Summary", "targetDistance: " + targetDistance );

        healthConditionTextView.setText(healthCondition);
        appointmentDateTextView.setText(bookingDate);
        appointmentTimeTextView.setText(bookingTime);
        appointmentMethodTextView.setText(bookingMethod);
        selectedClinicianTextView.setText(selectedClinician);

        confirmAppointment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Toast.makeText(summaryDetailsConfirmation.this, "Appointment booked successfully.", Toast.LENGTH_SHORT).show();
                showSuccessDialog();

                // Sending data to db
                firestoreDatabase = new FirestoreDatabase();
                //firestoreDatabase.saveAppointmentToDatabase("ConsultationAppointments", name, email, bookingDate,bookingMethod, passport, healthCondition, selectedClinician, bookingTime);

                // Direct user to appointment fragments, there u will read all data from db and list them
                FragmentManager fragmentManager = getSupportFragmentManager();
                appointmentFragment appointmentFragment = new appointmentFragment();
                fragmentManager.beginTransaction()
                        .replace(R.id.summaryActivityLayout, appointmentFragment).commit();


            }
        });


    }

    public void showSuccessDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.AlertDialogTheme);
        View view = LayoutInflater.from(this).inflate(R.layout.layout_dialog_success,
                (ConstraintLayout) findViewById(R.id.LayoutDialogContainer));
        builder.setView(view);
        ((TextView) view.findViewById(R.id.textTitle)).setText(getResources().getString(R.string.confirmBooking));
        ((TextView) view.findViewById(R.id.textMessage)).setText(getResources().getString(R.string.confirmBookingMsg));
        ((Button) view.findViewById(R.id.buttonAction)).setText(getResources().getString(R.string.Confirm));
        ((ImageView) view.findViewById(R.id.imageIcon)).setImageResource(R.drawable.ic_success);

        AlertDialog alertDialog = builder.create();

        view.findViewById(R.id.buttonAction).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
                Intent dashboardIntent = new Intent(summaryDetailsConfirmation.this, dashboardActivity.class);
                dashboardIntent.putExtra("name", name);
                dashboardIntent.putExtra("email", email);
                dashboardIntent.putExtra("passport", passport);
                dashboardIntent.putExtra("selectedClinician", selectedClinician);
                dashboardIntent.putExtra("bookingDate", bookingDate);
                dashboardIntent.putExtra("bookingTime", bookingTime);
                dashboardIntent.putExtra("consultationMethod", bookingMethod);
                dashboardIntent.putExtra("passport", passport);
                dashboardIntent.putExtra("healthCondition", healthCondition);
                dashboardIntent.putExtra("selectedClinician", selectedClinician);
                dashboardIntent.putExtra("password", password);
                dashboardIntent.putExtra("username", username);
                dashboardIntent.putExtra("phoneNumber", phoneNumber);
                dashboardIntent.putExtra("age", age);
                dashboardIntent.putExtra("gender", gender);
                dashboardIntent.putExtra("address", address);
                dashboardIntent.putExtra("weight", weight);
                dashboardIntent.putExtra("height", height);
                dashboardIntent.putExtra("targetDistance", targetDistance);

                startActivity(dashboardIntent);
            }
        });

        if (alertDialog.getWindow() != null){
            alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
            alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        }

        alertDialog.show();
    }


    public void showErrorDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.AlertDialogTheme);
        View view = LayoutInflater.from(this).inflate(R.layout.layout_dialog_error,
                (ConstraintLayout) findViewById(R.id.LayoutDialogContainer));
        builder.setView(view);
        ((TextView) view.findViewById(R.id.textTitle)).setText(getResources().getString(R.string.errorBooking));
        ((TextView) view.findViewById(R.id.textMessage)).setText(getResources().getString(R.string.errorBookingMsg));
        ((Button) view.findViewById(R.id.buttonAction)).setText(getResources().getString(R.string.okay));
        ((ImageView) view.findViewById(R.id.imageIcon)).setImageResource(R.drawable.ic_error);

        AlertDialog alertDialog = builder.create();

        view.findViewById(R.id.buttonAction).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
//                startActivity(new Intent(getApplicationContext(), DashboardActivity.class));
            }
        });

        if (alertDialog.getWindow() != null){
            alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        }

        alertDialog.show();
    }
}