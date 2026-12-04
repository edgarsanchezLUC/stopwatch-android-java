package edu.luc.etl.cs313.android.simplestopwatch.test.model;

import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.MAX_TIME;
import static edu.luc.etl.cs313.android.simplestopwatch.common.Constants.MIN_TIME;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import edu.luc.etl.cs313.android.simplestopwatch.model.time.TimeModel;

/**
 * Testcase superclass for the time model abstraction.
 * This is a simple unit test of an object without dependencies.
 *
 * @author laufer
 * @see http://xunitpatterns.com/Testcase%20Superclass.html
 */
public abstract class AbstractTimeModelTest {

    private TimeModel model;

    protected void setModel(final TimeModel model) {
        this.model = model;
    }

    /** Verifies that runtime and wait time are initially 0. */
    @Test
    public void testPreconditions() {
        assertEquals(MIN_TIME, model.getRuntime());
        assertEquals(0, model.getWaitTime());
    }

    /** Verifies that runtime is incremented correctly. */
    @Test
    public void testIncrementRuntimeOne() {
        final var rt = model.getRuntime();
        model.incRuntime();
        assertEquals(rt + 1, model.getRuntime());
    }

    /** Verifies that runtime stops at the maximum instead of turning over. */
    @Test
    public void testIncrementRuntimeCapsAtMax() {
        for (var i = 0; i < MAX_TIME + 10; i++) {
            model.incRuntime();
        }
        assertEquals(MAX_TIME, model.getRuntime());
    }

    /** Verifies that runtime is decremented correctly and never goes below zero. */
    @Test
    public void testDecrementRuntime() {
        model.incRuntime();
        model.incRuntime();
        model.decRuntime();
        assertEquals(1, model.getRuntime());
        model.decRuntime();
        assertEquals(MIN_TIME, model.getRuntime());
        model.decRuntime();
        assertEquals(MIN_TIME, model.getRuntime());
    }

    /** Verifies that reset sets runtime back to zero. */
    @Test
    public void testResetRuntime() {
        model.incRuntime();
        model.incRuntime();
        model.resetRuntime();
        assertEquals(MIN_TIME, model.getRuntime());
    }

    /** Verifies that the wait time counts up and resets independently of runtime. */
    @Test
    public void testWaitTime() {
        model.incRuntime();
        model.incWaitTime();
        model.incWaitTime();
        assertEquals(2, model.getWaitTime());
        assertEquals(1, model.getRuntime());
        model.resetWaitTime();
        assertEquals(0, model.getWaitTime());
        assertEquals(1, model.getRuntime());
    }
}