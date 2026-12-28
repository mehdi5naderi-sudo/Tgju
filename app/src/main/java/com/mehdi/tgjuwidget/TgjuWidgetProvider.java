package com.mehdi.tgjuwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class TgjuWidgetProvider extends AppWidgetProvider {
    private static final String ACTION_REFRESH = "com.mehdi.tgjuwidget.REFRESH";
    private static final int SLOT_COUNT = 9;
    private static final String[] DEFAULT_KEYS = {
            "crypto-tether-irr","price_dollar_rl","geram18","ime_fund_kahroba",
            "ime_fund_ayar","ons","oil_brent","gc30","sekee","crypto-bitcoin"
    };
    private static final int[] PRICE_IDS = {R.id.price1,R.id.price2,R.id.price3,R.id.price4,R.id.price5,R.id.price6,R.id.price7,R.id.price8,R.id.price9};
    private static final int[] PRICE_INLINE_IDS = {R.id.priceInline1,R.id.priceInline2,R.id.priceInline3,R.id.priceInline4,R.id.priceInline5,R.id.priceInline6,R.id.priceInline7,R.id.priceInline8,R.id.priceInline9};
    private static final int[] PRICE_VERTICAL_IDS = {R.id.priceVertical1,R.id.priceVertical2,R.id.priceVertical3,R.id.priceVertical4,R.id.priceVertical5,R.id.priceVertical6,R.id.priceVertical7,R.id.priceVertical8,R.id.priceVertical9};
    private static final int[] PRICE_RIGHT_IDS = {R.id.priceRight1,R.id.priceRight2,R.id.priceRight3,R.id.priceRight4,R.id.priceRight5,R.id.priceRight6,R.id.priceRight7,R.id.priceRight8,R.id.priceRight9};
    private static final int[] NAME_IDS = {R.id.name1,R.id.name2,R.id.name3,R.id.name4,R.id.name5,R.id.name6,R.id.name7,R.id.name8,R.id.name9};
    private static final int[] NAME_INLINE_IDS = {R.id.nameInline1,R.id.nameInline2,R.id.nameInline3,R.id.nameInline4,R.id.nameInline5,R.id.nameInline6,R.id.nameInline7,R.id.nameInline8,R.id.nameInline9};
    private static final int[] NAME_VERTICAL_IDS = {R.id.nameVertical1,R.id.nameVertical2,R.id.nameVertical3,R.id.nameVertical4,R.id.nameVertical5,R.id.nameVertical6,R.id.nameVertical7,R.id.nameVertical8,R.id.nameVertical9};
    private static final int[] NAME_RIGHT_IDS = {R.id.nameRight1,R.id.nameRight2,R.id.nameRight3,R.id.nameRight4,R.id.nameRight5,R.id.nameRight6,R.id.nameRight7,R.id.nameRight8,R.id.nameRight9};
    private static final int[] PCT_IDS = {R.id.pct1,R.id.pct2,R.id.pct3,R.id.pct4,R.id.pct5,R.id.pct6,R.id.pct7,R.id.pct8,R.id.pct9};
    private static final int[] TIME_IDS = {R.id.time1,R.id.time2,R.id.time3,R.id.time4,R.id.time5,R.id.time6,R.id.time7,R.id.time8,R.id.time9};
    private static final int[] PCT_INLINE_IDS = {R.id.pctInline1,R.id.pctInline2,R.id.pctInline3,R.id.pctInline4,R.id.pctInline5,R.id.pctInline6,R.id.pctInline7,R.id.pctInline8,R.id.pctInline9};
    private static final int[] TIME_INLINE_IDS = {R.id.timeInline1,R.id.timeInline2,R.id.timeInline3,R.id.timeInline4,R.id.timeInline5,R.id.timeInline6,R.id.timeInline7,R.id.timeInline8,R.id.timeInline9};
    private static final int[] DASH_VERTICAL_IDS = {R.id.dashVertical1,R.id.dashVertical2,R.id.dashVertical3,R.id.dashVertical4,R.id.dashVertical5,R.id.dashVertical6,R.id.dashVertical7,R.id.dashVertical8,R.id.dashVertical9};
    private static final int[] DASH_HORIZONTAL_IDS = {R.id.dashHorizontal1,R.id.dashHorizontal2,R.id.dashHorizontal3,R.id.dashHorizontal4,R.id.dashHorizontal5,R.id.dashHorizontal6,R.id.dashHorizontal7,R.id.dashHorizontal8,R.id.dashHorizontal9};
    private static final int[] META_VERTICAL_IDS = {R.id.metaVertical1,R.id.metaVertical2,R.id.metaVertical3,R.id.metaVertical4,R.id.metaVertical5,R.id.metaVertical6,R.id.metaVertical7,R.id.metaVertical8,R.id.metaVertical9};
    private static final int[] META_HORIZONTAL_IDS = {R.id.metaHorizontal1,R.id.metaHorizontal2,R.id.metaHorizontal3,R.id.metaHorizontal4,R.id.metaHorizontal5,R.id.metaHorizontal6,R.id.metaHorizontal7,R.id.metaHorizontal8,R.id.metaHorizontal9};
    private static final int[] META_IDS = {R.id.meta1,R.id.meta2,R.id.meta3,R.id.meta4,R.id.meta5,R.id.meta6,R.id.meta7,R.id.meta8,R.id.meta9};
    private static final int[] ROW_IDS = {R.id.row1,R.id.row2,R.id.row3,R.id.row4,R.id.row5,R.id.row6,R.id.row7,R.id.row8,R.id.row9};
    private static final int REFRESH_PROGRESS_ID = R.id.refreshProgress;
    private static final int REFRESH_FAILED_ID = R.id.refreshFailedLine;
    private static final int GREEN=Color.rgb(85,200,120), RED=Color.rgb(239,102,102), YELLOW=Color.rgb(229,192,74);

    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){
        for(int id:ids){
            RemoteViews views=buildViews(c,id);
            m.updateAppWidget(id,views);
            refresh(c,new int[]{id});
        }
    }

    @Override public void onReceive(Context c,Intent i){
        super.onReceive(c,i);
        if(ACTION_REFRESH.equals(i.getAction())){
            if(i.getBooleanExtra("openSettings",false)){
                int widgetId=AppWidgetManager.INVALID_APPWIDGET_ID;
                if(i.getData()!=null){
                    try{widgetId=Integer.parseInt(i.getData().getLastPathSegment());}catch(Exception ignored){}
                }
                Intent settings=new Intent(c,WidgetSettingsActivity.class)
                        .setAction("com.mehdi.tgjuwidget.SETTINGS")
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,widgetId)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                c.startActivity(settings);
                return;
            }
            int[] ids=AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c,TgjuWidgetProvider.class));
            refresh(c,ids);
        }
    }

    public static RemoteViews buildViews(Context c,int id){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
        android.content.SharedPreferences p=c.getSharedPreferences("widget_"+id,Context.MODE_PRIVATE);
        int bgBase=p.getInt("bgColor",Color.BLACK), bgAlpha=p.getInt("bgAlpha",100), metaGap=p.getInt("metaGap",0), bg=Color.argb((int)(Math.max(0,Math.min(100,bgAlpha))*2.55f),Color.red(bgBase),Color.green(bgBase),Color.blue(bgBase)), muted=p.getInt("mutedColor",Color.LTGRAY), pad=p.getInt("padding",0), gap=p.getInt("rowSpace",0);
        float ps=p.getInt("priceSize",22), pct=p.getInt("pctSize",13), ts=p.getInt("timeSize",11), rs=p.getInt("refreshSize",9), ns=p.getInt("nameSize",10);
        boolean showPct=p.getBoolean("showPct",true), showTime=p.getBoolean("showTime",true), showRefresh=p.getBoolean("showRefresh",true), showNames=p.getBoolean("showNames",true);
        int metaWidth=p.getInt("metaWidth",40),metaLayout=p.getInt("metaLayout",0),pctWidth=p.getInt("pctWidth",40),timeWidth=p.getInt("timeWidth",40);
        int namePosition=p.getInt("namePosition",1);
        int selectedCount=0; for(int i=0;i<SLOT_COUNT;i++) if(!p.getString("key"+i,i<5?DEFAULT_KEYS[i]:"").isEmpty()) selectedCount++;
        int displayCount=Math.max(5,Math.min(7,p.getInt("displayCount",Math.max(5,Math.min(7,selectedCount)))));
        // Scale row typography with the selected row count so seven rows remain readable in the same widget area.
        float sizeScale=5f/displayCount;
        // Enlarge widget text while retaining row-count scaling to avoid clipping.
        float readabilityBoost=1.20f;
        ps*=sizeScale*readabilityBoost; pct*=sizeScale*readabilityBoost; ts*=sizeScale*readabilityBoost; ns*=sizeScale*readabilityBoost; rs*=readabilityBoost;
        v.setInt(R.id.root,"setBackgroundColor",bg); v.setViewPadding(R.id.root,pad,pad,pad,pad);
        v.setViewVisibility(R.id.rowsStatic,View.VISIBLE);
        for(int i=0;i<SLOT_COUNT;i++){
            String selectedKey=p.getString("key"+i,i<5?DEFAULT_KEYS[i]:"");
            v.setViewVisibility(ROW_IDS[i],i<displayCount&&!selectedKey.isEmpty()?View.VISIBLE:View.GONE);
            v.setTextViewTextSize(PRICE_IDS[i],2,ps);
            v.setTextViewTextSize(PRICE_INLINE_IDS[i],2,ps);
            v.setTextViewTextSize(PRICE_VERTICAL_IDS[i],2,ps);
            v.setTextViewTextSize(PRICE_RIGHT_IDS[i],2,ps);
            v.setTextViewTextSize(NAME_IDS[i],2,ns);
            v.setTextViewTextSize(NAME_INLINE_IDS[i],2,ns);
            v.setTextViewTextSize(NAME_VERTICAL_IDS[i],2,ns);
            v.setTextViewTextSize(NAME_RIGHT_IDS[i],2,ns);
            v.setTextViewTextSize(PCT_IDS[i],2,pct);
            v.setTextViewTextSize(TIME_IDS[i],2,ts);
            v.setTextViewTextSize(PCT_INLINE_IDS[i],2,pct);
            v.setTextViewTextSize(TIME_INLINE_IDS[i],2,ts);
            v.setViewVisibility(META_VERTICAL_IDS[i],metaLayout==1?View.GONE:View.VISIBLE);
            v.setViewVisibility(META_HORIZONTAL_IDS[i],metaLayout==1?View.VISIBLE:View.GONE);
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                v.setViewLayoutWidth(META_IDS[i],metaLayout==1?pctWidth+timeWidth+4:metaWidth,android.util.TypedValue.COMPLEX_UNIT_DIP);
                // Only apply fixed child widths in horizontal mode. Passing -1 with
                // COMPLEX_UNIT_DIP is not a valid MATCH_PARENT value in RemoteViews
                // and can make Android reject the entire widget layout.
                if (metaLayout == 1) {
                    v.setViewLayoutWidth(PCT_IDS[i],pctWidth,android.util.TypedValue.COMPLEX_UNIT_DIP);
                    v.setViewLayoutWidth(TIME_INLINE_IDS[i],timeWidth,android.util.TypedValue.COMPLEX_UNIT_DIP);
                    v.setViewLayoutWidth(PCT_INLINE_IDS[i],pctWidth,android.util.TypedValue.COMPLEX_UNIT_DIP);
                }
            }
            // Keep meta orientation fixed in XML; dynamic setOrientation breaks widget rendering on some launchers.
            if(gap>0)v.setViewLayoutMargin(ROW_IDS[i],RemoteViews.MARGIN_BOTTOM,gap,android.util.TypedValue.COMPLEX_UNIT_DIP);
            if(metaGap!=0)v.setViewLayoutMargin(PCT_IDS[i],RemoteViews.MARGIN_BOTTOM,metaGap,android.util.TypedValue.COMPLEX_UNIT_DIP);
            v.setTextColor(NAME_IDS[i],muted); v.setTextColor(NAME_RIGHT_IDS[i],muted); v.setTextColor(TIME_IDS[i],muted); v.setTextColor(TIME_INLINE_IDS[i],muted);
            v.setViewVisibility(NAME_IDS[i],View.GONE);
            v.setViewVisibility(NAME_INLINE_IDS[i],showNames&&namePosition==1?View.VISIBLE:View.GONE);
            v.setViewVisibility(NAME_VERTICAL_IDS[i],showNames&&namePosition==2?View.VISIBLE:View.GONE);
            v.setViewVisibility(NAME_RIGHT_IDS[i],showNames&&namePosition==3?View.VISIBLE:View.GONE);
            v.setViewVisibility(PRICE_IDS[i],View.GONE);
            v.setViewVisibility(PRICE_INLINE_IDS[i],namePosition==1?View.VISIBLE:View.GONE);
            v.setViewVisibility(PRICE_VERTICAL_IDS[i],namePosition==2?View.VISIBLE:View.GONE);
            v.setViewVisibility(PRICE_RIGHT_IDS[i],namePosition==3?View.VISIBLE:View.GONE);
            v.setViewVisibility(PCT_IDS[i],showPct?View.VISIBLE:View.GONE);
            v.setViewVisibility(TIME_IDS[i],showTime?View.VISIBLE:View.GONE);
            v.setViewVisibility(PCT_INLINE_IDS[i],showPct?View.VISIBLE:View.GONE);
            v.setViewVisibility(TIME_INLINE_IDS[i],showTime?View.VISIBLE:View.GONE);
            boolean showDash=showPct&&showTime;
            v.setViewVisibility(DASH_VERTICAL_IDS[i],metaLayout==1||!showDash?View.GONE:View.VISIBLE);
            v.setViewVisibility(DASH_HORIZONTAL_IDS[i],metaLayout==1&&showDash?View.VISIBLE:View.GONE);
            v.setTextColor(DASH_VERTICAL_IDS[i],muted);
            v.setTextColor(DASH_HORIZONTAL_IDS[i],muted);
        }
        // The selected five, six, or seven static rows share the available height equally.
        // The layout itself defines the three columns for right-title mode:
        // value | percentage/time | fixed-width title.
        for(int i=0;i<SLOT_COUNT;i++){
            v.setInt(ROW_IDS[i],"setLayoutDirection",View.LAYOUT_DIRECTION_LTR);
            v.setInt(META_VERTICAL_IDS[i],"setGravity",android.view.Gravity.CENTER_VERTICAL|android.view.Gravity.RIGHT);
            v.setInt(META_HORIZONTAL_IDS[i],"setGravity",android.view.Gravity.CENTER_VERTICAL|android.view.Gravity.RIGHT);
            v.setInt(PCT_IDS[i],"setGravity",metaLayout==1?android.view.Gravity.CENTER_VERTICAL|android.view.Gravity.RIGHT:android.view.Gravity.RIGHT);
            v.setInt(TIME_IDS[i],"setGravity",metaLayout==1?android.view.Gravity.CENTER_VERTICAL|android.view.Gravity.RIGHT:android.view.Gravity.RIGHT);
            v.setInt(PCT_IDS[i],"setGravity",android.view.Gravity.RIGHT);
            v.setInt(NAME_RIGHT_IDS[i],"setGravity",android.view.Gravity.RIGHT|android.view.Gravity.CENTER_VERTICAL);
            v.setInt(TIME_IDS[i],"setGravity",android.view.Gravity.END);
        }
        boolean refreshFailed=p.getBoolean("refreshFailed",false);
        v.setViewVisibility(REFRESH_PROGRESS_ID,View.GONE);
        v.setViewVisibility(REFRESH_FAILED_ID,refreshFailed?View.VISIBLE:View.GONE);

        Intent r=new Intent(c,TgjuWidgetProvider.class).setAction(ACTION_REFRESH).setData(Uri.parse("tgju://refresh/"+id));
        PendingIntent rp=PendingIntent.getBroadcast(c,id,r,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.root,rp);
        // Price/value fields explicitly refresh; do not rely only on the root click.
        for(int i=0;i<SLOT_COUNT;i++){
            v.setOnClickPendingIntent(PRICE_IDS[i],rp);
            v.setOnClickPendingIntent(PRICE_INLINE_IDS[i],rp);
            v.setOnClickPendingIntent(PRICE_VERTICAL_IDS[i],rp);
            v.setOnClickPendingIntent(PRICE_RIGHT_IDS[i],rp);
        }

        Intent s=new Intent(c,WidgetSettingsActivity.class).setAction("com.mehdi.tgjuwidget.SETTINGS").setData(Uri.parse("tgju://settings/"+id)).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id);
        PendingIntent sp=PendingIntent.getActivity(c,id+10000,s,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        // Tapping percentage or time opens settings; every other area refreshes.
        for(int i=0;i<SLOT_COUNT;i++){
            // Make the entire percentage/time area open settings, including empty
            // space around the text; this takes precedence over the root refresh.
            v.setOnClickPendingIntent(META_IDS[i],sp);
            v.setOnClickPendingIntent(META_VERTICAL_IDS[i],sp);
            v.setOnClickPendingIntent(META_HORIZONTAL_IDS[i],sp);
            v.setOnClickPendingIntent(PCT_IDS[i],sp);
            v.setOnClickPendingIntent(TIME_IDS[i],sp);
            v.setOnClickPendingIntent(PCT_INLINE_IDS[i],sp);
            v.setOnClickPendingIntent(TIME_INLINE_IDS[i],sp);
            v.setOnClickPendingIntent(DASH_VERTICAL_IDS[i],sp);
            v.setOnClickPendingIntent(DASH_HORIZONTAL_IDS[i],sp);
        }
        return v;
    }

    private void refresh(Context c,int[] ids){
        if(ids==null||ids.length==0)return;
        // Show an immediate, unmistakable loading state before the network request starts.
        AppWidgetManager manager=AppWidgetManager.getInstance(c);
        for(int id:ids){
            android.content.SharedPreferences prefs=c.getSharedPreferences("widget_"+id,Context.MODE_PRIVATE);
            RemoteViews loading=buildViews(c,id);
            loading.setViewVisibility(REFRESH_PROGRESS_ID,View.VISIBLE);
            manager.updateAppWidget(id,loading);
        }
        new Thread(()->{
            android.content.SharedPreferences p=c.getSharedPreferences("widget_"+ids[0],Context.MODE_PRIVATE);
            String[] keys=new String[SLOT_COUNT];
            for(int i=0;i<SLOT_COUNT;i++)keys[i]=p.getString("key"+i,i<5?DEFAULT_KEYS[i]:"");
            Map<String,JSONObject> data=new HashMap<>();
            boolean success=false;
            try{
                success=fetchCurrent(c,keys,data);
            }catch(Exception ignored){}
            final String requestTime=now();
            final boolean ok=success;
            new Handler(Looper.getMainLooper()).post(()->{
                AppWidgetManager m=AppWidgetManager.getInstance(c);
                for(int id:ids)update(c,m,id,data,requestTime,ok);
            });
        }).start();
    }

    private static boolean fetchCurrent(Context c,String[] keys,Map<String,JSONObject> data){
        // Keep the original TGJU source for the existing selections.
        HttpURLConnection con=null;
        try{
            URL url=new URL("https://call1.tgju.org/ajax.json?_="+System.currentTimeMillis());
            con=(HttpURLConnection)url.openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(10000);
            con.setReadTimeout(10000);
            con.setUseCaches(false);
            con.setRequestProperty("Accept","application/json");
            con.setRequestProperty("Cache-Control","no-cache, no-store, max-age=0");
            con.setRequestProperty("Pragma","no-cache");
            if(con.getResponseCode()==200){
                JSONObject root=new JSONObject(read(con));
                JSONObject current=root.optJSONObject("current");
                if(current!=null){
                    for(String key:keys){
                        if(key==null||key.isEmpty()||isTsetmcKey(key)||isMilliKey(key))continue;
                        JSONObject item=current.optJSONObject(key);
                        if(item!=null)data.put(key,item);
                    }
                }
            }
        }catch(Exception ignored){}finally{if(con!=null)con.disconnect();}

        // TSETMC alternatives are kept separate from the TGJU feed.
        for(String key:keys){
            if(!isTsetmcKey(key))continue;
            try{
                JSONObject item;
                if("tsetmc_index_total".equals(key)){
                    item=fetchTsetmcIndexForDay(c);
                }else{
                    String insCode="ime_fund_kahroba_tsetmc".equals(key)
                            ?"25559236668122210":"34144395039913458";
                    item=fetchTsetmcPrice(insCode);
                }
                if(item!=null)data.put(key,item);
            }catch(Exception ignored){}
        }

        // Milli quotes price18 in Rial per milligram; keep its own timestamp.
        for(String key:keys){
            if(!isMilliKey(key))continue;
            try{
                JSONObject item=fetchMilliPrice();
                if(item!=null)data.put(key,item);
            }catch(Exception ignored){}
        }

        return hasAny(keys,data);
    }

    private static boolean isTsetmcKey(String key){
        return "ime_fund_kahroba_tsetmc".equals(key)
                ||"ime_fund_ayar_tsetmc".equals(key)
                ||"tsetmc_index_total".equals(key);
    }

    private static boolean isMilliKey(String key){
        return "milli_gold".equals(key);
    }

    private static JSONObject fetchMilliPrice()throws Exception{
        HttpURLConnection con=null;
        try{
            URL url=new URL("https://milli.gold/api/v1/public/milli-price/external?_="+System.currentTimeMillis());
            con=(HttpURLConnection)url.openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(12000);
            con.setReadTimeout(12000);
            con.setUseCaches(false);
            con.setRequestProperty("Accept","application/json");
            con.setRequestProperty("Cache-Control","no-cache, no-store, max-age=0");
            con.setRequestProperty("Pragma","no-cache");
            con.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36");
            if(con.getResponseCode()!=200)return null;
            JSONObject root=new JSONObject(read(con));
            if(root.optInt("code",-1)!=0)return null;
            JSONObject payload=root.optJSONObject("data");
            if(payload==null||!payload.has("price18"))return null;
            double price18=payload.optDouble("price18",0);
            if(price18<=0)return null;
            JSONObject item=new JSONObject();
            item.put("p",price18);
            String date=payload.optString("date","");
            int separator=date.indexOf('T');
            if(separator>=0)date=date.substring(separator+1);
            if(date.length()>=5)date=date.substring(0,5);
            item.put("t",date.isEmpty()?"—":date);
            return item;
        }finally{
            if(con!=null)con.disconnect();
        }
    }

    // Read the intraday history endpoint; use its final record as the current index.
    private static JSONObject fetchTsetmcIndex()throws Exception{
        HttpURLConnection con=null;
        try{
            URL url=new URL("https://cdn.tsetmc.com/api/Index/GetIndexB1LastDay/32097828799138957?_="+System.currentTimeMillis());
            con=(HttpURLConnection)url.openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(15000);
            con.setReadTimeout(15000);
            con.setUseCaches(false);
            con.setInstanceFollowRedirects(true);
            con.setRequestProperty("Accept","application/json, text/plain, */*");
            con.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36");
            con.setRequestProperty("Referer","https://www.tsetmc.com/");
            con.setRequestProperty("Origin","https://www.tsetmc.com");
            con.setRequestProperty("Cache-Control","no-cache");
            if(con.getResponseCode()!=200)return null;
            JSONObject response=new JSONObject(read(con));
            JSONArray history=response.optJSONArray("indexB1");
            if(history==null||history.length()==0)return null;
            JSONObject root=null;
            for(int i=history.length()-1;i>=0;i--){
                JSONObject candidate=history.optJSONObject(i);
                if(candidate!=null){root=candidate;if(candidate.optBoolean("last",false))break;}
            }
            if(root==null)return null;
            double value=root.optDouble("xDrNivJIdx004",0);
            if(value<=0)return null;
            // TSETMC provides the signed daily percentage directly.
            double pctSigned=root.optDouble("xVarIdxJRfV",0);
            JSONObject item=new JSONObject();
            item.put("p",String.valueOf(value));
            item.put("dp",Math.abs(pctSigned));
            item.put("dt",pctSigned>0?"high":pctSigned<0?"low":"");
            int rawTime=root.optInt("hEven",0);
            String clock=String.format(Locale.US,"%06d",rawTime);
            item.put("t",clock.substring(0,2)+":"+clock.substring(2,4)+":"+clock.substring(4,6));
            item.put("indexChange",pctSigned);
            item.put("dEven",normalizeTsetmcDate(root.opt("dEven")));
            item.put("xPhNivJIdx004",root.optDouble("xPhNivJIdx004",0));
            item.put("xPbNivJIdx004",root.optDouble("xPbNivJIdx004",0));
            item.put("last",root.optBoolean("last",false));
            return item;
        }finally{if(con!=null)con.disconnect();}
    }

    // No intraday cutoff: refresh from TSETMC on every widget update.
    // Yellow is determined only by whether the history record's date is today.
    private static JSONObject fetchTsetmcIndexForDay(Context c)throws Exception{
        java.text.SimpleDateFormat dayFormat=new java.text.SimpleDateFormat("yyyyMMdd",Locale.US);
        dayFormat.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Tehran"));
        String today=dayFormat.format(new java.util.Date());
        android.content.SharedPreferences cache=c.getSharedPreferences("tsetmc_index_cache",Context.MODE_PRIVATE);
        JSONObject fresh=null;
        try{fresh=fetchTsetmcIndex();}catch(Exception ignored){}
        if(fresh!=null){
            cache.edit().putString("data",fresh.toString()).putString("dataDay",today).apply();
            return decorateIndexDate(fresh,today);
        }
        String saved=cache.getString("data","");
        if(!saved.isEmpty())return markCachedIndexFallback(decorateIndexDate(new JSONObject(saved),today));
        return null;
    }

    private static JSONObject markCachedIndexFallback(JSONObject item)throws Exception{
        item.put("cachedFallback",true);
        return item;
    }

    private static JSONObject decorateIndexDate(JSONObject item,String today)throws Exception{
        String rawDate=normalizeTsetmcDate(item.opt("dEven"));
        int dataDate=parseTsetmcDate(rawDate);
        boolean stale=!validTsetmcDate(dataDate)||!rawDate.equals(today);
        if(!rawDate.isEmpty())item.put("dEven",rawDate);
        item.put("stale",stale);
        if(stale){item.put("dp",0);item.put("dt","");}
        return item;
    }

    private static JSONObject fetchTsetmcPrice(String insCode)throws Exception{
        HttpURLConnection con=null;
        try{
            URL url=new URL("https://cdn.tsetmc.com/api/ClosingPrice/GetClosingPriceInfo/"+insCode);
            con=(HttpURLConnection)url.openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(15000);
            con.setReadTimeout(15000);
            con.setUseCaches(false);
            con.setInstanceFollowRedirects(true);
            con.setRequestProperty("Accept","application/json, text/plain, */*");
            con.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36");
            con.setRequestProperty("Referer","https://www.tsetmc.com/");
            con.setRequestProperty("Origin","https://www.tsetmc.com");
            con.setRequestProperty("Cache-Control","no-cache");
            if(con.getResponseCode()!=200)return null;
            JSONObject response=new JSONObject(read(con));
            JSONObject root=response.optJSONObject("closingPriceInfo");
            if(root==null)root=response;
            long last=Math.round(root.optDouble("pDrCotVal",0));
            long yesterday=Math.round(root.optDouble("priceYesterday",0));
            if(last<=0)return null;
            double change=yesterday>0?((last-yesterday)*100.0/yesterday):0.0;
            JSONObject item=new JSONObject();
            item.put("p",String.valueOf(last));
            item.put("dp",Math.abs(change));
            item.put("dt",change>0?"high":change<0?"low":"");
            int day=root.optInt("dEven",0);
            int lastTradeDay=root.optInt("finalLastDate",0);
            boolean validTradeDate=validTsetmcDate(lastTradeDay);
            java.text.SimpleDateFormat todayFormat=new java.text.SimpleDateFormat("yyyyMMdd",Locale.US);
            todayFormat.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Tehran"));
            int today=Integer.parseInt(todayFormat.format(new java.util.Date()));
            item.put("dEven",day);
            item.put("finalLastDate",lastTradeDay);
            boolean stale=!validTradeDate||lastTradeDay!=today;
            item.put("stale",stale);
            if(stale){item.put("dp",0);item.put("dt","");}
            int rawTime=root.optInt("lastHEven",root.optInt("hEven",0));
            String clock=String.format(Locale.US,"%06d",rawTime);
            item.put("t",clock.substring(0,2)+":"+clock.substring(2,4)+":"+clock.substring(4,6));
            return item;
        }finally{if(con!=null)con.disconnect();}
    }

    private static String read(HttpURLConnection con)throws Exception{
        BufferedReader br=new BufferedReader(new InputStreamReader(con.getInputStream()));
        StringBuilder sb=new StringBuilder(); String line;
        while((line=br.readLine())!=null)sb.append(line);
        br.close(); return sb.toString();
    }

    private static boolean hasAny(String[] keys,Map<String,JSONObject> data){
        for(String k:keys){
            JSONObject item=data.get(k);
            if(item!=null&&!item.optBoolean("cachedFallback",false))return true;
        }
        return false;
    }

    private void update(Context c,AppWidgetManager m,int id,Map<String,JSONObject>d,String request,boolean ok){
        RemoteViews v=buildViews(c,id);
        android.content.SharedPreferences p=c.getSharedPreferences("widget_"+id,Context.MODE_PRIVATE);
        boolean en="en".equals(p.getString("lang","fa"));
        boolean showNames=p.getBoolean("showNames",true);
        for(int i=0;i<SLOT_COUNT;i++){
            String k=p.getString("key"+i,i<5?DEFAULT_KEYS[i]:""); JSONObject o=k.isEmpty()?null:d.get(k);
            String price="—",pct="—",time="—"; int color=Color.LTGRAY; int muted=Color.LTGRAY;
            if(o!=null){
                price=price(o,k); double dp=o.optDouble("dp",Double.NaN); String dt=o.optString("dt","");
                if(!Double.isNaN(dp)){pct=percent(dp,en);color="high".equalsIgnoreCase(dt)?GREEN:"low".equalsIgnoreCase(dt)?RED:YELLOW;}
                boolean stale=isTsetmcKey(k)&&o.optBoolean("stale",false);
                if(stale)color=YELLOW;
                String rawTime=o.optString("t","—");
                // For the total index, treat any TSETMC timestamp after 12:30 as 12:30.
                // The existing five-minute timeColor rule will then turn the price white after 12:35.
                if("tsetmc_index_total".equals(k))rawTime=clampIndexTime(rawTime);
                if(stale&&isTsetmcKey(k)){
                    String staleDate="tsetmc_index_total".equals(k)?o.optString("dEven",""):o.optString("finalLastDate","");
                    time=formatTsetmcDate(staleDate,p.getInt("dateFormat",0),p.getInt("dateOrder",0));
                    if(time.isEmpty())time="—";
                }else{
                    time=formatTimeOrDate(rawTime,p.getInt("dateFormat",0),p.getInt("dateOrder",0),en);
                }
                muted=stale?YELLOW:timeColor(rawTime,color);
                p.edit().putString("lastPrice"+i,price).putString("lastPct"+i,pct).putString("lastTime"+i,time)
                        .putInt("lastColor"+i,color).putInt("lastTimeColor"+i,muted).apply();
            } else {
                price=p.getString("lastPrice"+i,"—");
                pct=p.getString("lastPct"+i,"—");
                time=p.getString("lastTime"+i,"—");
                color=p.getInt("lastColor"+i,Color.LTGRAY);
                muted=p.getInt("lastTimeColor"+i,color);
            }
            String name=showNames&&!k.isEmpty()?nameFor(k,en):"";
            v.setTextViewText(NAME_IDS[i],name);
            v.setTextViewText(NAME_INLINE_IDS[i],name);
            v.setTextViewText(NAME_VERTICAL_IDS[i],name);
            v.setTextViewText(NAME_RIGHT_IDS[i],name);
            int nameColor=o!=null&&isTsetmcKey(k)&&o.optBoolean("stale",false)?YELLOW:p.getInt("mutedColor",Color.LTGRAY);
            v.setTextColor(NAME_IDS[i],nameColor);
            v.setTextColor(NAME_INLINE_IDS[i],nameColor);
            v.setTextColor(NAME_VERTICAL_IDS[i],nameColor);
            v.setTextColor(NAME_RIGHT_IDS[i],nameColor);
            // Experimental color swap: price uses the previous time/percentage color,
            // while percentage and time use the previous price/status color.
            v.setTextViewText(PRICE_IDS[i],digits(price,en)); v.setTextColor(PRICE_IDS[i],muted);
            v.setTextViewText(PRICE_INLINE_IDS[i],digits(price,en)); v.setTextColor(PRICE_INLINE_IDS[i],muted);
            v.setTextViewText(PRICE_VERTICAL_IDS[i],digits(price,en)); v.setTextColor(PRICE_VERTICAL_IDS[i],muted);
            v.setTextViewText(PRICE_RIGHT_IDS[i],digits(price,en)); v.setTextColor(PRICE_RIGHT_IDS[i],muted);
            v.setTextViewText(PCT_IDS[i],digits(pct,en)); v.setTextColor(PCT_IDS[i],color);
            v.setTextViewText(TIME_IDS[i],digits(time,en)); v.setTextColor(TIME_IDS[i],color);
            v.setTextViewText(PCT_INLINE_IDS[i],digits(pct,en)); v.setTextColor(PCT_INLINE_IDS[i],color);
            v.setTextViewText(TIME_INLINE_IDS[i],digits(time,en)); v.setTextColor(TIME_INLINE_IDS[i],color);
        }
        final long failedAt=ok?0L:android.os.SystemClock.elapsedRealtime();
        p.edit().putBoolean("refreshFailed",!ok).putLong("refreshFailedAt",failedAt).apply();
        v.setViewVisibility(REFRESH_PROGRESS_ID,View.GONE);
        v.setViewVisibility(REFRESH_FAILED_ID,ok?View.GONE:View.VISIBLE);
        m.updateAppWidget(id,v);
    }

    private static String nameFor(String k,boolean en){
        if(en){
            if("crypto-tether-irr".equals(k))return "Tether";
            if("price_dollar_rl".equals(k))return "Dollar";
            if("geram18".equals(k))return "Gold 18";
            if("ime_fund_kahroba".equals(k)||"ime_fund_kahroba_tsetmc".equals(k))return "Kahroba";
            if("ime_fund_ayar".equals(k)||"ime_fund_ayar_tsetmc".equals(k))return "Ayar";
            if("ons".equals(k))return "Ounce";
            if("oil_brent".equals(k))return "Brent";
            if("gc30".equals(k))return "gc30";
            if("sekee".equals(k))return "Imami";
            if("crypto-bitcoin".equals(k))return "Bitcoin";
            if("milli_gold".equals(k))return "Milli";
            if("tsetmc_index_total".equals(k))return "Total Index";
        }
        if("crypto-tether-irr".equals(k))return "تتر";
        if("price_dollar_rl".equals(k))return "دلار";
        if("geram18".equals(k))return "گرم ۱۸";
        if("ime_fund_kahroba".equals(k))return "کهربا";
        if("ime_fund_kahroba_tsetmc".equals(k))return "کهربا (TSETMC)";
        if("ime_fund_ayar".equals(k))return "عیار";
        if("ime_fund_ayar_tsetmc".equals(k))return "عیار (TSETMC)";
        if("ons".equals(k))return "انس";
        if("oil_brent".equals(k))return "برنت";
        if("gc30".equals(k))return "بورس";
        if("sekee".equals(k))return "امامی";
        if("crypto-bitcoin".equals(k))return "بیت‌کوین";
        if("milli_gold".equals(k))return "میلی";
        if("tsetmc_index_total".equals(k))return "شاخص کل بورس";
        return k;
    }

    private static String price(JSONObject o,String k){
        try{
            double n;
            if("milli_gold".equals(k))
                n=Double.parseDouble(o.optString("p","0").replace(",",""))*100.0;
            else if("ons".equals(k)||"oil_brent".equals(k)||"gc30".equals(k)||"crypto-bitcoin".equals(k)||"tsetmc_index_total".equals(k))
                n=Double.parseDouble(o.optString("p","0").replace(",",""));
            else
                n=Double.parseDouble(o.optString("p","0").replace(",",""))/10.0;
            if("tsetmc_index_total".equals(k))return new DecimalFormat("#,##0").format(n);
            return new DecimalFormat("#,##0").format(n);
        }catch(Exception e){return "—";}
    }

    private static String percent(double p,boolean en){return String.format(Locale.US,"%.2f",Math.abs(p));}
    private static String now(){return new java.text.SimpleDateFormat("HH:mm",Locale.US).format(new java.util.Date());}

    private static String digits(String s,boolean en){
        if(s==null)return "—";
        if(en)return s.replace('۰','0').replace('۱','1').replace('۲','2').replace('۳','3').replace('۴','4').replace('۵','5').replace('۶','6').replace('۷','7').replace('۸','8').replace('۹','9').replace('٬',',').replace('٫','.').replace('٪','%');
        return s.replace('0','۰').replace('1','۱').replace('2','۲').replace('3','۳').replace('4','۴').replace('5','۵').replace('6','۶').replace('7','۷').replace('8','۸').replace('9','۹').replace(',', '٬').replace('.', '٫').replace('%','٪');
    }

    private static String clampIndexTime(String rawTime){
        if(rawTime==null)return rawTime;
        java.util.regex.Matcher m=java.util.regex.Pattern
                .compile("^\\s*(\\d{1,2}):(\\d{2})(?::(\\d{2}))?\\s*$")
                .matcher(rawTime);
        if(!m.matches())return rawTime;
        int h=Integer.parseInt(m.group(1)),min=Integer.parseInt(m.group(2));
        int sec=m.group(3)==null?0:Integer.parseInt(m.group(3));
        if(h*3600+min*60+sec>12*3600+30*60)return "12:30:00";
        return rawTime;
    }

    private static int timeColor(String rawTime,int changeColor){
        if(rawTime==null)return changeColor;
        String raw=rawTime.trim();
        if(raw.isEmpty()||"—".equals(raw))return changeColor;
        String normalized=raw.replace('۰','0').replace('۱','1').replace('۲','2').replace('۳','3')
                .replace('۴','4').replace('۵','5').replace('۶','6').replace('۷','7')
                .replace('۸','8').replace('۹','9');
        java.util.regex.Matcher m=java.util.regex.Pattern
                .compile("(?:^|\\s)(\\d{1,2}):(\\d{2})(?::(\\d{2}))?(?:\\s|$)")
                .matcher(normalized);
        if(!m.find())return changeColor;
        int h=Integer.parseInt(m.group(1)), min=Integer.parseInt(m.group(2));
        int sec=m.group(3)==null?0:Integer.parseInt(m.group(3));
        if(h>23||min>59||sec>59)return changeColor;
        java.util.Calendar changed=java.util.Calendar.getInstance();
        changed.set(java.util.Calendar.HOUR_OF_DAY,h);
        changed.set(java.util.Calendar.MINUTE,min);
        changed.set(java.util.Calendar.SECOND,sec);
        changed.set(java.util.Calendar.MILLISECOND,0);
        long age=System.currentTimeMillis()-changed.getTimeInMillis();
        return age>=0&&age<=5*60*1000?changeColor:Color.WHITE;
    }

    private static String normalizeTsetmcDate(Object raw){
        if(raw==null)return "";
        java.util.regex.Matcher matcher=java.util.regex.Pattern.compile("(\\d{8})").matcher(String.valueOf(raw).trim());
        return matcher.find()?matcher.group(1):"";
    }
    private static int parseTsetmcDate(String raw){
        try{return raw==null||raw.isEmpty()?0:Integer.parseInt(raw);}catch(Exception e){return 0;}
    }
    private static boolean validTsetmcDate(int value){
        String s=String.valueOf(value);
        if(s.length()!=8)return false;
        try{
            int y=Integer.parseInt(s.substring(0,4)),m=Integer.parseInt(s.substring(4,6)),d=Integer.parseInt(s.substring(6,8));
            java.util.GregorianCalendar c=new java.util.GregorianCalendar();
            c.setLenient(false);c.clear();c.set(y,m-1,d);c.getTime();
            return y>=1900&&m>=1&&m<=12&&d>=1;
        }catch(Exception e){return false;}
    }

    private static String formatTsetmcDate(String raw,int fmt,int dateOrder){
        if(fmt==5)return "";
        try{
            String value=raw==null?"":raw.trim();
            if(value.length()!=8)return "";
            int gy=Integer.parseInt(value.substring(0,4)),gm=Integer.parseInt(value.substring(4,6)),gd=Integer.parseInt(value.substring(6,8));
            if(!validTsetmcDate(Integer.parseInt(value)))return "";
            int[] gdm={0,31,59,90,120,151,181,212,243,273,304,334};
            int gy2=gm>2?gy+1:gy;
            int days=355666+365*gy+(gy2+3)/4-(gy2+99)/100+(gy2+399)/400+gd+gdm[gm-1];
            int jy=-1595+33*(days/12053);days%=12053;
            jy+=4*(days/1461);days%=1461;
            if(days>365){jy+=(days-1)/365;days=(days-1)%365;}
            int jm,jd;
            if(days<186){jm=1+days/31;jd=1+days%31;}
            else{jm=7+(days-186)/30;jd=1+(days-186)%30;}
            String d=String.format(Locale.US,"%02d",jd),m=String.format(Locale.US,"%02d",jm);
            switch(fmt){
                case 1:return dateOrder==1?d+" - "+m:m+"-"+d;
                case 2:return dateOrder==1?d+"."+m:m+"."+d;
                case 3:return jy+"/"+m+"/"+d;
                case 4:
                    String[] months={"فروردین","اردیبهشت","خرداد","تیر","مرداد","شهریور","مهر","آبان","آذر","دی","بهمن","اسفند"};
                    return d+" "+months[jm-1];
                default:return dateOrder==1?d+"/"+m:m+"/"+d;
            }
        }catch(Exception e){return "";}
    }

    private static String formatTimeOrDate(String t,int fmt,int dateOrder,boolean en){
        if(t==null||t.isEmpty()||"—".equals(t))return "—";
        if(t.contains(":")){String[] parts=t.trim().split("\\s+");String clock=parts[0];String[] hm=clock.split(":");if(hm.length>=2)return hm[0]+":"+hm[1];}
        if(!t.matches(".*[۰-۹0-9].*"))return t;
        if(t.contains(" ")&&!t.contains(":")){String[] parts=t.trim().split("\\s+");if(parts.length>=2){int day=parseNum(parts[0]);int month=month(parts[1]);if(fmt==5)return "";String d=String.format(Locale.US,"%02d",day),m=String.format(Locale.US,"%02d",month);switch(fmt){case 1:return "\u202A"+(dateOrder==1?d+" - "+m:m+"-"+d)+"\u202C";case 2:return "\u202A"+(dateOrder==1?d+"."+m:m+"."+d)+"\u202C";case 3:return "\u202A1405/"+m+"/"+d+"\u202C";case 4:return d+" "+parts[1];default:return "\u202A"+(dateOrder==1?d+"/"+m:m+"/"+d)+"\u202C";}}}
        return t;
    }
    private static int parseNum(String s){try{String x=s.replace('۰','0').replace('۱','1').replace('۲','2').replace('۳','3').replace('۴','4').replace('۵','5').replace('۶','6').replace('۷','7').replace('۸','8').replace('۹','9').replaceAll("[^0-9]","");return Integer.parseInt(x);}catch(Exception e){return 0;}}
    private static int month(String s){String[]m={"فروردین","اردیبهشت","خرداد","تیر","مرداد","شهریور","مهر","آبان","آذر","دی","بهمن","اسفند"};for(int i=0;i<m.length;i++)if(s.contains(m[i]))return i+1;return 0;}
}
