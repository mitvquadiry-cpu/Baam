package ir.baam.demo;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
public class MainActivity extends Activity {
 private WebView web;
 private ValueCallback<Uri[]> pending;
 @Override public void onCreate(Bundle saved){
  super.onCreate(saved);
  web=new WebView(this); setContentView(web);
  WebSettings settings=web.getSettings();
  settings.setJavaScriptEnabled(true); settings.setDomStorageEnabled(true);
  settings.setAllowFileAccess(false); settings.setBlockNetworkLoads(true);
  web.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){return true;}
  });
  web.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView view,ValueCallback<Uri[]> cb,FileChooserParams params){
    if(pending!=null)pending.onReceiveValue(null); pending=cb;
    try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),10);}
    catch(android.content.ActivityNotFoundException e){pending=null;cb.onReceiveValue(null);}return true;
   }
  });
  web.loadUrl("file:///android_asset/index.html");
 }
 @Override protected void onActivityResult(int code,int result,Intent data){
  super.onActivityResult(code,result,data);
  if(code==10 && pending!=null){Uri uri=result==RESULT_OK && data!=null?data.getData():null;
   pending.onReceiveValue(uri!=null && "content".equals(uri.getScheme())?new Uri[]{uri}:null); pending=null;}
 }
 @Override public void onBackPressed(){web.evaluateJavascript("if(dlg.open){dlg.close();true}else if(page){show(0);true}else{false}",r->{if(!"true".equals(r))finish();});}
}
