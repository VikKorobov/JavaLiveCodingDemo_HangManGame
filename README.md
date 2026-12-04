# Java Hangman

A Java-based implementation of the classic Hangman game, developed during a live coding demonstration for an entry-level programming audience. The project showcases two programming styles, imperative and procedural, through separate implementations of the same application, demonstrating how explicit control flow and direct state manipulation can evolve into a more structured, modular and maintainable solution.

## Overview

The project implements a console-based Hangman game in which a random German word is selected from a dictionary file.

Players attempt to discover the hidden word by guessing individual letters or entire words. Incorrect guesses reduce the number of remaining lives, while correct letter guesses reveal the corresponding positions within the word.

The game continues until the player successfully guesses the word or runs out of lives.

## Disclaimer

This project was developed during a short, time-constrained live coding session. As such, the code may contain inconsistencies, shortcuts and opportunities for refactoring. The primary focus was on demonstrating programming concepts in an accessible and interactive manner rather than producing a polished, optimized or production-ready implementation.

## Educational Purpose

The primary goal of this project was to demonstrate how fundamental programming concepts can be combined to implement a complete interactive application using an imperative programming style.

Rather than introducing complex abstractions or architectural patterns, the live coding session focused on explicitly describing the sequence of operations required to solve a problem and manage the application's state.

The project demonstrates:

- Imperative programming
- Variables and mutable state
- Sequential execution
- Conditional statements and branching
- Iterative control structures
- Collections and dynamic lists
- String manipulation
- Regular expressions
- File reading and console interaction
- Randomized selection
- Input validation
- State-driven program termination

## Programming Paradigms

This repository is intended to demonstrate different approaches to implementing the same application.

| Implementation | Focus |
|---|---|
| Imperative | Explicit control flow, direct state manipulation and sequential instructions within a single method. |
| Procedural (planned branch) | Decomposition of the same application into smaller, reusable methods with clearly defined responsibilities. |

Both implementations solve the same underlying problem, allowing learners to compare how code organization, readability and maintainability evolve through the introduction of additional structure.

Procedural programming is itself a form of imperative programming. The distinction in this project primarily concerns the organization and decomposition of the implementation rather than fundamentally different execution models.

## Game Features

- Random word selection from a German dictionary
- Nine lives per game
- Individual letter and whole-word guessing
- Case-insensitive input
- Progressive revelation of correctly guessed letters
- Tracking of previously attempted letters and words
- Duplicate guess detection
- Interactive console output
- Win and loss detection

## Project Structure

| File | Responsibility |
|---|---|
| `App.java` | Contains the imperative implementation of the game. |
| `dictionary-de.txt` | Provides the German vocabulary used for random word selection. |

## Example Output

```text
Guess the word: _ _ _ _ - You have 9 lives left!
Please enter a letter or word: A
Your guess was correct!
-----------------------------------------------------------------------------
Guess the word: _ A _ _ - You have 9 lives left!
You tried following letters: A
Please enter a letter or word: HAUS
Your guess was correct!
You won! The word was HAUS
```

## Design Philosophy

The implementation deliberately keeps the application's logic within a single method to make the execution flow and state transitions directly observable.

While this approach becomes increasingly difficult to maintain as an application grows, it provides an accessible starting point for understanding how programs execute instructions, evaluate conditions and manipulate data.

The procedural implementation will build upon this foundation by introducing method extraction, functional decomposition and reusable logic without fundamentally changing the game's behavior.

## Limitations

As this project originated from a live coding demonstration, it is primarily an educational implementation rather than a production-ready application.

Certain design decisions intentionally prioritize accessibility and explicit execution flow over modularity, extensibility and architectural sophistication.

## Technologies

- Java
- Java Collections Framework
- Java Standard Library
- Regular Expressions

No external dependencies are required.

## License

The original source code and educational material are licensed
under the Creative Commons Attribution 4.0 International License
(CC BY 4.0).

The German dictionary included in this repository is copyrighted by Uwe Schindler and Björn Jacke (2016–2017) and is distributed under the GNU Lesser General Public License, version 3.0 or later (LGPL-3.0-or-later).

The dictionary retains its original copyright and licensing terms independently of the application's own source code.
