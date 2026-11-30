package com.mehdi.tgjuwidget;

import android.app.Activity;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.RemoteViews;
import android.widget.Spinner;
import android.widget.Switch;
import java.util.HashMap;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.json.JSONObject;
import java.util.Locale;
import java.util.Map;

public class WidgetSettingsActivity extends Activity {
    private static final int SLOT_COUNT=9;
    private static final String[] KEYS={"crypto-tether-irr","price_dollar_rl","geram18","ime_fund_kahroba","ime_fund_ayar","ons","oil_brent","gc30","sekee","crypto-bitcoin","ime_fund_kahroba_tsetmc","ime_fund_ayar_tsetmc","tsetmc_index_total"};
    private static final String[] NAMES={"تتر","دلار","گرم ۱۸","کهربا (قدیمی)","عیار (قدیمی)","انس","برنت","بورس","امامی","بیت‌کوین","کهربا (TSETMC)","عیار (TSETMC)","شاخص کل بورس (TSETMC)"};
    private int widgetId=AppWidgetManager.INVALID_APPWIDGET_ID;
    private boolean launchedFromIcon=false;
    private Spinner[] spinners=new Spinner[SLOT_COUNT];
    private EditText priceSize,pctSize,timeSize,refreshSize,nameSize,rowSpace,metaGap,padding,bgColor,mutedColor,bgAlpha;
    private Spinner language,dateFormat,dateOrder,namePosition,metaWidth,displayCount,metaLayout,pctWidth,timeWidth;
    private Switch showNames,showPct,showTime,showRefresh;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        widgetId=getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,AppWidgetManager.INVALID_APPWIDGET_ID);
        if(widgetId==AppWidgetManager.INVALID_APPWIDGET_ID){launchedFromIcon=true;int[] ids=getWidgetIds();widgetId=ids.length>0?ids[0]:0;}
        setResult(RESULT_CANCELED);buildUi();load();
    }
    private int[] getWidgetIds(){return AppWidgetManager.getInstance(this).getAppWidgetIds(new ComponentName(this,TgjuWidgetProvider.class));}

    private void buildUi(){
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(16),dp(12),dp(16),dp(20));scroll.addView(root);
        root.addView(label("شماره بیلد: "+BuildConfig.BUILD_NUMBER),lpTop());
        root.addView(label("منبع داده‌ها: TGJU و TSETMC"),lpTop());TextView title=label("تنظیمات ویجت TGJU");title.setTextSize(22);title.setTextColor(Color.rgb(64,196,255));root.addView(title,lp());
        root.addView(label("۵ شاخص اصلی؛ امکان انتخاب ۶ یا ۷ شاخص"),lpTop());
        root.addView(heading("تعداد شاخص‌های نمایش داده‌شده"),lpTop());
        displayCount=spinner(root,new String[]{"۵ شاخص","۶ شاخص","۷ شاخص"});
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,NAMES);
        for(int i=0;i<SLOT_COUNT;i++){spinners[i]=new Spinner(this);if(i>=5){String[] optional=new String[NAMES.length+1];optional[0]="هیچ‌کدام";System.arraycopy(NAMES,0,optional,1,NAMES.length);spinners[i].setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,optional));}else spinners[i].setAdapter(adapter);root.addView(spinners[i],lp());if(i==4)root.addView(heading("شاخص‌های اضافه"),lpTop());}
        displayCount.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            @Override public void onItemSelected(android.widget.AdapterView<?> parent,android.view.View view,int position,long id){updateSlotVisibility();}
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent){}
        });
        root.addView(heading("اندازه فونت (sp)"),lpTop());
        priceSize=field(root,"قیمت","18");pctSize=field(root,"درصد","10");timeSize=field(root,"ساعت/تاریخ","8");refreshSize=field(root,"متن رفرش","7");nameSize=field(root,"نام شاخص","8");
        root.addView(heading("زبان کل ویجت"),lpTop());language=spinner(root,new String[]{"فارسی","English"});
        root.addView(heading("فرمت تاریخ بدون ساعت"),lpTop());dateFormat=spinner(root,new String[]{"23/06","23 - 06","23.06","1405/06/23","23 شهریور","مخفی"});
        root.addView(heading("ترتیب تاریخ کوتاه"),lpTop());dateOrder=spinner(root,new String[]{"اول ماه (06/23)","اول روز (23/06)"});
        root.addView(heading("نمایش اطلاعات"),lpTop());
        showNames=sw(root,"نمایش نام شاخص‌ها",true);
        root.addView(heading("محل نام شاخص"),lpTop());
        namePosition=spinner(root,new String[]{"جلوی شاخص (همان خط)","عمودی سمت چپ شاخص","سمت راست راست"});
        root.addView(heading("چیدمان زمان و درصد"),lpTop());
        metaLayout=spinner(root,new String[]{"زیر هم (حالت فعلی)","کنار هم"});
        root.addView(heading("عرض بخش زمان (dp)"),lpTop());
        timeWidth=spinner(root,new String[]{"25dp","30dp","35dp","40dp","45dp","50dp","55dp","60dp","65dp","70dp","75dp","80dp"});
        root.addView(heading("عرض بخش درصد (dp)"),lpTop());
        pctWidth=spinner(root,new String[]{"25dp","30dp","35dp","40dp","45dp","50dp","55dp","60dp","65dp","70dp","75dp","80dp"});
        root.addView(heading("عرض کل بخش اطلاعات در حالت زیر هم (dp)"),lpTop());
        metaWidth=spinner(root,new String[]{"20dp","25dp","30dp","35dp","40dp","45dp","50dp"});
        showPct=sw(root,"نمایش درصد تغییر",true);showTime=sw(root,"نمایش ساعت/تاریخ",true);showRefresh=sw(root,"نمایش زمان رفرش",true);
        root.addView(heading("ظاهر"),lpTop());
        bgColor=field(root,"رنگ پس‌زمینه (HEX)","#000000");bgAlpha=field(root,"شفافیت پس‌زمینه (%)","100");mutedColor=field(root,"رنگ متن ساعت/نام/رفرش (HEX)","#AAAAAA");
        rowSpace=field(root,"فاصله ردیف‌ها (dp)","0");metaGap=field(root,"فاصله درصد و تاریخ آپدیت (dp)","0");padding=field(root,"فاصله داخلی ویجت (dp)","4");
        root.addView(label("رنگ افزایش/کاهش ثابت است: سبز، قرمز، زرد"),lpTop());
        root.addView(heading("آزمایش کامل اتصال مستقیم به TSETMC"),lpTop());
        root.addView(label("این آزمایش روی خود گوشی اجرا می‌شود و مسیر دریافت قیمت ویجت را تغییر نمی‌دهد."),lp());
        Button test=new Button(this);test.setText("شروع آزمایش اتصال TSETMC");root.addView(test,lpTop());
        TextView testOutput=new TextView(this);testOutput.setText("هنوز آزمایشی اجرا نشده است.");testOutput.setTextIsSelectable(true);testOutput.setTextSize(13);testOutput.setTextColor(Color.WHITE);root.addView(testOutput,lpTop());
        test.setOnClickListener(v->{test.setEnabled(false);test.setText("در حال آزمایش...");testOutput.setText("آزمایش روی گوشی در حال اجراست؛ لطفاً چند لحظه صبر کنید...");new Thread(()->{String report=runTsetmcDiagnostics();runOnUiThread(()->{testOutput.setText(report);test.setEnabled(true);test.setText("تکرار آزمایش");});}).start();});
        root.addView(heading("آزمایش قوی بارگذاری خود ویجت"),lpTop());
        root.addView(label("این آزمایش سه مرحله دارد. هر مرحله را روی همان ویجت اعمال کن و ببین لانچر شیائومی آن را نشان می‌دهد یا نه. مرحله آخر ویجت اصلی را برمی‌گرداند."),lp());
        Button basicWidgetTest=new Button(this);
        basicWidgetTest.setText("مرحله ۱: ویجت بسیار ساده");
        basicWidgetTest.setOnClickListener(v->applyWidgetTest(R.layout.widget_test_basic,"مرحله ۱ - فقط یک TextView"));
        root.addView(basicWidgetTest,lpTop());
        Button rowsWidgetTest=new Button(this);
        rowsWidgetTest.setText("مرحله ۲: آزمایش ۷ ردیف و چیدمان");
        rowsWidgetTest.setOnClickListener(v->applyWidgetTest(R.layout.widget_test_rows,"مرحله ۲ - هفت ردیف و ۲۱ متن"));
        root.addView(rowsWidgetTest,lpTop());
        Button rawOriginalWidget=new Button(this);
        rawOriginalWidget.setText("مرحله ۳: قالب XML اصلی، بدون کدهای پویا");
        rawOriginalWidget.setOnClickListener(v->applyWidgetTest(R.layout.widget,"مرحله ۳ - XML اصلی بدون buildViews"));
        root.addView(rawOriginalWidget,lpTop());
        Button restoreWidget=new Button(this);
        restoreWidget.setText("مرحله ۴: بازگرداندن ویجت اصلی");
        restoreWidget.setOnClickListener(v->{
            if(widgetId>0){
                try{
                    AppWidgetManager.getInstance(this).updateAppWidget(widgetId,TgjuWidgetProvider.buildViews(this,widgetId));
                    TgjuWidgetProvider.recordDiagnostic(this,"بازگردانی قالب اصلی با buildViews؛ widgetId="+widgetId,null);
                    android.widget.Toast.makeText(this,"قالب اصلی ارسال شد؛ صفحه اصلی را بررسی کن.",android.widget.Toast.LENGTH_LONG).show();
                }catch(Throwable error){
                    TgjuWidgetProvider.recordDiagnostic(this,"خطا هنگام بازگردانی قالب اصلی؛ widgetId="+widgetId,error);
                    android.widget.Toast.makeText(this,"خطا؛ گزارش عیب‌یابی را بررسی کن.",android.widget.Toast.LENGTH_LONG).show();
                }
            }else android.widget.Toast.makeText(this,"شناسه ویجت پیدا نشد؛ تنظیمات را از خود ویجت باز کن.",android.widget.Toast.LENGTH_LONG).show();
        });
        root.addView(restoreWidget,lpTop());
        Button textWidgetTest=new Button(this);
        textWidgetTest.setText("آزمایش متن: نمایش چهار نوشته نمونه");
        textWidgetTest.setOnClickListener(v->{
            try{
                RemoteViews sample=new RemoteViews(getPackageName(),R.layout.widget);
                sample.setInt(R.id.root,"setBackgroundColor",Color.BLACK);
                sample.setViewVisibility(R.id.rowsStatic,View.VISIBLE);
                int[] sampleRows={R.id.row1,R.id.row2,R.id.row3,R.id.row4,R.id.row5,R.id.row6,R.id.row7,R.id.row8,R.id.row9};
                for(int i=0;i<sampleRows.length;i++)sample.setViewVisibility(sampleRows[i],i==0?View.VISIBLE:View.GONE);
                sample.setTextViewText(R.id.name1,"تتر");
                sample.setTextViewText(R.id.price1,"۱٬۲۳۴٬۵۶۷");
                sample.setTextViewText(R.id.pct1,"+۱٫۲٪");
                sample.setTextViewText(R.id.time1,"۱۲:۳۴");
                sample.setTextColor(R.id.name1,Color.WHITE);
                sample.setTextColor(R.id.price1,Color.WHITE);
                sample.setTextColor(R.id.pct1,Color.GREEN);
                sample.setTextColor(R.id.time1,Color.LTGRAY);
                AppWidgetManager.getInstance(this).updateAppWidget(widgetId,sample);
                TgjuWidgetProvider.recordDiagnostic(this,"آزمایش متن نمونه ارسال شد؛ widgetId="+widgetId,null);
                android.widget.Toast.makeText(this,"متن نمونه ارسال شد؛ ویجت را بررسی کن.",android.widget.Toast.LENGTH_LONG).show();
            }catch(Throwable error){
                TgjuWidgetProvider.recordDiagnostic(this,"خطا در آزمایش متن نمونه؛ widgetId="+widgetId,error);
                android.widget.Toast.makeText(this,"خطا؛ گزارش عیب‌یابی را بررسی کن.",android.widget.Toast.LENGTH_LONG).show();
            }
        });
        root.addView(textWidgetTest,lpTop());

        root.addView(label("آزمایش مرحله‌ای دستورات buildViews"),lpTop());
        root.addView(label("این مراحل دستورات اصلی را کم‌کم اضافه می‌کنند تا عامل خطا مشخص شود."),lp());
        for(int stage=5;stage<=10;stage++){
            final int testStage=stage;
            Button b=new Button(this);
            String[] labels={"","","","","","مرحله ۵: پس‌زمینه و نمایش ردیف‌ها","مرحله ۶: اندازه نوشته‌ها","مرحله ۷: همه تغییرات عرض و فاصله","مرحله ۸: رنگ و مخفی/نمایش","مرحله ۹: تنظیم تراز متن‌ها","مرحله ۱۰: کلیک‌ها و PendingIntent"};
            b.setText(labels[stage]);
            b.setOnClickListener(v->applyBuildViewsStage(testStage));
            root.addView(b,lpTop());
        }
        root.addView(heading("آزمایش جداگانه اجزای مرحله ۷"),lpTop());
        String[] splitLabels={"۷-الف: فقط تغییر عرض بخش اطلاعات","۷-ب: فقط تغییر جهت عمودی/افقی","۷-ج: فقط فاصله بین ردیف‌ها","۷-د: فقط فاصله درصد و زمان"};
        for(int n=0;n<4;n++){
            final int testStage=71+n;
            Button b=new Button(this);
            b.setText(splitLabels[n]);
            b.setOnClickListener(v->applyBuildViewsStage(testStage));
            root.addView(b,lpTop());
        }

        root.addView(heading("عیب‌یابی خطای بارگذاری ویجت"),lpTop());
        root.addView(label("اگر هنگام افزودن ویجت پیام خطا می‌بینی، اینجا گزارش فنی گوشی ثبت می‌شود."),lp());
        TextView diagnosticOutput=new TextView(this);
        diagnosticOutput.setText(TgjuWidgetProvider.getDiagnosticReport(this));
        diagnosticOutput.setTextIsSelectable(true);
        diagnosticOutput.setTextSize(12);
        diagnosticOutput.setTextColor(Color.WHITE);
        diagnosticOutput.setPadding(dp(8),dp(8),dp(8),dp(8));
        root.addView(diagnosticOutput,lpTop());
        LinearLayout diagnosticButtons=new LinearLayout(this);
        diagnosticButtons.setOrientation(LinearLayout.HORIZONTAL);
        Button showDiagnostic=new Button(this);
        showDiagnostic.setText("نمایش گزارش");
        showDiagnostic.setOnClickListener(v->diagnosticOutput.setText(TgjuWidgetProvider.getDiagnosticReport(this)));
        diagnosticButtons.addView(showDiagnostic,new LinearLayout.LayoutParams(0,-2,1));
        Button copyDiagnostic=new Button(this);
        copyDiagnostic.setText("کپی گزارش");
        copyDiagnostic.setOnClickListener(v->{
            String report=TgjuWidgetProvider.getDiagnosticReport(this);
            android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("TGJU Widget Diagnostic",report));
            android.widget.Toast.makeText(this,"گزارش کپی شد؛ آن را اینجا ارسال کن.",android.widget.Toast.LENGTH_LONG).show();
        });
        diagnosticButtons.addView(copyDiagnostic,new LinearLayout.LayoutParams(0,-2,1));
        root.addView(diagnosticButtons,lpTop());
        Button save=new Button(this);save.setText("ذخیره");save.setOnClickListener(v->save());root.addView(save,lpTop());setContentView(scroll);
    }


    private void applyBuildViewsStage(int stage){
        boolean splitStage=stage>=71&&stage<=74;
        int baseStage=splitStage?6:stage;
        String stageName=stage>=71&&stage<=74?new String[]{"۷-الف فقط عرض","۷-ب فقط جهت","۷-ج فقط فاصله ردیف","۷-د فقط فاصله درصد و زمان"}[stage-71]:"مرحله "+stage;
        TgjuWidgetProvider.clearDiagnosticReport(this);
        TgjuWidgetProvider.recordDiagnostic(this,"شروع آزمایش "+stageName+"؛ widgetId="+widgetId,null);
        String diagnosticStep="آماده‌سازی RemoteViews";
        try{
            RemoteViews v=new RemoteViews(getPackageName(),R.layout.widget);
            android.content.SharedPreferences p=getSharedPreferences("widget_"+widgetId,Context.MODE_PRIVATE);
            int muted=p.getInt("mutedColor",Color.LTGRAY),pad=p.getInt("padding",4);
            float ps=p.getInt("priceSize",18),pct=p.getInt("pctSize",10),ts=p.getInt("timeSize",8),ns=p.getInt("nameSize",8);
            int count=Math.max(5,Math.min(7,p.getInt("displayCount",5)));
            int[] rows={R.id.row1,R.id.row2,R.id.row3,R.id.row4,R.id.row5,R.id.row6,R.id.row7,R.id.row8,R.id.row9};
            int[] prices={R.id.price1,R.id.price2,R.id.price3,R.id.price4,R.id.price5,R.id.price6,R.id.price7,R.id.price8,R.id.price9};
            int[] inlinePrices={R.id.priceInline1,R.id.priceInline2,R.id.priceInline3,R.id.priceInline4,R.id.priceInline5,R.id.priceInline6,R.id.priceInline7,R.id.priceInline8,R.id.priceInline9};
            int[] verticalPrices={R.id.priceVertical1,R.id.priceVertical2,R.id.priceVertical3,R.id.priceVertical4,R.id.priceVertical5,R.id.priceVertical6,R.id.priceVertical7,R.id.priceVertical8,R.id.priceVertical9};
            int[] rightPrices={R.id.priceRight1,R.id.priceRight2,R.id.priceRight3,R.id.priceRight4,R.id.priceRight5,R.id.priceRight6,R.id.priceRight7,R.id.priceRight8,R.id.priceRight9};
            int[] names={R.id.name1,R.id.name2,R.id.name3,R.id.name4,R.id.name5,R.id.name6,R.id.name7,R.id.name8,R.id.name9};
            int[] inlineNames={R.id.nameInline1,R.id.nameInline2,R.id.nameInline3,R.id.nameInline4,R.id.nameInline5,R.id.nameInline6,R.id.nameInline7,R.id.nameInline8,R.id.nameInline9};
            int[] verticalNames={R.id.nameVertical1,R.id.nameVertical2,R.id.nameVertical3,R.id.nameVertical4,R.id.nameVertical5,R.id.nameVertical6,R.id.nameVertical7,R.id.nameVertical8,R.id.nameVertical9};
            int[] rightNames={R.id.nameRight1,R.id.nameRight2,R.id.nameRight3,R.id.nameRight4,R.id.nameRight5,R.id.nameRight6,R.id.nameRight7,R.id.nameRight8,R.id.nameRight9};
            int[] pcts={R.id.pct1,R.id.pct2,R.id.pct3,R.id.pct4,R.id.pct5,R.id.pct6,R.id.pct7,R.id.pct8,R.id.pct9};
            int[] times={R.id.time1,R.id.time2,R.id.time3,R.id.time4,R.id.time5,R.id.time6,R.id.time7,R.id.time8,R.id.time9};
            int[] metas={R.id.meta1,R.id.meta2,R.id.meta3,R.id.meta4,R.id.meta5,R.id.meta6,R.id.meta7,R.id.meta8,R.id.meta9};
            int[] colors={R.id.price1,R.id.price2,R.id.price3,R.id.price4,R.id.price5,R.id.price6,R.id.price7,R.id.price8,R.id.price9};
            v.setInt(R.id.root,"setBackgroundColor",p.getInt("bgColor",Color.BLACK));
            v.setViewPadding(R.id.root,pad,pad,pad,pad);
            v.setViewVisibility(R.id.rowsStatic,View.VISIBLE);
            for(int i=0;i<9;i++)v.setViewVisibility(rows[i],i<count?View.VISIBLE:View.GONE);
            if(baseStage>=6){
                for(int i=0;i<9;i++){
                    v.setTextViewTextSize(prices[i],2,ps);v.setTextViewTextSize(inlinePrices[i],2,ps);
                    v.setTextViewTextSize(verticalPrices[i],2,ps);v.setTextViewTextSize(rightPrices[i],2,ps);
                    v.setTextViewTextSize(names[i],2,ns);v.setTextViewTextSize(inlineNames[i],2,ns);
                    v.setTextViewTextSize(verticalNames[i],2,ns);v.setTextViewTextSize(rightNames[i],2,ns);
                    v.setTextViewTextSize(pcts[i],2,pct);v.setTextViewTextSize(times[i],2,ts);
                }
            }
            if(stage>=7&&stage<8){
                int metaLayout=p.getInt("metaLayout",0),metaWidth=p.getInt("metaWidth",40);
                int pctWidth=p.getInt("pctWidth",40),timeWidth=p.getInt("timeWidth",40);
                int gap=p.getInt("rowSpace",0),metaGap=p.getInt("metaGap",0);
                TgjuWidgetProvider.recordDiagnostic(this,"مرحله ۷: تنظیمات خوانده شد؛ metaLayout="+metaLayout+", metaWidth="+metaWidth+", pctWidth="+pctWidth+", timeWidth="+timeWidth+", rowSpace="+gap+", metaGap="+metaGap,null);
                for(int i=0;i<9;i++){
                    if(android.os.Build.VERSION.SDK_INT>=31){
                        diagnosticStep="مرحله ۷ / ردیف "+(i+1)+" / setViewLayoutWidth(meta)";
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ شروع",null);
                        v.setViewLayoutWidth(metas[i],metaLayout==1?pctWidth+timeWidth:metaWidth,android.util.TypedValue.COMPLEX_UNIT_DIP);
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ انجام شد",null);
                        if(metaLayout==1){
                            diagnosticStep="مرحله ۷ / ردیف "+(i+1)+" / setViewLayoutWidth(pct)";
                            TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ شروع",null);
                            v.setViewLayoutWidth(pcts[i],pctWidth,android.util.TypedValue.COMPLEX_UNIT_DIP);
                            TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ انجام شد",null);
                            diagnosticStep="مرحله ۷ / ردیف "+(i+1)+" / setViewLayoutWidth(time)";
                            TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ شروع",null);
                            v.setViewLayoutWidth(times[i],timeWidth,android.util.TypedValue.COMPLEX_UNIT_DIP);
                            TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ انجام شد",null);
                        }
                    }
                    diagnosticStep="مرحله ۷ / ردیف "+(i+1)+" / setOrientation(meta)";
                    TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ شروع",null);
                    v.setInt(metas[i],"setOrientation",metaLayout==1?android.widget.LinearLayout.HORIZONTAL:android.widget.LinearLayout.VERTICAL);
                    TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ انجام شد",null);
                    if(gap>0){
                        diagnosticStep="مرحله ۷ / ردیف "+(i+1)+" / setViewLayoutMargin(row)";
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ شروع",null);
                        v.setViewLayoutMargin(rows[i],RemoteViews.MARGIN_BOTTOM,gap,android.util.TypedValue.COMPLEX_UNIT_DIP);
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ انجام شد",null);
                    }
                    if(metaGap!=0){
                        diagnosticStep="مرحله ۷ / ردیف "+(i+1)+" / setViewLayoutMargin(pct)";
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ شروع",null);
                        v.setViewLayoutMargin(pcts[i],RemoteViews.MARGIN_BOTTOM,metaGap,android.util.TypedValue.COMPLEX_UNIT_DIP);
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ انجام شد",null);
                    }
                }
            }
            if(splitStage){
                for(int i=0;i<9;i++){
                    if(stage==71){
                        diagnosticStep="۷-الف / ردیف "+(i+1)+" / فقط setViewLayoutWidth(meta)";
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ شروع",null);
                        if(android.os.Build.VERSION.SDK_INT>=31){
                            v.setViewLayoutWidth(metas[i],p.getInt("metaWidth",40),android.util.TypedValue.COMPLEX_UNIT_DIP);
                        }else{
                            diagnosticStep+="؛ رد شد، نیازمند Android 12 یا بالاتر";
                        }
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ انجام شد",null);
                    }else if(stage==72){
                        diagnosticStep="۷-ب / ردیف "+(i+1)+" / فقط setOrientation(meta)";
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ شروع",null);
                        int orientation=p.getInt("metaLayout",0)==1?android.widget.LinearLayout.HORIZONTAL:android.widget.LinearLayout.VERTICAL;
                        v.setInt(metas[i],"setOrientation",orientation);
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ انجام شد",null);
                    }else if(stage==73){
                        diagnosticStep="۷-ج / ردیف "+(i+1)+" / فقط setViewLayoutMargin(row)";
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ شروع",null);
                        v.setViewLayoutMargin(rows[i],RemoteViews.MARGIN_BOTTOM,4,android.util.TypedValue.COMPLEX_UNIT_DIP);
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ انجام شد",null);
                    }else if(stage==74){
                        diagnosticStep="۷-د / ردیف "+(i+1)+" / فقط setViewLayoutMargin(pct)";
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ شروع",null);
                        v.setViewLayoutMargin(pcts[i],RemoteViews.MARGIN_BOTTOM,2,android.util.TypedValue.COMPLEX_UNIT_DIP);
                        TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ انجام شد",null);
                    }
                }
            }
            if(baseStage>=8){
                boolean showPct=p.getBoolean("showPct",true),showTime=p.getBoolean("showTime",true),showNames=p.getBoolean("showNames",true);
                int pos=p.getInt("namePosition",1);
                for(int i=0;i<9;i++){
                    v.setTextColor(names[i],muted);v.setTextColor(rightNames[i],muted);v.setTextColor(times[i],muted);
                    v.setViewVisibility(names[i],View.GONE);
                    v.setViewVisibility(inlineNames[i],showNames&&pos==1?View.VISIBLE:View.GONE);
                    v.setViewVisibility(verticalNames[i],showNames&&pos==2?View.VISIBLE:View.GONE);
                    v.setViewVisibility(rightNames[i],showNames&&pos==3?View.VISIBLE:View.GONE);
                    v.setViewVisibility(prices[i],View.GONE);
                    v.setViewVisibility(inlinePrices[i],pos==1?View.VISIBLE:View.GONE);
                    v.setViewVisibility(verticalPrices[i],pos==2?View.VISIBLE:View.GONE);
                    v.setViewVisibility(rightPrices[i],pos==3?View.VISIBLE:View.GONE);
                    v.setViewVisibility(pcts[i],showPct?View.VISIBLE:View.GONE);
                    v.setViewVisibility(times[i],showTime?View.VISIBLE:View.GONE);
                }
            }
            if(baseStage>=9){
                for(int i=0;i<9;i++){
                    v.setInt(rows[i],"setLayoutDirection",View.LAYOUT_DIRECTION_LTR);
                    v.setInt(metas[i],"setGravity",android.view.Gravity.CENTER_VERTICAL|android.view.Gravity.RIGHT);
                    v.setInt(pcts[i],"setGravity",android.view.Gravity.RIGHT);
                    v.setInt(times[i],"setGravity",android.view.Gravity.RIGHT);
                    v.setInt(rightNames[i],"setGravity",android.view.Gravity.RIGHT|android.view.Gravity.CENTER_VERTICAL);
                    v.setInt(times[i],"setGravity",android.view.Gravity.END);
                }
            }
            if(baseStage>=10){
                Intent r=new Intent(this,TgjuWidgetProvider.class).setAction("com.mehdi.tgjuwidget.REFRESH").setData(android.net.Uri.parse("tgju://refresh/"+widgetId));
                PendingIntent rp=PendingIntent.getBroadcast(this,widgetId,r,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
                v.setOnClickPendingIntent(R.id.root,rp);
                Intent si=new Intent(this,WidgetSettingsActivity.class).setAction("com.mehdi.tgjuwidget.SETTINGS").setData(android.net.Uri.parse("tgju://settings/"+widgetId)).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,widgetId);
                PendingIntent sp=PendingIntent.getActivity(this,widgetId+10000,si,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
                for(int i=0;i<9;i++){v.setOnClickPendingIntent(pcts[i],sp);v.setOnClickPendingIntent(times[i],sp);}
            }
            diagnosticStep="ارسال RemoteViews به AppWidgetManager";
            TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ شروع",null);
            AppWidgetManager.getInstance(this).updateAppWidget(widgetId,v);
            TgjuWidgetProvider.recordDiagnostic(this,diagnosticStep+"؛ فراخوانی بدون خطای فوری تمام شد",null);
            TgjuWidgetProvider.recordDiagnostic(this,"آزمایش "+stageName+" ارسال شد؛ widgetId="+widgetId,null);
            android.widget.Toast.makeText(this,stageName+" ارسال شد؛ صفحه اصلی را بررسی کن.",android.widget.Toast.LENGTH_LONG).show();
        }catch(Throwable error){
            TgjuWidgetProvider.recordDiagnostic(this,"خطا در "+diagnosticStep+"؛ آزمایش="+stageName+"؛ widgetId="+widgetId,error);
            android.widget.Toast.makeText(this,"خطا؛ گزارش عیب‌یابی را بررسی کن.",android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private void applyWidgetTest(int layoutId,String stage){
        if(widgetId<=0){
            android.widget.Toast.makeText(this,"شناسه ویجت پیدا نشد؛ تنظیمات را از خود ویجت باز کن.",android.widget.Toast.LENGTH_LONG).show();
            return;
        }
        try{
            RemoteViews testViews=new RemoteViews(getPackageName(),layoutId);
            AppWidgetManager.getInstance(this).updateAppWidget(widgetId,testViews);
            TgjuWidgetProvider.recordDiagnostic(this,stage+"؛ ارسال RemoteViews موفق؛ widgetId="+widgetId,null);
            android.widget.Toast.makeText(this,stage+" ارسال شد؛ صفحه اصلی را بررسی کن.",android.widget.Toast.LENGTH_LONG).show();
        }catch(Throwable error){
            TgjuWidgetProvider.recordDiagnostic(this,stage+"؛ خطا هنگام ارسال؛ widgetId="+widgetId,error);
            android.widget.Toast.makeText(this,"خطا هنگام اجرای آزمایش؛ گزارش عیب‌یابی را ببین.",android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private String runTsetmcDiagnostics(){
        StringBuilder out=new StringBuilder();
        out.append("گزارش چندحالته اتصال مستقیم\n");
        out.append("زمان گوشی: ").append(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US).format(new java.util.Date())).append("\n");
        out.append("Android: ").append(android.os.Build.VERSION.RELEASE).append(" (API ").append(android.os.Build.VERSION.SDK_INT).append(")\n");
        out.append("اعتبارسنجی گواهی در تمام حالت‌ها روشن است؛ هیچ گواهی نامعتبری پذیرفته نمی‌شود.\n");
        out.append("================================================\n");
        testTsetmcModes(out,"کهربا","25559236668122210");
        out.append("\n================================================\n");
        testTsetmcModes(out,"عیار","34144395039913458");
        out.append("\n================================================\nکنترل سلامت مسیر TGJU\n");
        testEndpoint(out,"TGJU ajax.json","https://call1.tgju.org/ajax.json?_"+System.currentTimeMillis(),0);
        out.append("\nپایان آزمایش. گزارش کامل را ارسال کنید.");
        return out.toString();
    }

    private void testTsetmcModes(StringBuilder out,String name,String insCode){
        String address="https://cdn.tsetmc.com/api/ClosingPrice/GetClosingPriceInfo/"+insCode;
        out.append("\nنماد: ").append(name).append(" | InsCode: ").append(insCode).append("\n");
        out.append("نشانی: ").append(address).append("\n");
        out.append("حالت 1: تنظیمات پیش‌فرض Android/HTTPS و هدرهای مرورگر\n");
        testEndpoint(out,"حالت 1 - پیش‌فرض",address,0);
        out.append("حالت 2: TLS 1.2 اجباری با همان گواهی‌های مورد اعتماد Android\n");
        testEndpoint(out,"حالت 2 - TLS 1.2",address,12);
        if(android.os.Build.VERSION.SDK_INT>=29){
            out.append("حالت 3: TLS 1.3 اجباری با همان گواهی‌های مورد اعتماد Android\n");
            testEndpoint(out,"حالت 3 - TLS 1.3",address,13);
        }else{
            out.append("حالت 3: رد شد؛ این نسخه Android از TLS 1.3 پشتیبانی نمی‌کند.\n");
        }
        out.append("حالت 4: تنظیمات پیش‌فرض و هدرهای حداقلی (بدون Origin/Referer)\n");
        testEndpoint(out,"حالت 4 - هدر حداقلی",address,4);
        out.append("حالت 5: ثبت زنجیره گواهی دریافتی، با اعتبارسنجی واقعی Android\n");
        testEndpoint(out,"حالت 5 - ثبت زنجیره گواهی",address,5);
    }

    // mode: 0=default browser-like headers, 12=TLS1.2, 13=TLS1.3, 4=minimal headers
    private void testEndpoint(StringBuilder out,String label,String address,int mode){
        javax.net.ssl.HttpsURLConnection con=null;
        long started=System.currentTimeMillis();
        final StringBuilder certificateTrace=new StringBuilder();
        try{
            URL url=new URL(address);
            con=(javax.net.ssl.HttpsURLConnection)url.openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(9000);
            con.setReadTimeout(9000);
            con.setUseCaches(false);
            con.setInstanceFollowRedirects(true);
            con.setRequestProperty("Accept","application/json, text/plain, */*");
            con.setRequestProperty("Cache-Control","no-cache");
            if(mode!=4){
                con.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");
                con.setRequestProperty("Referer","https://www.tsetmc.com/");
                con.setRequestProperty("Origin","https://www.tsetmc.com");
            }
            if(mode==12||mode==13){
                String protocol=mode==12?"TLSv1.2":"TLSv1.3";
                javax.net.ssl.TrustManagerFactory tmf=javax.net.ssl.TrustManagerFactory.getInstance(javax.net.ssl.TrustManagerFactory.getDefaultAlgorithm());
                tmf.init((java.security.KeyStore)null);
                javax.net.ssl.SSLContext context=javax.net.ssl.SSLContext.getInstance(protocol);
                context.init(null,tmf.getTrustManagers(),null);
                con.setSSLSocketFactory(context.getSocketFactory());
            }
            int status=con.getResponseCode();
            long elapsed=System.currentTimeMillis()-started;
            out.append("  ").append(label).append(": HTTP ").append(status)
                    .append(" | ").append(elapsed).append(" ms")
                    .append(" | TLS=").append(con.getCipherSuite()).append("\n");
            java.security.cert.Certificate[] certs=con.getServerCertificates();
            if(mode==5){
                java.util.ArrayList<java.security.cert.X509Certificate> chain=new java.util.ArrayList<>();
                for(java.security.cert.Certificate item:certs){
                    if(item instanceof java.security.cert.X509Certificate)chain.add((java.security.cert.X509Certificate)item);
                }
                certificateTrace.append(describeCertificateChain(chain.toArray(new java.security.cert.X509Certificate[0])));
                certificateTrace.append("  نتیجه اعتبارسنجی Android: موفق؛ اتصال HTTPS با تنظیمات دامنه‌ای Android برقرار شد.\\n");
            }
            if(certs.length>0&&certs[0] instanceof java.security.cert.X509Certificate){
                java.security.cert.X509Certificate cert=(java.security.cert.X509Certificate)certs[0];
                out.append("    گواهی سرور: ").append(cert.getSubjectX500Principal().getName()).append("\n");
                out.append("    صادرکننده: ").append(cert.getIssuerX500Principal().getName()).append("\n");
                out.append("    اعتبار: ").append(cert.getNotBefore()).append(" تا ").append(cert.getNotAfter()).append("\n");
            }
            java.io.InputStream stream=status>=200&&status<400?con.getInputStream():con.getErrorStream();
            if(stream==null){out.append("    بدنه پاسخ خالی است.\n");return;}
            BufferedReader reader=new BufferedReader(new InputStreamReader(stream,"UTF-8"));
            StringBuilder body=new StringBuilder();String line;
            while((line=reader.readLine())!=null)body.append(line);
            reader.close();
            out.append("    Content-Type: ").append(con.getContentType()).append(" | حجم: ").append(body.length()).append(" کاراکتر\n");
            if(address.contains("GetClosingPriceInfo")&&status==200){
                JSONObject response=new JSONObject(body.toString());
                JSONObject root=response.optJSONObject("closingPriceInfo");
                if(root==null)root=response;
                long rial=Math.round(root.optDouble("pDrCotVal",0));
                out.append("    JSON معتبر | pDrCotVal=").append(rial)
                        .append(" | priceYesterday=").append(root.opt("priceYesterday"))
                        .append(" | lastHEven=").append(root.opt("lastHEven"));
                if(rial>0)out.append(" | تومان=").append(new java.text.DecimalFormat("#,##0").format(rial/10.0));
                out.append("\n");
            }else if(address.contains("ajax.json")&&status==200){
                JSONObject root=new JSONObject(body.toString());
                JSONObject current=root.optJSONObject("current");
                out.append("    JSON معتبر | current=").append(current==null?"وجود ندارد":"وجود دارد")
                        .append(" | کهربا TGJU=").append(current!=null&&current.optJSONObject("ime_fund_kahroba")!=null?"موجود":"ناموجود")
                        .append(" | عیار TGJU=").append(current!=null&&current.optJSONObject("ime_fund_ayar")!=null?"موجود":"ناموجود").append("\n");
            }else{
                out.append("    ابتدای پاسخ: ").append(body.substring(0,Math.min(180,body.length()))).append("\n");
            }
        }catch(Exception e){
            out.append("  ").append(label).append(": شکست پس از ").append(System.currentTimeMillis()-started)
                    .append(" ms | ").append(errorChain(e)).append("\n");
            if(mode==5&&certificateTrace.length()>0)out.append(certificateTrace);
        }finally{
            if(con!=null)con.disconnect();
        }
    }


    private String describeCertificateChain(java.security.cert.X509Certificate[] chain){
        StringBuilder b=new StringBuilder();
        if(chain==null){b.append("  سرور زنجیره گواهی خالی فرستاد.\\n");return b.toString();}
        b.append("  تعداد گواهی‌های دریافتی: ").append(chain.length).append("\\n");
        for(int i=0;i<chain.length;i++){
            java.security.cert.X509Certificate cert=chain[i];
            b.append("  گواهی ").append(i+1).append(" subject: ").append(cert.getSubjectX500Principal().getName()).append("\\n");
            b.append("    issuer: ").append(cert.getIssuerX500Principal().getName()).append("\\n");
            b.append("    اعتبار: ").append(cert.getNotBefore()).append(" تا ").append(cert.getNotAfter()).append("\\n");
            try{
                byte[] digest=java.security.MessageDigest.getInstance("SHA-256").digest(cert.getEncoded());
                StringBuilder hex=new StringBuilder();
                for(byte value:digest)hex.append(String.format(Locale.US,"%02X",value&0xff));
                b.append("    SHA-256: ").append(hex).append("\\n");
            }catch(Exception ignored){}
        }
        return b.toString();
    }

    private String errorChain(Throwable error){
        StringBuilder b=new StringBuilder();
        Throwable t=error;
        int depth=0;
        while(t!=null&&depth<6){
            if(depth>0)b.append(" -> ");
            b.append(t.getClass().getSimpleName());
            if(t.getMessage()!=null)b.append(": ").append(t.getMessage());
            t=t.getCause();depth++;
        }
        return b.toString();
    }

    private Spinner spinner(LinearLayout root,String[] values){Spinner s=new Spinner(this);s.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values));root.addView(s,lp());return s;}
    private Switch sw(LinearLayout root,String text,boolean val){Switch s=new Switch(this);s.setText(text);s.setChecked(val);root.addView(s,lp());return s;}
    private EditText field(LinearLayout root,String hint,String val){root.addView(label(hint),lp());EditText e=new EditText(this);e.setSingleLine(true);e.setText(val);e.setSelectAllOnFocus(true);root.addView(e,lp());return e;}
    private TextView label(String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(15);t.setTextColor(Color.rgb(129,199,132));return t;}
    private TextView heading(String s){TextView t=label(s);t.setTextColor(Color.rgb(64,196,255));return t;}
    private LinearLayout.LayoutParams lp(){return new LinearLayout.LayoutParams(-1,-2);}
    private LinearLayout.LayoutParams lpTop(){LinearLayout.LayoutParams p=lp();p.topMargin=dp(12);return p;}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private String hexColor(android.content.SharedPreferences p,String key,int def){String fallback=String.format(Locale.US,"#%06X",def&0xFFFFFF);try{return String.format(Locale.US,"#%06X",p.getInt(key,def)&0xFFFFFF);}catch(ClassCastException e){try{return p.getString(key,fallback);}catch(Exception ignored){return fallback;}}}

    private void load(){
        android.content.SharedPreferences p=getSharedPreferences("widget_"+widgetId,Context.MODE_PRIVATE);
        Map<String,Integer> idx=new HashMap<>();for(int i=0;i<KEYS.length;i++)idx.put(KEYS[i],i);
        for(int i=0;i<5;i++){String k=p.getString("key"+i,KEYS[i]);spinners[i].setSelection(idx.containsKey(k)?idx.get(k):i);}
        java.util.ArrayList<String> oldExtras=new java.util.ArrayList<>();
        for(int i=5;i<SLOT_COUNT;i++){String k=p.getString("key"+i,"");if(!k.isEmpty()&&!oldExtras.contains(k))oldExtras.add(k);}
        for(int i=5;i<=6;i++){String k=(i-5)<oldExtras.size()?oldExtras.get(i-5):"";int sel=0;for(int j=0;j<KEYS.length;j++)if(KEYS[j].equals(k)){sel=j+1;break;}spinners[i].setSelection(sel);}
        priceSize.setText(String.valueOf(p.getInt("priceSize",18)));pctSize.setText(String.valueOf(p.getInt("pctSize",10)));timeSize.setText(String.valueOf(p.getInt("timeSize",8)));refreshSize.setText(String.valueOf(p.getInt("refreshSize",7)));nameSize.setText(String.valueOf(p.getInt("nameSize",8)));
        language.setSelection(p.getString("lang","fa").equals("en")?1:0);int savedDateFormat=p.getInt("dateFormat",0);dateFormat.setSelection(Math.max(0,Math.min(dateFormat.getCount()-1,savedDateFormat)));dateOrder.setSelection(Math.max(0,Math.min(dateOrder.getCount()-1,p.getInt("dateOrder",0))));
        int extraCount=0;for(int i=5;i<SLOT_COUNT;i++)if(!p.getString("key"+i,"").isEmpty())extraCount++;
        int inferredCount=Math.max(5,Math.min(7,5+extraCount));
        int savedCount=p.getInt("displayCount",inferredCount);
        displayCount.setSelection(Math.max(0,Math.min(2,savedCount-5)));
        updateSlotVisibility();showNames.setChecked(p.getBoolean("showNames",true));int oldPos=p.getInt("namePosition",1);namePosition.setSelection(oldPos>=1&&oldPos<=3?oldPos-1:0);metaWidth.setSelection(widthSelection(p.getInt("metaWidth",40)));metaLayout.setSelection(p.getInt("metaLayout",0)==1?1:0);timeWidth.setSelection(widthSelection25(p.getInt("timeWidth",40)));pctWidth.setSelection(widthSelection25(p.getInt("pctWidth",40)));showPct.setChecked(p.getBoolean("showPct",true));showTime.setChecked(p.getBoolean("showTime",true));showRefresh.setChecked(p.getBoolean("showRefresh",true));
        bgColor.setText(hexColor(p,"bgColor",Color.BLACK));bgAlpha.setText(String.valueOf(p.getInt("bgAlpha",100)));mutedColor.setText(hexColor(p,"mutedColor",Color.LTGRAY));rowSpace.setText(String.valueOf(p.getInt("rowSpace",0)));metaGap.setText(String.valueOf(p.getInt("metaGap",0)));padding.setText(String.valueOf(p.getInt("padding",4)));
    }
    private int widthSelection(int width){if(width<=20)return 0;if(width<=25)return 1;if(width<=30)return 2;if(width<=35)return 3;if(width<=40)return 4;if(width<=45)return 5;return 6;}
    private int selectedMetaWidth(){return 20+metaWidth.getSelectedItemPosition()*5;}
    private int widthSelection25(int width){return Math.max(0,Math.min(11,(width-25+4)/5));}
    private int selectedTimeWidth(){return 25+timeWidth.getSelectedItemPosition()*5;}
    private int selectedPctWidth(){return 25+pctWidth.getSelectedItemPosition()*5;}
    private int num(EditText e,int def,int min,int max){try{return Math.max(min,Math.min(max,Integer.parseInt(e.getText().toString().trim())));}catch(Exception x){return def;}}
    private int color(String s,int def){try{return Color.parseColor(s.trim());}catch(Exception e){return def;}}

    private void updateSlotVisibility(){
        if(displayCount==null)return;
        int count=5+displayCount.getSelectedItemPosition();
        for(int i=5;i<SLOT_COUNT;i++)spinners[i].setVisibility(i<count?View.VISIBLE:View.GONE);
    }

    private void save(){
        android.content.SharedPreferences.Editor e=getSharedPreferences("widget_"+widgetId,Context.MODE_PRIVATE).edit();
        int count=5+displayCount.getSelectedItemPosition();
        for(int i=0;i<5;i++)e.putString("key"+i,KEYS[spinners[i].getSelectedItemPosition()]);
        for(int i=5;i<SLOT_COUNT;i++){
            int sel=i<count?spinners[i].getSelectedItemPosition():0;
            e.putString("key"+i,sel==0?"":KEYS[sel-1]);
        }
        e.putInt("priceSize",num(priceSize,18,8,30)).putInt("pctSize",num(pctSize,10,6,20)).putInt("timeSize",num(timeSize,8,6,18)).putInt("refreshSize",num(refreshSize,7,5,18)).putInt("nameSize",num(nameSize,8,5,16));
        e.putString("lang",language.getSelectedItemPosition()==1?"en":"fa").putInt("dateFormat",dateFormat.getSelectedItemPosition()).putInt("dateOrder",dateOrder.getSelectedItemPosition());
        e.putBoolean("showNames",showNames.isChecked()).putInt("namePosition",namePosition.getSelectedItemPosition()+1).putInt("metaWidth",selectedMetaWidth()).putInt("metaLayout",metaLayout.getSelectedItemPosition()).putInt("timeWidth",selectedTimeWidth()).putInt("pctWidth",selectedPctWidth()).putBoolean("showPct",showPct.isChecked()).putBoolean("showTime",showTime.isChecked()).putBoolean("showRefresh",showRefresh.isChecked()).putInt("displayCount",count);
        e.putInt("bgColor",color(bgColor.getText().toString(),Color.BLACK)).putInt("bgAlpha",num(bgAlpha,100,0,100)).putInt("mutedColor",color(mutedColor.getText().toString(),Color.LTGRAY));
        e.putInt("rowSpace",num(rowSpace,0,0,8)).putInt("metaGap",num(metaGap,0,-4,8)).putInt("padding",num(padding,4,0,12)).apply();
        AppWidgetManager manager=AppWidgetManager.getInstance(this);
        if(launchedFromIcon){int[] ids=getWidgetIds();for(int id:ids){if(id!=widgetId)copySettings(widgetId,id);manager.updateAppWidget(id,TgjuWidgetProvider.buildViews(this,id));}}
        else if(widgetId!=0)manager.updateAppWidget(widgetId,TgjuWidgetProvider.buildViews(this,widgetId));
        // Refresh immediately after saving new data-source selections.
        sendBroadcast(new Intent(this,TgjuWidgetProvider.class).setAction("com.mehdi.tgjuwidget.REFRESH"));
        Intent result=new Intent();result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,widgetId);setResult(RESULT_OK,result);finish();
    }

    private void copySettings(int fromId,int toId){
        android.content.SharedPreferences from=getSharedPreferences("widget_"+fromId,Context.MODE_PRIVATE);
        android.content.SharedPreferences.Editor to=getSharedPreferences("widget_"+toId,Context.MODE_PRIVATE).edit();
        for(int i=0;i<SLOT_COUNT;i++)to.putString("key"+i,from.getString("key"+i,i<5?KEYS[i]:""));
        to.putInt("priceSize",from.getInt("priceSize",18)).putInt("pctSize",from.getInt("pctSize",10)).putInt("timeSize",from.getInt("timeSize",8)).putInt("refreshSize",from.getInt("refreshSize",7)).putInt("nameSize",from.getInt("nameSize",8));
        to.putString("lang",from.getString("lang","fa")).putInt("dateFormat",from.getInt("dateFormat",0)).putInt("dateOrder",from.getInt("dateOrder",0));
        to.putBoolean("showNames",from.getBoolean("showNames",true)).putInt("namePosition",from.getInt("namePosition",0)).putInt("metaWidth",from.getInt("metaWidth",40)).putInt("metaLayout",from.getInt("metaLayout",0)).putInt("timeWidth",from.getInt("timeWidth",40)).putInt("pctWidth",from.getInt("pctWidth",40)).putBoolean("showPct",from.getBoolean("showPct",true)).putBoolean("showTime",from.getBoolean("showTime",true)).putBoolean("showRefresh",from.getBoolean("showRefresh",true)).putInt("displayCount",from.getInt("displayCount",5));
        to.putInt("bgColor",from.getInt("bgColor",Color.BLACK)).putInt("bgAlpha",from.getInt("bgAlpha",100)).putInt("mutedColor",from.getInt("mutedColor",Color.LTGRAY)).putInt("rowSpace",from.getInt("rowSpace",0)).putInt("metaGap",from.getInt("metaGap",0)).putInt("padding",from.getInt("padding",4)).apply();
    }
}
