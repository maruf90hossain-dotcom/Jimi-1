package com.freshbd.jimi;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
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
    private WebView webView;
    private TextToSpeech textToSpeech;
    private boolean bengaliTtsReady = false;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(android.graphics.Color.rgb(7,27,24));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(7,27,24));
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = textToSpeech.setLanguage(new Locale("bn", "BD"));
                bengaliTtsReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED;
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

    private class JimiBridge {
        @JavascriptInterface
        public void speakText(String text) {
            runOnUiThread(() -> {
                if (text == null || text.trim().isEmpty()) return;
                if (textToSpeech != null && bengaliTtsReady) {
                    textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "JIMI_REPLY");
                } else {
                    Toast.makeText(MainActivity.this, "বাংলা ভয়েস চালু নেই। ফোনের Text-to-Speech সেটিংসে বাংলা ভয়েস ইনস্টল করুন।", Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface
        public void startVoiceInput() {
            runOnUiThread(() -> {
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD");
                intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "JIMI-কে বলুন");
                try {
                    startActivityForResult(intent, VOICE_REQUEST);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(MainActivity.this, "এই ফোনে ভয়েস ইনপুট অ্যাপ নেই", Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_REQUEST && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                String spoken = results.get(0).replace("\\", "\\\\").replace("'", "\\'").replace("\n", " ");
                webView.evaluateJavascript("document.getElementById('message').value='" + spoken + "';document.getElementById('send').click();", null);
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
