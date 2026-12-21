package com.example.android_lab_class;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler extends SQLiteOpenHelper {

    private static final int DB_VER = 1;
    private static final String DB_TITLE = "contactsManager";
    private static final String TBL_CONTACTS = "contacts";
    
    private static final String COL_REC_ID = "id";
    private static final String COL_REC_NAME = "name";
    private static final String COL_REC_PHONE = "phone_number";

    public DatabaseHandler(Context context) {
        super(context, DB_TITLE, null, DB_VER);
    }

    @Override
    public void onCreate(SQLiteDatabase sqliteDb) {
        String queryCreate = "CREATE TABLE " + TBL_CONTACTS + " ("
                + COL_REC_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_REC_NAME + " TEXT,"
                + COL_REC_PHONE + " TEXT)";
        sqliteDb.execSQL(queryCreate);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqliteDb, int oldVersion, int newVersion) {
        sqliteDb.execSQL("DROP TABLE IF EXISTS " + TBL_CONTACTS);
        onCreate(sqliteDb);
    }

    public void addContact(Contact contactObj) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues cv = new ContentValues();
            cv.put(COL_REC_NAME, contactObj.getName());
            cv.put(COL_REC_PHONE, contactObj.getPhoneNumber());

            db.insert(TBL_CONTACTS, null, cv);
        } finally {
            db.close();
        }
    }

    public Contact getContact(int recordId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Contact foundRecord = null;

        Cursor cur = db.query(
                TBL_CONTACTS,
                new String[]{COL_REC_ID, COL_REC_NAME, COL_REC_PHONE},
                COL_REC_ID + "=?",
                new String[]{String.valueOf(recordId)},
                null, null, null, null
        );

        if (cur != null) {
            if (cur.moveToFirst()) {
                int extractedId = cur.getInt(cur.getColumnIndexOrThrow(COL_REC_ID));
                String extractedName = cur.getString(cur.getColumnIndexOrThrow(COL_REC_NAME));
                String extractedPhone = cur.getString(cur.getColumnIndexOrThrow(COL_REC_PHONE));
                foundRecord = new Contact(extractedId, extractedName, extractedPhone);
            }
            cur.close();
        }
        db.close();
        return foundRecord;
    }

    public List<Contact> getAllContacts() {
        List<Contact> contactList = new ArrayList<>();
        String fetchSql = "SELECT * FROM " + TBL_CONTACTS;

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(fetchSql, null);

        try {
            if (cursor.moveToFirst()) {
                do {
                    Contact item = new Contact();
                    item.setID(cursor.getInt(cursor.getColumnIndexOrThrow(COL_REC_ID)));
                    item.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_REC_NAME)));
                    item.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(COL_REC_PHONE)));
                    contactList.add(item);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            db.close();
        }
        return contactList;
    }

    public int updateContact(Contact contactObj) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsCount;
        try {
            ContentValues values = new ContentValues();
            values.put(COL_REC_NAME, contactObj.getName());
            values.put(COL_REC_PHONE, contactObj.getPhoneNumber());

            rowsCount = db.update(
                    TBL_CONTACTS,
                    values,
                    COL_REC_ID + " = ?",
                    new String[]{String.valueOf(contactObj.getID())}
            );
        } finally {
            db.close();
        }
        return rowsCount;
    }

    public int updatedata(String idKey, String nameVal, String phoneVal) {
        SQLiteDatabase db = this.getWritableDatabase();
        int affected;
        try {
            ContentValues values = new ContentValues();
            values.put(COL_REC_NAME, nameVal);
            values.put(COL_REC_PHONE, phoneVal);

            affected = db.update(
                    TBL_CONTACTS,
                    values,
                    COL_REC_ID + " = ?",
                    new String[]{idKey}
            );
        } finally {
            db.close();
        }
        return affected;
    }

    public void deleteContact(Contact contactObj) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(
                    TBL_CONTACTS,
                    COL_REC_ID + " = ?",
                    new String[]{String.valueOf(contactObj.getID())}
            );
        } finally {
            db.close();
        }
    }

    public void deletedata(String keyId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(
                    TBL_CONTACTS,
                    COL_REC_ID + " = ?",
                    new String[]{keyId}
            );
        } finally {
            db.close();
        }
    }

    public int getContactsCount() {
        String countSql = "SELECT COUNT(*) FROM " + TBL_CONTACTS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countSql, null);
        int total = 0;
        try {
            if (cursor != null && cursor.moveToFirst()) {
                total = cursor.getInt(0);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return total;
    }
}
