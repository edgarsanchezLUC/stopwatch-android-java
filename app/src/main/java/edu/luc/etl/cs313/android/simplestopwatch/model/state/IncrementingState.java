package edu.luc.etl.cs313.android.simplestopwatch.model.state;

import edu.luc.etl.cs313.android.simplestopwatch.R;

class IncrementingState implements StopwatchState {

    public IncrementingState(final StopwatchSMStateView sm) {
        this.sm = sm;
    }

    private final StopwatchSMStateView sm;

    @Override
    public void onButtonPress() {
        sm.actionInc();
        sm.actionResetWait();
        // restart the clock so the 3 seconds count from this press
        sm.actionRestartClock();
        // guard: [time == max] -> beep and start running right away
        if (sm.isTimeMax()) {
            sm.actionBeep();
            sm.toRunningState();
        }
    }

    @Override
    public void onTick() {
        sm.actionIncWait();
        // guard: [3 seconds since last press] -> beep and start running
        if (sm.isWaitOver()) {
            sm.actionBeep();
            sm.toRunningState();
        }
    }

    @Override
    public void updateView() {
        sm.updateUIRuntime();
    }

    @Override
    public int getId() {
        return R.string.INCREMENTING;
    }
}