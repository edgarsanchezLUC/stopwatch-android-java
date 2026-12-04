package edu.luc.etl.cs313.android.simplestopwatch.test.android;

import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.MAX_TIME;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import android.widget.Button;
import android.widget.TextView;

import edu.luc.etl.cs313.android.simplestopwatch.R;
import edu.luc.etl.cs313.android.simplestopwatch.android.StopwatchAdapter;

/**
 * Abstract GUI-level test superclass of several essential timer scenarios.
 * Shared by the Robolectric unit test and the on-device instrumented test.
 *
 * @author laufer
 */
public abstract class AbstractStopwatchActivityTest {

    @Test
    public void testActivityCheckTestCaseSetUpProperly() {
        assertNotNull("activity should be launched successfully", getActivity());
    }

    /** Time is 0 and the timer is stopped. */
    @Test
    public void testActivityScenarioInit() throws Throwable {
        getActivity().runOnUiThread(() -> {
            assertEquals(0, getDisplayedValue());
            assertEquals(getActivity().getString(R.string.STOPPED), getStateName());
        });
    }

    /** Press 3x, expect 3, wait 5.5s, expect 1 and running, press, expect 0 and stopped. */
    @Test
    public void testActivityScenarioIncRunCancel() throws Throwable {
        getActivity().runOnUiThread(() -> {
            assertEquals(0, getDisplayedValue());
            for (var i = 0; i < 3; i++) {
                assertTrue(getButton().performClick());
            }
            assertEquals(3, getDisplayedValue());
        });
        Thread.sleep(5500); // <-- do not run this in the UI thread!
        runUiThreadTasks();
        getActivity().runOnUiThread(() -> {
            assertEquals(1, getDisplayedValue());
            assertEquals(getActivity().getString(R.string.RUNNING), getStateName());
            assertTrue(getButton().performClick());
        });
        runUiThreadTasks();
        getActivity().runOnUiThread(() -> {
            assertEquals(0, getDisplayedValue());
            assertEquals(getActivity().getString(R.string.STOPPED), getStateName());
        });
    }

    /** Press 2x, wait 6.5s, expect 0 and alarming, press, expect stopped. */
    @Test
    public void testActivityScenarioAlarm() throws Throwable {
        getActivity().runOnUiThread(() -> {
            assertTrue(getButton().performClick());
            assertTrue(getButton().performClick());
            assertEquals(2, getDisplayedValue());
        });
        Thread.sleep(6500); // <-- do not run this in the UI thread!
        runUiThreadTasks();
        getActivity().runOnUiThread(() -> {
            assertEquals(0, getDisplayedValue());
            assertEquals(getActivity().getString(R.string.ALARMING), getStateName());
            assertTrue(getButton().performClick());
        });
        runUiThreadTasks();
        getActivity().runOnUiThread(() -> {
            assertEquals(0, getDisplayedValue());
            assertEquals(getActivity().getString(R.string.STOPPED), getStateName());
        });
    }

    /** Press 99x, expect 99 and running right away, press, expect 0. */
    @Test
    public void testActivityScenarioMax() throws Throwable {
        getActivity().runOnUiThread(() -> {
            for (var i = 0; i < MAX_TIME; i++) {
                assertTrue(getButton().performClick());
            }
            assertEquals(MAX_TIME, getDisplayedValue());
            assertEquals(getActivity().getString(R.string.RUNNING), getStateName());
            assertTrue(getButton().performClick());
        });
        runUiThreadTasks();
        getActivity().runOnUiThread(() -> assertEquals(0, getDisplayedValue()));
    }

    // auxiliary methods for easy access to UI widgets

    protected abstract StopwatchAdapter getActivity();

    protected int tvToInt(final TextView t) {
        return Integer.parseInt(t.getText().toString().trim());
    }

    protected int getDisplayedValue() {
        final TextView ts = getActivity().findViewById(R.id.seconds);
        return tvToInt(ts);
    }

    protected String getStateName() {
        final TextView tv = getActivity().findViewById(R.id.stateName);
        return tv.getText().toString();
    }

    protected Button getButton() {
        return getActivity().findViewById(R.id.button);
    }

    /**
     * Explicitly runs tasks scheduled to run on the UI thread in case this is required
     * by the testing framework, e.g., Robolectric.
     */
    protected void runUiThreadTasks() { }
}