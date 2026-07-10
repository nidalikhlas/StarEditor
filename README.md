# Star Editor

A JavaFX-based graphical editor for creating, manipulating, and organizing star-shaped objects with full undo/redo support.

## Overview

Star Editor is an interactive drawing application that demonstrates Model-View-Controller (MVC) architecture and the Command design pattern. Users can create star objects, transform them (move, rotate, resize), organize them into groups, and undo/redo all actions.

## Features

- **Create Stars**: Add star-shaped objects to the canvas
- **Transform Operations**:
  - Move stars by dragging
  - Rotate stars around their center
  - Resize stars using scaling operations
- **Grouping**: Combine multiple stars into groups and manipulate them together
- **Undo/Redo**: Full support for undoing and redoing all operations using the Command pattern
- **Selection**: Select individual stars or groups for manipulation
- **Hit Detection**: Click detection using bitmap-based collision testing

## Architecture

### Design Patterns

- **Model-View-Controller (MVC)**: Clear separation between data (StarModel), presentation (StarView), and input handling (StarController)
- **Command Pattern**: All operations (create, delete, move, rotate, resize, group, ungroup) are implemented as Command objects supporting undo/redo
- **Publish-Subscribe**: PSManager handles communication between MVC components
- **Composite Pattern**: StarGroup and Star both implement the Groupable interface, allowing hierarchical organization

### Key Components

- `StarEditor.java` - Main application entry point
- `MainUI.java` - Root container that instantiates and wires MVC components
- `StarModel.java` - Stores all star and group objects
- `StarView.java` - Renders stars and handles visual presentation
- `StarController.java` - Processes user input and manages command history
- `InteractionModel.java` - Tracks UI state (selection, tool mode, etc.)
- `PSManager.java` - Publish-subscribe manager for component communication
- `Star.java` - Individual star object with transform properties
- `StarGroup.java` - Container for grouped stars
- `Groupable.java` - Interface implemented by both Star and StarGroup

### Command Classes

All in `org.example.a4.Command` package:
- `Command.java` - Interface defining doIt()/undoIt() methods
- `CreateCommand.java` - Add new stars
- `DeleteCommand.java` - Remove stars/groups
- `MoveCommand.java` - Translate position
- `RotateCommand.java` - Rotate around center
- `ResizeCommand.java` - Scale dimensions
- `GroupCommand.java` - Combine stars into groups
- `UngroupCommand.java` - Break groups apart

## Technology Stack

- **Java 25**
- **JavaFX 21.0.6** - UI framework
- **Maven** - Build and dependency management
- **JUnit 5.12.1** - Testing framework

## Building and Running

### Prerequisites

- Java Development Kit (JDK) 25 or later
- Maven 3.x

### Run the Application

```bash
mvn clean javafx:run
```

### Compile

```bash
mvn compile
```

### Run Tests

```bash
mvn test
```

## Project Structure

```
A4/
├── src/
│   └── main/
│       ├── java/
│       │   └── org/example/a4/
│       │       ├── Command/          # Command pattern implementations
│       │       ├── StarEditor.java   # Main application
│       │       ├── MainUI.java       # UI setup
│       │       ├── StarModel.java    # Data model
│       │       ├── StarView.java     # View layer
│       │       ├── StarController.java # Controller
│       │       ├── InteractionModel.java
│       │       ├── PSManager.java    # Pub-sub manager
│       │       ├── Star.java         # Star object
│       │       ├── StarGroup.java    # Group container
│       │       └── Groupable.java    # Common interface
│       └── resources/
├── pom.xml
└── README.md
```

## Usage

1. **Create Stars**: Use the create tool to add stars to the canvas
2. **Select Objects**: Click on stars to select them
3. **Move**: Drag selected stars to move them
4. **Rotate**: Use the rotate tool and drag to rotate selected stars
5. **Resize**: Use the resize tool to scale stars
6. **Group**: Select multiple stars and use the group command
7. **Ungroup**: Select a group and use the ungroup command
8. **Undo/Redo**: Use keyboard shortcuts or buttons to undo/redo actions

## Development

This project was developed as Assignment 4 for CMPT 381 (User Interface Design) at the University of Saskatchewan.

## License

Educational project - see course policies for usage restrictions.
