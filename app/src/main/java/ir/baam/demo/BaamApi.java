package ir.baam.demo;
import android.app.Activity;
import android.content.SharedPreferences;
import java.io.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;
import java.util.*;
import java.util.concurrent.*;
import org.json.JSONObject;

final class BaamApi {
 interface Result {void done(JSONObject result,String error,int status);}
 final ExecutorService queue=Executors.newSingleThreadExecutor();
 final SharedPreferences prefs;
 final Activity host;
 boolean busy;
 BaamApi(Activity a){host=a;prefs=a.getSharedPreferences("baam-native",0);}
 String token(){return prefs.getString("session","");}
 void save(String t){prefs.edit().putString("session",t).apply();}
 void post(String op,Map<String,String> fields,Result cb){
  if(busy)return;busy=true;String token=token();
  queue.execute(()->{
   JSONObject response=null;String problem=null;int status=0;HttpsURLConnection c=null;
   try{
    StringBuilder body=new StringBuilder("action=baam_native&op="+op+"&token="+token);
    for(Map.Entry<String,String> item:fields.entrySet())body.append('&').append(item.getKey()).append('=').append(URLEncoder.encode(item.getValue(),"UTF-8"));
    c=(HttpsURLConnection)new URL("https://baam.donitoo.ir/wp-admin/admin-ajax.php").openConnection();
    c.setInstanceFollowRedirects(false);c.setUseCaches(false);c.setConnectTimeout(12000);c.setReadTimeout(30000);c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/x-www-form-urlencoded; charset=UTF-8");
    byte[] data=body.toString().getBytes("UTF-8");c.setFixedLengthStreamingMode(data.length);
    try(OutputStream out=c.getOutputStream()){out.write(data);}
    status=c.getResponseCode();
    try(InputStream in=status>=400?c.getErrorStream():c.getInputStream();ByteArrayOutputStream buf=new ByteArrayOutputStream()){
     if(in==null)throw new IOException();byte[] bytes=new byte[8192];int n;
     while((n=in.read(bytes))!=-1){buf.write(bytes,0,n);if(buf.size()>8000000)throw new IOException();}
     response=new JSONObject(buf.toString("UTF-8"));
     if(status!=200||response.has("error"))problem=response.optString("error","پاسخ نامعتبر از سرور");
    }
   }catch(Exception e){problem=status==0?"ارتباط برقرار نشد. اینترنت را بررسی کنید.":"پاسخ سرویس بام معتبر نیست. نصب افزونه نسخه ۹ را بررسی کنید.";}
   finally{if(c!=null)c.disconnect();}
   final JSONObject r=response;final String message=problem;final int s=status;
   host.runOnUiThread(()->{busy=false;if(!host.isFinishing()&&!host.isDestroyed())cb.done(r,message,s);});
  });
 }
}
