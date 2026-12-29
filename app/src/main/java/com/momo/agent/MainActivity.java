package com.momo.agent;
import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    SharedPreferences p;
    TextView info, historyText;
    EditText pin, phone, amount, commission, setFloat;
    Spinner network, type;
    String history;

    protected void onCreate(Bundle b){
        super.onCreate(b);
        p=getSharedPreferences("agent",MODE_PRIVATE);
        if(!p.contains("MTN")){
            p.edit().putFloat("MTN",10000).putFloat("Telecel",0)
            .putFloat("AT",0).putFloat("cash",0).putFloat("profit",0)
            .putString("history","No transactions yet").apply();
        }
        history=p.getString("history","");
        showPin();
    }
    void showPin(){
        LinearLayout l=layout();
        l.addView(text("Momo Agent Business",28));
        l.addView(text("MTN • Telecel • AT",18));
        pin=input("Enter PIN 1234"); pin.setInputType(129); l.addView(pin);
        Button btn=button("LOGIN");
        btn.setOnClickListener(v->{
            if(pin.getText().toString().equals("1234")) showHome();
            else toast("Wrong PIN");
        });
        l.addView(btn); setContentView(l);
    }
    void showHome(){
        LinearLayout l=layout();
        info=text("",18); l.addView(info);

        network=new Spinner(this);
        network.setAdapter(adapter(new String[]{"MTN","Telecel","AT"}));
        l.addView(network);

        type=new Spinner(this);
        type.setAdapter(adapter(new String[]{"Deposit","Withdraw"}));
        l.addView(type);

        phone=input("Customer phone number"); phone.setInputType(3); l.addView(phone);
        amount=input("Amount GHS"); amount.setInputType(8194); l.addView(amount);
        commission=input("Commission GHS (optional)"); commission.setInputType(8194); l.addView(commission);

        Button save=button("SAVE TRANSACTION");
        save.setOnClickListener(v->transact()); l.addView(save);

        setFloat=input("Set float for selected network"); setFloat.setInputType(8194); l.addView(setFloat);
        Button set=button("UPDATE FLOAT / CASH");
        set.setOnClickListener(v->{
            try{
                float v1=Float.parseFloat(setFloat.getText().toString());
                p.edit().putFloat(network.getSelectedItem().toString(),v1).apply();
                toast("Float updated"); update();
            }catch(Exception e){toast("Enter float amount");}
        });
        l.addView(set);

        l.addView(text("History",20));
        historyText=text(history,15); historyText.setGravity(Gravity.LEFT);
        l.addView(historyText);

        ScrollView s=new ScrollView(this); s.addView(l);
        update(); setContentView(s);
    }
    void transact(){
        try{
            String net=network.getSelectedItem().toString();
            String tp=type.getSelectedItem().toString();
            float amt=Float.parseFloat(amount.getText().toString());
            float com=commission.getText().toString().isEmpty()?0:
                Float.parseFloat(commission.getText().toString());
            float bal=p.getFloat(net,0), cash=p.getFloat("cash",0);
            if(tp.equals("Deposit")){
                if(amt>bal){toast("Not enough "+net+" float");return;}
                bal-=amt; cash+=amt;
            }else{
                if(amt>cash && cash>0){toast("Check cash in hand");}
                bal+=amt; cash-=amt;
            }
            String line=tp+" "+net+" GHS"+amt+" | "+phone.getText()
                +" | Com:"+com;
            history=history.equals("No transactions yet")?line:line+"\n"+history;
            p.edit().putFloat(net,bal).putFloat("cash",cash)
             .putFloat("profit",p.getFloat("profit",0)+com)
             .putString("history",history).apply();
            amount.setText(""); phone.setText(""); commission.setText("");
            update(); toast("Saved King");
        }catch(Exception e){toast("Enter amount");}
    }
    void update(){
        info.setText("Welcome King 👑\nMTN Float: GHS "+p.getFloat("MTN",0)
        +"\nTelecel Float: GHS "+p.getFloat("Telecel",0)
        +"\nAT Float: GHS "+p.getFloat("AT",0)
        +"\nCash in Hand: GHS "+p.getFloat("cash",0)
        +"\nTotal Commission Profit: GHS "+p.getFloat("profit",0));
        if(historyText!=null) historyText.setText(history);
    }
    ArrayAdapter<String> adapter(String[] a){
        return new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,a);
    }
    LinearLayout layout(){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(50,60,50,50); return l;
    }
    TextView text(String t,int s){
        TextView v=new TextView(this); v.setText(t); v.setTextSize(s);
        v.setGravity(Gravity.CENTER); v.setPadding(0,15,0,15); return v;
    }
    EditText input(String h){EditText e=new EditText(this);e.setHint(h);return e;}
    Button button(String t){Button b=new Button(this);b.setText(t);return b;}
    void toast(String t){Toast.makeText(this,t,Toast.LENGTH_SHORT).show();}
}
