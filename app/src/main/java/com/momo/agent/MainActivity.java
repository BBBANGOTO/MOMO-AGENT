package com.momo.agent;
import android.app.Activity;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    SharedPreferences p;
    TextView info,historyText;
    EditText pin,phone,amount,commission;
    Spinner network,type;
    String history;

    protected void onCreate(Bundle b){
        super.onCreate(b);
        p=getSharedPreferences("agent",MODE_PRIVATE);
        if(!p.contains("MTN")) p.edit().putFloat("MTN",10000)
            .putFloat("Telecel",0).putFloat("AT",0)
            .putFloat("cash",0).putFloat("profit",0)
            .putString("history","No transactions yet").apply();
        history=p.getString("history","");
        showPin();
    }
    void showPin(){
        LinearLayout l=layout(); l.setBackgroundColor(Color.parseColor("#FFCC00"));
        l.addView(text("mAgent",34));
        l.addView(text("Cash In • Cash Out • Send Money",17));
        pin=input("Enter PIN 1234"); pin.setInputType(129); l.addView(pin);
        Button btn=button("LOGIN",Color.BLACK,Color.WHITE);
        btn.setOnClickListener(v->{
            if(pin.getText().toString().equals("1234")) showHome();
            else toast("Wrong PIN");
        });
        l.addView(btn); setContentView(l);
    }
    void showHome(){
        LinearLayout l=layout();
        l.addView(text("mAgent King 👑",28));
        info=text("",17); l.addView(info);

        network=new Spinner(this);
        network.setAdapter(adapter(new String[]{"MTN","Telecel","AT"}));
        l.addView(network);

        // mBanqer style buttons
        l.addView(bigBtn("💰 CASH IN / DEPOSIT","Deposit"));
        l.addView(bigBtn("💸 CASH OUT / WITHDRAW","Withdraw"));
        l.addView(bigBtn("📲 SEND MONEY","Send Money"));
        l.addView(bigBtn("📱 AIRTIME","Airtime"));

        Button bal=button("CHECK BALANCE (USSD)",Color.parseColor("#0066CC"),Color.WHITE);
        bal.setOnClickListener(v->dial()); l.addView(bal);

        l.addView(text("After USSD success, record here:",18));
        type=new Spinner(this);
        type.setAdapter(adapter(new String[]{"Deposit","Withdraw","Send Money","Airtime"}));
        l.addView(type);
        phone=input("Customer phone number"); phone.setInputType(3); l.addView(phone);
        amount=input("Amount GHS"); amount.setInputType(8194); l.addView(amount);
        commission=input("Commission GHS (optional)"); commission.setInputType(8194); l.addView(commission);

        Button save=button("SAVE RECORD",Color.parseColor("#009900"),Color.WHITE);
        save.setOnClickListener(v->transact()); l.addView(save);

        l.addView(text("History",20));
        historyText=text(history,15); historyText.setGravity(Gravity.LEFT);
        l.addView(historyText);

        ScrollView s=new ScrollView(this); s.addView(l);
        update(); setContentView(s);
    }
    Button bigBtn(String label,String tp){
        Button b=button(label,Color.parseColor("#FFCC00"),Color.BLACK);
        b.setTextSize(20); b.setPadding(0,35,0,35);
        b.setOnClickListener(v->{
            type.setSelection(tp.equals("Deposit")?0:tp.equals("Withdraw")?1:tp.equals("Send Money")?2:3);
            toast(tp+" - finish in USSD, then record");
            dial();
        });
        return b;
    }
    void dial(){
        String net=network.getSelectedItem().toString();
        String code=net.equals("MTN")?"*170#":net.equals("Telecel")?"*110#":"*500#";
        startActivity(new Intent(Intent.ACTION_DIAL,
            Uri.parse("tel:"+Uri.encode(code))));
    }
    void transact(){
        try{
            String net=network.getSelectedItem().toString();
            String tp=type.getSelectedItem().toString();
            float amt=Float.parseFloat(amount.getText().toString());
            float com=commission.getText().toString().isEmpty()?0:
                Float.parseFloat(commission.getText().toString());
            float bal=p.getFloat(net,0),cash=p.getFloat("cash",0);
            if(tp.equals("Deposit")||tp.equals("Send Money")||tp.equals("Airtime")){
                bal-=amt; if(tp.equals("Deposit")) cash+=amt;
            }else{ bal+=amt; cash-=amt; }
            String line=tp+" "+net+" GHS"+amt+" | "+phone.getText()+" | Com:"+com;
            history=history.equals("No transactions yet")?line:line+"\n"+history;
            p.edit().putFloat(net,bal).putFloat("cash",cash)
             .putFloat("profit",p.getFloat("profit",0)+com)
             .putString("history",history).apply();
            amount.setText("");phone.setText("");commission.setText("");
            update();toast("Saved King");
        }catch(Exception e){toast("Enter amount");}
    }
    void update(){
        info.setText("MTN Float: GHS "+p.getFloat("MTN",0)
        +"\nTelecel: GHS "+p.getFloat("Telecel",0)
        +"   AT: GHS "+p.getFloat("AT",0)
        +"\nCash: GHS "+p.getFloat("cash",0)
        +"   Profit: GHS "+p.getFloat("profit",0));
        if(historyText!=null)historyText.setText(history);
    }
    ArrayAdapter<String> adapter(String[] a){
        return new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,a);}
    LinearLayout layout(){LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);l.setPadding(40,50,40,50);return l;}
    TextView text(String t,int s){TextView v=new TextView(this);v.setText(t);
        v.setTextSize(s);v.setGravity(Gravity.CENTER);v.setPadding(0,12,0,12);return v;}
    EditText input(String h){EditText e=new EditText(this);e.setHint(h);return e;}
    Button button(String t,int bg,int fg){Button b=new Button(this);b.setText(t);
        b.setBackgroundColor(bg);b.setTextColor(fg);b.setPadding(0,25,0,25);return b;}
    void toast(String t){Toast.makeText(this,t,Toast.LENGTH_SHORT).show();}
}
