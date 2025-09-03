package myRehab.RehabTrack.y2024v1;

import android.app.Application;

//import com.parse.Parse;
//import com.parse.ParseACL;
//import com.parse.ParseUser;

public class StarterApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Enable Local Datastore.
//        Parse.enableLocalDatastore(this);

        // Parse  ip changes every time you stop and start EC2 instance
        // OLD SERVER URL: 18.223.169.85
        // NEW SERVER UR : http://18.220.235.77/parse/

        // Add your initialization code here
//        Parse.initialize(new Parse.Configuration.Builder(getApplicationContext())
//                .applicationId("myappID")
//                .clientKey("7j7vZ0r9PrWO")
//                .server("http://18.220.235.77/parse/")
//                .build()
//        );

        //       Working !
//        ParseObject object = new ParseObject("collection");
//        object.put("Name", "Usama");
//        object.put("Phone Number", "1136180508");
//        object.put("Steps Taken", "230");
//        object.put("Distance Covered", "50 m");

//        object.saveInBackground(new SaveCallback() {
//            @Override
//            public void done(ParseException ex) {
//                if (ex == null) {
//                    Log.i("Parse Result", "Successful!");
//                } else {
//                    Log.i("Parse Result", "Failed" + ex.toString());
//                }
//            }
//        });



//        ParseUser.enableAutomaticUser();
//
//        ParseACL defaultACL = new ParseACL();
//        defaultACL.setPublicReadAccess(true);
//        defaultACL.setPublicWriteAccess(true);
//        ParseACL.setDefaultACL(defaultACL, true);



    }
}