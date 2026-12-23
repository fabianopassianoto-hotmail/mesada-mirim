package br.com.mesadamirim;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/** Local-only storage and cycle rules. Money is always stored as integer centavos. */
public final class MesadaDb extends SQLiteOpenHelper {
    public static final String DB_NAME = "mesada_mirim.db";
    public static final int DB_VERSION = 1;
    private final Context context;

    public MesadaDb(Context context) { super(context, DB_NAME, null, DB_VERSION); this.context = context; }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE settings(id INTEGER PRIMARY KEY CHECK(id=1), nickname TEXT NOT NULL DEFAULT '', cap INTEGER NOT NULL DEFAULT 0, cycle_type TEXT NOT NULL DEFAULT 'WEEKLY', week_start INTEGER NOT NULL DEFAULT 1)");
        db.execSQL("CREATE TABLE tasks(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, emoji TEXT NOT NULL, cents INTEGER NOT NULL, schedule TEXT NOT NULL, day_value INTEGER NOT NULL DEFAULT 0, active INTEGER NOT NULL DEFAULT 1)");
        db.execSQL("CREATE TABLE cycles(id INTEGER PRIMARY KEY AUTOINCREMENT, start_date TEXT NOT NULL, end_date TEXT NOT NULL, total_cents INTEGER NOT NULL DEFAULT 0, status TEXT NOT NULL)");
        db.execSQL("CREATE TABLE occurrences(id INTEGER PRIMARY KEY AUTOINCREMENT, cycle_id INTEGER NOT NULL REFERENCES cycles(id), task_id INTEGER NOT NULL REFERENCES tasks(id), due_date TEXT NOT NULL, name_snapshot TEXT NOT NULL, emoji_snapshot TEXT NOT NULL, cents INTEGER NOT NULL, done INTEGER NOT NULL DEFAULT 0, UNIQUE(cycle_id, task_id, due_date))");
        db.execSQL("INSERT INTO settings(id) VALUES(1)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }

    public boolean configured() { return cap() > 0; }
    public long cap() { try (Cursor c = getReadableDatabase().rawQuery("SELECT cap FROM settings WHERE id=1", null)) { return c.moveToFirst() ? c.getLong(0) : 0; } }
    public String nickname() { try (Cursor c = getReadableDatabase().rawQuery("SELECT nickname FROM settings WHERE id=1", null)) { return c.moveToFirst() ? c.getString(0) : ""; } }
    public String cycleType() { try (Cursor c = getReadableDatabase().rawQuery("SELECT cycle_type FROM settings WHERE id=1", null)) { return c.moveToFirst() ? c.getString(0) : "WEEKLY"; } }
    public int weekStart() { try (Cursor c = getReadableDatabase().rawQuery("SELECT week_start FROM settings WHERE id=1", null)) { return c.moveToFirst() ? c.getInt(0) : 1; } }

    public void saveSettings(String nickname, long cap, String type, int weekStart) {
        ContentValues v = new ContentValues(); v.put("nickname", nickname); v.put("cap", cap); v.put("cycle_type", type); v.put("week_start", weekStart);
        getWritableDatabase().update("settings", v, "id=1", null);
    }

    public static class Task {
        public long id; public String name, emoji, schedule; public long cents; public int day; public boolean active;
        Task(long id, String n, String e, long c, String s, int d, boolean a) { this.id=id; name=n; emoji=e; cents=c; schedule=s; day=d; active=a; }
        public String cadenceLabel() { if (schedule.equals("DAILY")) return "Todos os dias"; if (schedule.equals("WEEKDAYS")) return "Dias selecionados"; if (schedule.equals("WEEKLY")) return "Semanal"; return "Uma vez"; }
    }
    public List<Task> tasks(boolean activeOnly) {
        ArrayList<Task> out = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT id,name,emoji,cents,schedule,day_value,active FROM tasks " + (activeOnly ? "WHERE active=1 " : "") + "ORDER BY name", null)) {
            while (c.moveToNext()) out.add(new Task(c.getLong(0), c.getString(1), c.getString(2), c.getLong(3), c.getString(4), c.getInt(5), c.getInt(6)==1));
        } return out;
    }

    public long prospectiveMaximum(Task candidate, long editingId) {
        String[] dates=currentDates(); if(dates==null) return 0;
        LocalDate today=LocalDate.now(), end=LocalDate.parse(dates[1]); long total=0;
        try(Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(cents),0) FROM occurrences WHERE cycle_id=? AND done=1",new String[]{String.valueOf(currentCycleId())})) { if(c.moveToFirst()) total=c.getLong(0); }
        try(Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(cents),0) FROM occurrences WHERE cycle_id=? AND done=0 AND due_date>=? AND task_id!=?",new String[]{String.valueOf(currentCycleId()),today.toString(),String.valueOf(editingId)})) { if(c.moveToFirst()) total+=c.getLong(0); }
        if(candidate!=null) {
            LocalDate firstFuture=today.plusDays(1);
            if(!firstFuture.isAfter(end)) total+=candidate.cents*count(candidate,firstFuture,end);
            if(editingId==0 && matches(candidate,today)) total+=candidate.cents;
            else if(editingId!=0 && matches(candidate,today)) {
                try(Cursor c=getReadableDatabase().rawQuery("SELECT done FROM occurrences WHERE cycle_id=? AND task_id=? AND due_date=?",new String[]{String.valueOf(currentCycleId()),String.valueOf(editingId),today.toString()})) {
                    if(!c.moveToFirst() || c.getInt(0)==0) total+=candidate.cents;
                }
            }
        }
        return total;
    }

    public long saveTask(Task t, LocalDate today, LocalDate end) {
        SQLiteDatabase db = getWritableDatabase(); db.beginTransaction();
        try {
            ContentValues v = new ContentValues(); v.put("name", t.name); v.put("emoji", t.emoji); v.put("cents", t.cents); v.put("schedule", t.schedule); v.put("day_value", t.day); v.put("active", 1);
            long id = t.id == 0 ? db.insert("tasks", null, v) : t.id;
            if (t.id != 0) db.update("tasks", v, "id=?", new String[]{String.valueOf(id)});
            try (Cursor cycles = db.rawQuery("SELECT id FROM cycles WHERE status='OPEN' ORDER BY id DESC LIMIT 1", null)) {
                if (cycles.moveToFirst()) {
                    long cycleId=cycles.getLong(0);
                    if (t.id != 0) db.delete("occurrences", "cycle_id=? AND task_id=? AND due_date>=? AND done=0", new String[]{String.valueOf(cycleId),String.valueOf(id),today.toString()});
                    insertOccurrences(db, cycleId, new Task(id,t.name,t.emoji,t.cents,t.schedule,t.day,true), today, end);
                }
            }
            db.setTransactionSuccessful(); return id;
        } finally { db.endTransaction(); }
    }

    public void deactivateTask(long id, LocalDate today) {
        SQLiteDatabase db=getWritableDatabase(); ContentValues v=new ContentValues(); v.put("active",0); db.update("tasks",v,"id=?",new String[]{String.valueOf(id)});
        try (Cursor c=db.rawQuery("SELECT id FROM cycles WHERE status='OPEN' ORDER BY id DESC LIMIT 1",null)) { if(c.moveToFirst()) db.delete("occurrences","cycle_id=? AND task_id=? AND due_date>=? AND done=0",new String[]{String.valueOf(c.getLong(0)),String.valueOf(id),today.toString()}); }
    }

    public long currentCycleId() { try(Cursor c=getReadableDatabase().rawQuery("SELECT id FROM cycles WHERE status='OPEN' ORDER BY id DESC LIMIT 1",null)) { return c.moveToFirst()?c.getLong(0):0; } }
    public String[] currentDates() { try(Cursor c=getReadableDatabase().rawQuery("SELECT start_date,end_date FROM cycles WHERE status='OPEN' ORDER BY id DESC LIMIT 1",null)) { return c.moveToFirst()?new String[]{c.getString(0),c.getString(1)}:null; } }
    public void ensureCycles(LocalDate today) {
        SQLiteDatabase db=getWritableDatabase();
        String[] d=currentDates();
        if(d==null) { LocalDate start = cycleType().equals("MONTHLY") ? today.withDayOfMonth(1) : today.with(TemporalAdjusters.previousOrSame(DayOfWeek.of(weekStart()))); createCycle(start); d=currentDates(); }
        while(d!=null && today.isAfter(LocalDate.parse(d[1]))) {
            long cid=currentCycleId(); long total=0;
            try(Cursor c=db.rawQuery("SELECT COALESCE(SUM(cents),0) FROM occurrences WHERE cycle_id=? AND done=1",new String[]{String.valueOf(cid)})) { if(c.moveToFirst()) total=c.getLong(0); }
            ContentValues v=new ContentValues(); v.put("total_cents",total); v.put("status","PENDING"); db.update("cycles",v,"id=?",new String[]{String.valueOf(cid)});
            LocalDate next=LocalDate.parse(d[1]).plusDays(1); createCycle(next); d=currentDates();
        }
        if(d!=null) {
            try(Cursor c=db.rawQuery("SELECT COUNT(*) FROM occurrences WHERE cycle_id=?",new String[]{String.valueOf(currentCycleId())})) { if(c.moveToFirst() && c.getInt(0)==0) generateCurrent(); }
        }
    }
    private void createCycle(LocalDate start) {
        if(cycleType().equals("WEEKLY")) start=start.with(TemporalAdjusters.nextOrSame(DayOfWeek.of(weekStart())));
        LocalDate end=cycleType().equals("MONTHLY")?start.withDayOfMonth(start.lengthOfMonth()):start.plusDays(6);
        ContentValues v=new ContentValues(); v.put("start_date",start.toString()); v.put("end_date",end.toString()); v.put("status","OPEN"); long id=getWritableDatabase().insert("cycles",null,v);
        insertAll(id,start,end);
    }
    private void generateCurrent() { String[] d=currentDates(); if(d!=null) insertAll(currentCycleId(),LocalDate.parse(d[0]),LocalDate.parse(d[1])); }
    private void insertAll(long cid, LocalDate start, LocalDate end) { for(Task t:tasks(true)) insertOccurrences(getWritableDatabase(),cid,t,start,end); }
    private void insertOccurrences(SQLiteDatabase db,long cid,Task t,LocalDate start,LocalDate end) {
        LocalDate from=start.isAfter(LocalDate.now())?start:LocalDate.now();
        for(LocalDate date=from; !date.isAfter(end); date=date.plusDays(1)) if(matches(t,date)) {
            ContentValues v=new ContentValues(); v.put("cycle_id",cid); v.put("task_id",t.id); v.put("due_date",date.toString()); v.put("name_snapshot",t.name); v.put("emoji_snapshot",t.emoji); v.put("cents",t.cents); db.insertWithOnConflict("occurrences",null,v,SQLiteDatabase.CONFLICT_IGNORE);
        }
    }
    public static boolean matches(Task t,LocalDate date) { if(t.schedule.equals("DAILY")) return true; if(t.schedule.equals("WEEKDAYS")) return (t.day & (1 << (date.getDayOfWeek().getValue()-1)))!=0; if(t.schedule.equals("WEEKLY")) return date.getDayOfWeek().getValue()==t.day; return date.toEpochDay()==t.day; }
    public static int count(Task t,LocalDate start,LocalDate end) { int n=0; for(LocalDate d=start;!d.isAfter(end);d=d.plusDays(1)) if(matches(t,d)) n++; return n; }

    public static class Occurrence { public long id,cents; public String name,emoji; public boolean done; Occurrence(long i,String n,String e,long c,boolean d){id=i;name=n;emoji=e;cents=c;done=d;} }
    public List<Occurrence> today() {
        ArrayList<Occurrence> out=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,name_snapshot,emoji_snapshot,cents,done FROM occurrences WHERE cycle_id=? AND due_date=? ORDER BY done,name_snapshot",new String[]{String.valueOf(currentCycleId()),LocalDate.now().toString()})) { while(c.moveToNext()) out.add(new Occurrence(c.getLong(0),c.getString(1),c.getString(2),c.getLong(3),c.getInt(4)==1)); }
        return out;
    }
    public void mark(long id,boolean done) { ContentValues v=new ContentValues();v.put("done",done?1:0);getWritableDatabase().update("occurrences",v,"id=? AND cycle_id=?",new String[]{String.valueOf(id),String.valueOf(currentCycleId())}); }
    public long earned() { try(Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(cents),0) FROM occurrences WHERE cycle_id=? AND done=1",new String[]{String.valueOf(currentCycleId())})) { return c.moveToFirst()?c.getLong(0):0; } }
    public long allocated() { try(Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(cents),0) FROM occurrences WHERE cycle_id=?",new String[]{String.valueOf(currentCycleId())})) { return c.moveToFirst()?c.getLong(0):0; } }
    public List<String> history() { ArrayList<String> out=new ArrayList<>(); try(Cursor c=getReadableDatabase().rawQuery("SELECT start_date,end_date,total_cents,status FROM cycles WHERE status!='OPEN' ORDER BY id DESC",null)) { while(c.moveToNext()) out.add(c.getString(0)+" a "+c.getString(1)+"  •  "+money(c.getLong(2))+"  •  "+(c.getString(3).equals("PAID")?"Pago":"Pendente")); } return out; }
    public void setPaid(long id,boolean paid) { ContentValues v=new ContentValues();v.put("status",paid?"PAID":"PENDING");getWritableDatabase().update("cycles",v,"id=? AND status!='OPEN'",new String[]{String.valueOf(id)}); }
    public List<Long> historyIds() { ArrayList<Long> out=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT id FROM cycles WHERE status!='OPEN' ORDER BY id DESC",null)){while(c.moveToNext())out.add(c.getLong(0));}return out;}
    public static String money(long cents) { return String.format(java.util.Locale.forLanguageTag("pt-BR"),"R$ %,.2f",cents/100.0); }
}
