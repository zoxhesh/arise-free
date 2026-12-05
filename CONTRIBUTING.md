# Contributing to Arise Free

Thank you for your interest in contributing to Arise Free! This document provides guidelines for contributing to the project.

## Code of Conduct

By participating in this project, you agree to abide by our Code of Conduct. Please be respectful and inclusive in all interactions.

## How to Contribute

### Reporting Bugs

1. Check if the bug has already been reported in Issues
2. Create a new issue with:
   - Clear title describing the bug
   - Steps to reproduce
   - Expected vs actual behavior
   - Device/OS version
   - Screenshots if applicable

### Suggesting Features

1. Check existing feature requests
2. Create a feature request issue with:
   - Clear description of the feature
   - Use cases and benefits
   - Any relevant mockups or references

### Code Contributions

1. **Fork** the repository
2. **Create a branch** for your feature/fix:
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. **Make your changes** following the coding standards
4. **Test your changes** thoroughly
5. **Submit a Pull Request** with:
   - Clear description of changes
   - Reference to related issues
   - Screenshots for UI changes

## Development Setup

### Prerequisites
- Android Studio Koala (2024.1.1) or later
- JDK 17
- Android SDK 34

### Building
```bash
# Clone your fork
git clone https://github.com/yourusername/arise-free.git
cd arise-free

# Build debug APK
./gradlew assembleDebug

# Run tests
./gradlew test

# Run lint
./gradlew lint
```

## Coding Standards

### Kotlin Style
- Follow [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use `ktlint` for formatting (configured in project)
- 4-space indentation
- Max line length: 120 characters

### Compose Guidelines
- Use Material 3 components
- Follow Compose best practices
- Prefer stateless composables
- Use `remember` and `derivedStateOf` appropriately

### Architecture
- Follow MVVM + Clean Architecture
- Keep business logic in ViewModels/UseCases
- Use Repository pattern for data
- Dependency injection with Hilt

### Git Commit Messages
Follow [Conventional Commits](https://www.conventionalcommits.org/):
```
type(scope): description

[optional body]

[optional footer]
```

Types: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`

## Pull Request Process

1. Ensure all tests pass
2. Update documentation if needed
3. Add tests for new features
4. Ensure lint passes
5. Request review from maintainers
6. Address review feedback
7. Maintainer will merge after approval

## Testing

### Unit Tests
```bash
./gradlew testDebugUnitTest
```

### UI Tests
```bash
./gradlew connectedDebugAndroidTest
```

### Test Coverage
- Aim for >80% coverage on new code
- Test ViewModels, Repositories, UseCases
- Use Turbine for Flow testing
- Use MockK for mocking

## Adding Exercises

To add new exercises:
1. Add to `SeedData.kt` in `data/seed/`
2. Include all required fields (name, muscle group, equipment, etc.)
3. Add instructions and tips
4. Test in exercise library

## Adding Programs

To add new programs:
1. Add to `SeedData.kt` in `data/seed/`
2. Create corresponding workouts
3. Ensure workout IDs match
3. Set appropriate difficulty and equipment

## Translation

To add a new language:
1. Create `values-<lang>/strings.xml`
2. Translate all strings
3. Test with device language changed

## Questions?

Feel free to open a discussion or ask in the PR/comments.

Thank you for contributing! 💪