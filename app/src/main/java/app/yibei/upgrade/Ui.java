package app.yibei.upgrade;

import android.app.Activity;
import android.graphics.*;
import android.graphics.drawable.*;
import android.content.res.ColorStateList;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

/** Shared layout and accessible native controls. Measurements except font sizes are in dp. */
abstract class Ui extends Activity {
    static final int INK=0xff42291D, EDGE=0xff543522, MUTED=0xff805E47, TAN=0xffE5CCA5,
        PALE=0xffF9EBD2, PAGE=0xffFFF8EA, PAPER=0xffFFFEF8, GREEN=0xff246249,
        DARK_GREEN=0xff174938, MINT=0xffE0F1DC, RED=0xffB13A2D, GOLD=0xffFFDF88,
        FILL=ViewGroup.LayoutParams.MATCH_PARENT, AUTO=ViewGroup.LayoutParams.WRAP_CONTENT;
    int side, screen;
    float scale, font;
    boolean compact;
    Ledger ledger;
    FrameLayout host;
    Bitmap tea;

    @SuppressWarnings("deprecation")
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        scale=getResources().getDisplayMetrics().density;
        font=Math.min(1.35f, Math.max(0.85f,getResources().getConfiguration().fontScale));
        screen=Math.min(512,getResources().getConfiguration().screenWidthDp);
        compact=screen < 355;
        side=compact?12:18;
        ledger = new Ledger(this);
        tea = BitmapFactory.decodeResource(getResources(), R.drawable.tea);
        Window w=getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        if(Build.VERSION.SDK_INT>=26) w.setNavigationBarColor(Color.TRANSPARENT);
        if(Build.VERSION.SDK_INT>=29) w.setNavigationBarContrastEnforced(false);
        int flags=View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if(Build.VERSION.SDK_INT>=26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR |
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        w.getDecorView().setSystemUiVisibility(flags);
        if(Build.VERSION.SDK_INT>=30) {
            w.setDecorFitsSystemWindows(false);
            WindowInsetsController ctl=w.getInsetsController();
            int light=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS |
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            if(ctl!=null) ctl.setSystemBarsAppearance(light, light);
        }
        host=new FrameLayout(this);
        host.setBackgroundColor(PAGE);
        host.setOnApplyWindowInsetsListener((v,insets)->{
            if (Build.VERSION.SDK_INT>=30) {
                Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                v.setPadding(bars.left,bars.top,bars.right,bars.bottom);
            } else {
                v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        setContentView(host);
    }
    void mount(View child) {
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(
            getResources().getConfiguration().screenWidthDp>512?dp(512):FILL,FILL,Gravity.CENTER_HORIZONTAL);
        host.addView(child,lp);
    }
    @Override protected void onDestroy() {
        ledger.close();
        super.onDestroy();
    }
    int dp(float d) { return Math.round(scale*d); }
    int dim(int n) { return n<0?n:dp(n); }
    LinearLayout line(boolean column) {
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(column ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        if(!column) l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    LinearLayout row() { return line(false); }
    LinearLayout col() { return line(true); }
    void pad(View v,int l,int t,int r,int b) { v.setPadding(dp(l),dp(t),dp(r),dp(b)); }
    <T extends View> T add(LinearLayout parent,T view,int w,int h,int top,float weight) {
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dim(w),dim(h),weight);
        p.topMargin=dp(top);
        parent.addView(view,p);
        return view;
    }
    <T extends View> T add(LinearLayout parent,T view,int w,int h) { return add(parent,view,w,h,0,0); }
    <T extends View> T block(LinearLayout parent,T view,int top) { return add(parent,view,FILL,AUTO,top,0); }
    <T extends View> T stretch(LinearLayout parent,T view,int h) { return add(parent,view,0,h,0,1); }
    void gap(LinearLayout p,int space) {
        if(p.getOrientation()==LinearLayout.VERTICAL) add(p,new Space(this),1,space);
        else add(p,new Space(this),space,1);
    }
    void spring(LinearLayout p) { stretch(p,new Space(this),1); }
    TextView label(String s,float size,int color,boolean bold) {
        FitText t=new FitText(this,size*scale*font);
        t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setText(s);
        return t;
    }
    TextView title(String s) { return label(s,compact?20:22,INK,true); }
    GradientDrawable box(int bg,float radius,int stroke,float thickness) {
        GradientDrawable g=new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(bg);
        g.setCornerRadius(radius*scale);
        if (thickness>0) g.setStroke(Math.max(1,dp(thickness)),stroke);
        return g;
    }
    GradientDrawable box(int bg,float radius) { return box(bg,radius,0,0); }
    Drawable tap(Drawable bg,float radius) {
        return new RippleDrawable(ColorStateList.valueOf(0x220C3623),bg,box(0xffffffff,radius));
    }
    void button(View v,String description,View.OnClickListener listener) {
        v.setContentDescription(description);
        v.setFocusable(true);
        v.setOnClickListener(listener);
        v.setAccessibilityDelegate(new View.AccessibilityDelegate(){
            @Override public void onInitializeAccessibilityNodeInfo(View host,android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host,info);
                info.setClassName(Button.class.getName());
            }
        });
        if(v instanceof ViewGroup) {
            ViewGroup group=(ViewGroup)v;
            for(int i=0;i<group.getChildCount();i++) group.getChildAt(i).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }
    }
    Art art(int kind) { return new Art(this,kind); }
    LinearLayout smallAction(String s,int kind,int color,View.OnClickListener listener) {
        LinearLayout action=row();
        action.setGravity(Gravity.CENTER);
        pad(action,7,0,7,0);
        if(kind!=0) {
            Art icon=art(kind); icon.tint=color;
            add(action,icon,17,17);
            gap(action,5);
        }
        add(action,label(s,14,color,true),AUTO,32);
        action.setBackground(tap(null,14));
        action.setMinimumHeight(dp(48));
        button(action,s,listener);
        return action;
    }
    // A paper surface with a thin outline and a small offset shadow, with the illustration clipped at the top.
    LinearLayout paper(LinearLayout parent,int top,boolean strong) {
        float r=strong?21:18, border=strong?1.6f:1.15f;
        FrameLayout outer=new FrameLayout(this);
        outer.setBackground(box(strong?0xffE7CB9F:0xffEFDDBF,r));
        FrameLayout edge=new FrameLayout(this);
        edge.setBackground(box(strong?EDGE:0xffB78D61,r));
        int n=dp(border);
        edge.setPadding(n,n,n,n);
        LinearLayout content=col();
        content.setBackground(box(PAPER,r-border));
        content.setClipToOutline(true);
        edge.addView(content,new FrameLayout.LayoutParams(FILL,AUTO));
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(FILL,AUTO);
        p.bottomMargin=dp(strong?4:2);
        outer.addView(edge,p);
        block(parent,outer,top);
        return content;
    }
    void hideIme(View v) {
        InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
        if(imm!=null) imm.hideSoftInputFromWindow(v.getWindowToken(),0);
        v.clearFocus();
    }
    void fail() {
        Toast.makeText(this,"无法保存，请检查手机剩余空间后重试",Toast.LENGTH_LONG).show();
    }
    static class FitText extends TextView {
        final float normal;
        FitText(Context ctx,float px) {
            super(ctx);
            normal=px;
            setTextSize(TypedValue.COMPLEX_UNIT_PX,px);
            setIncludeFontPadding(false);
            setSingleLine(true);
            setHorizontallyScrolling(false);
            setEllipsize(TextUtils.TruncateAt.END);
            setFocusable(false);
        }
        @Override protected void onMeasure(int w,int h) {
            float target=normal;
            if(MeasureSpec.getMode(w)!=MeasureSpec.UNSPECIFIED && length()>0) {
                int cap=getMaxWidth()>0?Math.min(MeasureSpec.getSize(w),getMaxWidth()):MeasureSpec.getSize(w);
                int max=cap-getCompoundPaddingLeft()-getCompoundPaddingRight()-2;
                if(max>0) {
                    float width=getPaint().measureText(getText().toString());
                    if(width>0) target=Math.max(normal*.38f, Math.min(normal, max*getTextSize()/width));
                }
            }
            if(MeasureSpec.getMode(h)!=MeasureSpec.UNSPECIFIED) {
                int max=MeasureSpec.getSize(h)-getCompoundPaddingTop()-getCompoundPaddingBottom();
                if(max>0) target=Math.min(target,max*.82f);
            }
            if(Math.abs(target-getTextSize())>.05f) setTextSize(TypedValue.COMPLEX_UNIT_PX,target);
            super.onMeasure(w,h);
        }
    }
}
