package it.codex.vivavoce;

import android.app.*;import android.os.*;import android.bluetooth.*;import android.content.*;import android.media.AudioManager;import android.view.*;import android.widget.*;import java.lang.reflect.*;import java.util.*;

public class MainActivity extends Activity {
  TextView log; BluetoothAdapter bt; BluetoothProfile headsetClient;
  void add(String s){ log.append("\n"+s); }
  @Override public void onCreate(Bundle b){super.onCreate(b);
    LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(32,20,32,20);
    TextView title=new TextView(this);title.setText("Vivavoce diagnostica — TIM Box");title.setTextSize(24);l.addView(title);
    log=new TextView(this);log.setTextSize(16);ScrollView sc=new ScrollView(this);sc.addView(log);l.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
    Button scan=new Button(this);scan.setText("Verifica Bluetooth");scan.setOnClickListener(v->check());l.addView(scan);
    Button sco=new Button(this);sco.setText("Prova audio chiamata");sco.setOnClickListener(v->audio());l.addView(sco);setContentView(l);check(); }
  void check(){ bt=BluetoothAdapter.getDefaultAdapter(); if(bt==null){add("ERRORE: Bluetooth non disponibile");return;} add("Bluetooth: "+(bt.isEnabled()?"attivo":"spento"));
    add("Nome box: "+bt.getName()); add("Dispositivi associati: "+bt.getBondedDevices().size()); for(BluetoothDevice d:bt.getBondedDevices())add("- "+d.getName()+" "+d.getAddress());
    try { bt.getProfileProxy(this,new BluetoothProfile.ServiceListener(){public void onServiceConnected(int p,BluetoothProfile s){headsetClient=s;add("Servizio chiamate: DISPONIBILE (profilo "+p+")");dump();}public void onServiceDisconnected(int p){add("Servizio chiamate disconnesso");}},16); add("Richiesta servizio chiamate inviata"); }catch(Throwable t){add("Servizio chiamate non accessibile: "+t.getClass().getSimpleName());}
  }
  void dump(){if(headsetClient==null)return;try{Method m=headsetClient.getClass().getMethod("getConnectedDevices");List<?> x=(List<?>)m.invoke(headsetClient);add("Telefoni collegati: "+x.size());for(Object d:x)add("Collegato: "+d);}catch(Throwable t){add("Lettura collegamenti: "+t.getClass().getSimpleName());}}
  void audio(){AudioManager a=(AudioManager)getSystemService(AUDIO_SERVICE);a.setMode(AudioManager.MODE_IN_CALL);a.startBluetoothSco();a.setBluetoothScoOn(true);add("Richiesta audio Bluetooth inviata; SCO="+a.isBluetoothScoOn());}
}
