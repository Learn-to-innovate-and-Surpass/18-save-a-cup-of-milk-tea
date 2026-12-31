package app.yibei.upgrade;

import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.Calendar;

final class CalendarStrip {
    final Ui ui;
    final TextView summary;
    final LinearLayout[] cells=new LinearLayout[7];
    final TextView[] captions=new TextView[7];
    final FrameLayout[] stamps=new FrameLayout[7];
    final int diameter;
    static final String[] LABELS={"一","二","三","四","五","六","日"};

    CalendarStrip(Ui ui,LinearLayout body) {
        this.ui=ui;
        diameter=Math.max(26,Math.min(40,(ui.screen-ui.side*2-30)/7-5));
        LinearLayout panel=ui.paper(body,ui.compact?4:8,false);
        panel.setId(R.id.week);
        ui.pad(panel,ui.compact?9:14,14,ui.compact?9:14,17);
        LinearLayout head=ui.block(panel,ui.row(),0);
        ui.pad(head,4,0,4,0);
        ui.add(head,ui.art(Art.CALENDAR),21,21);
        ui.gap(head,8);
        ui.stretch(head,ui.label("本周打卡",17,Ui.INK,true),28);
        summary=ui.add(head,ui.label("",13,Ui.MUTED,false),Ui.AUTO,24);
        LinearLayout week=ui.block(panel,ui.row(),10);
        for(int i=0;i<7;i++) {
            LinearLayout cell=cells[i]=ui.stretch(week,ui.col(),Ui.AUTO);
            cell.setGravity(Gravity.CENTER);
            cell.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
            TextView day=captions[i]=ui.add(cell,ui.label(LABELS[i],13,Ui.MUTED,false),Ui.FILL,23);
            day.setGravity(Gravity.CENTER);
            day.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            ui.gap(cell,6);
            stamps[i]=ui.add(cell,new FrameLayout(ui),diameter,diameter);
        }
    }
    void refresh() {
        Calendar now=Calendar.getInstance();
        int today=Goal.day(now), hit=0;
        int[] days=Goal.week(now);
        long[] counts=ui.ledger.counts(days);
        for(int i=0;i<7;i++) {
            boolean current=days[i]==today, done=counts[i]>0;
            if(done)hit++;
            captions[i].setText(current?"今天":"周"+LABELS[i]);
            captions[i].setTextColor(current?Ui.GREEN:Ui.MUTED);
            captions[i].setTypeface(Typeface.DEFAULT,current?Typeface.BOLD:Typeface.NORMAL);
            FrameLayout stamp=stamps[i];
            stamp.removeAllViews();
            if(done) {
                stamp.setBackground(ui.box(Ui.MINT,11,Ui.GREEN,current?1.9f:1.1f));
                stamp.addView(ui.art(Art.TEA),new FrameLayout.LayoutParams(ui.dp(diameter-11),ui.dp(diameter-9),Gravity.CENTER));
            } else {
                GradientDrawable bg=ui.box(current?0xffFFF0C9:0xffFFFAF0,11);
                if(current) bg.setStroke(ui.dp(1.6f),0xffC88A31);
                else bg.setStroke(ui.dp(1.25f),0xffD7BF9B,ui.dp(3),ui.dp(3));
                stamp.setBackground(bg);
                View dot=new View(ui);
                dot.setBackground(ui.box(current?0xffCA8833:0xffDFCCAB,6));
                stamp.addView(dot,new FrameLayout.LayoutParams(ui.dp(6),ui.dp(6),Gravity.CENTER));
            }
            cells[i].setContentDescription(Goal.shortDay(days[i])+" 周"+LABELS[i]+(current?" 今天":"")+
                (done?"，已省 "+counts[i]+" 杯":(days[i]>today?"":"，未打卡")));
        }
        summary.setText(hit+" / 7 天");
        summary.setContentDescription("本周已打卡 "+hit+" 天");
    }
}
