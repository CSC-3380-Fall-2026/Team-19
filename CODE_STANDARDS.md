
# Shuffly — Team 19 Code Standards

These standards document the coding conventions and development practices used for the Shuffly Java project.

## 1. Language and Technology

- Use Java 17 as the project's target Java version.
- Use JavaFX 21.0.4 for the desktop user interface.
- Use Apache Maven to manage dependencies and build the project.
- Use JUnit 5 for automated tests.

## 2. Naming Conventions

Follow standard Java naming conventions:

- **Classes and interfaces:** PascalCase (e.g., `SpotifyService`, `ShuffleManager`).
- **Methods and variables:** camelCase (e.g., `getLikedSongs`, `currentTrack`).
- **Constants:** UPPER_SNAKE_CASE (e.g., `CLIENT_ID`).
- **Packages:** lowercase names.

Use descriptive names that communicate the purpose of classes, methods, and variables.

## 3. Code Organization

- Organize Java classes into packages based on their responsibilities.
- Keep UI components separate from application logic and service integrations.
- Keep Spotify API interactions within the appropriate service or integration classes.
- Avoid unnecessarily large classes and methods.
- Reuse existing functionality rather than duplicating code.

## 4. Formatting and Readability

- Use consistent indentation and formatting throughout Java files.
- Use descriptive method and variable names.
- Keep methods focused on a clear responsibility.
- Add comments when they clarify complex or non-obvious behavior.
- Remove unused imports and unnecessary code.

## 5. Error Handling and Security

- Handle exceptions appropriately rather than silently ignoring errors.
- Avoid hardcoding credentials, passwords, or other sensitive information.
- Load Spotify application credentials through environment variables.
- Never commit secrets or private credentials to the repository.
- Provide useful error messages when required configuration is missing.

## 6. Testing

- Use JUnit 5 for automated unit tests.
- Run the Maven test suite before submitting changes.
- Verify that the application builds and launches successfully.
- Test relevant functionality when modifying existing features.

## 7. Git and Collaboration

- Create feature branches from the `development` branch.
- Use descriptive branch names that identify the task.
- Make commits with meaningful messages describing the changes.
- Submit completed work through pull requests into `development`.
- Use `development` to integrate and test team changes.
- Merge tested and stable changes from `development` into `main`.
- Keep `main` in a working, runnable state.
- Include clear descriptions of changes in pull requests.
