//package myRehab.RehabTrack.y2024v1;
//
//import android.content.BroadcastReceiver;
//import android.content.ComponentName;
//import android.content.ContentResolver;
//import android.content.Context;
//import android.content.Intent;
//import android.content.IntentFilter;
//import android.content.IntentSender;
//import android.content.ServiceConnection;
//import android.content.SharedPreferences;
//import android.content.pm.ApplicationInfo;
//import android.content.pm.PackageManager;
//import android.content.res.AssetManager;
//import android.content.res.Configuration;
//import android.content.res.Resources;
//import android.database.DatabaseErrorHandler;
//import android.database.sqlite.SQLiteDatabase;
//import android.graphics.Bitmap;
//import android.graphics.drawable.Drawable;
//import android.net.Uri;
//import android.os.Bundle;
//import android.os.CountDownTimer;
//import android.os.Handler;
//import android.os.Looper;
//import android.os.Message;
//import android.os.UserHandle;
//import android.view.Display;
//import android.view.TextureView;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.appcompat.app.AlertDialog;
//
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.FileNotFoundException;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.io.InputStream;
//import java.text.SimpleDateFormat;
//import java.util.Locale;
//import java.util.concurrent.CopyOnWriteArrayList;
//
//class OutputAnalyzer_ind extends Context {
//
//    private final measureheartrate_ind activity;
//
//    private MeasureStore store;
//
//    private final int measurementInterval = 45;
//    private final int measurementLength = 15000; // ensure the number of data points is the power of two
//    private final int clipLength = 3500;
//
//    private int detectedValleys = 0;
//    private int ticksPassed = 0;
//
//    private final CopyOnWriteArrayList<Long> valleys = new CopyOnWriteArrayList<>();
//
//    private CountDownTimer timer;
//
//    private final Handler mainHandler;
//
//    OutputAnalyzer_ind(measureheartrate_ind activity, Handler mainHandler) {
//        this.activity = activity;
//
//        this.mainHandler = mainHandler;
//    }
//
//    //A valley is determined by a reference value in the middle of the window and a series of measurements that are all greater than or equal to that reference value.
//    private boolean detectValley() {
//        final int valleyDetectionWindowSize = 13;
//        CopyOnWriteArrayList<Measurement<Integer>> subList = store.getLastStdValues(valleyDetectionWindowSize);
//        if (subList.size() < valleyDetectionWindowSize) {
//            return false;
//        } else {
//            Integer referenceValue = subList.get((int) Math.ceil(valleyDetectionWindowSize / 2f)).measurement;
//
//            for (Measurement<Integer> measurement : subList) {
//                if (measurement.measurement < referenceValue) return false;
//            }
//
//            // filter out consecutive measurements due to too high measurement rate
//            return (!subList.get((int) Math.ceil(valleyDetectionWindowSize / 2f)).measurement.equals(
//                    subList.get((int) Math.ceil(valleyDetectionWindowSize / 2f) - 1).measurement));
//        }
//    }
//
//    void measurePulse(TextureView textureView, CameraService cameraService) {
//
//        // 20 times a second, get the amount of red on the picture.
//        // detect local minimums, calculate pulse.
//
//        store = new MeasureStore();
//
//        detectedValleys = 0;
//
//        timer = new CountDownTimer(measurementLength, measurementInterval) {
//
//            @Override
//            public void onTick(long millisUntilFinished) {  //increments a counter
//                // skip the first measurements, which are broken by exposure metering
//                if (clipLength > (++ticksPassed * measurementInterval)) return;
//
//                Thread thread = new Thread(() -> { //obtain current image from the camera as bitmap
//                    Bitmap currentBitmap = textureView.getBitmap();
//                    int pixelCount = textureView.getWidth() * textureView.getHeight();
//                    int measurement = 0;
//                    int[] pixels = new int[pixelCount];
//
//                    currentBitmap.getPixels(pixels, 0, textureView.getWidth(), 0, 0, textureView.getWidth(), textureView.getHeight());
//
//                    // extract the red component from each pixel in the image
//                    // https://developer.android.com/reference/android/graphics/Color.html#decoding
//                    for (int pixelIndex = 0; pixelIndex < pixelCount; pixelIndex++) {
//                        measurement += (pixels[pixelIndex] >> 16) & 0xff;
//                    }
//                    // max int is 2^31 (2147483647) , so width and height can be at most 2^11,
//                    // as 2^8 * 2^11 * 2^11 = 2^30, just below the limit
//
//                    store.add(measurement); //store the sum of red components in a variable
//
//                    if (detectValley()) { //checks the return value, if true, it will increments counter and adds the current timestamp
//                        detectedValleys = detectedValleys + 1;
//                        valleys.add(store.getLastTimestamp().getTime());
//                        // in 13 seconds (13000 milliseconds), I expect 15 valleys. that would be a pulse of 15 / 130000 * 60 * 1000 = 69
//
//                        String currentValue = String.format(
//                                Locale.getDefault(),
//                                activity.getResources().getQuantityString(R.plurals.measurement_output_template, detectedValleys), //sends msg to the main activity to update the real-time measurement display
//                                (valleys.size() == 1)
//                                        ? Math.round((60f * (detectedValleys) / (Math.max(1, (measurementLength - millisUntilFinished - clipLength) / 1000f))))
//                                        : Math.round((60f * (detectedValleys - 1) / (Math.max(1, (valleys.get(valleys.size() - 1) - valleys.get(0)) / 1000f)))),
//                                detectedValleys,
//                                Math.round(1f * (measurementLength - millisUntilFinished - clipLength) / 1000f));
//
//                        sendMessage(measureHR_after.MESSAGE_UPDATE_REALTIME, currentValue);
//                    }
//
//
//                });
//                thread.start();
//            }
//
//            @Override
//            public void onFinish() {
//                CopyOnWriteArrayList<Measurement<Integer>> stdValues = store.getStdValues();
//
//                // clip the interval to the first till the last one - on this interval, there were detectedValleys - 1 periods
//
//                // If the camera only provided a static image, there are no valleys in the signal.
//                // A camera not available error is shown, which is the most likely cause.
//                // Declare a boolean flag to track if the dialog has been shown
//                final boolean[] isAlertDialogShown = {false};
//
//                if (valleys.size() == 0  && !isAlertDialogShown[0]) {
//                    androidx.appcompat.app.AlertDialog alertDialog = new AlertDialog.Builder(OutputAnalyzer_ind.this)
//                            .setTitle("Place your finger on the camera lens")
//                            .setMessage("Please make sure your finger is covering the camera lens completely.")
//                            .setPositiveButton(android.R.string.ok, null)
//                            .setIcon(android.R.drawable.ic_dialog_alert)
//                            .show();
//
//                    // Set the flag to true to indicate that the dialog has been shown
//                    isAlertDialogShown[0] = true;
//
//                    // Dismiss the dialog after a delay of 2 seconds
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            alertDialog.dismiss();
//                            isAlertDialogShown[0] = false; // Reset the flag after dismissing the dialog
//                        }
//                    }, 2000); // Adjust the delay time as needed
//                    return;
//                }
//
//
//                String currentValue = String.format(
//                        Locale.getDefault(),
//                        activity.getResources().getQuantityString(R.plurals.measurement_output_template, detectedValleys - 1),
//                        Math.round(60f * (detectedValleys - 1) / (Math.max(1, (valleys.get(valleys.size() - 1) - valleys.get(0)) / 1000f))),
//                        Math.round(detectedValleys - 1),
//                        Math.round(1f * (valleys.get(valleys.size() - 1) - valleys.get(0)) / 1000f));
//
//                sendMessage(measureHR_after.MESSAGE_UPDATE_REALTIME, currentValue);
//
//                StringBuilder returnValueSb = new StringBuilder();
//                returnValueSb.append(currentValue);
//                returnValueSb.append(activity.getString(R.string.row_separator));
//
//                // look for "drops" of 0.15 - 0.75 in the value
//                // a drop may take 2-3 ticks.
//                // int dropCount = 0;
//                // for (int stdValueIdx = 4; stdValueIdx < stdValues.size(); stdValueIdx++) {
//                //     if (((stdValues.get(stdValueIdx - 2).measurement - stdValues.get(stdValueIdx).measurement) > dropHeight) &&
//                //             !((stdValues.get(stdValueIdx - 3).measurement - stdValues.get(stdValueIdx - 1).measurement) > dropHeight) &&
//                //            !((stdValues.get(stdValueIdx - 4).measurement - stdValues.get(stdValueIdx - 2).measurement) > dropHeight)
//                //    ) {
//                //        dropCount++;
//                //    }
//                // }
//
//                // returnValueSb.append(activity.getString(R.string.detected_pulse));
//                // returnValueSb.append(activity.getString(R.string.separator));
//                // returnValueSb.append((float) dropCount / ((float) (measurementLength - clipLength) / 1000f / 60f));
//                // returnValueSb.append(activity.getString(R.string.row_separator));
//
//                returnValueSb.append(activity.getString(R.string.raw_values));
//                returnValueSb.append(activity.getString(R.string.row_separator));
//
//
//                for (int stdValueIdx = 0; stdValueIdx < stdValues.size(); stdValueIdx++) {
//                    // stdValues.forEach((value) -> { // would require API level 24 instead of 21.
//                    Measurement<Integer> value = stdValues.get(stdValueIdx);
//                    String timeStampString =
//                            new SimpleDateFormat(
//                                    activity.getString(R.string.dateFormatGranular),
//                                    Locale.getDefault()
//                            ).format(value.timestamp);
//                    returnValueSb.append(timeStampString);
//                    returnValueSb.append(activity.getString(R.string.separator));
//                    returnValueSb.append(value.measurement);
//                    returnValueSb.append(activity.getString(R.string.row_separator));
//                }
//
//                returnValueSb.append(activity.getString(R.string.output_detected_peaks_header));
//                returnValueSb.append(activity.getString(R.string.row_separator));
//
//                // add detected valleys location
//                for (long tick : valleys) {
//                    returnValueSb.append(tick);
//                    returnValueSb.append(activity.getString(R.string.row_separator));
//                }
//
//                sendMessage(measureHR_after.MESSAGE_UPDATE_FINAL, returnValueSb.toString());
//
//                cameraService.stop();
//            }
//        };
//
//        //activity.setViewState(measureheartrate_ind.VIEW_STATE.MEASUREMENT);
//        timer.start();
//    }
//
//    void stop() {
//        if (timer != null) {
//            timer.cancel();
//        }
//    }
//
//    void sendMessage(int what, Object message) {
//        Message msg = new Message();
//        msg.what = what;
//        msg.obj = message;
//        mainHandler.sendMessage(msg);
//    }
//
//    @Override
//    public AssetManager getAssets() {
//        return null;
//    }
//
//    @Override
//    public Resources getResources() {
//        return null;
//    }
//
//    @Override
//    public PackageManager getPackageManager() {
//        return null;
//    }
//
//    @Override
//    public ContentResolver getContentResolver() {
//        return null;
//    }
//
//    @Override
//    public Looper getMainLooper() {
//        return null;
//    }
//
//    @Override
//    public Context getApplicationContext() {
//        return null;
//    }
//
//    @Override
//    public void setTheme(int resid) {
//
//    }
//
//    @Override
//    public Resources.Theme getTheme() {
//        return null;
//    }
//
//    @Override
//    public ClassLoader getClassLoader() {
//        return null;
//    }
//
//    @Override
//    public String getPackageName() {
//        return null;
//    }
//
//    @Override
//    public ApplicationInfo getApplicationInfo() {
//        return null;
//    }
//
//    @Override
//    public String getPackageResourcePath() {
//        return null;
//    }
//
//    @Override
//    public String getPackageCodePath() {
//        return null;
//    }
//
//    @Override
//    public SharedPreferences getSharedPreferences(String name, int mode) {
//        return null;
//    }
//
//    @Override
//    public boolean moveSharedPreferencesFrom(Context sourceContext, String name) {
//        return false;
//    }
//
//    @Override
//    public boolean deleteSharedPreferences(String name) {
//        return false;
//    }
//
//    @Override
//    public FileInputStream openFileInput(String name) throws FileNotFoundException {
//        return null;
//    }
//
//    @Override
//    public FileOutputStream openFileOutput(String name, int mode) throws FileNotFoundException {
//        return null;
//    }
//
//    @Override
//    public boolean deleteFile(String name) {
//        return false;
//    }
//
//    @Override
//    public File getFileStreamPath(String name) {
//        return null;
//    }
//
//    @Override
//    public File getDataDir() {
//        return null;
//    }
//
//    @Override
//    public File getFilesDir() {
//        return null;
//    }
//
//    @Override
//    public File getNoBackupFilesDir() {
//        return null;
//    }
//
//    @Nullable
//    @Override
//    public File getExternalFilesDir(@Nullable String type) {
//        return null;
//    }
//
//    @Override
//    public File[] getExternalFilesDirs(String type) {
//        return new File[0];
//    }
//
//    @Override
//    public File getObbDir() {
//        return null;
//    }
//
//    @Override
//    public File[] getObbDirs() {
//        return new File[0];
//    }
//
//    @Override
//    public File getCacheDir() {
//        return null;
//    }
//
//    @Override
//    public File getCodeCacheDir() {
//        return null;
//    }
//
//    @Nullable
//    @Override
//    public File getExternalCacheDir() {
//        return null;
//    }
//
//    @Override
//    public File[] getExternalCacheDirs() {
//        return new File[0];
//    }
//
//    @Override
//    public File[] getExternalMediaDirs() {
//        return new File[0];
//    }
//
//    @Override
//    public String[] fileList() {
//        return new String[0];
//    }
//
//    @Override
//    public File getDir(String name, int mode) {
//        return null;
//    }
//
//    @Override
//    public SQLiteDatabase openOrCreateDatabase(String name, int mode, SQLiteDatabase.CursorFactory factory) {
//        return null;
//    }
//
//    @Override
//    public SQLiteDatabase openOrCreateDatabase(String name, int mode, SQLiteDatabase.CursorFactory factory, @Nullable DatabaseErrorHandler errorHandler) {
//        return null;
//    }
//
//    @Override
//    public boolean moveDatabaseFrom(Context sourceContext, String name) {
//        return false;
//    }
//
//    @Override
//    public boolean deleteDatabase(String name) {
//        return false;
//    }
//
//    @Override
//    public File getDatabasePath(String name) {
//        return null;
//    }
//
//    @Override
//    public String[] databaseList() {
//        return new String[0];
//    }
//
//    @Override
//    public Drawable getWallpaper() {
//        return null;
//    }
//
//    @Override
//    public Drawable peekWallpaper() {
//        return null;
//    }
//
//    @Override
//    public int getWallpaperDesiredMinimumWidth() {
//        return 0;
//    }
//
//    @Override
//    public int getWallpaperDesiredMinimumHeight() {
//        return 0;
//    }
//
//    @Override
//    public void setWallpaper(Bitmap bitmap) throws IOException {
//
//    }
//
//    @Override
//    public void setWallpaper(InputStream data) throws IOException {
//
//    }
//
//    @Override
//    public void clearWallpaper() throws IOException {
//
//    }
//
//    @Override
//    public void startActivity(Intent intent) {
//
//    }
//
//    @Override
//    public void startActivity(Intent intent, @Nullable Bundle options) {
//
//    }
//
//    @Override
//    public void startActivities(Intent[] intents) {
//
//    }
//
//    @Override
//    public void startActivities(Intent[] intents, Bundle options) {
//
//    }
//
//    @Override
//    public void startIntentSender(IntentSender intent, @Nullable Intent fillInIntent, int flagsMask, int flagsValues, int extraFlags) throws IntentSender.SendIntentException {
//
//    }
//
//    @Override
//    public void startIntentSender(IntentSender intent, @Nullable Intent fillInIntent, int flagsMask, int flagsValues, int extraFlags, @Nullable Bundle options) throws IntentSender.SendIntentException {
//
//    }
//
//    @Override
//    public void sendBroadcast(Intent intent) {
//
//    }
//
//    @Override
//    public void sendBroadcast(Intent intent, @Nullable String receiverPermission) {
//
//    }
//
//    @Override
//    public void sendOrderedBroadcast(Intent intent, @Nullable String receiverPermission) {
//
//    }
//
//    @Override
//    public void sendOrderedBroadcast(@NonNull Intent intent, @Nullable String receiverPermission, @Nullable BroadcastReceiver resultReceiver, @Nullable Handler scheduler, int initialCode, @Nullable String initialData, @Nullable Bundle initialExtras) {
//
//    }
//
//    @Override
//    public void sendBroadcastAsUser(Intent intent, UserHandle user) {
//
//    }
//
//    @Override
//    public void sendBroadcastAsUser(Intent intent, UserHandle user, @Nullable String receiverPermission) {
//
//    }
//
//    @Override
//    public void sendOrderedBroadcastAsUser(Intent intent, UserHandle user, @Nullable String receiverPermission, BroadcastReceiver resultReceiver, @Nullable Handler scheduler, int initialCode, @Nullable String initialData, @Nullable Bundle initialExtras) {
//
//    }
//
//    @Override
//    public void sendStickyBroadcast(Intent intent) {
//
//    }
//
//    @Override
//    public void sendStickyOrderedBroadcast(Intent intent, BroadcastReceiver resultReceiver, @Nullable Handler scheduler, int initialCode, @Nullable String initialData, @Nullable Bundle initialExtras) {
//
//    }
//
//    @Override
//    public void removeStickyBroadcast(Intent intent) {
//
//    }
//
//    @Override
//    public void sendStickyBroadcastAsUser(Intent intent, UserHandle user) {
//
//    }
//
//    @Override
//    public void sendStickyOrderedBroadcastAsUser(Intent intent, UserHandle user, BroadcastReceiver resultReceiver, @Nullable Handler scheduler, int initialCode, @Nullable String initialData, @Nullable Bundle initialExtras) {
//
//    }
//
//    @Override
//    public void removeStickyBroadcastAsUser(Intent intent, UserHandle user) {
//
//    }
//
//    @Nullable
//    @Override
//    public Intent registerReceiver(@Nullable BroadcastReceiver receiver, IntentFilter filter) {
//        return null;
//    }
//
//    @Nullable
//    @Override
//    public Intent registerReceiver(@Nullable BroadcastReceiver receiver, IntentFilter filter, int flags) {
//        return null;
//    }
//
//    @Nullable
//    @Override
//    public Intent registerReceiver(BroadcastReceiver receiver, IntentFilter filter, @Nullable String broadcastPermission, @Nullable Handler scheduler) {
//        return null;
//    }
//
//    @Nullable
//    @Override
//    public Intent registerReceiver(BroadcastReceiver receiver, IntentFilter filter, @Nullable String broadcastPermission, @Nullable Handler scheduler, int flags) {
//        return null;
//    }
//
//    @Override
//    public void unregisterReceiver(BroadcastReceiver receiver) {
//
//    }
//
//    @Nullable
//    @Override
//    public ComponentName startService(Intent service) {
//        return null;
//    }
//
//    @Nullable
//    @Override
//    public ComponentName startForegroundService(Intent service) {
//        return null;
//    }
//
//    @Override
//    public boolean stopService(Intent service) {
//        return false;
//    }
//
//    @Override
//    public boolean bindService(Intent service, @NonNull ServiceConnection conn, int flags) {
//        return false;
//    }
//
//    @Override
//    public void unbindService(@NonNull ServiceConnection conn) {
//
//    }
//
//    @Override
//    public boolean startInstrumentation(@NonNull ComponentName className, @Nullable String profileFile, @Nullable Bundle arguments) {
//        return false;
//    }
//
//    @Override
//    public Object getSystemService(@NonNull String name) {
//        return null;
//    }
//
//    @Nullable
//    @Override
//    public String getSystemServiceName(@NonNull Class<?> serviceClass) {
//        return null;
//    }
//
//    @Override
//    public int checkPermission(@NonNull String permission, int pid, int uid) {
//        return PackageManager.PERMISSION_GRANTED;
//    }
//
//    @Override
//    public int checkCallingPermission(@NonNull String permission) {
//        return PackageManager.PERMISSION_GRANTED;
//    }
//
//    @Override
//    public int checkCallingOrSelfPermission(@NonNull String permission) {
//        return PackageManager.PERMISSION_GRANTED;
//    }
//
//    @Override
//    public int checkSelfPermission(@NonNull String permission) {
//        return PackageManager.PERMISSION_GRANTED;
//    }
//
//    @Override
//    public void enforcePermission(@NonNull String permission, int pid, int uid, @Nullable String message) {
//
//    }
//
//    @Override
//    public void enforceCallingPermission(@NonNull String permission, @Nullable String message) {
//
//    }
//
//    @Override
//    public void enforceCallingOrSelfPermission(@NonNull String permission, @Nullable String message) {
//
//    }
//
//    @Override
//    public void grantUriPermission(String toPackage, Uri uri, int modeFlags) {
//
//    }
//
//    @Override
//    public void revokeUriPermission(Uri uri, int modeFlags) {
//
//    }
//
//    @Override
//    public void revokeUriPermission(String toPackage, Uri uri, int modeFlags) {
//
//    }
//
//    @Override
//    public int checkUriPermission(Uri uri, int pid, int uid, int modeFlags) {
//        return PackageManager.PERMISSION_GRANTED;
//    }
//
//    @Override
//    public int checkCallingUriPermission(Uri uri, int modeFlags) {
//        return PackageManager.PERMISSION_GRANTED;
//    }
//
//    @Override
//    public int checkCallingOrSelfUriPermission(Uri uri, int modeFlags) {
//        return PackageManager.PERMISSION_GRANTED;
//    }
//
//    @Override
//    public int checkUriPermission(@Nullable Uri uri, @Nullable String readPermission, @Nullable String writePermission, int pid, int uid, int modeFlags) {
//        return PackageManager.PERMISSION_GRANTED;
//    }
//
//    @Override
//    public void enforceUriPermission(Uri uri, int pid, int uid, int modeFlags, String message) {
//
//    }
//
//    @Override
//    public void enforceCallingUriPermission(Uri uri, int modeFlags, String message) {
//
//    }
//
//    @Override
//    public void enforceCallingOrSelfUriPermission(Uri uri, int modeFlags, String message) {
//
//    }
//
//    @Override
//    public void enforceUriPermission(@Nullable Uri uri, @Nullable String readPermission, @Nullable String writePermission, int pid, int uid, int modeFlags, @Nullable String message) {
//
//    }
//
//    @Override
//    public Context createPackageContext(String packageName, int flags) throws PackageManager.NameNotFoundException {
//        return null;
//    }
//
//    @Override
//    public Context createContextForSplit(String splitName) throws PackageManager.NameNotFoundException {
//        return null;
//    }
//
//    @Override
//    public Context createConfigurationContext(@NonNull Configuration overrideConfiguration) {
//        return null;
//    }
//
//    @Override
//    public Context createDisplayContext(@NonNull Display display) {
//        return null;
//    }
//
//    @Override
//    public Context createDeviceProtectedStorageContext() {
//        return null;
//    }
//
//    @Override
//    public boolean isDeviceProtectedStorage() {
//        return false;
//    }
//}
//
