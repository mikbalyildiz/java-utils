# Contributing

**English** | [Türkçe](../tr/KATKI.md)

Thanks for taking the time to improve java-utils. Bug reports, fixes and new
helpers are all welcome.

## Before you open a pull request

1. Open an issue first for anything larger than a small fix, so we can
   agree on the API.
2. Build and run the tests:

   ```sh
   mvn -f en/code/pom.xml verify
   mvn -f tr/kodlar/pom.xml verify
   ```

3. Every change goes into both trees: `en/code` (English comments) and
   `tr/kodlar` (the same code with Turkish comments). Update the module's
   README in both when you add or change a public function.

## Code style

- Java 17, no dependencies outside the JDK (JUnit for tests only).
- The build uses `-Xlint:all -Werror`; keep it free of warnings.
- Document public classes and methods with Javadoc.
- New code comes with JUnit 5 tests in the module's `src/test`.
- Formatting follows `.editorconfig`.

## Commit messages

[Conventional Commits](https://www.conventionalcommits.org/) with the
module as scope, for example `feat(commons-tr): add TurkishStrings.initials` or
`fix(mini-cache): count loads only once`.
