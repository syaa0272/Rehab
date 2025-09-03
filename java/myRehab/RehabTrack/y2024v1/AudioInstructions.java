package myRehab.RehabTrack.y2024v1;

import android.content.Context;
import android.os.Build;
import android.speech.tts.TextToSpeech;
import android.util.Log;

import java.util.Locale;

public class AudioInstructions {
    TextToSpeech textToSpeech;
    Boolean supported = Boolean.FALSE;

    // Initialization: onCreate Method
    public void setTextToSpeech(Context context) {
        textToSpeech = new TextToSpeech(context, new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) {
                    int result = textToSpeech.setLanguage(Locale.ENGLISH);

                    if (result == TextToSpeech.LANG_MISSING_DATA
                            || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        Log.e("TTS", "Language not supported");
                    } else {
                        // Success
                        Log.i("TTS", "Language supported");
                        supported = Boolean.TRUE;
                    }
                } else {
                    Log.e("TTS", "Initialization failed");
                }
            }
        });
    }

    public void generateAudio(String text) {
        if (supported) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
            } else {
                textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null);
            }
        }
    }
    public void stopAudio() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            supported = Boolean.FALSE;
            textToSpeech = null;
        }
    }
}
