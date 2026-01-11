package com.farukbasarturan.medicinereminder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "SaglikDB";
    private static final int DATABASE_VERSION = 3;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE ilaclar (id INTEGER PRIMARY KEY AUTOINCREMENT, ad TEXT, dozaj TEXT, saat TEXT, stok INTEGER, ilkStok INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS ilaclar");
        onCreate(db);
    }

    public void ilacEkle(String ad, String dozaj, String saat, int stok) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("ad", ad); v.put("dozaj", dozaj); v.put("saat", saat); v.put("stok", stok); v.put("ilkStok", stok);
        db.insert("ilaclar", null, v);
        db.close();
    }

    // YENİ EKLENEN GÜNCELLEME METODU
    public void ilacGuncelle(int id, String ad, String saat, int stok) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("ad", ad);
        v.put("saat", saat);
        v.put("stok", stok);
        v.put("ilkStok", stok);
        db.update("ilaclar", v, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void stokDusur(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE ilaclar SET stok = stok - 1 WHERE id = ? AND stok > 0", new Object[]{id});
        db.close();
    }

    public void ilacSil(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("ilaclar", "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public List<Ilac> tumIlaclariGetir() {
        List<Ilac> liste = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM ilaclar", null);
        if (c.moveToFirst()) {
            do {
                liste.add(new Ilac(c.getInt(0), c.getString(1), c.getString(2), c.getString(3), c.getInt(4), c.getInt(5)));
            } while (c.moveToNext());
        }
        c.close(); db.close();
        return liste;
    }
}