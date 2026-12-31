package app.yibei.upgrade;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Calendar;
import java.util.Locale;

/** All amounts are integer fen. One saved cup always represents exactly ten yuan. */
final class Goal {
    static final long CUP = 1000L;
    static final long LIMIT = 999_999_999L;
    final long id, target, cups;

    Goal(long id, long target, long cups) {
        this.id = id;
        this.target = target;
        this.cups = cups;
    }
    boolean exists() { return id > 0; }
    long saved() { return cups * CUP; }
    long remaining() { return Math.max(0L, target - saved()); }
    long moreCups() { return (remaining() + CUP - 1) / CUP; }
    boolean done() { return exists() && remaining() == 0L; }
    float fraction() { return target == 0 ? 0f : Math.min(1f, saved() / (float) target); }

    /** Invalid or empty input returns zero. Never round an invalid amount or discard a sign. */
    static long parse(String input) {
        if (input == null || input.length() > 40) return 0;
        String s = Normalizer.normalize(input, Normalizer.Form.NFKC).trim();
        if (s.startsWith("¥")) s = s.substring(1).trim();
        if (s.endsWith("元")) s = s.substring(0, s.length()-1).trim();
        if (s.matches("[0-9]{1,3}(,[0-9]{3})+(\\.[0-9]{1,2})?")) s = s.replace(",", "");
        if (s.matches("[0-9]+,[0-9]{1,2}")) s = s.replace(',', '.');
        if (!s.matches("(?:[0-9]+(?:\\.[0-9]{0,2})?|\\.[0-9]{1,2})")) return 0;
        try {
            long n = new BigDecimal(s).movePointRight(2).longValueExact();
            return n > 0 && n <= LIMIT ? n : 0;
        } catch (ArithmeticException | NumberFormatException ex) {
            return 0;
        }
    }

    static String yuan(long fen) {
        return (fen / 100) + (fen % 100 == 0 ? "" : String.format(Locale.US, ".%02d", fen % 100));
    }
    static String number(long fen) {
        return String.format(Locale.US, "%,d", fen / 100) +
            (fen % 100 == 0 ? "" : String.format(Locale.US, ".%02d", fen % 100));
    }
    static String money(long fen) { return "¥" + number(fen); }

    // Freeze the local date of a check-in. Calculations use calendar days, including DST changes.
    static int day(Calendar c) {
        return c.get(Calendar.YEAR)*10000 + (c.get(Calendar.MONTH)+1)*100 + c.get(Calendar.DAY_OF_MONTH);
    }
    static int[] week(Calendar now) {
        Calendar c = (Calendar) now.clone();
        c.add(Calendar.DAY_OF_MONTH, -((c.get(Calendar.DAY_OF_WEEK) + 5) % 7));
        int[] days = new int[7];
        for (int i=0; i<7; i++) {
            days[i] = day(c);
            c.add(Calendar.DAY_OF_MONTH, 1);
        }
        return days;
    }
    static String shortDay(int day) { return (day / 100 % 100) + "月" + (day % 100) + "日"; }
    static String fullDay(int day) { return (day / 10000) + "年" + shortDay(day); }
}
