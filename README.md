# PROG2004 Assessment 2 - Theme Park Attraction and Visitor Management

Yaohan Jia / 25258790

A console program that models a small theme park: attractions run service cycles in
threads, visitors queue up and ride, staff inspect facilities, and the whole park can be
saved to and restored from a single text file.

The brief asks for no user interface and no menus, so `AssignmentTwo.main` just creates
objects, calls methods and prints what happens. The console output is the only way to see
the park working, which is why every method that changes state logs a line.

## How to build and run

```
javac -encoding UTF-8 -d bin src/*.java
java -cp bin AssignmentTwo
```

Written for JDK 8 and using only the classes covered in Modules 3-6 (`java.util`,
`java.io`, `java.util.concurrent`). No external libraries and no lambda expressions.

## Classes

| Class | Role |
| --- | --- |
| `AssignmentTwo` | `main`, split into eight commented parts, one per required demo |
| `Staff` | park staff member; can inspect any `Inspectable` facility |
| `Visitor` | park visitor; sorted by age through `Comparable` |
| `VisitorNameComparator` | second sort order, by name and then ticket type |
| `Inspectable` | interface for anything that can be checked and closed |
| `Attraction` | abstract base for attractions: queue, history, cycle counter, `Runnable` |
| `Ride` | attraction with a ride operator and three guards before it opens |
| `Show` | attraction that performs even with an empty audience |
| `Toilet` | inspectable facility that is not an attraction |
| `ParkCounter` | park wide visitor total, updated under `synchronized` |
| `ThemePark` | registry of attractions, lookups and summary output |
| `ParkStorage` | saves the park to one file and loads it back with error tolerance |

## Where the four OOP pillars show up

- **Encapsulation**: every class keeps its fields private and exposes behaviour through
  methods; `Attraction` owns its own queue and never hands the collection out.
- **Inheritance**: `Ride` and `Show` extend `Attraction` and only override the rules that
  differ, namely `getKind()` and `runCycle()`.
- **Abstraction**: `Attraction` and `Inspectable` define what an attraction or an
  inspectable facility must be able to do, without saying how.
- **Polymorphism**: `Staff.performInspection(Inspectable, String)` works on a ride or a
  toilet through the interface, and the thread pool calls `run()` on the abstract type.

## Output files

Running the program writes `park-backup.txt` (a normal save), `park-damaged.txt` (a
deliberately corrupted copy used to show the loader skipping bad lines) and
`run-output.txt` when redirected. These are generated files and are not tracked.