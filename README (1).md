# SkyTrack Aviation Training Academy

A Java console application for registering student pilots and tracking their readiness for certification. Built to practise object-oriented programming.

## Features

- Register students on the PPL or CPL programme
- View student profiles
- Log flight hours and update theory scores
- View a progress report with a readiness score and status
- See remaining flight hours to meet the minimum

## How Readiness Works

| Programme | Required hours |
|-----------|----------------|
| PPL | 45 |
| CPL | 200 |

```
CRI = (flightHours / requiredHours) x 50 + (theoryScore / 100) x 50
```

| CRI | Status |
|-----|--------|
| Below 40 | Not Ready |
| 40 to 74.99 | In Progress |
| 75 and above | Exam Ready |

## Run It

Requires JDK 8 or later.

```bash
javac SkyTrackApp.java
java SkyTrackApp
```

## Code Structure

- `ProgressTracker`: interface for the CRI and status
- `Student`: abstract class with validation and shared logic
- `PPLStudent` / `CPLStudent`: programme-specific subclasses
- `SkyTrackApp`: menu and user input

Demonstrates abstraction, inheritance, polymorphism, encapsulation, method overloading and exception handling.

## Limitations

Data is stored in memory only and is lost when the program exits. Students are looked up by name.

## Author

Onalerona Kearabilwe Modise Mfolwe, Eduvos IT student
GitHub: [Onalerona-oss](https://github.com/Onalerona-oss)
