package app.yibei.upgrade;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.Calendar;
import java.util.Locale;

/** Private, offline ledger. A goal's amount may change without erasing any check-ins. */
final class Ledger extends SQLiteOpenHelper {
    static final int ADD = 1, UNDO = 2, EDIT = 3, NEW = 4;
    Ledger(Context context) { super(context.getApplicationContext(), "cups.db", null, 1); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE plans (id INTEGER PRIMARY KEY, target INTEGER NOT NULL " +
            "CHECK(target BETWEEN 1 AND " + Goal.LIMIT + "), started INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE cups (id INTEGER PRIMARY KEY, plan INTEGER NOT NULL " +
            "REFERENCES plans(id), day INTEGER NOT NULL, time TEXT NOT NULL)");
        db.execSQL("CREATE INDEX by_plan ON cups(plan,id)");
        db.execSQL("CREATE INDEX by_date ON cups(day)");
    }
    @Override public void onConfigure(SQLiteDatabase db) { db.setForeignKeyConstraintsEnabled(true); }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Unsupported schema upgrade");
    }

    Goal current() { return current(getReadableDatabase()); }
    private Goal current(SQLiteDatabase db) {
        try (Cursor c = db.rawQuery("SELECT p.id, target, (SELECT count(*) FROM cups WHERE plan=p.id) " +
                "FROM plans p ORDER BY p.id DESC LIMIT 1", null)) {
            return c.moveToFirst() ? new Goal(c.getLong(0),c.getLong(1),c.getLong(2)) : new Goal(0,0,0);
        }
    }

    // Goal creation plus the first cup is a single transaction. The committed DB is the source of truth.
    Goal change(int action, long amount, long expectedPlan) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Goal old = current(db);
            if (old.id != expectedPlan) return old;
            Calendar now = Calendar.getInstance();
            long plan = old.id;
            if (action == NEW || (!old.exists() && (action == ADD || action == EDIT))) {
                if (amount < 1 || amount > Goal.LIMIT || (old.exists() && !old.done())) return old;
                ContentValues p = new ContentValues();
                p.put("target", amount);
                p.put("started", Goal.day(now));
                plan = db.insertOrThrow("plans", null, p);
            } else if (action == EDIT) {
                if (amount < 1 || amount > Goal.LIMIT) return old;
                db.execSQL("UPDATE plans SET target=? WHERE id=?", new Object[]{amount,plan});
            }
            if (action == ADD && !old.done()) {
                ContentValues cup = new ContentValues();
                cup.put("plan", plan);
                cup.put("day", Goal.day(now));
                cup.put("time", String.format(Locale.US, "%02d:%02d", now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE)));
                db.insertOrThrow("cups", null, cup);
            } else if (action == UNDO && old.cups > 0) {
                db.execSQL("DELETE FROM cups WHERE id=(SELECT max(id) FROM cups WHERE plan=?)", new Object[]{plan});
            }
            Goal updated = current(db);
            db.setTransactionSuccessful();
            return updated;
        } finally { db.endTransaction(); }
    }

    // The weekly habit spans goals, including a goal completed earlier this week.
    long[] counts(int[] days) {
        long[] out = new long[days.length];
        try (Cursor c=getReadableDatabase().rawQuery("SELECT day,count(*) FROM cups WHERE day BETWEEN ? AND ? GROUP BY day",
                new String[]{String.valueOf(days[0]),String.valueOf(days[days.length-1])})) {
            while (c.moveToNext()) for (int i=0; i<days.length; i++) if (days[i]==c.getInt(0)) out[i]=c.getLong(1);
        }
        return out;
    }
    long total() { return DatabaseUtils.queryNumEntries(getReadableDatabase(), "cups"); }
    long activeDays() {
        return DatabaseUtils.longForQuery(getReadableDatabase(),"SELECT count(DISTINCT day) FROM cups",null);
    }
    Cursor history() {
        return getReadableDatabase().rawQuery("SELECT c.id AS _id,c.day,c.time,c.plan,p.target " +
                "FROM cups c JOIN plans p ON c.plan=p.id ORDER BY c.id DESC", null);
    }
}
