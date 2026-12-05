package fr.fraisdep.suivi;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONObject;

/** Base SQLite privée de l'application (fraisdep.db) : dossiers d'avances de frais, méta. */
public class DbHelper extends SQLiteOpenHelper {

    public DbHelper(Context c) {
        super(c, "fraisdep.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE frais(" +
                "id TEXT PRIMARY KEY, item_date TEXT NOT NULL, label TEXT NOT NULL, " +
                "advanced REAL NOT NULL DEFAULT 0, declared REAL NOT NULL DEFAULT 0, refunded REAL NOT NULL DEFAULT 0, " +
                "status TEXT NOT NULL, service TEXT, decl_date TEXT, note TEXT)");
        db.execSQL("CREATE TABLE meta(key TEXT PRIMARY KEY, value TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) { }

    /** Retourne toutes les données au format JSON attendu par l'interface. */
    public String loadJson() throws Exception {
        SQLiteDatabase db = getReadableDatabase();
        JSONObject root = new JSONObject();
        JSONArray items = new JSONArray();
        try (Cursor c = db.rawQuery("SELECT id,item_date,label,advanced,declared,refunded,status,service,decl_date,note FROM frais ORDER BY item_date DESC", null)) {
            while (c.moveToNext()) {
                JSONObject o = new JSONObject();
                o.put("id", c.getString(0));
                o.put("date", c.getString(1));
                o.put("label", c.getString(2));
                o.put("advanced", c.getDouble(3));
                o.put("declared", c.getDouble(4));
                o.put("refunded", c.getDouble(5));
                o.put("status", c.getString(6));
                o.put("service", c.isNull(7) ? "" : c.getString(7));
                o.put("declDate", c.isNull(8) ? "" : c.getString(8));
                o.put("note", c.isNull(9) ? "" : c.getString(9));
                items.put(o);
            }
        }
        root.put("items", items);
        try (Cursor m = db.rawQuery("SELECT value FROM meta WHERE key='lastBackup'", null)) {
            if (m.moveToFirst() && !m.isNull(0)) root.put("lastBackup", m.getString(0));
        }
        return root.toString();
    }

    /** Enregistre l'état complet dans une transaction (tout ou rien). */
    public void saveJson(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONArray items = root.getJSONArray("items");
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("frais", null, null);
            for (int i = 0; i < items.length(); i++) {
                JSONObject o = items.getJSONObject(i);
                ContentValues cv = new ContentValues();
                cv.put("id", o.getString("id"));
                cv.put("item_date", o.getString("date"));
                cv.put("label", o.getString("label"));
                cv.put("advanced", o.optDouble("advanced", 0));
                cv.put("declared", o.optDouble("declared", 0));
                cv.put("refunded", o.optDouble("refunded", 0));
                cv.put("status", o.optString("status", "Payé"));
                cv.put("service", o.optString("service", ""));
                cv.put("decl_date", o.optString("declDate", ""));
                cv.put("note", o.optString("note", ""));
                db.insertOrThrow("frais", null, cv);
            }
            ContentValues mv = new ContentValues();
            mv.put("key", "lastBackup");
            mv.put("value", root.optString("lastBackup", ""));
            db.insertWithOnConflict("meta", null, mv, SQLiteDatabase.CONFLICT_REPLACE);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
