package com.izung.guitartuner;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Process;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;

public class MainActivity extends Activity {
    private static final int REQUEST_MIC = 41;
    private volatile boolean listening = false;
    private AudioRecord recorder;
    private TextView noteView, freqView, centsView, statusView, adviceView;
    private final int[] stringMidi = {40,45,50,55,59,64};
    private final String[] stringNames = {"E2","A2","D3","G3","B3","E4"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(13,25,22));
        getWindow().setNavigationBarColor(Color.rgb(13,25,22));
        buildUi();
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_MIC);
        else startTuner();
    }

    private TextView label(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size);
        t.setTextColor(color); t.setGravity(Gravity.CENTER); return t;
    }
    private void buildUi() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(1);
        root.setGravity(Gravity.CENTER); root.setPadding(28,28,28,28);
        root.setBackgroundColor(Color.rgb(13,25,22));
        TextView title=label("GUITAR TUNER",25,Color.WHITE); title.setTypeface(null,Typeface.BOLD);
        root.addView(title);
        root.addView(label("Penyetem gitar standar • E A D G B E",14,0xffa8bbb3));
        noteView=label("--",100,0xff78e0a6); noteView.setTypeface(null,Typeface.BOLD); root.addView(noteView);
        freqView=label("Menunggu suara gitar…",18,Color.WHITE); root.addView(freqView);
        centsView=label("0 cents",22,0xffffd166); root.addView(centsView);
        adviceView=label("Petik satu senar, lalu dekatkan gitar ke mikrofon.",15,0xffc5d5ce); root.addView(adviceView);
        statusView=label("Mikrofon belum aktif",13,0xff8fa79c); root.addView(statusView);
        TextView strings=label("SENAR STANDAR",14,0xff78e0a6); strings.setPadding(0,32,0,8); root.addView(strings);
        for(String s:stringNames) {
            TextView row=label(s,18,Color.WHITE); row.setPadding(0,7,0,7); root.addView(row);
        }
        setContentView(root);
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode,permissions,results);
        if(requestCode==REQUEST_MIC && results.length>0 && results[0]==PackageManager.PERMISSION_GRANTED) startTuner();
        else statusView.setText("Izin mikrofon diperlukan untuk menyetem gitar.");
    }
    private void startTuner() {
        if(listening) return;
        listening=true; statusView.setText("Mikrofon aktif • Petik satu senar");
        new Thread(() -> {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
            int rate=44100, size=4096;
            int min=AudioRecord.getMinBufferSize(rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
            try {
                recorder=new AudioRecord(MediaRecorder.AudioSource.UNPROCESSED,rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min,size*2));
                if(recorder.getState()!=AudioRecord.STATE_INITIALIZED) throw new IllegalStateException("Mikrofon tidak tersedia");
                short[] data=new short[size]; recorder.startRecording();
                while(listening) {
                    int n=recorder.read(data,0,data.length);
                    if(n>size/2) {
                        double rms=0; for(int i=0;i<n;i++){double v=data[i]/32768.0;rms+=v*v;}
                        rms=Math.sqrt(rms/n);
                        double hz=rms<0.008? -1:detectPitch(data,n,rate);
                        final double level=rms, pitch=hz;
                        runOnUiThread(() -> updatePitch(pitch,level));
                    }
                }
            } catch(Exception e) { runOnUiThread(() -> statusView.setText("Tidak dapat mengakses mikrofon.")); }
            finally { if(recorder!=null){try{recorder.stop();}catch(Exception ignored){} recorder.release();recorder=null;} listening=false; }
        }).start();
    }
    private double detectPitch(short[] x,int n,int rate) {
        int minLag=rate/380, maxLag=Math.min(rate/65,n/2);
        double best=0; int bestLag=-1;
        for(int lag=minLag;lag<=maxLag;lag++) {
            double corr=0; for(int i=0;i<n-maxLag;i++) corr+=(x[i]/32768.0)*(x[i+lag]/32768.0);
            if(corr>best){best=corr;bestLag=lag;}
        }
        if(bestLag<0)return -1;
        return (double)rate/bestLag;
    }
    private void updatePitch(double hz,double level) {
        if(hz<0 || hz>500){freqView.setText("Mendengarkan…");return;}
        double midi=69+12*(Math.log(hz/440.0)/Math.log(2));
        int nearest=(int)Math.round(midi);
        double cents=(midi-nearest)*100;
        String[] notes={"C","C♯","D","D♯","E","F","F♯","G","G♯","A","A♯","B"};
        String note=notes[(nearest%12+12)%12]+(nearest/12-1);
        noteView.setText(note);
        freqView.setText(String.format(java.util.Locale.US,"%.1f Hz",hz));
        centsView.setText(String.format(java.util.Locale.US,"%+.0f cents",cents));
        adviceView.setText(Math.abs(cents)<5?"PAS! Senar sudah tepat":cents>0?"Terlalu tinggi • Kendurkan sedikit":"Terlalu rendah • Kencangkan sedikit");
        centsView.setTextColor(Math.abs(cents)<5?0xff78e0a6:0xffffd166);
    }
    @Override protected void onDestroy(){listening=false;super.onDestroy();}
}
