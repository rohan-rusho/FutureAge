package com.raje.hindi;

import android.app.DatePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText inputBirthDate, inputFutureYear;
    private TextView textFutureAgeResult;
    private CardView resultCardFutureAge;
    private AppCompatButton btnCalculateFutureAge, btnCopyFutureAge, btnShareFutureAge, btnResetFutureAge;

    private String birthDateStr = "";
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputBirthDate = findViewById(R.id.inputBirthDate);
        inputFutureYear = findViewById(R.id.inputFutureYear);
        textFutureAgeResult = findViewById(R.id.textFutureAgeResult);
        resultCardFutureAge = findViewById(R.id.resultCardFutureAge);

        btnCalculateFutureAge = findViewById(R.id.btnCalculateFutureAge);
        btnCopyFutureAge = findViewById(R.id.btnCopyFutureAge);
        btnShareFutureAge = findViewById(R.id.btnShareFutureAge);
        btnResetFutureAge = findViewById(R.id.btnResetFutureAge);

        inputBirthDate.setOnClickListener(view -> showDatePicker(inputBirthDate));
        btnCalculateFutureAge.setOnClickListener(view -> calculateFutureAge());
        btnCopyFutureAge.setOnClickListener(view -> copyResultToClipboard());
        btnShareFutureAge.setOnClickListener(view -> shareResult());
        btnResetFutureAge.setOnClickListener(view -> resetForm());
    }

    private void showDatePicker(EditText target) {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog picker = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    cal.set(year, month, day);
                    String dateStr = sdf.format(cal.getTime());
                    target.setText(dateStr);
                    birthDateStr = dateStr;
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        picker.show();
    }

    private void calculateFutureAge() {
        String futureYearStr = inputFutureYear.getText().toString().trim();

        if(TextUtils.isEmpty(birthDateStr)) {
            inputBirthDate.setError("Select birthdate");
            return;
        }
        if(TextUtils.isEmpty(futureYearStr)) {
            inputFutureYear.setError("Enter future year");
            return;
        }

        int futureYear;
        try {
            futureYear = Integer.parseInt(futureYearStr);
            if (futureYear < 1900 || futureYear > 9999) throw new NumberFormatException();
        } catch (Exception e) {
            inputFutureYear.setError("Enter a valid year");
            return;
        }

        try {
            Calendar birth = Calendar.getInstance();
            birth.setTime(sdf.parse(birthDateStr));
            int birthYear = birth.get(Calendar.YEAR);

            int age = futureYear - birthYear;

            if (age < 0) {
                inputFutureYear.setError("Year must be after birthdate");
                return;
            }
            int birthMonth = birth.get(Calendar.MONTH);
            int birthDay = birth.get(Calendar.DAY_OF_MONTH);

            Calendar onBirthday = Calendar.getInstance();
            onBirthday.set(Calendar.YEAR, futureYear);
            onBirthday.set(Calendar.MONTH, birthMonth);
            onBirthday.set(Calendar.DAY_OF_MONTH, birthDay);

            String result = "On " + futureYear + "-"
                    + String.format("%02d", birthMonth + 1)
                    + "-" + String.format("%02d", birthDay)
                    + " your age will be: " + age;

            textFutureAgeResult.setText(result);
            resultCardFutureAge.setVisibility(View.VISIBLE);
            btnCopyFutureAge.setVisibility(View.VISIBLE);
            btnShareFutureAge.setVisibility(View.VISIBLE);

        } catch(Exception e) {
            Toast.makeText(this, "Invalid date or year", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResultToClipboard() {
        String result = textFutureAgeResult.getText().toString();
        if (TextUtils.isEmpty(result) || result.contains("--")) {
            Toast.makeText(this, "No result to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("FutureAge Result", result);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Result copied to clipboard!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        String result = textFutureAgeResult.getText().toString();
        if (TextUtils.isEmpty(result) || result.contains("--")) {
            Toast.makeText(this, "No result to share", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, "FutureAge:\n" + result);
        sendIntent.setType("text/plain");
        Intent shareIntent = Intent.createChooser(sendIntent, "Share via");
        startActivity(shareIntent);
    }

    private void resetForm() {
        inputBirthDate.setText("");
        inputFutureYear.setText("");
        birthDateStr = "";
        resultCardFutureAge.setVisibility(View.GONE);
        btnCopyFutureAge.setVisibility(View.GONE);
        btnShareFutureAge.setVisibility(View.GONE);
    }
}