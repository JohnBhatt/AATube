package local.cove.player;
import android.app.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.webkit.*;
import android.net.Uri;
import java.io.*;
public class Player extends Activity {
 WebView web; FrameLayout root; View full; WebChromeClient.CustomViewCallback callback;
 volatile boolean filter=true;
 static final String HOME="https://m.youtube.com/";
 static boolean domain(String h,String d){return h!=null&&(h.equals(d)||h.endsWith("."+d));}
 static boolean block(Uri u){
  String h=u.getHost(),p=u.getPath();
  return domain(h,"doubleclick.net")||domain(h,"googlesyndication.com")||domain(h,"googleadservices.com")||domain(h,"googletagservices.com")||
   (domain(h,"youtube.com")&&p!=null&&(p.startsWith("/pagead/")||p.startsWith("/api/stats/ads")||p.startsWith("/youtubei/v1/player/ad_")||p.startsWith("/get_midroll_info")));
 }
 void inject(){
  if(!filter||web.getUrl()==null||!domain(Uri.parse(web.getUrl()).getHost(),"youtube.com"))return;
  web.evaluateJavascript("(function(){if(window.cove||!document.documentElement)return;window.cove=true;"+
  "const s=document.createElement('style');s.textContent='ytm-ad-slot-renderer,ytm-promoted-sparkles-web-renderer,ytm-promoted-video-renderer,ytd-ad-slot-renderer,ytd-promoted-sparkles-web-renderer,#player-ads,#masthead-ad,.ytp-ad-overlay-container{display:none!important}';document.documentElement.append(s);"+
  "function clean(x){if(x&&typeof x==='object'){for(const k of ['adPlacements','playerAds','adSlots'])if(Array.isArray(x[k]))x[k]=[];if(x.playerResponse)clean(x.playerResponse)}return x}"+
  "clean(window.ytInitialPlayerResponse);const parse=JSON.parse;JSON.parse=function(...a){return clean(parse.apply(this,a))};const json=Response.prototype.json;Response.prototype.json=function(){return json.call(this).then(clean)};"+
  "setInterval(()=>{const b=document.querySelector('.ytp-ad-skip-button-modern,.ytp-skip-ad-button,.ytp-ad-skip-button');if(b&&b.offsetWidth&&!b.disabled)b.click()},650)})()",null);
 }
 void button(LinearLayout row,String label,View.OnClickListener action){
  Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(14);b.setTextColor(0xff70ebce);b.setBackgroundColor(0xff10232e);b.setPadding(0,0,0,0);b.setOnClickListener(action);row.addView(b,new LinearLayout.LayoutParams(0,-1,1));
 }
 public void onCreate(Bundle state){
  super.onCreate(state);root=new FrameLayout(this);setContentView(root);
  root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
  LinearLayout body=new LinearLayout(this);body.setOrientation(1);root.addView(body);
  LinearLayout row=new LinearLayout(this);body.addView(row,-1,(int)(48*getResources().getDisplayMetrics().density));
  web=new WebView(this);body.addView(web,new LinearLayout.LayoutParams(-1,0,1));
  button(row,"Back",v->onBackPressed());button(row,"Home",v->web.loadUrl(HOME));button(row,"Reload",v->web.reload());
  button(row,"Filter on",v->{filter=!filter;((Button)v).setText(filter?"Filter on":"Filter off");web.reload();});
  button(row,"About",v->new AlertDialog.Builder(this).setTitle("AATube 1.1").setMessage("Authors\nJohn & ChatGPT").setPositiveButton("Close",null).show());
  WebSettings opt=web.getSettings();opt.setJavaScriptEnabled(true);opt.setDomStorageEnabled(true);opt.setAllowFileAccess(false);opt.setAllowContentAccess(false);
  web.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){Uri u=r.getUrl();return !"https".equals(u.getScheme())||(r.isForMainFrame()&&!domain(u.getHost(),"youtube.com"));}
   public WebResourceResponse shouldInterceptRequest(WebView w,WebResourceRequest r){return filter&&block(r.getUrl())?new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0])):null;}
   public void onPageStarted(WebView w,String url,android.graphics.Bitmap icon){inject();}
   public void onPageCommitVisible(WebView w,String url){inject();}
   public void onPageFinished(WebView w,String url){inject();}
  });
  web.setWebChromeClient(new WebChromeClient(){
   public void onShowCustomView(View v,CustomViewCallback c){if(full!=null){c.onCustomViewHidden();return;}full=v;callback=c;root.addView(v,-1,-1);body.setVisibility(View.GONE);}
   public void onHideCustomView(){if(full!=null){root.removeView(full);full=null;body.setVisibility(View.VISIBLE);callback.onCustomViewHidden();}}
  });
  web.loadUrl(HOME);
 }
 public void onBackPressed(){if(full!=null)web.getWebChromeClient().onHideCustomView();else if(web.canGoBack())web.goBack();else finish();}
 protected void onPause(){web.evaluateJavascript("document.querySelectorAll('video,audio').forEach(v=>v.pause())",null);web.onPause();super.onPause();}
 protected void onResume(){super.onResume();web.onResume();}
 protected void onDestroy(){root.removeAllViews();((ViewGroup)web.getParent()).removeView(web);web.destroy();super.onDestroy();}
}

