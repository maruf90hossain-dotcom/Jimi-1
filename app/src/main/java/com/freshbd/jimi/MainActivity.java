package com.freshbd.jimi;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int VOICE_REQUEST = 701;
    private static final int MIC_PERMISSION_REQUEST = 702;
    private WebView webView;
    private TextToSpeech textToSpeech;
    private boolean bengaliTtsReady = false;
    private boolean ttsInitialized = false;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(android.graphics.Color.rgb(7,27,24));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(7,27,24));
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS && textToSpeech != null) {
                ttsInitialized = true;
                int result = textToSpeech.setLanguage(new Locale("bn", "BD"));
                bengaliTtsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
        webView = new WebView(this);
        webView.setBackgroundColor(android.graphics.Color.rgb(7,27,24));
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.addJavascriptInterface(new JimiBridge(), "JIMI");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }

    private void launchVoiceInput() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, MIC_PERMISSION_REQUEST);
            return;
        }
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD");
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "bn-BD");
        intent.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "JIMI-কে বলুন");
        try {
            startActivityForResult(intent, VOICE_REQUEST);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "ভয়েস টাইপিংয়ের জন্য Google app বা Speech Services ইনস্টল/আপডেট করুন।", Toast.LENGTH_LONG).show();
        } catch (SecurityException e) {
            Toast.makeText(this, "মাইক্রোফোন ব্যবহারের অনুমতি পাওয়া যায়নি।", Toast.LENGTH_LONG).show();
        }
    }

    private class JimiBridge {
        @JavascriptInterface
        public void speakText(String text) {
            runOnUiThread(() -> {
                if (text == null || text.trim().isEmpty()) return;
                if (textToSpeech != null && ttsInitialized && bengaliTtsReady) {
                    textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "JIMI_REPLY");
                } else {
                    Toast.makeText(MainActivity.this,
                            "বাংলা ভয়েস পাওয়া যায়নি। Settings থেকে বাংলা Text-to-Speech voice ইনস্টল করুন।",
                            Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface
        public void startVoiceInput() {
            runOnUiThread(() -> launchVoiceInput());
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == MIC_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchVoiceInput();
            } else {
                Toast.makeText(this, "JIMI-তে কথা বলতে Microphone permission Allow করতে হবে।", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_REQUEST) {
            if (resultCode == RESULT_OK && data != null) {
                ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (results != null && !results.isEmpty() && webView != null) {
                    String spoken = org.json.JSONObject.quote(results.get(0));
                    webView.evaluateJavascript("(function(){var m=document.getElementById('message');if(m){m.value=" + spoken + ";document.getElementById('send').click();}})();", null);
                }
            } else if (resultCode == RESULT_CANCELED) {
                Toast.makeText(this, "কথা শোনা বাতিল হয়েছে। আবার মাইক্রোফোন চাপুন।", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override protected void onDestroy() {
        if (textToSpeech != null) { textToSpeech.stop(); textToSpeech.shutdown(); }
        if (webView != null) webView.destroy();
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack(); else super.onBackPressed();
    }
}