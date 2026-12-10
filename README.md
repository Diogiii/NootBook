# NootBook

**A personal reading notebook to organize your library, track your
progress, and keep the thoughts that matter.**

NootBook is a native Android app that brings your reading life and
personal notes together in one place. Organize the books you are
reading, follow your progress, rate and review finished books, and save
notes linked to the books that inspired them.

> **Project status:** NootBook is currently under active development.
> Features and interfaces may change as the project evolves.

------------------------------------------------------------------------

## Introducing Noot!

Meet **Noot**, the little companion of your reading journey!

Noot is the friendly mascot of NootBook, representing the cozy,
personal, and playful spirit behind the project. Whether you're starting
a new book, reaching the final chapter, or saving a thought worth
remembering, Noot is here to keep you company.

Because every reading journey deserves a little companion. **Noot
noot!**

```{=html}
<!-- Add the mascot illustration to docs/images/noot-mascot.png and uncomment the line below. -->
```
```{=html}
<!-- ![Meet Noot](docs/images/noot-mascot.png) -->
```

------------------------------------------------------------------------

## Features

### Your personal library

-   Keep your books organized in one place.
-   Sort books by reading status:
    -   To Read
    -   Reading
    -   Paused
    -   Finished
    -   Dropped
-   Open a dedicated detail screen for each book.

### Reading progress

-   Track progress by pages or chapters.
-   See your progress as a percentage with a visual progress indicator.
-   Keep useful reading dates, including when you started, your latest
    reading session, and when you finished a book.

### Book details

-   Add a custom cover or use a generated typographic cover.
-   Store details such as genre, language, and length.
-   Keep a synopsis alongside the rest of each book's information.

### Ratings and reviews

-   Rate books on a 0--5 star scale, including half-star ratings.
-   Write a personal review for a finished book.
-   Mark books as favourites.
-   Keep track of rereads where applicable.

### Notes linked to books

-   Create notes associated with a specific book.
-   Browse your notes separately from your library.
-   Favourite individual notes.

### A warm, book-inspired interface

NootBook follows a paper-and-ink visual direction, with a warm palette
and serif typography for book titles. The goal is to make the app feel
more like a personal reading journal than a spreadsheet.

------------------------------------------------------------------------

## Screenshots

Screenshots will be added here as the interface develops.

```{=html}
<!--
Add screenshots to docs/screenshots/ and replace this comment with image links, for example:

![NootBook library](docs/screenshots/library.png)
![Book details](docs/screenshots/book-details.png)
![Notes](docs/screenshots/notes.png)
-->
```

------------------------------------------------------------------------

## Built with

  -----------------------------------------------------------------------------------------------------------------------
  Technology                                                                          Purpose
  ----------------------------------------------------------------------------------- -----------------------------------
  [Kotlin](https://kotlinlang.org/)                                                   Main programming language

  [Jetpack Compose](https://developer.android.com/compose)                            Declarative Android UI

  [Material 3](https://m3.material.io/)                                               UI components and design system

  [Room](https://developer.android.com/training/data-storage/room)                    Local database and persistence

  [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)   UI state management

  [Kotlin Coroutines & Flow](https://kotlinlang.org/docs/coroutines-overview.html)    Asynchronous work and observable
                                                                                      data streams

  [Coil](https://coil-kt.github.io/coil/)                                             Image loading
  -----------------------------------------------------------------------------------------------------------------------

------------------------------------------------------------------------

## Architecture

NootBook follows the **MVVM (Model--View--ViewModel)** architecture and
separates its main responsibilities:

-   **Data layer:** local persistence and data models, including the
    Room database.
-   **UI layer:** Compose screens, reusable components, and the app
    theme.
-   **ViewModels:** screen state and UI-related logic.

The app uses Room for local data persistence, keeping the library and
notes stored on the device without requiring an account or a remote
service.

### Project structure

The source code is organized under the `eus.julen.nootbook` package. The
main areas include:

``` text
app/
└── src/
    └── main/
        ├── java/
        │   └── eus/julen/nootbook/
        │       ├── data/
        │       │   ├── local/
        │       │   │   ├── dao/
        │       │   │   ├── entity/
        │       │   │   └── relation/
        │       │   └── repository/
        │       ├── navigation/
        │       └── ui/
        │           ├── components/
        │           ├── screens/
        │           ├── theme/
        │           └── viewmodels/
        └── res/
```

*This is a high-level overview; individual files and packages may change
during development.*

------------------------------------------------------------------------

## Getting started

### Requirements

-   Android Studio
-   Android SDK compatible with the project's configured Gradle and
    Android plugin versions
-   An Android emulator or a physical Android device

The project uses the Gradle Wrapper, so you do not need to install
Gradle separately.

### Run the project

1.  Clone the repository:

    ``` bash
    git clone https://github.com/Diogiii/NootBook.git
    ```

2.  Open the cloned `NootBook` folder in Android Studio.

3.  Allow Android Studio to sync the Gradle project and download the
    required dependencies.

4.  Select an emulator or connect an Android device with USB debugging
    enabled.

5.  Run the `app` configuration.

### Build from the command line

On macOS or Linux:

``` bash
./gradlew assembleDebug
```

On Windows:

``` powershell
.\gradlew.bat assembleDebug
```

The debug APK is generated under:

``` text
app/build/outputs/apk/debug/
```

------------------------------------------------------------------------

## Roadmap

NootBook is a work in progress. The following items represent areas for
future improvements and ongoing development:

-   [ ] Refine the library and book-detail experience.
-   [ ] Improve note organization and navigation.
-   [ ] Add more ways to browse and filter books and notes.
-   [ ] Polish accessibility, animations, and responsive layouts.
-   [ ] Add the Noot mascot illustration and app screenshots.
-   [ ] Prepare release builds.

The roadmap may change as development continues.

------------------------------------------------------------------------

## Contributing

NootBook is currently a personal project, but suggestions, bug reports,
and feedback are welcome.

If you find a problem or have an idea:

1.  Check the existing
    [issues](https://github.com/Diogiii/NootBook/issues).
2.  Open a new issue with a clear description and, if possible, steps to
    reproduce the problem.
3.  For code contributions, open a pull request describing the change.

Please keep contributions focused and make sure the project builds
before submitting a pull request.

------------------------------------------------------------------------

## License

NootBook is licensed under the [MIT License](LICENSE).

------------------------------------------------------------------------

```{=html}
<p align="center">
```
Made with care for readers, note-takers, and people who like keeping a
little piece of every book.
```{=html}
</p>
```
