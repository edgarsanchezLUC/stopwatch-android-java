# Project 4 Report – Group 5

**Members:** Max Uribe, Edgar Sanchez, Batty Toure, Alisa Samakhval
**Repository:** cs313413f25group5p4

## Our development journey

We started by importing the stopwatch example into our shared private GitHub repository and making sure every member could build and run it in the emulator before changing anything.

Before writing code, we drew the extended state machine together in class. That model became our task list: each state (Stopped, Incrementing, Running, Alarming) and each transition turned into a small piece of work. We worked in pairs / split by layer, with Max and Edgar handling the state classes and state machine, and Batty and Alisa handling the adapter, the beep and alarm sounds, and the layout. We used [feature branches and pull requests / frequent small commits to main] and reviewed each other's changes before merging.

The most important design decision was how the states should check the time without static members. We gave the state machine a reference to the time model through its constructor (dependency injection), so guards such as "time has reached zero" or "three seconds have passed since the last press" ask the injected model. We kept the adapter lean: it only forwards button clicks to the model and updates the display, while media playback stays in the Activity, as the assignment requires.

Our main refactoring was replacing the stopwatch's Lap states with Incrementing and Alarming, and renaming the start/stop and lap/reset events to a single onButtonPress event. The hardest bug was the display changing immediately at the 3-second timeout instead of one second later, which we fixed by beeping on the transition tick and decrementing only on the next tick. For testing, we adapted the stopwatch's unit tests to our new states and added Android tests for rotation and the alarm.

## Model versus code

Our code follows the model closely. Each state in the diagram is a class implementing the state interface, each event is a method (button press and clock tick), and each transition is a call such as `sm.toRunningState()`. The extended state variables in the model, the remaining time and the seconds since the last press, are fields in the time model.

There are differences too. The model shows guards as simple conditions, but in code they need helper methods and explicit checks of the time model. The model does not show Android details at all: rotation, saving state, the beep and alarm playback, and threading between the clock and the UI.

We found that modeling first worked better for us. The diagram exposed edge cases early, such as reaching 99 by pressing the button, and gave us a shared vocabulary.

Now that the code exists, we would add the 99 maximum transition more prominently, label each transition with the exact method name used in code, and note which actions run on the UI thread.
