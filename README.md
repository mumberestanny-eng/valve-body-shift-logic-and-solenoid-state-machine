# Valve Body Shift Logic and Solenoid State Machine

## Table of contents
1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Shift procedure](#shift-procedure)
4. [Hydraulic operation](#hydraulic-operation)
5. [Domain model](#domain-model)
6. [Error handling](#error-handling)
7. [Testing](#testing)
8. [Build and run](#build-and-run)
9. [Sources and assumptions](#sources-and-assumptions)
10. [Design decisions](#design-decisions)
11. [Limitations and roadmap](#limitations-and-roadmap)

## Overview

A Java model of the upshift logic of the Mercedes-Benz 722.6 (NAG1) five-speed automatic transmission: which elements change on each shift, which solenoid is pulsed, and what happens when a solenoid fails.

I have worked on the 722.6 three times in a workshop, including scope measurements. This is a learning model, not control software for a real vehicle.

## Architecture

| Module | Contents |
|---|---|
| `shift-plan` | Gears, shift plans, transmission states, controller and the `SolenoidDriver` interface |
| `actuators` | `SimulatedSolenoidDriver` and the runnable `ShiftDemo` |

`actuators` depends on `shift-plan`, never the reverse.

## Shift procedure

1. An upshift is requested while driving.
2. The next gear gives a shift plan: elements held, applied and released.
3. The controller looks up the solenoid for that plan and pulses it.
4. `shiftCompleted()` moves the transmission into the new gear.

### Separation and command direction

```mermaid
flowchart LR
    D[DRIVING] --> R([shiftRequested]) --> S[SHIFTING]
    S --> C([shiftCompleted]) --> D
    D --> F1([faultDetected]) --> L[LIMP_HOME]
    S --> F2([faultDetected]) --> L
```

- **Driving:** holds the current gear, starting in 1st.
- **Shifting:** carries out one planned gear change until it completes or a fault occurs.
- **Limp home:** ignores shift requests until a reset, which version 1 does not have.

### State and event matrix

| Current state | shiftRequested | shiftCompleted | faultDetected |
|---|---|---|---|
| Driving | Shifting | Driving (no change) | Limp home |
| Shifting | Shifting (ignored) | Driving | Limp home |
| Limp home | Limp home (rejected) | Limp home (rejected) | Limp home |

In 5th gear there is no higher gear, so a request changes nothing.

### Boundaries

The state machine knows nothing about driver intent, such as pedal input. Callers send the requests and the completion event. A fault means an open or short circuit on a monitored solenoid circuit.

## Hydraulic operation

This is how the real 722.6 carries out a shift. Version 1 does not model it.

```mermaid
flowchart TB
    SOL[Shift solenoid] --> CMD[Command valve]
    SP[Shift pressure] --> CMD
    CA[Clutch] --> CMD
    CMD --> CB[Clutch]
    CMD --> OV[Overlap valve]
    CMD --> HV[Holding valve]
    HV --> CMD
```

- The **command valve** takes the signal from the shift solenoid and routes clutch pressures.
- The **holding valve** holds one of the two clutches applied.
- The **shift pressure valve** modulates pressure to the clutch during a shift.
- The **overlap valve** coordinates the release of one clutch with the apply of the other.

## Domain model

| Gear | Applied elements |
|---|---|
| 1st | K3, B1, B2 |
| 2nd | K1, K3, B2 |
| 3rd | K1, K2, B2 |
| 4th | K1, K2, K3 |
| 5th | K2, K3, B1 |

Every upshift releases exactly one element and applies exactly one.

| Shift | Solenoid | Held | Applied | Released |
|---|---|---|---|---|
| 1 → 2 | SS1 | K3, B2 | K1 | B1 |
| 2 → 3 | SS2 | K1, B2 | K2 | K3 |
| 3 → 4 | SS3 | K1, K2 | K3 | B2 |
| 4 → 5 | SS1 | K2, K3 | B1 | K1 |

- `Gear`: `FIRST` to `FIFTH`, each with its three applied elements.
- `ShiftPlan`: the change between two gears.
- `TransmissionState`: driving, shifting or limp home.
- `SolenoidFault`: the solenoid and the kind of fault.

## Error handling

- A driver reports a failure by throwing `SolenoidFaultException`, which carries a `SolenoidFault`. The controller catches it and enters limp home.
- Version 1 covers electrical open and short circuits on the shift solenoid circuits, as values of `FaultKind`.
- The controller rejects null collaborators, and `PulseConfig` rejects a null, zero or negative duration.

## Testing

`mvn test` runs 140 tests (136 in `shift-plan`, 4 in `actuators`) using JUnit 5, AssertJ and Mockito.

Controller scenarios:

- **Valid upshift:** 1st to 2nd pulses SS1 once and enters the shifting state.
- **Full sequence:** four upshifts pulse SS1, SS2, SS3, SS1 in order (`InOrder`). A fifth request changes nothing.
- **Request during a shift:** ignored, with no second pulse.
- **Solenoid fault:** the controller catches the exception and enters limp home.
- **Request in limp home:** ignored, with no further pulse.

The simulated driver tests cover pulse order, a fault that fires once and only on its own solenoid, and invalid arguments that leave the armed fault in place.

## Build and run

Requires JDK 25 and Maven.

```bash
mvn test
```

Run `com.mechanics.demo.ShiftDemo` from your IDE. It shows a full 1st to 5th sequence, then an open-circuit fault on SS1. Log lines go to `stderr`, so an IDE may show them in red and out of order.

## Sources and assumptions

**Source:** ATSG (Automatic Transmission Service Group) rebuild manual, *Mercedes, Jaguar, Daimler/Chrysler 722.6 5-Speed Technical Service Information*, Solenoid Application Chart, page 9.

**Solenoid timing.** The manual gives about 1.5 seconds of energizing time for a shift solenoid. In the workshop, scope measurements on working gearboxes after repair showed about 0.5 to 2 seconds.

**3-4 solenoid.** It is also pulsed continuously in Park and during selector lever movement, to control "garage shifts" from Park or Neutral into Drive or Reverse. Version 1 does not model this.

**Shift completion.** The transmission control module (TCM) has no hydraulic switches to confirm clutch engagement. It compares input speed, from the N2 and N3 sensors, with output speed, received over CAN from the ABS wheel speed sensors:

`current gear ratio = input speed / output speed`

The model replaces this check with an explicit `shiftCompleted` event.

**Limp home.** The real transmission falls back to 2nd gear, and can sometimes engage Reverse harshly. The TCM stops commanding the solenoids. The model sends no pulses after a fault, but does not model the fallback gear.

## Design decisions

- States are immutable and carry their own data.
- Each state method returns the next state instead of calling a setter. The controller owns the actual switch.
- Transition rules are kept apart from solenoid and I/O concerns (single responsibility).
- A shift ends only on an explicit `shiftCompleted` event.
- `SolenoidDriver` lives in `shift-plan`; implementations live in `actuators`.
- Limp home is part of version 1 because it is central to safe behaviour.

**State pattern or transition table?** With the State pattern, a fourth state means one new class plus changes to the states that can reach it. The interface guarantees every event method exists, but the full matrix is spread across files. A table would keep the matrix in one place, but would need completeness checks so that no cell is silently left out.

## Limitations and roadmap

Not in version 1:

- Downshifts, including kickdown and coast overlap.
- Line-pressure sensors and faults.
- Queuing of shift requests.
- Freewheels and hydraulic timing.

Planned later: thread safety (Phase 3), and leaving limp home through an ignition reset:

```mermaid
flowchart LR
    L[LIMP_HOME] --> I([ignitionReset]) --> D[DRIVING]
```
