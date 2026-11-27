package com.bora.talk;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.graphics.Color;
import android.view.View;
import com.google.mlkit.nl.translate.*;
import com.google.mlkit.common.model.DownloadConditions;
public class MainActivity extends Activity {
 String[] names={"한국어","영어","일본어","중국어","베트남어"};
 String[] codes={"ko","en","ja","zh","vi"};
 Translator client; boolean busy=false;
 public void onCreate(Bundle b){super.onCreate(b);
 ScrollView scroll=new ScrollView(this); LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(32,64,32,32); root.setBackgroundColor(Color.rgb(247,244,255)); scroll.addView(root); setContentView(scroll);
 TextView title=new TextView(this); title.setText("BORA TALK"); title.setTextSize(32); title.setTextColor(0xff6942b8); root.addView(title);
 TextView status=new TextView(this); status.setText("언어팩을 준비하면 오프라인 번역 가능"); root.addView(status);
 Spinner from=new Spinner(this),to=new Spinner(this); for(Spinner s:new Spinner[]{from,to}){ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names);s.setAdapter(a);root.addView(s);} to.setSelection(1);
 EditText input=new EditText(this);input.setHint("번역할 문장");input.setMinLines(4);root.addView(input);
 Button download=new Button(this);download.setText("언어팩 준비");root.addView(download);
 Button translate=new Button(this);translate.setText("번역");root.addView(translate);
 TextView output=new TextView(this);output.setTextSize(24);output.setTextIsSelectable(true);root.addView(output);
 download.setOnClickListener(v->{if(busy)return; if(client!=null)client.close();client=make(from,to);busy=true;status.setText("언어팩 준비 중...");client.downloadModelIfNeeded(new DownloadConditions.Builder().build()).addOnSuccessListener(x->{busy=false;status.setText("선택 언어팩 준비 완료");}).addOnFailureListener(e->{busy=false;status.setText("다운로드 실패: "+e.getMessage());});});
 translate.setOnClickListener(v->{if(busy)return;String value=input.getText().toString();if(from.getSelectedItemPosition()==to.getSelectedItemPosition()){output.setText(value);return;}if(client!=null)client.close();client=make(from,to);busy=true;client.translate(value).addOnSuccessListener(x->{busy=false;output.setText(x);}).addOnFailureListener(e->{busy=false;status.setText("언어팩을 먼저 준비해 주세요: "+e.getMessage());});});
 }
 Translator make(Spinner f,Spinner t){return Translation.getClient(new TranslatorOptions.Builder().setSourceLanguage(codes[f.getSelectedItemPosition()]).setTargetLanguage(codes[t.getSelectedItemPosition()]).build());}
 protected void onDestroy(){if(client!=null)client.close();super.onDestroy();}
}