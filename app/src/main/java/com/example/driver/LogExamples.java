package com.example.driver;

import static android.content.ContentValues.TAG;

import android.util.Log;

import java.sql.SQLException;

public class LogExamples {

    protected void onCreate() {

//        # Log.v (Verbose)
//        Purpose: Provides the most detailed level of logging.
//        When to Use: Use for logging detailed information about the app's state or progress,
//        usually useful for debugging.
        // Example of Log.v
        Log.v(TAG, "Entering onCreate()");

//        # Log.d (Debug)
//        Purpose: Used for debugging purposes.
//        When to Use: Use when you want to log messages that may help in debugging your application
//        but are less verbose than verbose logs. This might include variable values or method calls.
        // Example of Log.d
        int a = 5;
        int b = 10;
        int sum = a + b;
        Log.d(TAG, "onCreate: a = " + a + ", b = " + b + ", sum = " + sum);

//        # Log.i (Info)
//        Purpose: Provides informational messages that highlight the progress of the application.
//        When to Use: Use for general information about app flow, like initialization or major
//        actions that occur. This is useful for understanding the app's operational flow.
        // Example of Log.i
        Log.i(TAG, "Splash started");

//        # Log.w (Warning)
//        Purpose: Indicates potential issues or warnings in the application.
//        When to Use: Use when something unexpected happens, but the app can still continue running.
//        For example, logging when an optional feature is unavailable.
        // Example of Log.w
        String userId = getUserId();
        if (userId == null) {
            Log.w(TAG, "User ID is null, loading default profile");
        }

//        # Log.e (Error)
//        Purpose: Used for error messages that indicate a failure in the application.
//        When to Use: Use when catching exceptions or logging fatal errors that may cause issues
//        in your application. This is crucial for identifying and fixing problems.
        // Example of Log.e
        try {
            performDatabaseOperation();
        } catch (SQLException e) {
            Log.e(TAG, "Database operation failed", e);
        }

//        # Log.wtf (What a Terrible Failure)
//        Purpose: Indicates a critical failure that should never happen.
//        When to Use: Use for logging assertions that fail or for situations where you want to
//        indicate something has gone terribly wrong.
        // Example of Log.wtf
        int state = getState();
        if (state < 0) {
            Log.wtf(TAG, "Invalid state: " + state);
        }
        // Example of Log.v
        Log.v(TAG, "Exiting onCreate()");
    }

    private String getUserId() {
        // Simulated method to get user ID
        return null;
    }

    private void performDatabaseOperation() throws SQLException {
        // Simulated method that might throw an exception
        throw new SQLException("Database error");
    }

    private int getState() {
        // Simulated method to get state
        return -1;
    }
}
