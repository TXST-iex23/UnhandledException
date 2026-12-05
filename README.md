# Vehicle Rental System

This Java project models a small vehicle rental lot. The current application starts a Swing interface backed by shared inventory, rental, and reservation classes. The interface supports core vehicle and booking workflows, while the backend enforces availability and booking rules.

> **GUI preview pending:** add a genuine screenshot captured from a live application run. No preview image is included yet.

## Team

- Jaime Martinez
- Brandon Crenshaw

Confirm the roster with the team before submission.

## Java version and entry point

The source uses `java.time.LocalDate` and requires Java 8 or later. `Main.java` creates sample inventory with two cars and one motorcycle, then launches `gui.GraphicUI` with a shared `BookingManager`.

## Features exposed in the Swing interface

- View lot inventory and available vehicles, with vehicle-specific daily pricing.
- Add cars or motorcycles and remove eligible vehicles.
- Rent an available vehicle, view active rentals, and return a vehicle.
- Create, view, and cancel reservations for a requested pickup date and rental duration. The backend checks date validity and vehicle availability for the requested period.
- Validate required names, years, dates, and positive rental durations; rejected operations display explanatory dialogs.
- Refresh the inventory, rental, and reservation views after successful changes.

Vehicle history and reservation activation methods exist in the backend, but the current Swing interface does not expose controls for either workflow.

## Limitations

- Inventory and booking records are held in memory and are lost when the application closes.
- There is no database, internet-connected operation, payment processing, customer account system, or persistent customer data.
- The Swing interface does not currently provide vehicle-history viewing or reservation activation.
- This is a course project demonstration, not a production rental service.

## Setup, compile, and run

Install a JDK (Java 8 or later) and open PowerShell in the project root. Compile the application source and existing validation driver:

```powershell
$javaFiles = Get-ChildItem -Path common, gui, console, tests -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }
$javaFiles += (Resolve-Path Main.java).Path
New-Item -ItemType Directory -Force out | Out-Null
javac -d out $javaFiles
```

Launch the Swing application:

```powershell
java -cp out Main
```

Run the existing backend validation driver:

```powershell
java -cp out tests.VehicleRentalValidationTest
```

The application and validation driver compiled with Eclipse Temurin JDK 25 on December 4, 2026. The validation driver completed successfully and reported 69 checks passed.

## Project documentation

The Java source includes Javadocs. Generated API documentation is available from `docs/index.html` and covers the current `common`, `common.features`, `common.features.vehicles`, `console`, and `gui` packages.

## Report and evidence status

Before submission, update the UML diagram to match the current source and include genuine application screenshots and test evidence in the project report. No optional extra-credit feature is claimed here.
