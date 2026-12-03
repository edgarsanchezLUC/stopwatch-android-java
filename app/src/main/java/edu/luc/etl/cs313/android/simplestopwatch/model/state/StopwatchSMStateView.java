package edu.luc.etl.cs313.android.simplestopwatch.model.state;

/**
 * The restricted view states have of their surrounding state machine.
 * This is a client-specific interface in Peter Coad's terminology.
 *
 * @author laufer
 */
interface StopwatchSMStateView {

    // transitions
    void toStoppedState();
    void toIncrementingState();
    void toRunningState();
    void toAlarmingState();


    // actions
    void actionInit();
    void actionReset();
    void actionStart();
    void actionStop();
    void actionRestartClock();
    void actionInc();
    void actionDec();
    void actionIncWait();
    void actionResetWait();
    void actionBeep();
    void actionUpdateView();

    //queries used by the states' guards
    boolean isTimeZero();
    boolean isTimeMax();
    boolean isWaitOver();


    // state-dependent UI updates
    void updateUIRuntime();

}
