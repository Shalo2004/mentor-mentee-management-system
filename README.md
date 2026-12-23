# Mentor-Mentee Management System

A Java Swing desktop application for managing mentee records, including marks and attendance. Data is stored in a plain text file, so no database or external library is needed.

## Features
- Add, update and delete mentee records
- Track marks and attendance (percentage calculated automatically)
- Search by register number, name or mentor; click a column header to sort
- Input validation and duplicate register number checks
- Text-file storage, saved after every change

## Run
Requires JDK 17 or later.

- Windows: `run.bat`
- macOS / Linux: `./run.sh`

## Structure
```
src/mms/Main.java         entry point
src/mms/MainFrame.java    GUI
src/mms/Mentee.java       record and validation
src/mms/MenteeStore.java  file storage
data/mentees.txt          tab-separated records (sample data)
```
