# Upgrade Plan: unimarket-backend (jdk25-20261203)

- **Generated**: 2026-12-03
- **HEAD Branch**: N/A
- **HEAD Commit ID**: N/A

## Available Tools

**JDKs**
- JDK 17: C:\Program Files\Java\jdk-17 (base/baseline)
- JDK 25: C:\Users\js8an\.jdk\jdk-25.0.5.1+2 (required for execution)

**Build Tools**
- Maven 3.9.15: C:\Users\js8an\.m2\wrapper\dists\apache-maven-3.9.15\0226a00282e400185496f3b60ec5a3f029cbdc6893912937d4876d57695224e1\bin\mvn.cmd

## Guidelines

- Java runtime compatibility only.
- Preserve unrelated dependencies and application behavior.
- The React frontend is out of scope.

> Note: You can add any specific guidelines or constraints for the upgrade process here if needed, bullet points are preferred.

## Options

- Working branch: N/A
- Run tests before and after the upgrade: true

## Upgrade Goals

- Java 25 (latest LTS)

## Technology Stack

| Technology/Dependency | Current | Min Compatible Version | Why Incompatible |
|---|---:|---:|---|
| Java | 17 | 25 | User requested latest LTS |
| Spring Boot | 3.3.5 | 3.5.16 | 3.3.5 repackage plugin cannot read Java 25 class files (major 69); the 3.5 line provides required compatibility |
| Maven | 3.9.15 | 3.9+ | Compatible |
| maven-surefire-plugin | Parent-managed | 3.0+ | Existing Java 21/25 agent flags preserve test compatibility |

## Derived Upgrades

- Set the Spring Boot `java.version` property to 25.
- Update the documented Java prerequisite to 25.
- No dependency, framework, source, or configuration upgrade is otherwise required.

## Impact Analysis

#### Dependency Changes

| File | Dependency | Current | Action | Target | Reason |
|---|---|---|---|---|---|
| pom.xml | java.version | 17 | upgrade | 25 | User requested runtime upgrade |
| pom.xml | spring-boot-starter-parent | 3.3.5 | upgrade | 3.5.16 | Required by Maven repackage compatibility with Java 25 class files |

#### Source Code Changes

| File | Location | Current | Required Change | Reason |
|---|---|---|---|---|
| None | - | - | No source rewrite identified | Compatibility scan found no removed JDK APIs or javax/jakarta migration issue |

#### Configuration Changes

| File | Property/Setting | Current | Required Change | Reason |
|---|---|---|---|---|
| README.md | Java prerequisite | Java 17 or superior | Java 25 | Keep workspace documentation consistent |

#### CI/CD Changes

No CI/CD Java version configuration was found.

#### Risks & Warnings

- **Byte Buddy/Mockito on Java 25**: Test agents may reject a newer VM. **Mitigation**: Existing Surefire flags enable dynamic agent loading and experimental Byte Buddy support; verify with the full test suite.
- **No wrapper in the backend**: Builds use the available Maven 3.9.15 executable. **Mitigation**: Verify Maven and JDK together during validation.

## Upgrade Steps

- Step 1: Setup Environment
  - **Rationale**: Ensure Java 25 is available.
  - **Changes to Make**: Install and verify Temurin JDK 25.
  - **Verification**: `java -version` under JDK 25; JDK path exists.

- Step 2: Setup Baseline
  - **Rationale**: Establish the pre-upgrade build and test baseline with JDK 17.
  - **Changes to Make**: None.
  - **Verification**: `mvn clean compile test-compile -q && mvn clean test -q`; baseline passed.

- Step 3: Upgrade Java Runtime to 25
  - **Rationale**: Apply the only required project configuration changes.
  - **Changes to Make**: Update `pom.xml` java.version and README prerequisite.
  - **Verification**: `mvn clean test-compile -q` with JDK 25.

- Step 4: Final Validation
  - **Rationale**: Validate the target runtime and all behavior-preserving tests.
  - **Changes to Make**: Fix any Java 25 build or test issues found.
  - **Verification**: `mvn clean test -q` and `mvn clean verify -q` with JDK 25.
