package com.example.libraryapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "library.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_BOOKS = "books";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COL_AUTHOR = "author";
    public static final String COL_YEAR = "year";
    public static final String COL_AVAILABLE = "available";


    public static final String TABLE_REQUESTS = "requests";
    public static final String COLUMN_REQ_ID = "req_id";
    public static final String COLUMN_REQ_TITLE = "req_title";
    public static final String COLUMN_REQ_AUTHOR = "req_author";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createBooksTable = "CREATE TABLE " + TABLE_BOOKS + "(" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_TITLE + " TEXT," +
                COL_AUTHOR + " TEXT," +
                COL_YEAR + " INTEGER," +
                COL_AVAILABLE + " INTEGER DEFAULT 1)";
        db.execSQL(createBooksTable);

        String createRequestsTable = "CREATE TABLE " + TABLE_REQUESTS + "(" +
                COLUMN_REQ_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_REQ_TITLE + " TEXT," +
                COLUMN_REQ_AUTHOR + " TEXT)";
        db.execSQL(createRequestsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REQUESTS);
        onCreate(db);
    }

    public void addBook(Book book) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_TITLE, book.getTitle());
        values.put(COL_AUTHOR, book.getAuthor());
        values.put(COL_YEAR, book.getYear());
        values.put(COL_AVAILABLE, 1);

        db.insert(TABLE_BOOKS, null, values);
        db.close();
    }


    public ArrayList<Book> getAllBooks() {
        ArrayList<Book> bookList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BOOKS, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                String author = cursor.getString(cursor.getColumnIndexOrThrow(COL_AUTHOR));
                int year = cursor.getInt(cursor.getColumnIndexOrThrow(COL_YEAR));
                int available = cursor.getInt(cursor.getColumnIndexOrThrow(COL_AVAILABLE));

                Book book = new Book(id, title, author, year, available);
                bookList.add(book);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return bookList;
    }


    public void updateBookStatus(int id, int status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_AVAILABLE, status);

        db.update(TABLE_BOOKS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }


    public void deleteBook(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BOOKS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void addRequest(String title, String author) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_REQ_TITLE, title);
        values.put(COLUMN_REQ_AUTHOR, author);

        db.insert(TABLE_REQUESTS, null, values);
        db.close();
    }

    public ArrayList<Book> getAllRequests() {
        ArrayList<Book> requestList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_REQUESTS, null);

        if (cursor.moveToFirst()) {
            do {
                int reqId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REQ_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REQ_TITLE));
                String author = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REQ_AUTHOR));
                

                Book requestedBook = new Book(title, author, 0); 
                requestedBook.setId(reqId);
                requestList.add(requestedBook);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return requestList;
    }

    public void deleteRequest(int reqId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_REQUESTS, COLUMN_REQ_ID + " = ?", new String[]{String.valueOf(reqId)});
        db.close();
    }
    

    public void updateBook(int id, String title, String author, int year) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TITLE, title);
        cv.put(COL_AUTHOR, author);
        cv.put(COL_YEAR, year);
        db.update(TABLE_BOOKS, cv, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}
