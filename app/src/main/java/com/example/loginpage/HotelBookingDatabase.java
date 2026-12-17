package com.example.loginpage;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class HotelBookingDatabase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "HotelBookings.db";
    private static final int DATABASE_VERSION = 2; // Increment version for schema update

    // Table name
    private static final String TABLE_HOTEL_BOOKINGS = "hotel_bookings";

    // Column names
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_USER_ID = "user_id"; // New column for user association
    private static final String COLUMN_HOTEL_NAME = "hotel_name";
    private static final String COLUMN_LOCATION = "location";
    private static final String COLUMN_CHECK_IN_DATE = "check_in_date";
    private static final String COLUMN_CHECK_OUT_DATE = "check_out_date";
    private static final String COLUMN_ROOM_TYPE = "room_type";
    private static final String COLUMN_GUESTS = "guests";
    private static final String COLUMN_RATING = "rating";
    private static final String COLUMN_PRICE = "price";
    private static final String COLUMN_BOOKING_DATE = "booking_date";
    private static final String COLUMN_BOOKING_STATUS = "booking_status";

    // Create table query
    private static final String CREATE_TABLE_HOTEL_BOOKINGS = 
        "CREATE TABLE " + TABLE_HOTEL_BOOKINGS + " (" +
        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_USER_ID + " TEXT, " +
        COLUMN_HOTEL_NAME + " TEXT, " +
        COLUMN_LOCATION + " TEXT, " +
        COLUMN_CHECK_IN_DATE + " TEXT, " +
        COLUMN_CHECK_OUT_DATE + " TEXT, " +
        COLUMN_ROOM_TYPE + " TEXT, " +
        COLUMN_GUESTS + " TEXT, " +
        COLUMN_RATING + " TEXT, " +
        COLUMN_PRICE + " TEXT, " +
        COLUMN_BOOKING_DATE + " TEXT, " +
        COLUMN_BOOKING_STATUS + " TEXT" +
        ")";

    public HotelBookingDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_HOTEL_BOOKINGS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Add user_id column to existing table
            db.execSQL("ALTER TABLE " + TABLE_HOTEL_BOOKINGS + " ADD COLUMN " + COLUMN_USER_ID + " TEXT");
        }
    }

    // Add a new hotel booking with user ID
    public long addHotelBooking(HotelBooking booking) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_USER_ID, booking.getUserId());
        values.put(COLUMN_HOTEL_NAME, booking.getHotelName());
        values.put(COLUMN_LOCATION, booking.getLocation());
        values.put(COLUMN_CHECK_IN_DATE, booking.getCheckInDate());
        values.put(COLUMN_CHECK_OUT_DATE, booking.getCheckOutDate());
        values.put(COLUMN_ROOM_TYPE, booking.getRoomType());
        values.put(COLUMN_GUESTS, booking.getGuests());
        values.put(COLUMN_RATING, booking.getRating());
        values.put(COLUMN_PRICE, booking.getPrice());
        values.put(COLUMN_BOOKING_DATE, booking.getBookingDate());
        values.put(COLUMN_BOOKING_STATUS, booking.getBookingStatus());

        long id = db.insert(TABLE_HOTEL_BOOKINGS, null, values);
        db.close();
        return id;
    }

    // Get all hotel bookings for a specific user
    public List<HotelBooking> getHotelBookingsByUserId(String userId) {
        List<HotelBooking> bookings = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_HOTEL_BOOKINGS + 
                           " WHERE " + COLUMN_USER_ID + " = ? " +
                           " ORDER BY " + COLUMN_BOOKING_DATE + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{userId});

        if (cursor.moveToFirst()) {
            do {
                HotelBooking booking = new HotelBooking();
                booking.setId(cursor.getInt(cursor.getColumnIndex(COLUMN_ID)));
                booking.setUserId(cursor.getString(cursor.getColumnIndex(COLUMN_USER_ID)));
                booking.setHotelName(cursor.getString(cursor.getColumnIndex(COLUMN_HOTEL_NAME)));
                booking.setLocation(cursor.getString(cursor.getColumnIndex(COLUMN_LOCATION)));
                booking.setCheckInDate(cursor.getString(cursor.getColumnIndex(COLUMN_CHECK_IN_DATE)));
                booking.setCheckOutDate(cursor.getString(cursor.getColumnIndex(COLUMN_CHECK_OUT_DATE)));
                booking.setRoomType(cursor.getString(cursor.getColumnIndex(COLUMN_ROOM_TYPE)));
                booking.setGuests(cursor.getString(cursor.getColumnIndex(COLUMN_GUESTS)));
                booking.setRating(cursor.getString(cursor.getColumnIndex(COLUMN_RATING)));
                booking.setPrice(cursor.getString(cursor.getColumnIndex(COLUMN_PRICE)));
                booking.setBookingDate(cursor.getString(cursor.getColumnIndex(COLUMN_BOOKING_DATE)));
                booking.setBookingStatus(cursor.getString(cursor.getColumnIndex(COLUMN_BOOKING_STATUS)));

                bookings.add(booking);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return bookings;
    }

    // Get all hotel bookings (for backward compatibility)
    public List<HotelBooking> getAllHotelBookings() {
        List<HotelBooking> bookings = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_HOTEL_BOOKINGS + " ORDER BY " + COLUMN_BOOKING_DATE + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                HotelBooking booking = new HotelBooking();
                booking.setId(cursor.getInt(cursor.getColumnIndex(COLUMN_ID)));
                booking.setUserId(cursor.getString(cursor.getColumnIndex(COLUMN_USER_ID)));
                booking.setHotelName(cursor.getString(cursor.getColumnIndex(COLUMN_HOTEL_NAME)));
                booking.setLocation(cursor.getString(cursor.getColumnIndex(COLUMN_LOCATION)));
                booking.setCheckInDate(cursor.getString(cursor.getColumnIndex(COLUMN_CHECK_IN_DATE)));
                booking.setCheckOutDate(cursor.getString(cursor.getColumnIndex(COLUMN_CHECK_OUT_DATE)));
                booking.setRoomType(cursor.getString(cursor.getColumnIndex(COLUMN_ROOM_TYPE)));
                booking.setGuests(cursor.getString(cursor.getColumnIndex(COLUMN_GUESTS)));
                booking.setRating(cursor.getString(cursor.getColumnIndex(COLUMN_RATING)));
                booking.setPrice(cursor.getString(cursor.getColumnIndex(COLUMN_PRICE)));
                booking.setBookingDate(cursor.getString(cursor.getColumnIndex(COLUMN_BOOKING_DATE)));
                booking.setBookingStatus(cursor.getString(cursor.getColumnIndex(COLUMN_BOOKING_STATUS)));

                bookings.add(booking);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return bookings;
    }

    // Delete a hotel booking
    public void deleteHotelBooking(int bookingId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HOTEL_BOOKINGS, COLUMN_ID + " = ?", new String[]{String.valueOf(bookingId)});
        db.close();
    }

    // Update booking status
    public void updateBookingStatus(int bookingId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_BOOKING_STATUS, status);
        db.update(TABLE_HOTEL_BOOKINGS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(bookingId)});
        db.close();
    }
} 