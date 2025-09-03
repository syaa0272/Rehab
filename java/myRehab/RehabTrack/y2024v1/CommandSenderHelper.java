package myRehab.RehabTrack.y2024v1;

import android.util.Log;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Helper class to send "start" and "stop" commands to the middleware server
 * with automatic retries and callback handling.
 */
public class CommandSenderHelper {
    private static final String TAG = "CommandSenderHelper";
    private static final String SERVER_URL = "https://rehabtrack-middlewareserver.onrender.com/send-command";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private static final OkHttpClient client = new OkHttpClient();

    /**
     * Callback interface for command results.
     */
    public interface CommandCallback {
        void onSuccess();
        void onFailure();
    }

    /**
     * Sends a "start" command with a countdownRemaining value.
     *
     * @param countdownRemaining Time remaining in seconds
     * @param callback Callback to handle success or failure
     */
    public static void sendStartCommand(int countdownRemaining, CommandCallback callback) {
        sendCommandWithRetry("start", countdownRemaining, callback, 3);
    }

    /**
     * Sends a "stop" command.
     *
     * @param callback Callback to handle success or failure
     */
    public static void sendStopCommand(CommandCallback callback) {
        String command = "stop";
        int countdownRemaining = 0; // not needed for "stop" but kept for compatibility
        sendCommandWithRetry(command, countdownRemaining, callback, 3);
    }

    /**
     * Sends the given command to the server, with retries on failure.
     *
     * @param command The command string ("start" or "stop")
     * @param countdownRemaining Time remaining (only relevant for "start")
     * @param callback Callback for result
     * @param retriesLeft Number of retry attempts remaining
     */
    private static void sendCommandWithRetry(String command, int countdownRemaining, CommandCallback callback, int retriesLeft) {
        try {
            JSONObject json = new JSONObject();
            json.put("command", command);
            json.put("from", "master_app");

            if ("start".equals(command)) {
                json.put("countdownRemaining", countdownRemaining);
            }

            RequestBody body = RequestBody.create(json.toString(), JSON);

            Request request = new Request.Builder()
                    .url(SERVER_URL)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new okhttp3.Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "Failed to send command: " + command + " | Error: " + e.getMessage());
                    if (retriesLeft > 0) {
                        Log.d(TAG, "Retrying... attempts left: " + (retriesLeft - 1));
                        sendCommandWithRetry(command, countdownRemaining, callback, retriesLeft - 1);
                    } else {
                        if (callback != null) callback.onFailure();
                    }
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "Command '" + command + "' sent successfully");
                        if (callback != null) callback.onSuccess();
                    } else {
                        Log.e(TAG, "Command '" + command + "' failed with HTTP " + response.code());
                        if (retriesLeft > 0) {
                            Log.d(TAG, "Retrying... attempts left: " + (retriesLeft - 1));
                            sendCommandWithRetry(command, countdownRemaining, callback, retriesLeft - 1);
                        } else {
                            if (callback != null) callback.onFailure();
                        }
                    }
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "Exception in sendCommand('" + command + "'): " + e.getMessage());
            if (retriesLeft > 0) {
                Log.d(TAG, "Retrying due to exception... attempts left: " + (retriesLeft - 1));
                sendCommandWithRetry(command, countdownRemaining, callback, retriesLeft - 1);
            } else {
                if (callback != null) callback.onFailure();
            }
        }
    }
}
