package app.yibei.upgrade;

import android.app.Dialog;
import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Bundle;
import android.os.Build;
import android.provider.Settings;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.Calendar;

public final class MainActivity extends Ui {
    private Goal goal;
    private ScrollView scroll;
    private MoneyField setupField;
    private LinearLayout setup, summary, undo, action, amountLine;
    private TextView hint, remaining, saved, target, cupsLeft, todayText, mainText, badge, metric, note;
    private FrameLayout actionIcon, actionBase;
    private PixelBurst burst;
    private CalendarStrip strip;
    private Meter meter;
    private Art dailyArt;
    private View badgeGap;
    private Dialog dialog;
    private boolean isNewDialog;
    private int lastDay;
    private int padInside;
    private final Runnable rollover = new Runnable() {
        @Override public void run() {
            if(lastDay!=Goal.day(Calendar.getInstance())) refreshCalendar();
            scheduleRollover();
        }
    };

    private void scheduleRollover() {
        Calendar next=Calendar.getInstance();
        next.add(Calendar.DAY_OF_MONTH,1);
        next.set(Calendar.HOUR_OF_DAY,0);
        next.set(Calendar.MINUTE,0);
        next.set(Calendar.SECOND,1);
        host.removeCallbacks(rollover);
        host.postDelayed(rollover,Math.max(1000L,next.getTimeInMillis()-System.currentTimeMillis()));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        goal=ledger.current();
        padInside=compact?14:19;
        scroll=new ScrollView(this);
        scroll.setId(R.id.scroll);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.setFocusableInTouchMode(true);
        LinearLayout body=col();
        body.setFocusableInTouchMode(true);
        pad(body,side,0,side,18);
        scroll.addView(body,new ScrollView.LayoutParams(FILL,AUTO));
        mount(scroll);
        header(body);
        LinearLayout card=paper(body,0,true);
        hero(card);
        createSetup(card);
        createSummary(card);
        createButton(body);
        createDaily(body);
        strip=new CalendarStrip(this,body);
        createFooter(body);
        burst=new PixelBurst(this);
        host.addView(burst,new FrameLayout.LayoutParams(FILL,FILL));
        scroll.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            if(!goal.exists() && setupField.editor.hasFocus() && b-t!=ob-ot) {
                scroll.post(this::keepActionVisible);
            }
        });
        render(false);
        body.requestFocus();
        if(state!=null && state.getBoolean("editing") && goal.exists()) {
            showEdit(state.getBoolean("newPlan"),state.getString("draft",""));
        }
    }
    // Make the input and the direct check-in action reachable together above a soft keyboard.
    private void keepActionVisible() {
        if(goal.exists() || !setupField.editor.hasFocus() || scroll.getHeight()<=0)return;
        int[] pos=new int[2], origin=new int[2];
        scroll.getLocationInWindow(origin);
        setupField.getLocationInWindow(pos);
        int top=pos[1]-origin[1]+scroll.getScrollY()-dp(12);
        int desired=actionBase.getBottom()+dp(14)-scroll.getHeight();
        scroll.scrollTo(0,Math.max(0,Math.min(top,desired)));
    }
    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if(dialog!=null && dialog.isShowing()) {
            EditText input=(EditText)dialog.findViewById(R.id.dialog_goal);
            out.putBoolean("editing",true);
            out.putBoolean("newPlan",isNewDialog);
            out.putString("draft",input.getText().toString());
        }
    }
    @Override protected void onResume() {
        super.onResume();
        if (goal!=null) {
            Goal current=ledger.current();
            if(current.id!=goal.id || current.cups!=goal.cups || current.target!=goal.target) {
                goal=current;render(false);
            } else refreshCalendar();
        }
        scheduleRollover();
    }
    @Override protected void onPause() {
        host.removeCallbacks(rollover);
        super.onPause();
    }
    @Override protected void onDestroy() {
        if(dialog!=null)dialog.dismiss();
        super.onDestroy();
    }
    private void header(LinearLayout body) {
        LinearLayout bar=add(body,row(),FILL,compact?62:70);
        pad(bar,1,0,0,0);
        add(bar,art(Art.TEA),32,39);
        gap(bar,9);
        stretch(bar,title("省一杯奶茶"),43);
        LinearLayout history=smallAction("记录",Art.CLOCK,INK,v->{
            hideIme(setupField.editor);
            startActivity(new Intent(this,HistoryActivity.class));
        });
        history.setId(R.id.history);
        history.setContentDescription("查看省钱记录");
        add(bar,history,AUTO,48);
    }
    private void hero(LinearLayout card) {
        ImageView image=new ImageView(this);
        image.setImageResource(R.drawable.desk);
        image.setAdjustViewBounds(true);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        add(card,image,FILL,AUTO);
        add(card,new View(this),FILL,1).setBackgroundColor(EDGE);
    }
    private void createSetup(LinearLayout card) {
        setup=block(card,col(),0);
        pad(setup,padInside,17,padInside,17);
        LinearLayout top=block(setup,row(),0);
        add(top,art(Art.SSD),22,21);
        gap(top,8);
        stretch(top,label("电脑扩容计划",19,INK,true),32);
        LinearLayout entry=block(setup,row(),12);
        setupField=stretch(entry,new MoneyField(this,R.id.goal_input,false),58);
        gap(entry,9);
        TextView save=add(entry,label("保存目标",15,GREEN,true),compact?82:94,56);
        save.setId(R.id.save_goal);
        save.setGravity(Gravity.CENTER);
        save.setBackground(tap(box(MINT,14,GREEN,1.3f),14));
        button(save,"只保存目标金额",v->submit(false));
        hint=add(setup,label("",14,MUTED,false),FILL,26,11,0);
        hint.setId(R.id.hint_text);
        hint.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        setupField.listen(this::guide,()->submit(false));
        guide();
    }
    private void guide() {
        long n=setupField.value();
        boolean empty=setupField.editor.length()==0;
        hint.setTextColor(n>0?GREEN:MUTED);
        if(n>0) {
            long days=(n+Goal.CUP-1)/Goal.CUP;
            hint.setText("每天省一杯，"+days+" 天就能攒够 "+Goal.money(n));
        } else hint.setText(empty?"填入升级预算，少喝一杯就省 10 元。":setupField.issue());
    }
    private void createSummary(LinearLayout card) {
        summary=block(card,col(),0);
        pad(summary,padInside,7,padInside,17);
        LinearLayout top=block(summary,row(),0);
        add(top,art(Art.SSD),22,21);
        gap(top,8);
        metric=stretch(top,label("电脑扩容还差",17,INK,true),34);
        LinearLayout edit=smallAction("修改目标",Art.EDIT,GREEN,v->showEdit(false,null));
        edit.setId(R.id.edit_goal);
        pad(edit,6,0,0,0);
        add(top,edit,AUTO,48);
        amountLine=block(summary,row(),0);
        LinearLayout money=stretch(amountLine,row(),AUTO);
        money.setGravity(Gravity.BOTTOM);
        TextView yuan=add(money,label("¥",32,INK,true),AUTO,compact?52:56);
        yuan.setGravity(Gravity.CENTER_VERTICAL);
        gap(money,5);
        remaining=stretch(money,label("",compact?48:54,INK,true),compact?62:68);
        remaining.setId(R.id.amount);
        remaining.setLetterSpacing(-0.025f);
        remaining.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        gap(amountLine,5);
        cupsLeft=add(amountLine,label("",13,GREEN,true),AUTO,32);
        cupsLeft.setGravity(Gravity.CENTER);
        cupsLeft.setMaxWidth(dp(compact?92:119));
        pad(cupsLeft,10,0,10,0);
        cupsLeft.setBackground(box(MINT,11));
        meter=add(summary,new Meter(this),FILL,15,10,0);
        LinearLayout info=block(summary,row(),9);
        saved=stretch(info,label("",14,GREEN,true),25);
        saved.setId(R.id.total_saved);
        gap(info,5);
        target=add(info,label("",14,MUTED,false),AUTO,25);
        target.setMaxWidth(dp(compact?120:154));
    }
    private void createButton(LinearLayout body) {
        FrameLayout base=actionBase=add(body,new FrameLayout(this),FILL,compact?68:73,compact?13:18,0);
        base.setBackground(box(0xff193F30,20));
        action=row();
        action.setId(R.id.main_action);
        action.setGravity(Gravity.CENTER);
        pad(action,compact?10:17,0,compact?10:17,0);
        action.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x44FFFFFF),box(GREEN,20,0xff163D2E,1.6f),box(-1,20)));
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(FILL,FILL);
        p.bottomMargin=dp(4);
        base.addView(action,p);
        actionIcon=add(action,new FrameLayout(this),31,39);
        gap(action,10);
        mainText=add(action,label("省一杯奶茶",compact?20:22,PAPER,true),AUTO,44);
        mainText.setMaxWidth(dp(compact?121:158));
        badgeGap=add(action,new Space(this),compact?12:18,1);
        badge=add(action,label("−¥10",18,0xff513213,true),AUTO,34);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(box(GOLD,11));
        pad(badge,11,0,11,0);
        button(action,"省一杯奶茶，减十元",v->{
            if(goal.done())showEdit(true,null);
            else submit(true);
        });
        action.setOnTouchListener((v,event)->{
            switch(event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:v.animate().translationY(dp(3)).setDuration(55).start();break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:v.animate().translationY(0).setDuration(95).start();break;
            }
            return false;
        });
    }
    private void createDaily(LinearLayout body) {
        LinearLayout daily=add(body,row(),FILL,55);
        pad(daily,5,1,4,0);
        dailyArt=add(daily,art(Art.HEART),17,17);
        gap(daily,7);
        todayText=stretch(daily,label("",14,MUTED,false),34);
        todayText.setId(R.id.daily);
        undo=smallAction("撤销上一杯",Art.UNDO,MUTED,v->commit(Ledger.UNDO,0));
        undo.setId(R.id.undo);
        pad(undo,5,0,0,0);
        add(daily,undo,AUTO,48);
    }
    private void createFooter(LinearLayout body) {
        LinearLayout row=add(body,row(),FILL,38,12,0);
        row.setGravity(Gravity.CENTER);
        add(row,art(Art.STAR),13,13);
        gap(row,8);
        note=add(row,label("少喝一杯，给电脑多一点空间",13,MUTED,false),AUTO,32);
        note.setMaxWidth(dp(screen-side*2-50));
        gap(row,8);
        add(row,art(Art.STAR),13,13);
    }
    private void refreshCalendar() {
        Calendar now=Calendar.getInstance();
        lastDay=Goal.day(now);
        long count=ledger.counts(new int[]{lastDay})[0];
        todayText.setText(count==0?"今天还没打卡":"今天已省 "+count+" 杯");
        todayText.setTextColor(count==0?MUTED:GREEN);
        dailyArt.setAlpha(count==0?.72f:1f);
        strip.refresh();
    }
    private void render(boolean animated) {
        boolean active=goal.exists(), complete=goal.done();
        setup.setVisibility(active?View.GONE:View.VISIBLE);
        summary.setVisibility(active?View.VISIBLE:View.GONE);
        if(active) {
            metric.setText("电脑扩容还差");
            remaining.setText(Goal.number(goal.remaining()));
            remaining.setContentDescription("剩余 "+Goal.yuan(goal.remaining())+" 元");
            cupsLeft.setText(complete?"目标达成":"还需 "+goal.moreCups()+" 杯");
            boolean tight=Goal.number(goal.remaining()).length()>=9 && (screen<400 || font>1.15f);
            cupsLeft.setVisibility(tight?View.GONE:View.VISIBLE);
            saved.setText("已省 "+Goal.money(goal.saved())+"  ·  "+goal.cups+" 杯");
            target.setText("目标 "+Goal.money(goal.target));
            meter.setProgress(goal,animated);
        }
        undo.setEnabled(goal.cups>0);
        undo.setAlpha(goal.cups==0?.47f:1f);
        actionIcon.removeAllViews();
        actionIcon.addView(art(complete?Art.COIN:Art.TEA),new FrameLayout.LayoutParams(FILL,FILL));
        mainText.setText(complete?"开始新目标":"省一杯奶茶");
        badge.setVisibility(complete?View.GONE:View.VISIBLE);
        badgeGap.setVisibility(complete?View.GONE:View.VISIBLE);
        note.setText(complete?"攒够啦，可以给电脑扩容了！":"少喝一杯，给电脑多一点空间");
        action.setContentDescription(complete?"已攒够，开始新目标":"省一杯奶茶，减十元");
        refreshCalendar();
    }
    private void submit(boolean record) {
        long input=goal.exists()?goal.target:setupField.value();
        if(input<=0) {
            hint.setTextColor(RED);
            hint.setText(setupField.issue());
            setupField.editor.requestFocus();
            setupField.editor.post(()->{
                InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                if(imm!=null)imm.showSoftInput(setupField.editor,InputMethodManager.SHOW_IMPLICIT);
            });
            return;
        }
        if(!goal.exists()) hideIme(setupField.editor);
        boolean first=!goal.exists();
        if(commit(record?Ledger.ADD:Ledger.EDIT,input) && first) scroll.post(()->scroll.scrollTo(0,0));
    }
    private boolean commit(int actionCode,long amount) {
        try {
            Goal old=goal;
            goal=ledger.change(actionCode,amount,goal.id);
            render(true);
            if(old.cups!=goal.cups || old.target!=goal.target) {
                amountLine.animate().cancel();
                amountLine.setScaleX(.972f);
                amountLine.setScaleY(.972f);
                amountLine.animate().scaleX(1f).scaleY(1f).setDuration(190).start();
                if(actionCode==Ledger.ADD || actionCode==Ledger.UNDO) {
                    action.performHapticFeedback(Build.VERSION.SDK_INT>=30?HapticFeedbackConstants.CONFIRM:HapticFeedbackConstants.VIRTUAL_KEY);
                }
                if(actionCode==Ledger.ADD && Settings.Global.getFloat(getContentResolver(),
                        Settings.Global.ANIMATOR_DURATION_SCALE,1f)>0) {
                    boolean completed=goal.done();
                    action.postOnAnimation(()->burst.start(actionBase,completed));
                }
                if(!old.done() && goal.done()) {
                    Toast.makeText(this,"攒够啦！可以给电脑扩容了",Toast.LENGTH_SHORT).show();
                }
            }
            return true;
        } catch(SQLiteException e) {
            fail();return false;
        }
    }
    private void showEdit(boolean fresh,String draft) {
        if(dialog!=null && dialog.isShowing()) return;
        isNewDialog=fresh;
        Dialog d=dialog=new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout panel=col();
        panel.setBackground(box(PAPER,22,EDGE,1.5f));
        pad(panel,20,22,20,18);
        LinearLayout header=block(panel,row(),0);
        add(header,art(fresh?Art.COIN:Art.SSD),25,25);
        gap(header,8);
        stretch(header,label(fresh?"开始新目标":"修改目标金额",20,INK,true),32);
        String note=fresh?"新目标从零开始，原来的记录会保留。":"已省 "+Goal.money(goal.saved())+"，修改金额会保留打卡记录。";
        TextView subtitle=add(panel,label(note,14,MUTED,false),FILL,30,6,0);
        MoneyField field=add(panel,new MoneyField(this,R.id.dialog_goal,true),FILL,58,12,0);
        field.editor.setText(draft!=null?draft:(fresh?"":Goal.yuan(goal.target)));
        TextView help=add(panel,label("",13,MUTED,false),FILL,25,9,0);
        help.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        LinearLayout actions=block(panel,row(),13);
        TextView cancel=stretch(actions,label("取消",16,MUTED,true),50);
        cancel.setGravity(Gravity.CENTER);
        cancel.setBackground(tap(box(PALE,13),13));
        button(cancel,"取消",v->{hideIme(field.editor);d.dismiss();});
        gap(actions,12);
        TextView ok=stretch(actions,label(fresh?"开始":"保存",16,PAPER,true),50);
        ok.setId(R.id.dialog_save);
        ok.setGravity(Gravity.CENTER);
        ok.setBackground(tap(box(GREEN,13),13));
        Runnable save=()->{
            long n=field.value();
            if(n<1) {
                help.setText(field.issue());
                help.setTextColor(RED);
                return;
            }
            if(commit(fresh?Ledger.NEW:Ledger.EDIT,n)) {
                hideIme(field.editor);
                d.dismiss();
                scroll.post(()->scroll.scrollTo(0,0));
            }
        };
        button(ok,ok.getText().toString(),v->save.run());
        Runnable update=()->{
            long n=field.value();
            help.setTextColor(MUTED);
            if(n>0) {
                Goal preview=new Goal(1,n,fresh?0:goal.cups);
                help.setText(preview.done()?"现在已攒够这笔钱":"还差 "+Goal.money(preview.remaining())+"，再省 "+preview.moreCups()+" 杯");
            } else help.setText(field.editor.length()==0?"请输入新的升级预算":field.issue());
        };
        field.listen(update,save);
        update.run();
        ScrollView viewport=new ScrollView(this);
        viewport.addView(panel,new ScrollView.LayoutParams(FILL,AUTO));
        d.setContentView(viewport);
        Window w=d.getWindow();
        w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        w.setDimAmount(.36f);
        d.setOnDismissListener(v->{ if(dialog==d) dialog=null; });
        d.show();
        w.setLayout(dp(Math.min(screen-side*2,400)),AUTO);
        field.editor.requestFocus();
        field.editor.selectAll();
        field.editor.postDelayed(()->{
            if(!d.isShowing()) return;
            InputMethodManager imm=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
            if(imm!=null) imm.showSoftInput(field.editor,InputMethodManager.SHOW_IMPLICIT);
        },140);
    }
}
