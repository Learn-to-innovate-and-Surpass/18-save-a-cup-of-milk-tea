package app.yibei.upgrade;

import java.util.*;

public final class GoalTest {
    static int checks;
    static void eq(Object expected,Object actual) {
        checks++;
        if(!expected.equals(actual)) throw new AssertionError("Expected "+expected+" got "+actual);
    }
    public static void main(String[] args) {
        for(String s:new String[]{"", "0", "0.00", "0.", "-", "  ", "-1", "+23","10.999","1e4","00.001",
            "10000000","33333333333333333333333","2 0","--1.2","NaN","1,23,456","1.2.3"})
            eq(0L,Goal.parse(s));
        eq(1L,Goal.parse(".01"));
        eq(1020L,Goal.parse(" 10.2 "));
        eq(999999999L,Goal.parse("9,999,999.99"));
        eq(50000L,Goal.parse("￥５００元"));
        eq(1999L,Goal.parse("19,99"));
        eq(1000L,Goal.parse("10."));
        eq("1,234.05",Goal.number(123405));
        eq("¥600",Goal.money(60000));
        eq(9950L,new Goal(1,10950,1).remaining());
        eq(0L,new Goal(1,505,1).remaining());
        eq(1000L,new Goal(1,505,1).saved());
        eq(1L,new Goal(1,1001,1).moreCups());
        eq(0L,new Goal(1,1000,1).moreCups());
        eq(true,new Goal(1,3000,3).done());
        eq(false,new Goal(0,0,0).done());
        Calendar c=new GregorianCalendar(2027,Calendar.JANUARY,3);
        eq("[20261228, 20261229, 20261230, 20261231, 20270101, 20270102, 20270103]",Arrays.toString(Goal.week(c)));
        c.add(Calendar.DAY_OF_MONTH,1);
        eq(20270104,Goal.week(c)[0]);
        c.set(2028,Calendar.MARCH,1);
        eq(20280229,Goal.week(c)[1]);
        Random r=new Random(423);
        for(int i=0;i<10000;i++) {
            long n=1+r.nextInt((int)Goal.LIMIT);
            eq(n,Goal.parse(Goal.number(n)));
            long total=(n+999)/1000;
            Goal g=new Goal(1,n,total-1);
            eq(1L,g.moreCups());
            eq(true,g.remaining()>0&&g.remaining()<=1000);
            eq(0L,new Goal(1,n,total).remaining());
        }
        System.out.println("OK "+checks+" checks");
    }
}
