package app.yibei.upgrade;

import android.animation.ValueAnimator;
import android.graphics.*;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

final class Meter extends View {
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF r=new RectF();
    final Path inner=new Path();
    final float d;
    float value;
    ValueAnimator animation;
    Meter(Ui ui) {
        super(ui);
        d=ui.scale;
    }
    void setProgress(Goal goal, boolean animate) {
        if(animation!=null) animation.cancel();
        float next=goal.fraction();
        setContentDescription("已完成 "+(goal.done()?100:Math.min(99,(int)(next*100)))+"%");
        if(!animate || value==next) { value=next;invalidate();return; }
        animation=ValueAnimator.ofFloat(value,next);
        animation.setInterpolator(new DecelerateInterpolator());
        animation.setDuration(360);
        animation.addUpdateListener(a->{value=(Float)a.getAnimatedValue(); invalidate();});
        animation.start();
    }
    @Override protected void onDetachedFromWindow() {
        if(animation!=null)animation.cancel();
        super.onDetachedFromWindow();
    }
    void pill(Canvas c,int color,float l,float t,float right,float bottom) {
        if(right<=l||bottom<=t)return;
        p.setColor(color);
        r.set(l,t,right,bottom);
        float radius=(bottom-t)*.5f;
        c.drawRoundRect(r,radius,radius,p);
    }
    @Override protected void onDraw(Canvas c) {
        float h=getHeight(), w=getWidth(), b=1.4f*d;
        pill(c,Ui.EDGE,0,0,w,h);
        pill(c,0xffF4E6C9,b,b,w-b,h-b);
        if(value>0) {
            inner.rewind();
            inner.addRoundRect(r,h/2,h/2,Path.Direction.CW);
            c.save();
            c.clipPath(inner);
            float end=b+Math.max(d*2,(w-2*b)*value);
            pill(c,0xff288459,b,b,end,h-b);
            pill(c,0xff61BD79,b,b,end,h-3.6f*d);
            pill(c,0xffABE098,4*d,b+1.4f*d,end-3*d,b+3.3f*d);
            c.restore();
        }
    }
}
