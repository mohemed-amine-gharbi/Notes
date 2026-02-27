package com.example.notes;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "notes.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_NOTES = "notes";
    public static final String TABLE_TRASH = "trash";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_HEADING = "heading";
    public static final String COLUMN_DETAILS = "details";
    public static final String COLUMN_DELETED_TIME = "deleted_time";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_NOTES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_HEADING + " TEXT, " +
                    COLUMN_DETAILS + " TEXT);";

    private static final String TABLE_TRASH_CREATE =
            "CREATE TABLE " + TABLE_TRASH + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_HEADING + " TEXT, " +
                    COLUMN_DETAILS + " TEXT, " +
                    COLUMN_DELETED_TIME + " DATETIME DEFAULT CURRENT_TIMESTAMP);";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
        db.execSQL(TABLE_TRASH_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL(TABLE_TRASH_CREATE);
        }
    }

    public long insertNote(String heading, String details) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HEADING, heading);
        values.put(COLUMN_DETAILS, details);

        long newRowId = -1;
        try {
            newRowId = db.insert(TABLE_NOTES, null, values);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            db.close();
        }

        return newRowId;
    }

    public boolean updateNote(long noteId, String heading, String details) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HEADING, heading);
        values.put(COLUMN_DETAILS, details);

        int rowsAffected = 0;
        try {
            rowsAffected = db.update(TABLE_NOTES, values, COLUMN_ID + " = ?", new String[]{String.valueOf(noteId)});
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            db.close();
        }

        return rowsAffected > 0;
    }

    public List<Note> getAllNotes() {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_NOTES, null, null, null, null, null, null);

            if (cursor.moveToFirst()) {
                do {
                    @SuppressLint("Range") long id = cursor.getLong(cursor.getColumnIndex(COLUMN_ID));
                    @SuppressLint("Range") String heading = cursor.getString(cursor.getColumnIndex(COLUMN_HEADING));
                    @SuppressLint("Range") String details = cursor.getString(cursor.getColumnIndex(COLUMN_DETAILS));

                    Note note = new Note();
                    note.setId(id);
                    note.setHeading(heading);
                    note.setDetails(details);
                    notes.add(note);
                } while (cursor.moveToNext());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }

        return notes;
    }

    public Note getNoteById(long noteId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Note note = null;
        Cursor cursor = null;

        try {
            cursor = db.query(TABLE_NOTES, null, COLUMN_ID + " = ?",
                    new String[]{String.valueOf(noteId)}, null, null, null);

            if (cursor.moveToFirst()) {
                @SuppressLint("Range") long id = cursor.getLong(cursor.getColumnIndex(COLUMN_ID));
                @SuppressLint("Range") String heading = cursor.getString(cursor.getColumnIndex(COLUMN_HEADING));
                @SuppressLint("Range") String details = cursor.getString(cursor.getColumnIndex(COLUMN_DETAILS));

                note = new Note();
                note.setId(id);
                note.setHeading(heading);
                note.setDetails(details);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }

        return note;
    }

    public void deleteNoteById(long noteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_NOTES, COLUMN_ID + " = ?", new String[]{String.valueOf(noteId)});
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            db.close();
        }
    }

    public boolean moveNoteToTrash(long noteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            Note note = getNoteById(noteId);
            if (note == null) return false;

            ContentValues values = new ContentValues();
            values.put(COLUMN_HEADING, note.getHeading());
            values.put(COLUMN_DETAILS, note.getDetails());

            long trashId = db.insert(TABLE_TRASH, null, values);
            if (trashId == -1) return false;

            return db.delete(TABLE_NOTES, COLUMN_ID + " = ?", new String[]{String.valueOf(noteId)}) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }

    public List<Note> getTrashedNotes() {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.query(TABLE_TRASH, null, null, null, null, null, COLUMN_DELETED_TIME + " DESC");

            if (cursor.moveToFirst()) {
                do {
                    @SuppressLint("Range") long id = cursor.getLong(cursor.getColumnIndex(COLUMN_ID));
                    @SuppressLint("Range") String heading = cursor.getString(cursor.getColumnIndex(COLUMN_HEADING));
                    @SuppressLint("Range") String details = cursor.getString(cursor.getColumnIndex(COLUMN_DETAILS));

                    Note note = new Note();
                    note.setId(id);
                    note.setHeading(heading);
                    note.setDetails(details);

                    notes.add(note);
                } while (cursor.moveToNext());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }

        return notes;
    }

    public boolean restoreFromTrash(long trashId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            Note note = getTrashedNoteById(trashId);
            if (note == null) return false;

            ContentValues values = new ContentValues();
            values.put(COLUMN_HEADING, note.getHeading());
            values.put(COLUMN_DETAILS, note.getDetails());

            long newId = db.insert(TABLE_NOTES, null, values);
            if (newId == -1) return false;

            return db.delete(TABLE_TRASH, COLUMN_ID + " = ?", new String[]{String.valueOf(trashId)}) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }

    public boolean permanentlyDeleteFromTrash(long trashId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            return db.delete(TABLE_TRASH, COLUMN_ID + " = ?", new String[]{String.valueOf(trashId)}) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }

    public boolean emptyTrash() {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_TRASH, null, null);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }

    private Note getTrashedNoteById(long trashId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Note note = null;
        Cursor cursor = null;

        try {
            cursor = db.query(TABLE_TRASH, null, COLUMN_ID + " = ?",
                    new String[]{String.valueOf(trashId)}, null, null, null);

            if (cursor.moveToFirst()) {
                @SuppressLint("Range") long id = cursor.getLong(cursor.getColumnIndex(COLUMN_ID));
                @SuppressLint("Range") String heading = cursor.getString(cursor.getColumnIndex(COLUMN_HEADING));
                @SuppressLint("Range") String details = cursor.getString(cursor.getColumnIndex(COLUMN_DETAILS));

                note = new Note();
                note.setId(id);
                note.setHeading(heading);
                note.setDetails(details);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }

        return note;
    }
}
