package com.Chamuditha.voicecalculatorchamuditha;

import androidx.appcompat.app.AppCompatActivity;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.speech.RecognizerIntent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.InterstitialAd;

import net.sourceforge.jeval.EvaluationException;
import net.sourceforge.jeval.Evaluator;

import java.util.ArrayList;
import java.util.Locale;
import java.util.StringTokenizer;

public class MainActivity extends AppCompatActivity {

    private MySession session;
    private BillinProcessor bp;


    public static InterstitialAd interstitial;
    AdView adView;
    int countad = 0;
    boolean doubleBackToExitPressedOnce = false;
    private LinearLayout rootLayout;
    private TextView textView, txtanswer;
    private LinearLayout btnSpeak;
    TextView powerButton;
    private final int REQ_CODE_SPEECH_INPUT = 100;
    private MediaPlayer mp_one;
    private int cursorPosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        AdRequest adRequest = new AdRequest.Builder().build();
        adView = new AdView(MainActivity.this);
        adView.setAdSize(AdSize.SMART_BANNER);
        adView = (AdView) findViewById(R.id.adView);
        adView.loadAd(adRequest);

        showGoogleFull();

        rootLayout = (LinearLayout) findViewById(R.id.rootLayout);
        textView = (TextView) findViewById(R.id.textView);
        btnSpeak = (LinearLayout) findViewById(R.id.btnSpeak);
        powerButton = (TextView) findViewById(R.id.power);
        txtanswer = (TextView) findViewById(R.id.answer);

        cursorPosition = 0;
        initButtons(rootLayout);
    }

    public void voice(int i) {

        mp_one = MediaPlayer.create(this, i);
        mp_one.start();
    }

    private void stopSong() {

        if (mp_one != null) {
            if (mp_one.isPlaying()) {
                mp_one.reset();// It requires again setDataSource for player object.
                mp_one.release();// Release it
            }
        }
    }

    public void initButtons(LinearLayout layout) {
        for (int i = 0; i < layout.getChildCount(); i++) {
            View v = layout.getChildAt(i);

            if (v instanceof LinearLayout)
                initButtons((LinearLayout) v);

            if (v instanceof Button) {
                v.setSoundEffectsEnabled(false);
            }
        }
    }

    public void speak(View v) {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT,
                getString(R.string.speech_prompt));
        try {
            startActivityForResult(intent, REQ_CODE_SPEECH_INPUT);
        } catch (ActivityNotFoundException a) {
            Toast.makeText(getApplicationContext(),
                    getString(R.string.speech_not_supported),
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        switch (requestCode) {
            case REQ_CODE_SPEECH_INPUT: {
                if (resultCode == RESULT_OK && null != data) {

                    ArrayList<String> result = data
                            .getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    String res = result.get(0);
                    res = changeToOperators(res);
                    textView.append(res);
                    equal(textView);
                }
                break;
            }
        }
    }

    private String changeToOperators(String str) {
        str = str.replaceAll("one", "1");
        str = str.replaceAll("two", "2");
        str = str.replaceAll("three", "3");
        str = str.replaceAll("four", "4");
        str = str.replaceAll("five", "5");
        str = str.replaceAll("six", "6");
        str = str.replaceAll("seven", "7");
        str = str.replaceAll("eight", "8");
        str = str.replaceAll("nine", "9");
        str = str.replaceAll("times?", "*");
        str = str.replaceAll("multipl(y|ied)", "*");
        str = str.replaceAll("plus", "+");
        str = str.replaceAll("minus|negative", "-");
        str = str.replaceAll("divid(ed)?", "/");
        str = str.replaceAll("over", "/");
        str = str.replaceAll("power", "^");
        str = str.replaceAll("open(ed)? bracket(s)?", "(");
        str = str.replaceAll("close(d)? bracket(s)?", ")");
        str = str.replaceAll("[a-z]", "");

        return str;
    }

    private static String convertPower(String expression, int operator) throws EvaluationException {

        StringTokenizer tokens = new StringTokenizer(expression, "^");
        String first = tokens.nextToken();
        String second = tokens.nextToken();
        Double n, p, r = 1d;
        n = Double.parseDouble(first);
        p = Double.parseDouble(second);
        if (n >= 0 && p == 0) {
            r = 1d;
        } else if (n == 0 && p >= 1) {
            r = 0d;
        } else {
            for (int i = 1; i <= p; i++) {
                r = r * n;
            }
        }
        String value = String.valueOf(r);

        return value;
    }

    private static String calculateFactorial(String expression, int factOp) {
        try {
            String num = "", num1 = "";
            int index = factOp;
            while (index > 0 && (expression.charAt(--index) + "").matches("[0-9]"))
                num += expression.charAt(index);
            for (int i = num.length() - 1; i >= 0; i--) {
                num1 = num1 + num.charAt(i);
            }
            double num_i = Integer.parseInt(num1);
            double fact = num_i;

            if (num_i == 0)
                fact = 1;

            while (num_i > 1) {
                num_i = num_i - 1;
                fact = fact * num_i;
            }
            expression = expression.substring(0, index) + fact + expression.substring(factOp + 1);

            return expression;

        } catch (NumberFormatException e) {
            return "Invalid";
        }
    }


    public void clickZero(View v) {
        stopSong();
        voice(R.raw.zero);
        cursorPosition++;
        textView.append("0");
    }

    public void clickOne(View v) {
        stopSong();
        voice(R.raw.one);
        cursorPosition++;
        textView.append("1");
    }

    public void clickTwo(View v) {
        stopSong();
        voice(R.raw.two);
        cursorPosition++;
        textView.append("2");
    }

    public void clickThree(View v) {
        stopSong();
        voice(R.raw.three);
        cursorPosition++;
        textView.append("3");
    }


    public void clickFour(View v) {
        stopSong();
        voice(R.raw.four);
        cursorPosition++;
        textView.append("4");
    }

    public void clickFive(View v) {
        stopSong();
        voice(R.raw.five);
        cursorPosition++;
        textView.append("5");
    }

    public void clickSix(View v) {
        stopSong();
        voice(R.raw.six);
        cursorPosition++;
        textView.append("6");
    }

    public void clickSeven(View v) {
        stopSong();
        voice(R.raw.seven);
        cursorPosition++;
        textView.append("7");
    }

    public void clickEight(View v) {
        stopSong();
        voice(R.raw.eight);
        cursorPosition++;
        textView.append("8");
    }

    public void clickNine(View v) {
        stopSong();
        voice(R.raw.nine);
        cursorPosition++;
        textView.append("9");
    }


    public void clickDot(View v) {
        stopSong();
        voice(R.raw.dot);
        cursorPosition++;
        textView.append(".");
    }

    public void erase(View v) {
        stopSong();

        countad++;
        if (countad % 3 == 0) {

            if (MainActivity.interstitial != null && MainActivity.interstitial.isLoaded()) {
                MainActivity.interstitial.show();
            }
        }

        voice(R.raw.allclear);
        cursorPosition = 0;
        textView.setText("");
        txtanswer.setText("");
    }

    public void clickDelete(View v) {
        stopSong();
        voice(R.raw.clear);
        CharSequence text = textView.getText();
        if (text.length() > 0) {
            cursorPosition--;
            textView.setText(text.subSequence(0, text.length() - 1));
            txtanswer.setText(text.subSequence(0, text.length() - 1));
        }
    }

    public void add(View v) {
        stopSong();
        voice(R.raw.plus);
        cursorPosition++;
        textView.append("+");
    }

    public void subtract(View v) {
        stopSong();
        voice(R.raw.minus);
        cursorPosition++;
        textView.append("-");
    }


    public void multiply(View v) {
        stopSong();
        voice(R.raw.multiply);
        cursorPosition++;
        textView.append("x");
    }

    public void divide(View v) {
        stopSong();
        voice(R.raw.divide);
        cursorPosition++;
        textView.append("/");
    }

    public void negative(View v) {
        stopSong();
        voice(R.raw.plus_min);
        cursorPosition++;
        textView.append("-");
    }

    public void openBracket(View v) {
        stopSong();
        voice(R.raw.open_peranthisis);
        cursorPosition++;
        textView.append("(");
    }


    public void closedBracket(View v) {
        stopSong();
        voice(R.raw.closing);
        cursorPosition++;
        textView.append(")");
    }


    public void power(View v) {
        stopSong();
        voice(R.raw.power);
        cursorPosition++;
        textView.append("^");
    }

    public void clickSqrt(View v) {
        stopSong();
        voice(R.raw.squre_root);
        cursorPosition++;
        textView.append("√(");
    }

    public void factorial(View v) {
        stopSong();
        voice(R.raw.factoreal);
        cursorPosition++;
        textView.append("!");
    }

    public void equal(View v) {
        stopSong();
        voice(R.raw.equals);
        Evaluator evaluator = new Evaluator();
        try {

            String expression = textView.getText().toString();
            expression = expression.replaceAll("x", "*");
            expression = expression.replaceAll("√", "sqrt");

            try {
                for (int i = expression.length() - 1; i >= 0; i--) {
                    if (expression.charAt(i) == '^')
                        expression = convertPower(expression, i);


                    if (expression.charAt(i) == '!')
                        expression = calculateFactorial(expression, i);
                }
                String answer = evaluator.evaluate(expression);
                txtanswer.setText(answer);
                cursorPosition = answer.length();

            } catch (EvaluationException e) {
                txtanswer.setText(txtanswer.getText().toString().replaceAll("\\*", "x"));

                Toast.makeText(this, "Invalid Expression", Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, " Invalid Expression", Toast.LENGTH_SHORT).show();
        }
    }

    private void showGoogleFull() {
        final AdRequest adRequest = new AdRequest.Builder().build();
        interstitial = new InterstitialAd(MainActivity.this);
        interstitial.setAdUnitId(getString(R.string.interstitial_full));

        interstitial.loadAd(adRequest);
        interstitial.setAdListener(new AdListener() {
            public void onAdLoaded() {
            }

            @Override
            public void onAdClosed() {
                interstitial.loadAd(adRequest);
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (doubleBackToExitPressedOnce) {
            super.onBackPressed();
            return;
        }
        this.doubleBackToExitPressedOnce = true;
        Toast.makeText(this, "Back Again To Exit", Toast.LENGTH_SHORT).show();
        new Handler().postDelayed(new Runnable() {

            @Override
            public void run() {
                doubleBackToExitPressedOnce = false;
            }
        }, 2000);
    }
}