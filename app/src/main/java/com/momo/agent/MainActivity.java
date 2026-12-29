package com.momo.agent;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    SharedPreferences p;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CALL_PHONE, Manifest.permission.READ_PHONE_STATE}, 1);
        }
        p = getSharedPreferences("momoagent", MODE_PRIVATE);
        if (!p.contains("MTN")) {
            p.edit().putFloat("MTN", 10000).putFloat("Telecel", 0)
                    .putFloat("cash", 0).putFloat("profit", 0)
                    .putString("history", "").apply();
        }
        showPin();
    }

    String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    LinearLayout screen(String title) {
        ScrollView s = new ScrollView(this);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(40, 40, 40, 40);
        l.setBackgroundColor(Color.parseColor("#FFCC00"));
        s.addView(l);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(30);
        t.setTextColor(Color.BLACK);
        l.addView(t);
        setContentView(s);
        return l;
    }

    TextView label(LinearLayout l, String text, int size) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(Color.BLACK);
        l.addView(t);
        return t;
    }

    Button button(LinearLayout l, String text, View.OnClickListener click) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setOnClickListener(click);
        l.addView(btn);
        return btn;
    }

    EditText input(LinearLayout l, String hint, boolean number) {
        EditText e = new EditText(this);
        e.setHint(hint);
        if (number) e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        l.addView(e);
        return e;
    }

    void showPin() {
        LinearLayout l = screen("MOMO AGENT");
        label(l, "Send Money - Cash Out - Bundle - Airtime", 16);
        final EditText pin = input(l, "Enter PIN (1234)", true);
        pin.setInputType(129);
        button(l, "LOGIN", v -> {
            if (pin.getText().toString().equals("1234")) showHome();
            else Toast.makeText(this, "Wrong PIN", Toast.LENGTH_SHORT).show();
        });
    }

    void showHome() {
        LinearLayout l = screen("MOMO AGENT");
        label(l, "MTN Float: GHS " + p.getFloat("MTN", 0), 18);
        label(l, "Telecel Float: GHS " + p.getFloat("Telecel", 0), 18);
        label(l, "Cash: GHS " + p.getFloat("cash", 0), 18);
        label(l, "Profit: GHS " + p.getFloat("profit", 0), 18);
        button(l, "CHECK BALANCE *170#", v -> dial("*170#"));
        button(l, "SEND MONEY", v -> askPhoneAmount("Send Money", "*170*1*1*%s*%s#"));
        button(l, "CASH OUT", v -> askPhoneAmount("Cash Out", "*170*2*1*%s*%s#"));
        button(l, "BUY AIRTIME", v -> askPhoneAmount("Buy Airtime", "*170*3*1*%s*%s#"));
        button(l, "BUY DATA BUNDLE", v -> dial("*170*3*2#"));
        button(l, "PAY BILL", v -> dial("*170*4#"));
        button(l, "HISTORY", v -> showHistory());
        button(l, "SHARE REPORT", v -> shareReport());
        button(l, "RESET BALANCES", v -> {
            p.edit().putFloat("MTN", 10000).putFloat("Telecel", 0)
                    .putFloat("cash", 0).putFloat("profit", 0).apply();
            showHome();
        });
    }

    void askPhoneAmount(String title, String pattern) {
        LinearLayout l = screen(title);
        final EditText phone = input(l, "Phone number", true);
        final EditText amount = input(l, "Amount", true);
        button(l, "DIAL", v -> {
            String ph = phone.getText().toString().trim();
            String am = amount.getText().toString().trim();
            if (ph.isEmpty() || am.isEmpty()) {
                Toast.makeText(this, "Enter phone and amount", Toast.LENGTH_SHORT).show();
                return;
            }
            saveHistory(title + " " + ph + " GHS " + am);
            dial(String.format(pattern, ph, am));
        });
        button(l, "BACK", v -> showHome());
    }

    void saveHistory(String item) {
        String h = p.getString("history", "");
        p.edit().putString("history", today() + " " + item + "\n" + h).apply();
    }

    void showHistory() {
        LinearLayout l = screen("HISTORY");
        String h = p.getString("history", "");
        label(l, h.isEmpty() ? "No transactions yet" : h, 16);
        button(l, "BACK", v -> showHome());
    }

    void shareReport() {
        String report = "MOMO AGENT REPORT " + today()
                + "\nMTN Float: GHS " + p.getFloat("MTN", 0)
                + "\nTelecel Float: GHS " + p.getFloat("Telecel", 0)
                + "\nCash: GHS " + p.getFloat("cash", 0)
                + "\nProfit: GHS " + p.getFloat("profit", 0)
                + "\n\n" + p.getString("history", "");
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, report);
        startActivity(Intent.createChooser(i, "Share report"));
    }

    void dial(String code) {
        String encoded = code.replace("#", "%23");
        Intent i = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + encoded));
        if (checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            i.setAction(Intent.ACTION_DIAL);
        }
        startActivity(i);
    }
}
