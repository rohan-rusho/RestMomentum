package com.appultraer.restmomentum;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextRest, editTextWork;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextRest = findViewById(R.id.editTextRest);
        editTextWork = findViewById(R.id.editTextWork);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBalanceIndex();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateBalanceIndex() {
        String restStr = editTextRest.getText().toString().trim();
        String workStr = editTextWork.getText().toString().trim();

        if (restStr.isEmpty() || workStr.isEmpty()) {
            Toast.makeText(this, "Enter both rest time and work time.", Toast.LENGTH_SHORT).show();
            return;
        }

        double rest, work;
        try {
            rest = Double.parseDouble(restStr);
            work = Double.parseDouble(workStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers only.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (rest < 0 || work < 0) {
            resultText = "Time values can't be negative.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }
        if (work == 0 && rest == 0) {
            resultText = "You need to enter at least some work or rest!";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }
        if (work == 0) {
            resultText = "Balance index: Infinite (all rest, no work!)";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
            return;
        }

        double index = rest / work;
        DecimalFormat df = new DecimalFormat("#.##");

        String msg;
        if (index < 0.15) {
            msg = "Very low rest—risk of burnout!";
        } else if (index < 0.33) {
            msg = "Low rest. Try to relax more.";
        } else if (index < 0.67) {
            msg = "Some balance, but could use more rest.";
        } else if (index < 1.2) {
            msg = "Well balanced!";
        } else {
            msg = "Heavily rest-oriented. Nice recovery time!";
        }

        resultText = "Balance Index: " + df.format(index) + "\n" + msg;
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("RestMomentum Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextRest.setText("");
        editTextWork.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}