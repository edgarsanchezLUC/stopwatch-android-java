package edu.luc.etl.cs313.android.simplestopwatch.common;

/**
 * Constants for the time calculations used by the stopwatch.
 */
public enum Constants {

    ;

    //number of seconds that elapse with each tick of the clock
    public static final int SEC_PER_TICK = 1;
    // smallest possible remaining time
    public static final int MIN_TIME = 0;
    // preset maximum time
    public static final int MAX_TIME = 99;
    //seconds of button inactivity
    public static final int WAIT_TIME = 3;
    public static final int SEC_PER_MIN = 60;
    public static final int SEC_PER_HOUR = 3600;

}