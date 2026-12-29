package com.momo.agent;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    int balance = 0;
    TextView balanceText;
    EditText amountInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(50, 50, 50, 50);

        TextView title = new TextView(this);
        title.setText("Welcome King");
        title.setTextSize(32);
        title.setGravity(Gravity.CENTER);

        balanceText = new TextView(this);
        balanceText.setText("Balance: GHS 0");
        balanceText.setTextSize(24);
        balanceText.setGravity(Gravity.CENTER);
        balanceText.setPadding(0, 40, 0, 40);

        amountInput = new EditText(this);
        amountInput.setHint("Enter amount e.g. 50");
        amountInput.setInputType(2);
        amountInput.setGravity(Gravity.CENTER);
        amountInput.setTextSize(20);

        Button depositBtn = new Button(this);
        depositBtn.setText("DEPOSIT");
        depositBtn.setOnClickListener(v -> {
            int amount = getAmount();
            if (amount > 0) {
                balance += amount;
                updateBalance();
                amountInput.setText("");
            }
        });

        Button withdrawBtn = new Button(this);
        withdrawBtn.setText("WITHDRAW");
        withdrawBtn.setOnClickListener(v -> {
            int amount = getAmount();
            if (amount > 0) {
                if (amount > balance) {
                    Toast.makeText(this, "Insufficient balance King", Toast.LENGTH_SHORT).show();
                } else {
                    balance -= amount;
                    updateBalance();
                    amountInput.setText("");
                }
            }
        });

        layout.addView(title);
        layout.addView(balanceText);
        layout.addView(amountInput);
        layout.addView(depositBtn);
        layout.addView(withdrawBtn);
        setContentView(layout);
    }

    int getAmount() {
        String text = amountInput.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, "Enter amount first", Toast.LENGTH_SHORT).show();
            return 0;
        }
        return Integer.parseInt(text);
    }

    void updateBalance() {
        balanceText.setText("Balance: GHS " + balance);
    }
}
