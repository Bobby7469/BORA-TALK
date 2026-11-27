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
 Translator client; boolean busy=false; String screenSource,screenTarget;
 public void onCreate(Bundle b){super.onCreate(b);
 ScrollView scroll=new ScrollView(this); LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(32,64,32,32); root.setBackgroundColor(Color.rgb(247,244,255)); scroll.addView(root); setContentView(scroll);
 TextView title=new TextView(this); title.setText("BORA TALK"); title.setTextSize(32); title.setTextColor(0xff6942b8); root.addView(title);
 TextView status=new TextView(this); status.setText("언어팩을 준비하면 오프라인 번역 가능"); root.addView(status);
 Spinner from=new Spinner(this),to=new Spinner(this); for(Spinner s:new Spinner[]{from,to}){ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names);s.setAdapter(a);root.addView(s);} from.setSelection(1);to.setSelection(0);
 Button screen=new Button(this);screen.setText("실시간 화면 번역 시작");root.addView(screen);Button stop=new Button(this);stop.setText("화면 번역 종료");root.addView(stop);stop.setOnClickListener(v->{getSharedPreferences("natural",0).edit().putBoolean("enabled",false).apply();stopService(new android.content.Intent(this,ScreenService.class));});
 screen.setOnClickListener(v->{if(busy)return;if(android.os.Build.VERSION.SDK_INT>=34){String a=codes[from.getSelectedItemPosition()],b2=codes[to.getSelectedItemPosition()];if(a.equals(b2)){status.setText("서로 다른 언어를 선택하세요");return;}if(client!=null)client.close();client=make(from,to);busy=true;status.setText("언어팩 확인 중");client.downloadModelIfNeeded(new DownloadConditions.Builder().build()).addOnSuccessListener(x->{busy=false;getSharedPreferences("natural",0).edit().putString("source",a).putString("target",b2).putBoolean("enabled",true).apply();String enabled=android.provider.Settings.Secure.getString(getContentResolver(),android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);if(enabled==null||!enabled.contains(getPackageName())){status.setText("접근성 설정에서 BORA TALK 화면 번역을 허용하세요");startActivity(new android.content.Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS));}else moveTaskToBack(true);}).addOnFailureListener(e->{busy=false;status.setText("언어팩 준비 실패");});return;}if(!android.provider.Settings.canDrawOverlays(this)){startActivity(new android.content.Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));status.setText("다른 앱 위에 표시 허용 후 다시 시작하세요");return;}screenSource=codes[from.getSelectedItemPosition()];screenTarget=codes[to.getSelectedItemPosition()];if(screenSource.equals(screenTarget)){status.setText("서로 다른 언어를 선택하세요");return;}if(client!=null)client.close();client=make(from,to);busy=true;client.downloadModelIfNeeded(new DownloadConditions.Builder().build()).addOnSuccessListener(x->{busy=false;startActivityForResult(getSystemService(android.media.projection.MediaProjectionManager.class).createScreenCaptureIntent(),44);}).addOnFailureListener(e->{busy=false;status.setText("언어팩 준비 실패");});});
 EditText input=new EditText(this);input.setHint("번역할 문장");input.setMinLines(4);root.addView(input);
 Button download=new Button(this);download.setText("언어팩 준비");root.addView(download);
 Button translate=new Button(this);translate.setText("번역");root.addView(translate);
 TextView output=new TextView(this);output.setTextSize(24);output.setTextIsSelectable(true);root.addView(output);
 download.setOnClickListener(v->{if(busy)return; if(client!=null)client.close();client=make(from,to);busy=true;status.setText("언어팩 준비 중...");client.downloadModelIfNeeded(new DownloadConditions.Builder().build()).addOnSuccessListener(x->{busy=false;status.setText("선택 언어팩 준비 완료");}).addOnFailureListener(e->{busy=false;status.setText("다운로드 실패: "+e.getMessage());});});
 translate.setOnClickListener(v->{if(busy)return;String value=input.getText().toString();if(from.getSelectedItemPosition()==to.getSelectedItemPosition()){output.setText(value);return;}if(client!=null)client.close();client=make(from,to);busy=true;client.translate(value).addOnSuccessListener(x->{busy=false;output.setText(x);}).addOnFailureListener(e->{busy=false;status.setText("언어팩을 먼저 준비해 주세요: "+e.getMessage());});});
 }
 Translator make(Spinner f,Spinner t){return Translation.getClient(new TranslatorOptions.Builder().setSourceLanguage(codes[f.getSelectedItemPosition()]).setTargetLanguage(codes[t.getSelectedItemPosition()]).build());}
 protected void onActivityResult(int request,int result,android.content.Intent data){super.onActivityResult(request,result,data);if(request==44&&result==RESULT_OK&&data!=null){android.content.Intent i=new android.content.Intent(this,ScreenService.class);i.putExtra("result",result);i.putExtra("data",data);i.putExtra("source",screenSource);i.putExtra("target",screenTarget);startForegroundService(i);moveTaskToBack(true);}}
 protected void onDestroy(){if(client!=null)client.close();super.onDestroy();}
}