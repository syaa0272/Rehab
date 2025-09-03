package myRehab.RehabTrack.y2024v1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import android.os.Bundle;
import android.view.MenuItem;


import androidx.fragment.app.Fragment;

//import com.amplifyframework.core.Amplify;
//import com.parse.ParseAnalytics;

import static android.content.Context.MODE_PRIVATE;

public class homeFragment extends Fragment {

    ImageView signoutButton;
    TextView welcomeText;

    public DrawerLayout drawerLayout;
    public ActionBarDrawerToggle actionBarDrawerToggle;

    SharedPreferences isSignedIn;


    // 3
//    String name = "";
//    String email = "";
//    String phoneNumber = "";
//    SharedPreferences.Editor editor;

// 1
//    public void chooseOption(View view) {
//
//        // Setting up different Activity Intents
//        Intent howToIntent = new Intent(getActivity(), howToConductActivity.class);
//        Intent analysisIntent = new Intent(getActivity(), analysisActivity.class);
//        Intent whatYouNeedToKnowIntent = new Intent(getActivity(), whatYouNeedToKnow.class);
//
//        // Controlling switching between different activities from the dashboard
//        switch(view.getId()){
//            case R.id.testButton:
//                // pass data to intent
//                analysisIntent.putExtra("name", name);
//                analysisIntent.putExtra("email", email);
//
//                // Status key to control UI View at the Analysis Activity
//                editor = this.getActivity().getSharedPreferences( "analysisStatusKey", MODE_PRIVATE).edit();
//                editor.putInt("analysisStatusKey", 1);
//                editor.apply();
//
//                startActivity(analysisIntent);
//                break;
//
//            case R.id.howToButton:
//                // go to How To Conduct Activity
//                startActivity(howToIntent);
//                break;
//
//            case R.id.processButton:
//                // go to "What u need to know" Activity
//                startActivity(whatYouNeedToKnowIntent);
//                break;
//            case R.id.bookAppointment:
//                // Intent intent = new Intent("appointments.intent.action.Launch");
//                startActivity(new Intent("appointments.intent.action.Launch"));
//                break;
//        }
//    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        isSignedIn = getActivity().getSharedPreferences("myRehab.RehabTrack.y2024v1", Context.MODE_PRIVATE);
    }

//        ParseAnalytics.trackAppOpenedInBackground(getActivity().getIntent());

//        welcomeText = getActivity().findViewById(R.id.welcomeText);

        // 2
//        Intent intent = getActivity().getIntent();
//        name = intent.getStringExtra("name");
//        email = intent.getStringExtra("email");
//        phoneNumber = intent.getStringExtra("phoneNumber");

        // Toast.makeText(this, "Name: "+name+", Email: "+email+", phoneNumber: "+phoneNumber, Toast.LENGTH_SHORT).show();

        // Hide scroll view
//        ScrollView myScrollView = getActivity().findViewById(R.id.myScrollView);
//        myScrollView.setVerticalScrollBarEnabled(false);
//        myScrollView.setHorizontalScrollBarEnabled(false);

//        // To show the user name on screen
//        if (name != null){
//            welcomeText.setText("Welcome,\n" + name );
//        }else {
//            welcomeText.setText("Welcome!\n");
//        }

//        // Sign out process


    private void finish() {
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

//        signoutButton = (ImageView) view.findViewById(R.id.signoutButton);

//        signoutButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
                // Signing out
//                Amplify.Auth.signOut(
//                        () -> {
//                            Log.i("AuthQuickstart", "Signed out successfully");
//
//                            // Deleting History from db
//                            SharedPreferences testHistory
//                                    = getActivity().getSharedPreferences("testHistory", Context.MODE_PRIVATE);
//                            testHistory.edit().remove("stepCount").apply();
//                            testHistory.edit().remove("distanceMeasured").apply();
//                            testHistory.edit().remove("rotationCounterValue").apply();
//
//                            SharedPreferences.Editor firstTimeKeyeditor =
//                                    getActivity().getSharedPreferences("firstTimeKey", MODE_PRIVATE).edit();
//                            firstTimeKeyeditor.remove("firstTimeKey").apply();
//
//                            // Deleting isSignedIn data credentials
//                            isSignedIn.edit().clear().apply();
//
//                            // Moving to Main Activity
//                            startActivity(new Intent(getActivity(), MainActivity.class));
//                            getActivity().finish();
//
////                            Toast.makeText(getActivity(), "Logged out successfully", Toast.LENGTH_SHORT).show();
//                        },
//                        error -> Log.e("AuthQuickstart", error.toString())
//                );
//            }
//        });

        return view;
    }
}