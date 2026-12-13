package it.codex.vivavoce;

import android.app.*;import android.os.*;import android.bluetooth.*;import android.content.*;import android.graphics.Color;import android.media.AudioManager;import android.speech.tts.TextToSpeech;import android.view.*;import android.widget.*;import java.lang.reflect.*;import java.util.*;import java.util.Locale;

public class MainActivity extends Activity {
  TextView log; BluetoothAdapter bt; BluetoothProfile headsetClient; TextToSpeech tts; Handler handler=new Handler(); boolean pendingConnect=false;
  static final String ACTION_CALL="android.bluetooth.headsetclient.profile.action.CALL_CHANGED";
  static final String EXTRA_CALL="android.bluetooth.headsetclient.profile.extra.CALL";
  void add(String s){ log.append("\n"+s); }
  @Override public void onCreate(Bundle b){super.onCreate(b);
    LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(32,24,32,24);l.setBackgroundColor(Color.rgb(20,24,30));
    TextView title=new TextView(this);title.setText("Vivavoce TIM Box");title.setTextColor(Color.WHITE);title.setTextSize(28);l.addView(title);
    TextView sub=new TextView(this);sub.setText("Diagnostica chiamate Bluetooth  •  v0.3");sub.setTextColor(Color.rgb(170,190,205));sub.setTextSize(16);l.addView(sub);
    log=new TextView(this);log.setTextSize(16);log.setTextColor(Color.rgb(225,235,240));log.setPadding(18,18,18,18);ScrollView sc=new ScrollView(this);sc.setBackgroundColor(Color.rgb(35,42,50));sc.addView(log);l.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
    Button scan=new Button(this);scan.setText("1  •  Verifica Bluetooth");scan.setOnClickListener(v->check());l.addView(scan);
    Button connect=new Button(this);connect.setText("2  •  Collega telefono per chiamate");connect.setOnClickListener(v->connectPhones());l.addView(connect);
    Button sco=new Button(this);sco.setText("3  •  Prova audio chiamata");sco.setOnClickListener(v->audio());l.addView(sco);setContentView(l);
    tts=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS){tts.setLanguage(Locale.ITALIAN);add("Sintesi vocale pronta");}else add("Sintesi vocale non disponibile");});
    IntentFilter f=new IntentFilter();f.addAction(ACTION_CALL);f.addAction("android.bluetooth.headsetclient.profile.action.CONNECTION_STATE_CHANGED");registerReceiver(receiver,f);check(); }
  final BroadcastReceiver receiver=new BroadcastReceiver(){public void onReceive(Context c,Intent i){add("Evento: "+i.getAction());Object call=i.getParcelableExtra(EXTRA_CALL);if(call!=null){add("Chiamata: "+call);handler.postDelayed(()->answer(call),5000);add("Risposta pianificata tra 5 secondi");}}};
  void check(){ bt=BluetoothAdapter.getDefaultAdapter(); if(bt==null){add("ERRORE: Bluetooth non disponibile");return;} add("Bluetooth: "+(bt.isEnabled()?"attivo":"spento"));
    add("Nome box: "+bt.getName()); add("Dispositivi associati: "+bt.getBondedDevices().size()); for(BluetoothDevice d:bt.getBondedDevices())add("- "+d.getName()+" "+d.getAddress());
    try { bt.getProfileProxy(this,new BluetoothProfile.ServiceListener(){public void onServiceConnected(int p,BluetoothProfile s){headsetClient=s;add("Servizio chiamate: DISPONIBILE (profilo "+p+")");dump();if(pendingConnect){pendingConnect=false;handler.postDelayed(()->connectPhones(),300);}}public void onServiceDisconnected(int p){add("Servizio chiamate disconnesso");}},16); add("Richiesta servizio chiamate inviata"); }catch(Throwable t){add("Servizio chiamate non accessibile: "+t.getClass().getSimpleName());}
  }
  void connectPhones(){if(headsetClient==null){pendingConnect=true;add("Servizio non pronto: avvio automaticamente la verifica");check();handler.postDelayed(()->{if(headsetClient==null){pendingConnect=false;add("ERRORE: servizio chiamate non disponibile");}},4000);return;}for(BluetoothDevice d:bt.getBondedDevices()){try{Method m=headsetClient.getClass().getMethod("connect",BluetoothDevice.class);Object r=m.invoke(headsetClient,d);add("Collegamento chiamate a "+d.getName()+": "+r);}catch(Throwable t){add("Collegamento fallito a "+d.getName()+": "+t.getClass().getSimpleName());}}}
  void dump(){if(headsetClient==null)return;try{Method m=headsetClient.getClass().getMethod("getConnectedDevices");List<?> x=(List<?>)m.invoke(headsetClient);add("Telefoni collegati: "+x.size());for(Object d:x)add("Collegato: "+d);}catch(Throwable t){add("Lettura collegamenti: "+t.getClass().getSimpleName());}}
  void answer(Object call){try{BluetoothDevice device=null;for(Method m:call.getClass().getMethods())if(m.getName().equals("getDevice")){device=(BluetoothDevice)m.invoke(call);break;}Method chosen=null;for(Method m:headsetClient.getClass().getMethods())if(m.getName().equals("acceptCall")){chosen=m;break;}if(chosen==null||device==null){add("ERRORE: risposta non esposta o telefono non identificato");return;}Class<?>[] p=chosen.getParameterTypes();Object[] args=new Object[p.length];for(int i=0;i<p.length;i++)args[i]=(p[i]==BluetoothDevice.class?device:0);chosen.invoke(headsetClient,args);add("Risposta automatica inviata");audio();handler.postDelayed(()->speak(),800); }catch(Throwable t){add("Risposta rifiutata: "+t.getClass().getSimpleName()+" "+t.getMessage());}}
  void audio(){AudioManager a=(AudioManager)getSystemService(AUDIO_SERVICE);a.setMode(AudioManager.MODE_IN_CALL);a.startBluetoothSco();a.setBluetoothScoOn(true);add("Richiesta audio Bluetooth inviata; SCO="+a.isBluetoothScoOn());}
  void speak(){if(tts==null){add("Audio: TTS non disponibile");return;}String msg="Benvenuto. Grazie per aver chiamato. La tua telefonata è stata ricevuta dal sistema automatico del TIM Box. Ti chiediamo di attendere qualche istante. La chiamata è attiva e l’audio viene trasmesso attraverso il collegamento Bluetooth. Grazie per la pazienza e buona giornata.";int r=tts.speak(msg,TextToSpeech.QUEUE_FLUSH,null,"benvenuto");add("Messaggio audio inviato, esito="+r);}
  @Override protected void onDestroy(){try{unregisterReceiver(receiver);if(tts!=null){tts.stop();tts.shutdown();}}catch(Throwable ignored){}super.onDestroy();}
}
