# Criminal Management System

## Problem statement

The original prototype offered basic criminal and case records but had a dated
interface and limited filtering. This Java Swing redevelopment organizes the
workflow into three related forms and stores records locally without a database.

## Objectives

- Demonstrate object-oriented Java GUI development using Swing.
- Keep criminal, case, and assignment records in separate serializable files.
- Make it straightforward to create, find, update, and delete records.
- Show the relationship between criminals and cases through an assignment entity.

## Main features

- Dashboard summary cards for criminals, active cases, closed cases, and assignments.
- Sidebar and menu navigation for dashboard, record forms, reports, and exit.
- Searchable JTable displays with alternating rows and empty-state text.
- Add, update, delete, and clear actions with duplicate-ID and relationship checks.
- Input validation and clear confirmation, success, and error messages.
- Date-picker controls, radio-button gender and wanted selections, and enum selectors.
- Reports summary by case status and crime type.
- Migration of earlier `.ser` files into the new `.dat` files on first launch.

## Technologies used

- Java 8 or newer
- Java Swing and AWT
- Java object serialization (`ObjectInputStream` / `ObjectOutputStream`)
- Mermaid source for ERD and class diagrams

## The three forms

### Criminal management

Stores criminal ID, name, nickname, father name, age, birth date, address,
occupation, gender, wanted status, and arrest date. Birth date is selected using
a date picker; legacy birth-mark values remain preserved in serialized records.
The gender choices are
`MALE`, `FEMALE`, and `OTHER`.

### Case management

Stores case ID, title, crime type, description, location, status, opening date,
optional closing date, and assigned officer. Crime type and case status use enums.

### Case assignment / investigation

Links an existing criminal and case using their IDs, and records assignment ID,
officer, role, date, and status. Linked records cannot be removed until their
assignments have been deleted.

## Serialization

Three repository managers persist independent lists:

- `data/criminals.dat`
- `data/cases.dat`
- `data/assignments.dat`

Each record class implements `Serializable`. The data folder and empty files are
created automatically. When a corresponding legacy `.ser` file exists and the
new `.dat` file does not, the app imports the old list on startup.

## Future improvements

- Replace the demonstration login with secure, role-based authentication.
- Add encrypted storage, backups, and an audit history.
- Add date-range and multi-field reporting/export.
- Add unit and GUI automation tests.
- Move to a database if the project grows beyond a local classroom demo.
