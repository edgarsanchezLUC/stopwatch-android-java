package edu.luc.etl.cs313.android.simplestopwatch.model.state;

import edu.luc.etl.cs313.android.simplestopwatch.R;

class StoppedState implements StopwatchState {

    public StoppedState(final StopwatchSMStateView sm) {
        this.sm = sm;
    }

    private final StopwatchSMStateView sm;

    @Override
    public void onButtonPress() {
        sm.actionInc();
        sm.actionResetWait();
        sm.actionStart();
        sm.toIncrementingState();
    }

    @Override
    public void onTick() {
    // the clock isn't running in this state
    // a just cancelled timer is ignored instead of crashing
    }

    @Override
    public void updateView() {
        sm.updateUIRuntime();
    }

    @Override
    public int getId() {
        return R.string.STOPPED;
    }
}
