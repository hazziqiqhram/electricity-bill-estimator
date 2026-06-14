package com.example.electricitybillestimator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ElectricityBill.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_BILLS = "bills";

    public static final String COLUMN_ID = "id";
    public static final String COLUMN_MONTH = "month";
    public static final String COLUMN_UNIT = "unit";
    public static final String COLUMN_REBATE = "rebate";
    public static final String COLUMN_TOTAL_CHARGE = "total_charge";
    public static final String COLUMN_FINAL_COST = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {

        String createTable = "CREATE TABLE " + TABLE_BILLS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_MONTH + " TEXT, "
                + COLUMN_UNIT + " REAL, "
                + COLUMN_REBATE + " INTEGER, "
                + COLUMN_TOTAL_CHARGE + " REAL, "
                + COLUMN_FINAL_COST + " REAL)";

        database.execSQL(createTable);
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase database,
            int oldVersion,
            int newVersion
    ) {
        database.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(database);
    }

    public boolean insertBill(
            String month,
            double unit,
            int rebate,
            double totalCharge,
            double finalCost
    ) {

        SQLiteDatabase database = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COLUMN_MONTH, month);
        values.put(COLUMN_UNIT, unit);
        values.put(COLUMN_REBATE, rebate);
        values.put(COLUMN_TOTAL_CHARGE, totalCharge);
        values.put(COLUMN_FINAL_COST, finalCost);

        long result = database.insert(
                TABLE_BILLS,
                null,
                values
        );

        database.close();

        return result != -1;
    }

    public Cursor getAllBills() {

        SQLiteDatabase database = this.getReadableDatabase();

        return database.rawQuery(
                "SELECT * FROM " + TABLE_BILLS
                        + " ORDER BY " + COLUMN_ID + " DESC",
                null
        );
    }

    public Cursor getBillById(int id) {

        SQLiteDatabase database = this.getReadableDatabase();

        return database.rawQuery(
                "SELECT * FROM " + TABLE_BILLS
                        + " WHERE " + COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    public boolean updateBill(
            int id,
            String month,
            double unit,
            int rebate,
            double totalCharge,
            double finalCost
    ) {

        SQLiteDatabase database = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COLUMN_MONTH, month);
        values.put(COLUMN_UNIT, unit);
        values.put(COLUMN_REBATE, rebate);
        values.put(COLUMN_TOTAL_CHARGE, totalCharge);
        values.put(COLUMN_FINAL_COST, finalCost);

        int result = database.update(
                TABLE_BILLS,
                values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        database.close();

        return result > 0;
    }

    public boolean deleteBill(int id) {

        SQLiteDatabase database = this.getWritableDatabase();

        int result = database.delete(
                TABLE_BILLS,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        database.close();

        return result > 0;
    }
}