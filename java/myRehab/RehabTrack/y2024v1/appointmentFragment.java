package myRehab.RehabTrack.y2024v1;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

//import com.parse.FindCallback;
//import com.parse.ParseException;
//import com.parse.ParseObject;
//import com.parse.ParseQuery;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class appointmentFragment extends Fragment {

    // Consultation Fragment
    ArrayList<String> names = new ArrayList<>();
    ArrayList<String> bookingMethod = new ArrayList<>();
    ArrayList<String> emails = new ArrayList<>();
    ArrayList<String> dates = new ArrayList<>();
    ArrayList<String> ids = new ArrayList<>();
    RecyclerView recyclerView;
    Button startConsultationButton;
    int img[] = {R.drawable.video_icon, R.drawable.chat_icon};

//    Boolean getData = false;

    String passport = "";

    public appointmentFragment() {
        // Required empty public constructor
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

//        if(getData){
//        }

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_appointment, container, false);

        recyclerView = view.findViewById(R.id.recyclerview);

        if (getArguments() != null) {
            passport = getArguments().getString("passport");
            Log.i("Passport:", "Passport is: " + passport);

            queryAppointments();

//            getData = true;
        }


//        startConsultationButton = view.findViewById(R.id.button2);
//        startConsultationButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Uri uri = Uri.parse("https://chat-test-app-fyp.herokuapp.com/html/eConsultation-chat.html?username=phone&room=A23050860");
//                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
//                startActivity(intent);
//            }
//        });

        return view;
    }

    private void queryAppointments() {
        FirebaseFirestore rootRef = FirebaseFirestore.getInstance();

        rootRef
                .collection("ConsultationAppointments")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {

//                            https://stackoverflow.com/questions/55551433/android-firestore-get-keys-and-values-from-a-documentsnapshot-list

                            List<DocumentSnapshot> myListOfDocuments = task.getResult().getDocuments();
                            Log.i("DocumentSnapshot", String.valueOf(myListOfDocuments));



                        }
                    }
                });




        //asynchronously retrieve all documents



//        FirebaseFirestore db = FirebaseFirestore.getInstance();
//        CollectionReference bulletinRef = rootRef.collection("ConsultationAppointments/" + passport);
//      https://stackoverflow.com/questions/53799762/android-studio-how-do-i-get-documents-from-a-sub-collection-in-firestore
//        bulletinRef.whereEqualTo("Passport", passport).get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
//            @Override
//            public void onComplete(@NonNull Task<QuerySnapshot> task) {
//                if (task.isSuccessful()) {
//                    for (QueryDocumentSnapshot document : task.getResult()) {
//                        Log.d("DOCUMENT", document.getString("BookingMethod"));
//                    }
//                } else {
//                    Log.d("DOCUMENT", "Error getting documents: ", task.getException());
//                }
//            }
//        });

    }


};



//    public void queryAppointments(){
//
//        ParseQuery<ParseObject> query = ParseQuery.getQuery("ConsultationAppointments");
//        // TODO: Automate the passport/ic from login activity ~ user db
//        query.whereEqualTo("Passport", passport);
//        query.findInBackground(new FindCallback<ParseObject>() {
//            public void done(List<ParseObject> objects, ParseException e) {
//                if (e == null && objects != null && objects.size() > 0) {
//                    for (ParseObject object : objects){
//                        Log.i("ParseDB", "Data retrieved: " + object.getString("Name"));
//
//                        names.add(object.getString("Name"));
//                        bookingMethod.add(object.getString("BookingMethod"));
//                        emails.add(object.getString("Email"));
//                        dates.add(object.getString("BookingDate"));
//                        ids.add(object.getObjectId());
//
//                        // create unique id UUID, save into an array list and pass it to the adapter
//                        // adapter will set a text view as a unique id by order
//                        // find a way to iterate between different ids
//                        // use this id as room id for consultation, send to parse and link to dashboard
//
//                    }
//                    Log.i("ArrayList", names.toString());
//
//                    if(names.size() > 0){
//                        appointmentsAdapter appointmentsAdapter = new appointmentsAdapter(getContext(), names,
//                                bookingMethod, emails, dates,ids, img);
//                        recyclerView.setAdapter(appointmentsAdapter);
//                    }
//                    recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
//
//
//
//                } else {
//                    Log.d("Data", "Error: " + e);
//                }
//            }
//        });
//
//
//
//
//    }
