# MediTrack — Setup Instructions

## 1. Prerequisites

| Tool | Version | Notes |
|---|---|---|
| JDK | 20 | Check with `java -version` |
| Git | Any recent version | Check with `git --version` |
| IntelliJ IDEA | Any recent version | Community edition is enough |

You do **not** need to install Gradle. The Gradle Wrapper (`gradlew` / `gradlew.bat`) in the repository downloads the correct version on first use, so the first build needs internet access.

## 2. Get the code

```powershell
git clone <repository-url>
cd MediTrack
git checkout feature/member-1-foundation
```

Use the branch that matches your stage:

| Member | Branch |
|---|---|
| 1 | `feature/member-1-foundation` |
| 2 | `feature/member-2-services` |
| 3 | `feature/member-3-billing` |
| 4 | `feature/member-4-integration` |

Never commit directly to `main`. Pull the latest merged `main` before starting your stage.

## 3. Verify your Java installation

```powershell
java -version
```

Expected: a Java 20 version string such as `java version "20.0.1"`.

## 4. Open in IntelliJ IDEA

1. **File > Open** and select the project folder (the one containing `build.gradle.kts`).
2. Choose **Open as Project** and trust the project if asked.
3. Wait for the Gradle import to finish.
4. In **File > Project Structure > Project**, set the SDK to JDK 20.
5. In **Settings > Build, Execution, Deployment > Build Tools > Gradle**, set **Gradle JVM** to JDK 20.

## 5. Build and test from the command line

Windows PowerShell:

```powershell
.\gradlew.bat clean test build
```

macOS / Linux:

```bash
./gradlew clean test build
```

A successful run ends with `BUILD SUCCESSFUL`.

To compile only:

```powershell
.\gradlew.bat clean compileJava
```

## 6. Run the Java fundamentals demo

```powershell
.\gradlew.bat compileJava
java -cp build\classes\java\main org.airtribe.meditrack.BasicsDemo
```

In IntelliJ you can instead open `BasicsDemo.java` and click the green run arrow beside `main`.

The full console application (`Main`) is delivered in Stage 4. Until then `.\gradlew.bat run` fails because `org.airtribe.meditrack.Main` does not exist yet. That is expected.

## 7. Troubleshooting

| Problem | Fix |
|---|---|
| `JAVA_HOME is not set` | Set `JAVA_HOME` to your JDK 20 folder and reopen the terminal |
| Wrong Java version reported | Put the JDK 20 `bin` folder first in `PATH`, or fix Gradle JVM in IntelliJ |
| `gradlew.bat` is not recognized | Run it as `.\gradlew.bat` from the project root |
| Gradle cannot download dependencies | Check your internet connection and any proxy settings |
| `error: release version 20 not supported` | The JDK running Gradle is older than 20; switch to JDK 20 |

## 8. Screenshots

Add screenshots to `docs/images/` and update this section.

| Screenshot | Expected file | Status |
|---|---|---|
| JDK 20 version output | `docs/images/java-version.png` | PLACEHOLDER — not yet captured |
| Successful Gradle build | `docs/images/gradle-build.png` | PLACEHOLDER — not yet captured |
| BasicsDemo console output | `docs/images/basics-demo.png` | PLACEHOLDER — not yet captured |