package app.yibei.upgrade;

import android.content.Context;
import android.database.Cursor;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

public final class HistoryActivity extends Ui {
    private CursorAdapter rows;
    private long currentPlan;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        currentPlan=ledger.current().id;
        LinearLayout layout=col();
        mount(layout);
        LinearLayout header=add(layout,row(),FILL,68);
        pad(header,Math.max(0,side-12),0,side,0);
        FrameLayout back=add(header,new FrameLayout(this),48,48);
        back.setBackground(tap(null,20));
        back.addView(art(Art.BACK),new FrameLayout.LayoutParams(dp(24),dp(24),Gravity.CENTER));
        button(back,"返回",v->finish());
        gap(header,5);
        stretch(header,title("省钱记录"),44);

        ListView list=add(layout,new ListView(this),FILL,0,0,1);
        list.setVerticalScrollBarEnabled(false);
        pad(list,side,0,side,18);
        list.setClipToPadding(false);
        list.setDivider(null);
        list.setSelector(android.R.color.transparent);
        list.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        LinearLayout content=col();
        long count=ledger.total();
        LinearLayout summary=paper(content,1,true);
        pad(summary,19,17,19,18);
        LinearLayout caption=block(summary,row(),0);
        add(caption,art(Art.COIN),24,24);gap(caption,8);
        stretch(caption,label("累计省下",16,INK,true),29);
        add(summary,label(Goal.money(count*Goal.CUP),40,GREEN,true),FILL,55,4,0);
        add(summary,label("共省 "+count+" 杯奶茶   ·   打卡 "+ledger.activeDays()+" 天",15,MUTED,false),FILL,26,4,0);
        if(count==0) {
            LinearLayout empty=block(content,col(),54);
            empty.setGravity(Gravity.CENTER_HORIZONTAL);
            add(empty,art(Art.TEA),52,65);
            add(empty,label("还没有打卡记录",18,INK,true),AUTO,34,16,0);
            add(empty,label("回到首页，省下第一杯奶茶吧",14,MUTED,false),AUTO,28);
        } else {
            LinearLayout head=add(content,row(),FILL,58);
            pad(head,4,3,4,0);
            stretch(head,label("每一杯",17,INK,true),32);
            add(head,label("最近的在前",13,MUTED,false),AUTO,26);
        }
        list.addHeaderView(content,null,false);
        rows=new CursorAdapter(this,ledger.history(),0) {
            @Override public boolean isEnabled(int position) { return false; }
            @Override public boolean areAllItemsEnabled() { return false; }
            @Override public View newView(Context c, Cursor cursor, ViewGroup parent) {
                LinearLayout holder=col();
                pad(holder,0,0,0,9);
                LinearLayout row=add(holder,row(),FILL,78);
                row.setBackground(box(PAPER,16,TAN,1));
                pad(row,14,4,14,4);
                FrameLayout cup=add(row,new FrameLayout(HistoryActivity.this),42,44);
                cup.setBackground(box(PALE,12));
                cup.addView(art(Art.TEA),new FrameLayout.LayoutParams(dp(24),dp(30),Gravity.CENTER));
                gap(row,12);
                LinearLayout words=stretch(row,col(),AUTO);
                TextView date=add(words,label("",15,INK,true),FILL,25);
                TextView time=add(words,label("",13,MUTED,false),FILL,22);
                gap(row,6);
                add(row,label("+¥10",17,GREEN,true),AUTO,33);
                holder.setTag(new TextView[]{date,time});
                return holder;
            }
            @Override public void bindView(View v, Context c, Cursor cursor) {
                TextView[] labels=(TextView[])v.getTag();
                labels[0].setText(Goal.fullDay(cursor.getInt(1)));
                labels[1].setText(cursor.getString(2)+"  ·  "+(currentPlan==cursor.getLong(3)?"本次目标":"往期目标")+" "+Goal.money(cursor.getLong(4)));
            }
        };
        list.setAdapter(rows);
    }
    @Override protected void onDestroy() {
        if(rows!=null) rows.changeCursor(null);
        super.onDestroy();
    }
}
