package edu.luc.etl.cs313.android.simplestopwatch.test.model;

import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.MAX_TIME;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.luc.etl.cs313.android.simplestopwatch.R;
import edu.luc.etl.cs313.android.simplestopwatch.common.StopwatchModelListener;
import edu.luc.etl.cs313.android.simplestopwatch.model.clock.ClockModel;
import edu.luc.etl.cs313.android.simplestopwatch.model.clock.TickListener;
import edu.luc.etl.cs313.android.simplestopwatch.model.state.StopwatchStateMachine;
import edu.luc.etl.cs313.android.simplestopwatch.model.time.TimeModel;

/**
 * Testcase superclass for the timer state machine model. Unit-tests the state
 * machine in fast-forward mode by directly triggering successive tick events
 * without the presence of a pseudo-real-time clock. Uses a single unified mock
 * object for all dependencies of the state machine model.
 *
 * @author laufer
 * @see http://xunitpatterns.com/Testcase%20Superclass.html
 */
public abstract class AbstractStopwatchStateMachineTest {

    private StopwatchStateMachine model;

    private UnifiedMockDependency dependency;

    @BeforeEach
    public void setUp() throws Exception {
        dependency = new UnifiedMockDependency();
    }

    @AfterEach
    public void tearDown() {
        dependency = null;
    }

    protected void setModel(final StopwatchStateMachine model) {
        this.model = model;
        if (model == null)
            return;
        this.model.setModelListener(dependency);
        this.model.actionInit();
    }

    protected UnifiedMockDependency getDependency() {
        return dependency;
    }

    /** Presses the button n times. */
    protected void press(final int n) {
        for (var i = 0; i < n; i++) model.onButtonPress();
    }

    /** Lets n clock ticks happen. */
    protected void tick(final int n) {
        for (var i = 0; i < n; i++) model.onTick();
    }

    @Test
    public void testPreconditions() {
        assertEquals(R.string.STOPPED, dependency.getState());
        assertEquals(0, dependency.getTime());
        assertFalse(dependency.isStarted());
        assertEquals(0, dependency.getBeeps());
    }

    @Test
    public void testPressOnceIncrements() {
        press(1);
        assertEquals(R.string.INCREMENTING, dependency.getState());
        assertEquals(1, dependency.getTime());
        assertTrue(dependency.isStarted());
    }

    @Test
    public void testPressManyIncrements() {
        press(5);
        assertEquals(R.string.INCREMENTING, dependency.getState());
        assertEquals(5, dependency.getTime());
    }

    /** After 3 seconds without a press: beep once, start running, display unchanged */
    @Test
    public void testWaitThenRun() {
        press(3);
        tick(2);
        assertEquals(R.string.INCREMENTING, dependency.getState());
        assertEquals(0, dependency.getBeeps());
        tick(1);
        assertEquals(R.string.RUNNING, dependency.getState());
        assertEquals(1, dependency.getBeeps());
        assertEquals(3, dependency.getTime());
    }

    /** A press during the wait restarts the 3-second count */
    @Test
    public void testPressRestartsWait() {
        press(1);
        tick(2);
        press(1);
        tick(2);
        assertEquals(R.string.INCREMENTING, dependency.getState());
        tick(1);
        assertEquals(R.string.RUNNING, dependency.getState());
        assertEquals(2, dependency.getTime());
    }

    @Test
    public void testRunningCountsDown() {
        press(5);
        tick(3);
        tick(2);
        assertEquals(R.string.RUNNING, dependency.getState());
        assertEquals(3, dependency.getTime());
    }

    /** Reaching the maximum beeps and starts running immediately */
    @Test
    public void testMaxStartsRunning() {
        press(MAX_TIME);
        assertEquals(R.string.RUNNING, dependency.getState());
        assertEquals(MAX_TIME, dependency.getTime());
        assertEquals(1, dependency.getBeeps());
        tick(1);
        assertEquals(MAX_TIME - 1, dependency.getTime());
    }

    /** Pressing while running cancels */
    @Test
    public void testCancelWhileRunning() {
        press(5);
        tick(4);
        assertEquals(R.string.RUNNING, dependency.getState());
        press(1);
        assertEquals(R.string.STOPPED, dependency.getState());
        assertEquals(0, dependency.getTime());
        assertFalse(dependency.isStarted());
    }

    /** Reaching zero starts the alarm, which beeps every tick */
    @Test
    public void testAlarmAndStop() {
        press(2);
        tick(3); // wait over: beep 1, running
        tick(2); // 2 -> 1 -> 0: beep 2, alarming
        assertEquals(R.string.ALARMING, dependency.getState());
        assertEquals(0, dependency.getTime());
        assertEquals(2, dependency.getBeeps());
        tick(3); // keeps beeping
        assertEquals(5, dependency.getBeeps());
        press(1);
        assertEquals(R.string.STOPPED, dependency.getState());
        assertEquals(0, dependency.getTime());
        assertFalse(dependency.isStarted());
        tick(2); // no more beeps after stopping
        assertEquals(5, dependency.getBeeps());
    }
}

/**
 * Manually implemented mock object that unifies the three dependencies of the
 * timer state machine model.
 *
 * @author laufer
 */
class UnifiedMockDependency implements TimeModel, ClockModel, StopwatchModelListener {

    private int timeValue = -1, stateId = -1, beeps = 0;

    private int runningTime = 0, waitTime = 0;

    private boolean started = false;

    public int getTime() { return timeValue; }
    public int getState() { return stateId; }
    public int getBeeps() { return beeps; }
    public boolean isStarted() { return started; }

    @Override public void onTimeUpdate(final int timeValue) { this.timeValue = timeValue; }
    @Override public void onStateUpdate(final int stateId) { this.stateId = stateId; }
    @Override public void onBeep() { beeps++; }

    @Override public void setTickListener(TickListener listener) { throw new UnsupportedOperationException(); }
    @Override public void start() { started = true; }
    @Override public void stop() { started = false; }

    @Override public void resetRuntime() { runningTime = 0; }
    @Override public void incRuntime() { if (runningTime < MAX_TIME) runningTime++; }
    @Override public void decRuntime() { if (runningTime > 0) runningTime--; }
    @Override public int getRuntime() { return runningTime; }
    @Override public void resetWaitTime() { waitTime = 0; }
    @Override public void incWaitTime() { waitTime++; }
    @Override public int getWaitTime() { return waitTime; }
}