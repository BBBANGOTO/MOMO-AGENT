package com.momo.agent;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    int balance = 0;
    TextView balanceText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(50, 50, 50, 50);

        TextView title = new TextView(this);
        title.setText("MomoAgent\nWelcome King");
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);

        balanceText = new TextView(this);
        balanceText.setText("\nBalance: GHS 0\n");
        balanceText.setTextSize(24);
        balanceText.setGravity(Gravity.CENTER);

        Button deposit = new Button(this);
        deposit.setText("DEPOSIT GHS 100");
        deposit.setOnClickListener(v -> {
            balance += 100;
            updateBalance();
            Toast.makeText(this, "Deposit Successful", Toast.LENGTH_SHORT).show();
        });

        Button withdraw = new Button(this);
        withdraw.setText("WITHDRAW GHS 100");
        withdraw.setOnClickListener(v -> {
            if (balance >= 100) {
                balance -= 100;
                updateBalance();
                Toast.makeText(this, "Withdraw Successful", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Insufficient Balance", Toast.LENGTH_SHORT).show();
            }
        });

        layout.addView(title);
        layout.addView(balanceText);
        layout.addView(deposit);
        layout.addView(withdraw);

        setContentView(layout);
    }

    void updateBalance() {
        balanceText.setText("\nBalance: GHS " + balance + "\n");
    }
}
