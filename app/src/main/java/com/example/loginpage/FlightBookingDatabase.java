package com.example.loginpage;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class FlightBookingDatabase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "FlightBookings.db";
    private static final int DATABASE_VERSION = 2; // Increment version for schema update

    // Table name
    private static final String TABLE_FLIGHT_BOOKINGS = "flight_bookings";

    // Column names
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_USER_ID = "user_id"; // New column for user association
    private static final String COLUMN_AIRLINE_NAME = "airline_name";
    private static final String COLUMN_FLIGHT_NUMBER = "flight_number";
    private static final String COLUMN_DEPARTURE_TIME = "departure_time";
    private static final String COLUMN_ARRIVAL_TIME = "arrival_time";
    private static final String COLUMN_DURATION = "duration";
    private static final String COLUMN_FROM_CITY = "from_city";
    private static final String COLUMN_TO_CITY = "to_city";
    private static final String COLUMN_CLASS_TYPE = "class_type";
    private static final String COLUMN_PRICE = "price";
    private static final String COLUMN_PASSENGERS = "passengers";
    private static final String COLUMN_DEPARTURE_DATE = "departure_date";
    private static final String COLUMN_BOOKING_DATE = "booking_date";
    private static final String COLUMN_BOOKING_STATUS = "booking_status";

    // Create table query
    private static final String CREATE_TABLE_FLIGHT_BOOKINGS = 
        "CREATE TABLE " + TABLE_FLIGHT_BOOKINGS + " (" +
        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_USER_ID + " TEXT, " +
        COLUMN_AIRLINE_NAME + " TEXT, " +
        COLUMN_FLIGHT_NUMBER + " TEXT, " +
        COLUMN_DEPARTURE_TIME + " TEXT, " +
        COLUMN_ARRIVAL_TIME + " TEXT, " +
        COLUMN_DURATION + " TEXT, " +
        COLUMN_FROM_CITY + " TEXT, " +
        COLUMN_TO_CITY + " TEXT, " +
        COLUMN_CLASS_TYPE + " TEXT, " +
        COLUMN_PRICE + " INTEGER, " +
        COLUMN_PASSENGERS + " INTEGER, " +
        COLUMN_DEPARTURE_DATE + " TEXT, " +
        COLUMN_BOOKING_DATE + " TEXT, " +
        COLUMN_BOOKING_STATUS + " TEXT" +
        ")";

    public FlightBookingDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_FLIGHT_BOOKINGS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Add user_id column to existing table
            db.execSQL("ALTER TABLE " + TABLE_FLIGHT_BOOKINGS + " ADD COLUMN " + COLUMN_USER_ID + " TEXT");
        }
    }

    // Add a new flight booking with user ID
    public long addFlightBooking(FlightBooking booking) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_USER_ID, booking.getUserId());
        values.put(COLUMN_AIRLINE_NAME, booking.getAirlineName());
        values.put(COLUMN_FLIGHT_NUMBER, booking.getFlightNumber());
        values.put(COLUMN_DEPARTURE_TIME, booking.getDepartureTime());
        values.put(COLUMN_ARRIVAL_TIME, booking.getArrivalTime());
        values.put(COLUMN_DURATION, booking.getDuration());
        values.put(COLUMN_FROM_CITY, booking.getFromCity());
        values.put(COLUMN_TO_CITY, booking.getToCity());
        values.put(COLUMN_CLASS_TYPE, booking.getClassType());
        values.put(COLUMN_PRICE, booking.getPrice());
        values.put(COLUMN_PASSENGERS, booking.getPassengers());
        values.put(COLUMN_DEPARTURE_DATE, booking.getDepartureDate());
        values.put(COLUMN_BOOKING_DATE, booking.getBookingDate());
        values.put(COLUMN_BOOKING_STATUS, booking.getBookingStatus());

        long id = db.insert(TABLE_FLIGHT_BOOKINGS, null, values);
        db.close();
        return id;
    }

    // Get all flight bookings for a specific user
    public List<FlightBooking> getFlightBookingsByUserId(String userId) {
        List<FlightBooking> bookings = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_FLIGHT_BOOKINGS + 
                           " WHERE " + COLUMN_USER_ID + " = ? " +
                           " ORDER BY " + COLUMN_BOOKING_DATE + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{userId});

        if (cursor.moveToFirst()) {
            do {
                FlightBooking booking = new FlightBooking();
                booking.setId(cursor.getInt(cursor.getColumnIndex(COLUMN_ID)));
                booking.setUserId(cursor.getString(cursor.getColumnIndex(COLUMN_USER_ID)));
                booking.setAirlineName(cursor.getString(cursor.getColumnIndex(COLUMN_AIRLINE_NAME)));
                booking.setFlightNumber(cursor.getString(cursor.getColumnIndex(COLUMN_FLIGHT_NUMBER)));
                booking.setDepartureTime(cursor.getString(cursor.getColumnIndex(COLUMN_DEPARTURE_TIME)));
                booking.setArrivalTime(cursor.getString(cursor.getColumnIndex(COLUMN_ARRIVAL_TIME)));
                booking.setDuration(cursor.getString(cursor.getColumnIndex(COLUMN_DURATION)));
                booking.setFromCity(cursor.getString(cursor.getColumnIndex(COLUMN_FROM_CITY)));
                booking.setToCity(cursor.getString(cursor.getColumnIndex(COLUMN_TO_CITY)));
                booking.setClassType(cursor.getString(cursor.getColumnIndex(COLUMN_CLASS_TYPE)));
                booking.setPrice(cursor.getInt(cursor.getColumnIndex(COLUMN_PRICE)));
                booking.setPassengers(cursor.getInt(cursor.getColumnIndex(COLUMN_PASSENGERS)));
                booking.setDepartureDate(cursor.getString(cursor.getColumnIndex(COLUMN_DEPARTURE_DATE)));
                booking.setBookingDate(cursor.getString(cursor.getColumnIndex(COLUMN_BOOKING_DATE)));
                booking.setBookingStatus(cursor.getString(cursor.getColumnIndex(COLUMN_BOOKING_STATUS)));

                bookings.add(booking);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return bookings;
    }

    // Get all flight bookings (for backward compatibility)
    public List<FlightBooking> getAllFlightBookings() {
        List<FlightBooking> bookings = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_FLIGHT_BOOKINGS + " ORDER BY " + COLUMN_BOOKING_DATE + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                FlightBooking booking = new FlightBooking();
                booking.setId(cursor.getInt(cursor.getColumnIndex(COLUMN_ID)));
                booking.setUserId(cursor.getString(cursor.getColumnIndex(COLUMN_USER_ID)));
                booking.setAirlineName(cursor.getString(cursor.getColumnIndex(COLUMN_AIRLINE_NAME)));
                booking.setFlightNumber(cursor.getString(cursor.getColumnIndex(COLUMN_FLIGHT_NUMBER)));
                booking.setDepartureTime(cursor.getString(cursor.getColumnIndex(COLUMN_DEPARTURE_TIME)));
                booking.setArrivalTime(cursor.getString(cursor.getColumnIndex(COLUMN_ARRIVAL_TIME)));
                booking.setDuration(cursor.getString(cursor.getColumnIndex(COLUMN_DURATION)));
                booking.setFromCity(cursor.getString(cursor.getColumnIndex(COLUMN_FROM_CITY)));
                booking.setToCity(cursor.getString(cursor.getColumnIndex(COLUMN_TO_CITY)));
                booking.setClassType(cursor.getString(cursor.getColumnIndex(COLUMN_CLASS_TYPE)));
                booking.setPrice(cursor.getInt(cursor.getColumnIndex(COLUMN_PRICE)));
                booking.setPassengers(cursor.getInt(cursor.getColumnIndex(COLUMN_PASSENGERS)));
                booking.setDepartureDate(cursor.getString(cursor.getColumnIndex(COLUMN_DEPARTURE_DATE)));
                booking.setBookingDate(cursor.getString(cursor.getColumnIndex(COLUMN_BOOKING_DATE)));
                booking.setBookingStatus(cursor.getString(cursor.getColumnIndex(COLUMN_BOOKING_STATUS)));

                bookings.add(booking);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return bookings;
    }

    // Delete a flight booking
    public void deleteFlightBooking(int bookingId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_FLIGHT_BOOKINGS, COLUMN_ID + " = ?", new String[]{String.valueOf(bookingId)});
        db.close();
    }

    // Update booking status
    public void updateBookingStatus(int bookingId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_BOOKING_STATUS, status);
        db.update(TABLE_FLIGHT_BOOKINGS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(bookingId)});
        db.close();
    }
} 