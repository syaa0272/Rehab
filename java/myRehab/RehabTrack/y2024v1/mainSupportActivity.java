package myRehab.RehabTrack.y2024v1;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class mainSupportActivity extends AppCompatActivity {


    public void backButton(View view){
        // finish this activity and go back to dashboard
        finish();
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_support);
    }
}