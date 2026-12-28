package ai.antigem.debug;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Cross-process event log for the debug engine-process probe. */
final class EngineProbeDb extends SQLiteOpenHelper {
    private static final String NAME = "engine_probe.db";
    private static final int VERSION = 1;

    EngineProbeDb(Context context) {
        super(context, NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE events (id INTEGER PRIMARY KEY AUTOINCREMENT, ts INTEGER NOT NULL, kind TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}

    long record(String kind) {
        ContentValues values = new ContentValues();
        values.put("ts", System.currentTimeMillis());
        values.put("kind", kind);
        return getWritableDatabase().insert("events", null, values);
    }

    long count(String kind) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM events WHERE kind = ?", new String[]{kind})) {
            return c.moveToFirst() ? c.getLong(0) : 0L;
        }
    }

    long countAll() {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM events", null)) {
            return c.moveToFirst() ? c.getLong(0) : 0L;
        }
    }
}
