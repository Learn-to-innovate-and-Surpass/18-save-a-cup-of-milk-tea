package app.yibei.upgrade;

import android.animation.ValueAnimator;
import android.graphics.*;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Short pixel sparkles. The overlay is decorative and never receives taps. */
final class PixelBurst extends View {
    private final Art star,heart;
    private final float d;
    private ValueAnimator animator;
    private float t=1f;
    private boolean finished;
    private float left,right,top,height;
    private final int[] absolute=new int[2], origin=new int[2];

    PixelBurst(Ui ui) {
        super(ui);
        d=ui.scale;
        star=ui.art(Art.STAR);
        heart=ui.art(Art.HEART);
        star.layout(0,0,ui.dp(16),ui.dp(16));
        heart.layout(0,0,ui.dp(16),ui.dp(16));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setVisibility(INVISIBLE);
    }
    void start(View source,boolean complete) {
        if(!isAttachedToWindow()) return;
        if(animator!=null) animator.cancel();
        getLocationInWindow(origin);
        source.getLocationInWindow(absolute);
        left=absolute[0]-origin[0];
        right=left+source.getWidth();
        top=absolute[1]-origin[1];
        height=source.getHeight();
        finished=complete;
        t=0;
        setVisibility(VISIBLE);
        animator=ValueAnimator.ofFloat(0f,1f);
        animator.setDuration(finished?980:560);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a->{
            t=(Float)a.getAnimatedValue();
            if(t>=1f)setVisibility(INVISIBLE);
            invalidate();
        });
        animator.start();
    }
    @Override protected void onDetachedFromWindow() {
        if(animator!=null) animator.cancel();
        super.onDetachedFromWindow();
    }
    @Override protected void onDraw(Canvas c) {
        int n=finished?12:6;
        for(int i=0;i<n;i++) {
            int j=i/2;
            float u=Math.max(0f,Math.min(1f,(t-(j%3)*.055f)/.89f));
            float size=(float)Math.sin(Math.PI*u)*(j%2==0?1.1f:.71f);
            if(size<.04f)continue;
            float x=left+d*(22+12*j);
            float travel=(float)Math.sin(u*2.15)*(j%3-1)*d*21;
            x+=travel;
            if(i%2==1)x=left+right-x;
            float y=top+height*.42f-(finished?146:66)*d*(.55f+.14f*j)*u*(1.8f-.8f*u);
            c.save();
            c.translate(x,y);
            c.scale(size,size);
            c.translate(-8*d,-8*d);
            (j%3==1?heart:star).draw(c);
            c.restore();
        }
    }
}
