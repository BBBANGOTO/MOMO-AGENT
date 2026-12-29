package com.momo.agent;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    SharedPreferences prefs;
    double balance;
    String history;
    TextView balanceText, historyText;
    EditText amountInput, pinInput;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("momo", MODE_PRIVATE);
        balance = prefs.getFloat("balance", 0);
        history = prefs.getString("history", "No transactions yet");
        showPin();
    }

    void showPin() {
        LinearLayout l = layout();
        l.addView(text("Momo Agent", 32));
        l.addView(text("Enter PIN", 20));
        pinInput = input("PIN (1234)");
        pinInput.setInputType(129);
        l.addView(pinInput);
        Button btn = button("LOGIN");
        btn.setOnClickListener(v -> {
            if (pinInput.getText().toString().equals("1234")) showHome();
            else toast("Wrong PIN");
        });
        l.addView(btn);
        setContentView(l);
    }

    void showHome() {
        LinearLayout l = layout();
        l.addView(text("Welcome King 👑", 28));
        balanceText = text("", 24);
        l.addView(balanceText);
        amountInput = input("Enter amount GHS");
        amountInput.setInputType(8194);
        l.addView(amountInput);

        Button dep = button("DEPOSIT");
        dep.setOnClickListener(v -> transact(true));
        l.addView(dep);

        Button wit = button("WITHDRAW");
        wit.setOnClickListener(v -> transact(false));
        l.addView(wit);

        l.addView(text("History", 20));
        historyText = text(history, 16);
        historyText.setGravity(Gravity.LEFT);
        ScrollView s = new ScrollView(this);
        s.addView(historyText);
        l.addView(s);
        update();
        setContentView(l);
    }

    void transact(boolean isDeposit) {
        try {
            double amt = Double.parseDouble(amountInput.getText().toString());
            if (amt <= 0) { toast("Enter correct amount"); return; }
            if (!isDeposit && amt > balance) { toast("Insufficient balance"); return; }
            balance += isDeposit ? amt : -amt;
            String line = (isDeposit ? "Deposit +" : "Withdraw -") + amt + " | Bal: " + balance;
            history = history.equals("No transactions yet") ? line : line + "\n" + history;
            prefs.edit().putFloat("balance", (float) balance)
                        .putString("history", history).apply();
            amountInput.setText("");
            update();
            toast("Success");
        } catch (Exception e) { toast("Enter amount first"); }
    }

    void update() {
        balanceText.setText("Balance: GHS " + balance);
        historyText.setText(history);
    }

    LinearLayout layout() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        l.setPadding(50, 80, 50, 50);
        return l;
    }
    TextView text(String t, int size) {
        TextView v = new TextView(this);
        v.setText(t); v.setTextSize(size); v.setGravity(Gravity.CENTER);
        v.setPadding(0, 20, 0, 20); return v;
    }
    EditText input(String hint) {
        EditText e = new EditText(this); e.setHint(hint); return e;
    }
    Button button(String t) {
        Button b = new Button(this); b.setText(t); return b;
    }
    void toast(String t) { Toast.makeText(this, t, Toast.LENGTH_SHORT).show(); }
}
