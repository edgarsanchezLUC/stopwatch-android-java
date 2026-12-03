package edu.luc.etl.cs313.android.simplestopwatch.model.time;

import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.*;

/**
 * An implementation of the stopwatch data model.
 */
public class DefaultTimeModel implements TimeModel {

    // remaining time on display
    private int runningTime = MIN_TIME;

    //seconds elapsed wince the most recent button press
    private int waitTime = 0;

    @Override
    public void resetRuntime() {
        runningTime = MIN_TIME;
    }

    @Override
    public void incRuntime() {
        runningTime = Math.min(runningTime + SEC_PER_TICK, MAX_TIME);
    }

    @Override
    public void decRuntime() {
        runningTime = Math.max(runningTime - SEC_PER_TICK, MIN_TIME);
    }
    @Override
    public int getRuntime() {
        return runningTime;
    }

    @Override
    public void resetWaitTime() {
        waitTime = 0;
    }

    @Override
    public void incWaitTime() {
        waitTime += SEC_PER_TICK;
    }

    @Override
    public int getWaitTime() {
        return waitTime;
    }
}