package com.wanfobaochan.app;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.*;
import android.view.View;
import android.view.WindowManager;
import android.webkit.*;
import java.io.*;
public class MainActivity extends Activity {
    WebView wv; boolean fellBack=false, onlineDone=false;
    Handler handler=new Handler(Looper.getMainLooper());
    static final String ONLINE="https://wan-fo-bao-chan.go.altare.global/v2/";
    static final String LOCAL="https://app.local/index.html";
    void fallback(){
        if(fellBack) return; fellBack=true;
        handler.removeCallbacksAndMessages(null);
        if(wv!=null){ wv.stopLoading(); wv.loadUrl(LOCAL); }
    }
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},1);
        wv=new WebView(this); setContentView(wv); immersive();
        WebSettings s=wv.getSettings();
        s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false); s.setAllowFileAccess(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT); s.setLoadWithOverviewMode(true); s.setUseWideViewPort(true);
        wv.setWebChromeClient(new WebChromeClient(){
            @Override public void onPermissionRequest(PermissionRequest r){ r.grant(r.getResources()); }
        });
        wv.setWebViewClient(new WebViewClient(){
            @Override public void onPageFinished(WebView v,String url){
                if(url!=null && url.startsWith("https://wan-fo-bao-chan.go.altare.global")){ onlineDone=true; handler.removeCallbacksAndMessages(null); }
                v.clearHistory();
            }
            @Override public void onReceivedError(WebView v,WebResourceRequest req,WebResourceError err){
                if(req.isForMainFrame()) fallback();
            }
            @Override public void onReceivedHttpError(WebView v,WebResourceRequest req,WebResourceResponse resp){
                if(req.isForMainFrame() && resp.getStatusCode()>=400) fallback();
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest req){
                String u=req.getUrl().toString();
                if(u.startsWith("https://app.local/")){
                    String p=u.substring("https://app.local/".length());
                    int q=p.indexOf('?'); if(q>=0) p=p.substring(0,q);
                    if(p.isEmpty()) p="index.html";
                    try{
                        InputStream in=getAssets().open(p);
                        String mime=p.endsWith(".html")?"text/html":p.endsWith(".js")?"text/javascript":p.endsWith(".gz")?"application/gzip":"application/octet-stream";
                        return new WebResourceResponse(mime,"UTF-8",in);
                    }catch(IOException e){ return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream("404".getBytes())); }
                }
                return null;
            }
        });
        handler.postDelayed(new Runnable(){ public void run(){ if(!onlineDone) fallback(); } },6000);
        wv.loadUrl(ONLINE);
    }
    void immersive(){ getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE); }
    @Override public void onWindowFocusChanged(boolean f){ super.onWindowFocusChanged(f); if(f) immersive(); }
    @Override public void onBackPressed(){ finish(); }
}
