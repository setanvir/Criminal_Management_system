# Criminal Management System

A student-friendly desktop records application developed with Java Swing and OOP.
The project uses no database or third-party runtime dependencies.

## Run on Windows

Install a JDK 8 or newer. In PowerShell, move to this project folder and run:

```powershell
Set-Location "C:\path\to\CrimeManagementJava"
.\compile.bat
.\run.bat
```

Replace the example path with the folder where you extracted the project.
PowerShell does not support the Command Prompt-only `cd /d` syntax.
The build creates `CrimeManagementJava-BirthDate-Logo.jar`. The `run.bat`
script launches the compiled classes from `bin`, so an older open JAR will not
prevent rebuilding. The app opens maximized;
the demo login is `admin` / `password`.
If the application was already open during a rebuild, close it and run
`.\run.bat` again to load the updated interface.

## Features

- Data-driven dashboard with summary cards, the latest five criminal records, case-status bars,
  quick actions, and serialization-file information.
- Sidebar and menu navigation for Dashboard, Criminal Records, Case Records, Assignments,
  Reports, Settings, About, and Exit.
- Searchable JTable views, alternating row colors, empty-state messages, and CRUD forms.
- Calendar date pickers, radio buttons, and enum-backed selectors.
- Validation, duplicate-ID prevention, deletion confirmation, and relationship checks.
- Three local Java object-serialization files: `data/criminals.dat`,
  `data/cases.dat`, and `data/assignments.dat`.
- On first start, previous `.ser` records are migrated into the new `.dat` files when present.

## Project layout

- `src/com/crimemanagement/model` — serializable entities, date, and enums.
- `src/com/crimemanagement/repository` — file serialization managers.
- `src/com/crimemanagement/controller` — validation and record operations.
- `src/com/crimemanagement/view` — dashboard, reports, and record forms.
- `src/com/crimemanagement/assets` — application logo packaged into the JAR.
- `src/com/crimemanagement/ui` — application entry point and date picker.
- `src/com/crimemanagement/util` — shared UI, date, and validation helpers.

## Documentation

- [Project description](All%20Documents/project-description.md)
- [ERD](All%20Documents/erd.mmd)
- [Class diagram](All%20Documents/class-diagram.mmd)
- [Video demo script](All%20Documents/VIDEO_DEMO_SCRIPT.md)

The generated assignment PDF is kept in `All Documents` locally and excluded from Git.

## Persistence and privacy

Data is saved under `data/` relative to the application's working directory.
Those local records are ignored by Git. The included login is for classroom
demonstration only and is not suitable for real confidential case information.
