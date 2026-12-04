package edu.luc.etl.cs313.android.simplestopwatch.model.state;

import edu.luc.etl.cs313.android.simplestopwatch.R;

/**
 * The time has run out and the alarm beeps once per second, indefinitely.
 * Pressing the button silences the alarm and the timer is stopped at zero.
 */
class AlarmingState implements StopwatchState {

    public AlarmingState(final StopwatchSMStateView sm) {
        this.sm = sm;
    }

    private final StopwatchSMStateView sm;

    @Override
    public void onButtonPress() {
        sm.actionStop();
        sm.toStoppedState();
        sm.actionReset();
    }

    @Override
    public void onTick() {
        // keep beeping every second until the button is pressed
        sm.actionBeep();
    }

    @Override
    public void updateView() {
        sm.updateUIRuntime();
    }

    @Override
    public int getId() {
        return R.string.ALARMING;
    }
}