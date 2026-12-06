# Project 4 Report – Group 5

**Members:** Max Uribe, Edgar Sanchez, Batty Toure, Alisa Samakhval

## Our development journey

We started by importing the stopwatch example into our shared GitHub repository and checking that it built and ran in the emulator before changing anything.

Before writing code, we drew the extended state machine together in class. That model became our task list: each state (Stopped, Incrementing, Running, Alarming) and each transition turned into a small piece of work. We discussed the design as a group, and Max committed the implementation on a separate `timer` branch, which was merged into `main` through a pull request.

We built the timer bottom-up in small commits: first the constants (maximum of 99, 3-second wait), then the time model with a capped increment and a counter for seconds since the last press, then a single button event, then the four states and their guards, and finally the Activity and layout.

The most important design decision was how the states check the time without static members. The time model and clock model are passed into the state machine through its constructor, so guards such as "the time has reached zero" or "three seconds have passed since the last press" ask the injected model. This also let us unit test the state machine with one mock object standing in for the clock, time model and UI. The adapter stays lean: it forwards button presses to the model and shows updates, while the beep is played in the Activity as the assignment requires.

A noteworthy problem was the 3-second timeout. It has to count from the most recent press, so each press resets the wait counter and restarts the clock. This required making the clock model safe to stop before it had started and to restart cleanly. We also fixed the start-up order so the model is initialized once when the Activity is created.

For testing, we have unit tests for the time model and the state machine (incrementing, the 3-second wait, a press restarting the wait, counting down, reaching 99, cancelling, and the alarm), plus GUI tests that run both with Robolectric and on a device.

## Model versus code

Our code follows the model closely. Each state in the diagram is a class, each event is a method (`onButtonPress` and `onTick`), and each transition is a call such as `sm.toRunningState()`. The extended state variables, the remaining time and the seconds since the last press, are fields in the time model.

There are differences. Guards in the model are simple conditions, but in code they are query methods (`isTimeZero`, `isTimeMax`, `isWaitOver`). The model also leaves out Android details: rotation, sound playback, and moving clock events onto the UI thread.

Modeling first worked better for us. The diagram showed edge cases early, such as reaching 99 by pressing the button, and gave us a shared vocabulary.

Now that we have code, we would add the clock restart on each press to the model, since it is essential to the 3-second timeout, and label each transition with the method name used in the code.