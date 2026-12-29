herepackage com.momo.agent;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.telecom.*;
import android.view.Gravity;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    SharedPreferences p;
    TextView info,historyText;
    EditText pin,amount,commission;
    AutoCompleteTextView phone;
    Spinner network,simMTN,simTelecel,simAT;
    CheckBox chkSuggest,chkAsk,chkBackup;
    EditText limitCash,limitAirtime,customName,customPattern;
    String history,filter="All";
    String[] simOptions={"None","SIM 1","SIM 2"};

    protected void onCreate(Bundle b){
        super.onCreate(b);
        if(checkSelfPermission(Manifest.permission.CALL_PHONE)!=PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.CALL_PHONE,
                Manifest.permission.READ_PHONE_STATE},1);
        p=getSharedPreferences("agent",MODE_PRIVATE);
        if(!p.contains("MTN"))p.edit().putFloat("MTN",10000).putFloat("Telecel",0)
            .putFloat("AT",0).putFloat("cash",0).putFloat("profit",0)
            .putString("history","").putString("simMTN","SIM 1")
            .putString("simTelecel","SIM 2").putString("simAT","None")
            .putBoolean("suggest",true).putBoolean("ask",true)
            .putBoolean("backup",true).putFloat("limitCash",5000)
            .putFloat("limitAirtime",100).putString("customs","").apply();
        history=p.getString("history","");showPin();
    }
    String today(){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}

    void showPin(){
        LinearLayout l=layout();l.setBackgroundColor(Color.parseColor("#FFCC00"));
        l.addView(text("👑 mAgent",36));
        l.addView(text("Cash In • Cash Out • Bundle • Airtime",16));
        pin=input("Enter PIN 1234");pin.setInputType(129);l.addView(pin);
        Button btn=button("LOGIN",Color.BLACK,Color.WHITE);
        btn.setOnClickListener(v->{
            if(pin.getText().toString().equals("1234"))showHome();
            else toast("Wrong PIN");});
        l.addView(btn);setContentView(l);
    }
    void showHome(){
        LinearLayout l=layout();
        l.addView(text("👑 mAgent",30));info=text("",16);l.addView(info);
        network=new Spinner(this);
        network.setAdapter(adapter(new String[]{"MTN","Telecel","AT"}));l.addView(network);
        phone=new AutoCompleteTextView(this);phone.setHint("Customer number");
        phone.setInputType(3);phone.setTextSize(20);
        if(p.getBoolean("suggest",true))phone.setAdapter(adapter(savedNumbers()));
        l.addView(phone);
        amount=input("Amount GHS");amount.setInputType(8194);l.addView(amount);
        commission=input("Commission GHS (optional)");commission.setInputType(8194);l.addView(commission);
        l.addView(service("💰 CASH IN","Cash In"));
        l.addView(service("💸 CASH OUT","Cash Out"));
        l.addView(service("🌐 BUNDLE","Bundle"));
        l.addView(service("📱 AIRTIME","Airtime"));
        Button bal=button("⚖️ BALANCE",Color.parseColor("#0066CC"),Color.WHITE);
        bal.setTextSize(20);bal.setOnClickListener(v->dialCode(codeFor(),simFor()));l.addView(bal);
        Button custom=button("⭐ CUSTOM USSD",Color.parseColor("#6600CC"),Color.WHITE);
        custom.setTextSize(20);custom.setOnClickListener(v->showCustom());l.addView(custom);
        Button hist=button("🧾 HISTORY / REPORT",Color.parseColor("#009900"),Color.WHITE);
        hist.setTextSize(20);hist.setOnClickListener(v->showHistory());l.addView(hist);
        Button set=button("⚙️ SETTINGS",Color.BLACK,Color.WHITE);
        set.setTextSize(20);set.setOnClickListener(v->showSettings());l.addView(set);
        ScrollView s=new ScrollView(this);s.addView(l);update();setContentView(s);
    }
    String[] savedNumbers(){
        Set<String> set=new HashSet<>();
        for(String line:history.split("\n")){
            String[] a=line.split("\\|");
            if(a.length>=5)set.add(a[4].trim());
        }
        return set.toArray(new String[0]);
    }
    void showSettings(){
        LinearLayout l=layout();l.addView(text("⚙️ Settings",30));
        l.addView(text("MTN Money / Airtime",18));
        simMTN=simSpinner(p.getString("simMTN","SIM 1"));l.addView(simMTN);
        l.addView(text("Telecel Cash / Airtime",18));
        simTelecel=simSpinner(p.getString("simTelecel","SIM 2"));l.addView(simTelecel);
        l.addView(text("AirtelTigo Money / Airtime",18));
        simAT=simSpinner(p.getString("simAT","None"));l.addView(simAT);
        l.addView(text("Settings Extras",22));
        chkBackup=check("Backup history + settings",p.getBoolean("backup",true));l.addView(chkBackup);
        chkSuggest=check("Suggest customer numbers",p.getBoolean("suggest",true));l.addView(chkSuggest);
        chkAsk=check("Always ask before adding to history",p.getBoolean("ask",true));l.addView(chkAsk);
        l.addView(text("Abnormal Cash In/Out warning above GHS",16));
        limitCash=input("5000");limitCash.setText(""+p.getFloat("limitCash",5000));
        limitCash.setInputType(8194);l.addView(limitCash);
        l.addView(text("Abnormal Airtime/Bundle warning above GHS",16));
        limitAirtime=input("100");limitAirtime.setText(""+p.getFloat("limitAirtime",100));
        limitAirtime.setInputType(8194);l.addView(limitAirtime);
        Button backup=button("☁️ BACKUP / SHARE HISTORY",Color.parseColor("#0066CC"),Color.WHITE);
        backup.setOnClickListener(v->shareText("mAgent Backup "+today(),history));l.addView(backup);
        Button save=button("SAVE SETTINGS",Color.parseColor("#009900"),Color.WHITE);
        save.setTextSize(20);save.setOnClickListener(v->{
            try{p.edit().putString("simMTN",simMTN.getSelectedItem().toString())
             .putString("simTelecel",simTelecel.getSelectedItem().toString())
             .putString("simAT",simAT.getSelectedItem().toString())
             .putBoolean("backup",chkBackup.isChecked())
             .putBoolean("suggest",chkSuggest.isChecked())
             .putBoolean("ask",chkAsk.isChecked())
             .putFloat("limitCash",Float.parseFloat(limitCash.getText().toString()))
             .putFloat("limitAirtime",Float.parseFloat(limitAirtime.getText().toString()))
             .apply();toast("Settings saved King");showHome();}
            catch(Exception e){toast("Check warning amounts");}});l.addView(save);
        Button back=button("BACK",Color.GRAY,Color.WHITE);
        back.setOnClickListener(v->showHome());l.addView(back);
        ScrollView s=new ScrollView(this);s.addView(l);setContentView(s);
    }
    void showHistory(){
        LinearLayout l=layout();l.addView(text("🧾 History",30));
        l.addView(text("Date: "+today()+"   Filter: "+filter,18));
        String[] filters={"All","Cash In","Cash Out","Bundle","Airtime"};
        for(String f:filters){
            Button b=button(f,Color.parseColor("#FFCC00"),Color.BLACK);
            b.setOnClickListener(v->{filter=f;showHistory();});l.addView(b);
        }
        float total=0;int count=0;StringBuilder out=new StringBuilder();
        for(String line:history.split("\n")){
            if(line.trim().isEmpty())continue;
            String[] a=line.split("\\|");
            if(a.length<5)continue;
            if(!a[0].trim().equals(today()))continue;
            if(!filter.equals("All")&&!a[1].trim().equals(filter))continue;
            try{total+=Float.parseFloat(a[3].trim());}catch(Exception e){}
            count++;out.append(line).append("\n");
        }
        l.addView(text("Total: GHS "+total+"   Count: "+count,20));
        historyText=text(out.length()==0?"No transaction today":out.toString(),15);
        historyText.setGravity(Gravity.LEFT);l.addView(historyText);
        Button share=button("📊 SHARE REPORT",Color.parseColor("#0066CC"),Color.WHITE);
        share.setOnClickListener(v->shareText("mAgent Report "+today(),
            "Total GHS "+total+" Count "+count+"\n"+out));l.addView(share);
        Button back=button("BACK",Color.GRAY,Color.WHITE);
        back.setOnClickListener(v->showHome());l.addView(back);
        ScrollView s=new ScrollView(this);s.addView(l);setContentView(s);
    }
    void showCustom(){
        LinearLayout l=layout();l.addView(text("⭐ Custom USSD",30));
        l.addView(text("Enter number + amount for home first, then run. "
            +"Placeholders replace automatically.",15));
        String[][] pre={
            {"MTN EVD","*138*3*<phoneNumber>*<amount>*0000*1#"},
            {"MTN MashUp","*567#,1,2,<phoneNumber>,<phoneNumber>"},
            {"MTN Bundle","*138#,1,2,<phoneNumber>,<phoneNumber>"}};
        for(String[] c:pre){
            Button b=button(c[0]+"\n"+c[1],Color.parseColor("#FFCC00"),Color.BLACK);
            b.setOnClickListener(v->runCustom(c[0],c[1]));l.addView(b);
        }
        String customs=p.getString("customs","");
        if(!customs.isEmpty())for(String line:customs.split("\n")){
            String[] a=line.split("=",2);if(a.length<2)continue;
            Button b=button(a[0]+"\n"+a[1],Color.WHITE,Color.BLACK);
            b.setOnClickListener(v->runCustom(a[0],a[1]));l.addView(b);
        }
        l.addView(text("Create Custom USSD",20));
        customName=input("Name e.g. My Bundle");l.addView(customName);
        customPattern=input("Pattern e.g. *138#,1,<phoneNumber>,<amount>");l.addView(customPattern);
        Button create=button("CREATE",Color.parseColor("#009900"),Color.WHITE);
        create.setOnClickListener(v->{
            String n=customName.getText().toString().trim();
            String pat=customPattern.getText().toString().trim();
            if(n.isEmpty()||pat.isEmpty()){toast("Enter name and pattern");return;}
            String old=p.getString("customs","");
            p.edit().putString("customs",old.isEmpty()?n+"="+pat:old+"\n"+n+"="+pat).apply();
            toast("Custom USSD created");showCustom();});l.addView(create);
        Button back=button("BACK",Color.GRAY,Color.WHITE);
        back.setOnClickListener(v->showHome());l.addView(back);
        ScrollView s=new ScrollView(this);s.addView(l);setContentView(s);
    }
    void runCustom(String name,String pattern){
        // Use last entered values saved before opening Custom page if available
        String num=p.getString("lastPhone","");
        String amt=p.getString("lastAmount","");
        if(num.isEmpty()){toast("Go back, enter number + amount, press Bundle/Airtime first OR enter in dialog"); }
        final EditText eNum=input("Customer number");eNum.setText(num);eNum.setInputType(3);
        final EditText eAmt=input("Amount");eAmt.setText(amt);eAmt.setInputType(8194);
        LinearLayout l=layout();l.addView(eNum);l.addView(eAmt);
        new AlertDialog.Builder(this).setTitle(name).setView(l)
            .setPositiveButton("RUN", (d,w)->{
                String run=pattern.replace("<phoneNumber>",eNum.getText().toString().trim())
                    .replace("<amount>",eAmt.getText().toString().trim());
                String first=run.split(",")[0];
                if(run.contains(","))toast("Steps: "+run);
                dialCode(first,p.getString("simMTN","SIM 1"));
            }).setNegativeButton("CANCEL",null).show();
    }
    Button service(String label,String tp){
        Button b=button(label,Color.parseColor("#FFCC00"),Color.BLACK);
        b.setTextSize(22);b.setOnClickListener(v->confirmService(tp));return b;
    }
    void confirmService(String tp){
        try{
            float amt=Float.parseFloat(amount.getText().toString());
            if(phone.getText().toString().trim().length()<9){toast("Enter customer number");return;}
            if(simFor().equals("None")){toast("SIM is None, go Settings set am");return;}
            float limit=(tp.equals("Airtime")||tp.equals("Bundle"))
                ?p.getFloat("limitAirtime",100):p.getFloat("limitCash",5000);
            if(amt>limit){
                new AlertDialog.Builder(this).setTitle("⚠️ Abnormal Amount")
                .setMessage(tp+" GHS "+amt+" pass your limit GHS "+limit+". Continue?")
                .setPositiveButton("YES",(d,w)->askHistory(tp))
                .setNegativeButton("NO",null).show();
            }else askHistory(tp);
        }catch(Exception e){toast("Enter number and amount");}
    }
    void askHistory(String tp){
        if(p.getBoolean("ask",true)){
            new AlertDialog.Builder(this).setTitle("Add to history?")
            .setMessage(tp+" "+network.getSelectedItem()+" GHS "+amount.getText()
                +" to "+phone.getText())
            .setPositiveButton("YES, RUN",(d,w)->{save(tp);dialCode(codeFor(),simFor());})
            .setNegativeButton("RUN ONLY",(d,w)->dialCode(codeFor(),simFor()))
            .setNeutralButton("CANCEL",null).show();
        }else{save(tp);dialCode(codeFor(),simFor());}
    }
    void save(String tp){
        String net=network.getSelectedItem().toString();
        float amt=Float.parseFloat(amount.getText().toString());
        float com=commission.getText().toString().isEmpty()?0:
            Float.parseFloat(commission.getText().toString());
        float bal=p.getFloat(net,0),cash=p.getFloat("cash",0);
        if(tp.equals("Cash Out")){bal+=amt;cash-=amt;}
        else{bal-=amt;if(tp.equals("Cash In"))cash+=amt;}
        String line=today()+" | "+tp+" | "+net+" | "+amt+" | "
            +phone.getText().toString().trim()+" | Com:"+com;
        history=history.isEmpty()?line:line+"\n"+history;
        p.edit().putFloat(net,bal).putFloat("cash",cash)
         .putFloat("profit",p.getFloat("profit",0)+com)
         .putString("history",history)
         .putString("lastPhone",phone.getText().toString().trim())
         .putString("lastAmount",amount.getText().toString().trim()).apply();
        update();
    }
    String codeFor(){
        String net=network.getSelectedItem().toString();
        return net.equals("MTN")?"*171#":net.equals("Telecel")?"*110#":"*500#";
    }
    String simFor(){return p.getString("sim"+network.getSelectedItem().toString(),"None");}
    void dialCode(String code,String sim){
        if(sim.equals("None")){toast("SIM is None, go Settings");return;}
        Intent i=new Intent(Intent.ACTION_CALL,Uri.parse("tel:"+Uri.encode(code)));
        try{
            TelecomManager tm=(TelecomManager)getSystemService(TELECOM_SERVICE);
            List<PhoneAccountHandle> a=tm.getCallCapablePhoneAccounts();
            int idx=sim.equals("SIM 1")?0:1;
            if(a.size()>idx)i.putExtra("android.telecom.extra.PHONE_ACCOUNT_HANDLE",a.get(idx));
        }catch(Exception e){}
        try{startActivity(i);}
        catch(Exception e){startActivity(new Intent(Intent.ACTION_DIAL,Uri.parse("tel:"+Uri.encode(code))));}
    }
    void shareText(String title,String body){
        Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT,title);i.putExtra(Intent.EXTRA_TEXT,body);
        startActivity(Intent.createChooser(i,title));
    }
    void update(){
        if(info==null)return;
        info.setText("MTN: GHS "+p.getFloat("MTN",0)+" ("+p.getString("simMTN","SIM 1")+")"
        +"\nTelecel: GHS "+p.getFloat("Telecel",0)+" ("+p.getString("simTelecel","SIM 2")+")"
        +"\nAT: GHS "+p.getFloat("AT",0)+" ("+p.getString("simAT","None")+")"
        +"\nCash: GHS "+p.getFloat("cash",0)+" Profit: GHS "+p.getFloat("profit",0));
    }
    Spinner simSpinner(String sel){
        Spinner s=new Spinner(this);s.setAdapter(adapter(simOptions));
        for(int i=0;i<simOptions.length;i++)if(simOptions[i].equals(sel))s.setSelection(i);
        return s;
    }
    CheckBox check(String t,boolean v){CheckBox c=new CheckBox(this);c.setText(t);c.setChecked(v);c.setTextSize(17);return c;}
    ArrayAdapter<String> adapter(String[] a){
        return new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,a);}
    LinearLayout layout(){LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);l.setPadding(40,50,40,50);return l;}
    TextView text(String t,int s){TextView v=new TextView(this);v.setText(t);
        v.setTextSize(s);v.setGravity(Gravity.CENTER);v.setPadding(0,12,0,12);return v;}
    EditText input(String h){EditText e=new EditText(this);e.setHint(h);e.setTextSize(20);return e;}
    Button button(String t,int bg,int fg){Button b=new Button(this);b.setText(t);
        b.setBackgroundColor(bg);b.setTextColor(fg);b.setPadding(0,30,0,30);return b;}
    void toast(String t){Toast.makeText(this,t,Toast.LENGTH_LONG).show();}
}
