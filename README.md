# Valve Body Shift Logic And Solenoid State Machine

## Table of contents
1. [Overview](#overview)
2. [Architecture](#achitecture)
3. [Shift procedure](#shift procedure)
4. [Domain model](#domain model)
5. [Error handling](#error handling)
6. [Testing](#testing)
7. [Build run](#build run)
8. [Sources and assumptions](#sources and assumptions)
9. [Design decisions](#design decisions)
10. [Limitations and roadmap](#limitations and roadmap)



## Overview


## Architecture


## Shift procedure


## Domain model


## Error handling


## Testing 


### Boundary Tests

Unit tests cover valid upshifts, illegal transitions, mid-shift solenoid open- and short-circuit faults into `LimpHome`, and constructor null-guard checks using clutch-to-clutch state transitions (`K1`, `K2`, `K3`, `B2`).

- **1. Valid clutch-to-cluth (`SECOND → THIRD`)**: The transmission state machine starts in SECOND gear with elements {`K1`, `B2`} held, {`K3`} released and {K2} not yet applied. When an upshift request form SECOND tot THIRD is executed, the transmission ends in THIRD gear with {`K1`, `B2`} held, {`K2`} applied, and {`K3`} released , with no exception thrown.

- **2. Illegal Gear Transition (`FIRST → FIFTH`).**: The transmission state machine starts in FIRST gear with its FRST-gear element configured active. When a shift request from `FIRST` to `FIFTH` is submitted, the controller throws **IllegalShiftTransitionException**, and the transmission remains in `FIRST` gear with its active elements and solenoid state unchanged. 

- **3. Mid-Shift Solenoid Open Circuit (`SECOND → THIRD`).**: The transmission is mid-shift between `SECOND` and `THIRD` gear with {`K1`, `B2`} held, {`K3`} being released, and {`K3`} being applied. When a solenoid open-circuit fault is triggered mid-shift, the transmission transitions to **LimpHome** sets the driver warning/notification to **`LIMP_HOME_ACTIVE`** (e.g., **`driverNotification == DriverNotification.LIMP_HOME_ACTIVE`)**, and records /throws **`SolenoidOpenCircuitException`** (with **`activeFault / lastException`** set to **`SolenoidOpenCircuitException`**) 

- **4. Mid-Shift Solenoid Short Circuit (`SECOND → THIRD`)**: The transmission is mid-shift between `SECOND` and `THIRD` gear with {`K1`, `B2`} held, {`K3`} being released, and {`K2`} being applied. When a solenoid short-circuit fault is triggered mid-shift. The transmission transitions to **`LimpHome`**, sets the driver warning/notification to **`LIMP_HOME_ACTIVE`** (e.g., **`driverNotification == DriverNotification.LIMP_HOME_ACTIVE`**), and records/throws **`SolenoidShortCircuitException`** (with **`activeFault / lastException`** set to **`SolenoidShortCircuitException`**).

- **5. Constructor Null Collaborator Guard.**: A required collaborator dependency (such as the solenoid actuator /controller or shift-plan provider) is ```null```. When the shift controller constructor is invoked with that null collaborator, constructor fails fast by throwing **`NullPointerException`** before any state or shift operation occurs.



### Scope & Not Modelled in v1
- **Modelled in v1:** Upshift transitions (such as `SECOND` to `THIRD`), illegal shift rejection, solenoid open- and short-circuit faults mid-shift with `LimpHome` fallback and driver notification, and constructor null checks.
- **Not Modelled in v1:** Downshifts (including `3→2` clutch-to-clutch transitions, kickdown, and coast overlap), line-pressure sensors/faults, and multi-shift queuing during an active transition.




## Build run


## Source assumptions


## Design decisions


## Limitations and roadmap