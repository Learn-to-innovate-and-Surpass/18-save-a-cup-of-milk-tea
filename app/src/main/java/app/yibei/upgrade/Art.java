package app.yibei.upgrade;

import android.graphics.*;
import android.view.View;

/** Small original pixel stamps and line icons. No icon fonts or remote resources. */
final class Art extends View {
    static final int TEA=1, SSD=2, HEART=3, CLOCK=4, EDIT=5, UNDO=6,
            CALENDAR=7, BACK=8, STAR=9, CHECK=10, COIN=11, PLUS=12;
    static final String[] DRIVE={
        "   ##########   ","  #wwwwwwwwww#  ","  #wccccccccs#  "," #wcccccccccss# ",
        " #wcccccccccss# ","#wcccccccccccss#","#wwwwwwwwwwwwww#","################",
        "#cccccccccccccc#","#cggc########cs#","#cggc########cs#","#ssssssssssssss#",
        " ############## "
    };
    static final String[] LOVE={
        "  ###   ###  "," #lll# #lll# ","#lwwrr#rrrrr#","#lwwrrrrrrrr#","#lrrrrrrrrrr#",
        "#rrrrrrrrrrd#"," #rrrrrrrrd# ","  #rrrrrrd#  ","   #rrrrd#   ","    #rrd#    ","     #d#     ","      #      "
    };
    static final String[] SPARK={
        "      #      ","     #y#     ","     #y#     ","    #wyb#    ","   #wwyyb#   ",
        " ##wwyyyyb## ","#yyyyyyyyyyb#"," ##byyyyyb## ","   #byyyb#   ","    #byb#    ",
        "     #b#     ","     #b#     ","      #      "
    };
    static final String[] DATE={
        "   ##    ##   ","  #ss#  #ss#  ","###ss####ss###","#r#ss#rr#ss#r#","#rrrrrrrrrrrr#",
        "##############","#wwwwwwwwwwww#","#wwccwccwccww#","#wwccwccwccww#","#wwwwwwwwwwww#",
        "#wwccwccwggww#","#wwccwccwggww#","#cccccccccccc#"," ############ "
    };
    static final String[] COINS={
        "     ######    ","   ##yyyyyy##  ","  #ywwyyyyyyb# ","  #yyyyyybbbb# ",
        "  #bbbbbbbbbb# ","  #yyybbyyybb# ","   ##########  ","  #yyyyyyyyyb# ",
        "  #bbbbbbbbbb# ","  #yyybbyyybb# ","   ##########  ","  #yyyyyyyyyb# ",
        "  #bbbbbbbbbb# ","   ##yyyybb##  ","     ######    "
    };
    final int kind;
    int tint=Ui.INK;
    final Paint paint=new Paint();
    final Path path=new Path();
    final RectF rect=new RectF();
    final Ui owner;
    Art(Ui ui,int icon) {
        super(ui);
        owner=ui; kind=icon;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    int pixel(char c) {
        switch(c) {
            case 'w':return 0xfffffcf1;
            case 'g':return 0xff46aa69;
            case 'c':return 0xffffdfac;
            case 's':return 0xffbf8351;
            case 'd':return 0xffdf392b;
            case 'r':return 0xffff674e;
            case 'l':return 0xffff9a6a;
            case 'b':return 0xfff2951a;
            case 'y':return 0xffffd53e;
            default:return Ui.INK;
        }
    }
    void stamp(Canvas c,String[] stamp) {
        int cols=stamp[0].length(), rows=stamp.length;
        float size=Math.min(getWidth()/(float)cols,getHeight()/(float)rows);
        c.translate((getWidth()-cols*size)/2,(getHeight()-rows*size)/2);
        paint.setStyle(Paint.Style.FILL); paint.setAntiAlias(false);
        for(int y=0;y<rows;y++) for(int x=0;x<stamp[y].length();x++) {
            char ch=stamp[y].charAt(x);
            if(ch==' ')continue;
            paint.setColor(pixel(ch));
            c.drawRect(x*size,y*size,(x+1)*size,(y+1)*size,paint);
        }
    }
    @Override protected void onDraw(Canvas c) {
        switch(kind) {
            case TEA:
                float f=Math.min(getWidth()/22f,getHeight()/27f);
                float x=(getWidth()-22*f)/2, y=(getHeight()-27*f)/2;
                rect.set(x,y,getWidth()-x,getHeight()-y);
                paint.setFilterBitmap(false);
                c.drawBitmap(owner.tea,null,rect,paint);return;
            case SSD:stamp(c,DRIVE);return;
            case HEART:stamp(c,LOVE);return;
            case STAR:stamp(c,SPARK);return;
            case CALENDAR:stamp(c,DATE);return;
            case COIN:stamp(c,COINS);return;
        }
        c.scale(getWidth()/24f,getHeight()/24f);
        paint.setColor(tint);paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2.2f);
        paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
        path.reset();
        switch(kind) {
            case CLOCK:
                rect.set(3,3,21,21);
                c.drawArc(rect,-145,302,false,paint);
                path.moveTo(2,4);path.lineTo(2,9);path.lineTo(7,9);
                path.moveTo(12,7);path.lineTo(12,12);path.lineTo(15.6f,14.3f);break;
            case EDIT:
                path.moveTo(4,15.8f);path.lineTo(16.3f,3.5f);path.quadTo(18.3f,1.5f,20.5f,4);
                path.quadTo(22.3f,5.9f,20.6f,7.7f);path.lineTo(8.3f,20.1f);
                path.lineTo(3,21);path.close();path.moveTo(14,6);path.lineTo(18,10);break;
            case UNDO:
                path.moveTo(8,4);path.lineTo(2.8f,9.3f);path.lineTo(8,14.6f);
                path.moveTo(3.5f,9.3f);path.lineTo(15,9.3f);path.cubicTo(23.5f,9.3f,23,20,15,20);path.lineTo(11,20);break;
            case BACK:
                path.moveTo(12,4);path.lineTo(4,12);path.lineTo(12,20);path.moveTo(4,12);path.lineTo(21,12);break;
            case CHECK:
                paint.setStrokeWidth(3);path.moveTo(4,12);path.lineTo(9,17);path.lineTo(20,6);break;
            case PLUS:
                path.moveTo(4,12);path.lineTo(20,12);path.moveTo(12,4);path.lineTo(12,20);break;
        }
        c.drawPath(path,paint);
    }
}
