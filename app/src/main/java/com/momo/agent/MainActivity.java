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
    Spinner network;
    String history;

    protected void onCreate(Bundle b){
        super.onCreate(b);
        p=getSharedPreferences("agent",MODE_PRIVATE);
        if(!p.contains("MTN"))p.edit().putFloat("MTN",10000)
            .putFloat("Telecel",0).putFloat("AT",0).putFloat("cash",0)
            .putFloat("profit",0).putString("history","No transactions yet").apply();
        history=p.getString("history",""); showPin();
    }
    void showPin(){
        LinearLayout l=layout();l.setBackgroundColor(Color.parseColor("#FFCC00"));
        l.addView(text("👑 mAgent",36));
        l.addView(text("Cash In • Cash Out • Bundle • Airtime",17));
        pin=input("Enter PIN 1234");pin.setInputType(129);l.addView(pin);
        Button btn=button("LOGIN",Color.BLACK,Color.WHITE);
        btn.setOnClickListener(v->{
            if(pin.getText().toString().equals("1234"))showHome();
            else toast("Wrong PIN");});
        l.addView(btn);setContentView(l);
    }
    void showHome(){
        LinearLayout l=layout();
        l.addView(text("👑 mAgent",30));
        info=text("",17);l.addView(info);
        network=new Spinner(this);
        network.setAdapter(new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_dropdown_item,
            new String[]{"MTN","Telecel","AT"}));
        l.addView(network);
        phone=input("Customer number");phone.setInputType(3);l.addView(phone);
        amount=input("Amount GHS");amount.setInputType(8194);l.addView(amount);
        commission=input("Commission GHS (optional)");commission.setInputType(8194);l.addView(commission);

        l.addView(service("💰 CASH IN","Cash In"));
        l.addView(service("💸 CASH OUT","Cash Out"));
        l.addView(service("🌐 BUNDLE","Bundle"));
        l.addView(service("📱 AIRTIME","Airtime"));

        Button bal=button("⚖️ BALANCE",Color.parseColor("#0066CC"),Color.WHITE);
        bal.setTextSize(20);bal.setOnClickListener(v->dial());l.addView(bal);

        l.addView(text("History",20));
        historyText=text(history,15);historyText.setGravity(Gravity.LEFT);
        l.addView(historyText);
        ScrollView s=new ScrollView(this);s.addView(l);
        update();setContentView(s);
    }
    Button service(String label,String tp){
        Button b=button(label,Color.parseColor("#FFCC00"),Color.BLACK);
        b.setTextSize(22);
        b.setOnClickListener(v->{ if(save(tp)) dial(); });
        return b;
    }
    boolean save(String tp){
        try{
            String net=network.getSelectedItem().toString();
            float amt=Float.parseFloat(amount.getText().toString());
            if(phone.getText().toString().length()<9){toast("Enter customer number");return false;}
            float com=commission.getText().toString().isEmpty()?0:
                Float.parseFloat(commission.getText().toString());
            float bal=p.getFloat(net,0),cash=p.getFloat("cash",0);
            if(tp.equals("Cash Out")){bal+=amt;cash-=amt;}
            else{bal-=amt;if(tp.equals("Cash In"))cash+=amt;}
            String line=tp+" "+net+" GHS"+amt+" | "+phone.getText()+" | Com:"+com;
            history=history.equals("No transactions yet")?line:line+"\n"+history;
            p.edit().putFloat(net,bal).putFloat("cash",cash)
             .putFloat("profit",p.getFloat("profit",0)+com)
             .putString("history",history).apply();
            update();toast(tp+" saved, enter PIN in USSD");
            return true;
        }catch(Exception e){toast("Enter number and amount first");return false;}
    }
    void dial(){
        String net=network.getSelectedItem().toString();
        String code=net.equals("MTN")?"*170#":net.equals("Telecel")?"*110#":"*500#";
        startActivity(new Intent(Intent.ACTION_DIAL,Uri.parse("tel:"+Uri.encode(code))));
    }
    void update(){
        info.setText("MTN: GHS "+p.getFloat("MTN",0)+"  Telecel: GHS "+p.getFloat("Telecel",0)
        +"\nAT: GHS "+p.getFloat("AT",0)+"  Cash: GHS "+p.getFloat("cash",0)
        +"\nProfit: GHS "+p.getFloat("profit",0));
        if(historyText!=null)historyText.setText(history);
    }
    LinearLayout layout(){LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);l.setPadding(40,50,40,50);return l;}
    TextView text(String t,int s){TextView v=new TextView(this);v.setText(t);
        v.setTextSize(s);v.setGravity(Gravity.CENTER);v.setPadding(0,12,0,12);return v;}
    EditText input(String h){EditText e=new EditText(this);e.setHint(h);e.setTextSize(20);return e;}
    Button button(String t,int bg,int fg){Button b=new Button(this);b.setText(t);
        b.setBackgroundColor(bg);b.setTextColor(fg);b.setPadding(0,35,0,35);return b;}
    void toast(String t){Toast.makeText(this,t,Toast.LENGTH_LONG).show();}
}
