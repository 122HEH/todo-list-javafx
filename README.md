# To-Do List (JavaFX)

A desktop To-Do List application built with Java and JavaFX.
It provides task management with deadlines, search and date filtering, local persistence, and a modern UI experience.

## Features

- Create and delete tasks
- Edit task title and details
- Set optional deadlines
- Search tasks by title/details
- Filter tasks by date range
- Sort tasks by deadline
- Local persistence to a text file
- Keyboard shortcuts and context menu
- Custom animated task cells for improved UX

## Tech Stack

- Java 17
- JavaFX 17 (controls + FXML)
- Maven

## Project Structure

```text
todoList/
├─ src/main/java/
│  ├─ com/example/todolist/
│  │  ├─ HelloApplication.java
│  │  ├─ Controller.java
│  │  ├─ DialogController.java
│  │  ├─ TodoListCell.java
│  │  ├─ AnimationUtils.java
│  │  ├─ datamodel/TodoData.java
│  │  └─ data/model/TodoItem.java
│  └─ module-info.java
├─ src/main/resources/com/example/todolist/
│  ├─ hello-view.fxml
│  ├─ todoItemDialog.fxml
│  └─ style.css
├─ pom.xml
└─ README.md
```

## Getting Started

### Prerequisites

- JDK 17+
- Maven 3.8+

### Install

```bash
git clone <your-repo-url>
cd todoList
```

### Run

```bash
mvn clean javafx:run
```

### Build

```bash
mvn clean package
```

## Keyboard Shortcuts

- `Ctrl + N`: new task
- `Delete`: remove selected task
- `F2`: rename selected task
- `Ctrl + F`: focus search field
- `Esc`: clear list selection

## Screenshots

Add screenshots in a `screenshots/` folder and reference them here:

- Main window: `![Main](screenshots/main.png)`
- New task dialog: `![Dialog](screenshots/new-task-dialog.png)`

## Notes

- Runtime data file (`TodoListItems.txt`) is intentionally ignored via `.gitignore`.
- This repository was organized and published as a clean project snapshot.
