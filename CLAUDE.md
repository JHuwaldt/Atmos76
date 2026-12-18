# CLAUDE.md

Guidance for Claude Code (claude.ai/code) in this repository.

## Purpose

Atmos76 calculates the properties of the U.S./ICAO 1976 Standard Atmosphere. The user types whichever values they know (altitude, pressure ratio, airspeeds, Mach number...) and the other 17 parameters are calculated. There are two versions that read and write the same `.atm76` files:

- `java/`: the original Swing app, "Atmos76 (Java)" (Java 11, Ant or NetBeans).
- `swift/`: a SwiftUI port for macOS 13+ and iOS 16+ (`swift/ParamTools` package plus `swift/Atmos76 Project`).
- `shared/`: help pages (`resources/help`) and `Example.atm76`, a file saved by the Java app, used by both.

## Build and test

Use a clean environment if the shell sets `LD`, `CC` or `CXX` (conda does); they break the builds.

Java (from `java/`):

```bash
env -u LD -u CC -u CXX ant compile        # classes only, into bin/
env -u LD -u CC -u CXX ant macosbundle    # dist/Atmos76 (Java).app
./buildDistributions.sh                    # Windows, Linux, source and Mac archives into dist/ (uses git archive HEAD, so commit first)
```

There is no Java test suite. To check behaviour, write a throwaway class outside the repository, in the default package, that builds the network the way `Atmos76.initParams` does, and run it with `-cp "<out>:bin:src:resources:lib/*"`.

Swift:

```bash
cd swift/ParamTools
env -i HOME=$HOME PATH=/usr/bin:/bin:/usr/sbin:/sbin swift test [--filter AtmosTests]
cd "swift/Atmos76 Project"   # the app
env -i HOME=$HOME PATH=/usr/bin:/bin:/usr/sbin:/sbin xcodebuild -project Atmos76.xcodeproj -scheme Atmos76 -destination 'platform=macOS' build
```

## Swift layout (`swift/ParamTools`)

- `ParamTools`: the generic parameter engine (`Param`, `ParamDatabase`, `ParamMethod`, units, number format). **Shared with Wing Geometry.**
- `ParamToolsUI`: generic SwiftUI (`ParamRowView`, `SymbolLabel`, `HelpView`, `AboutView`, `ParamDocument`, `LaunchBehavior`). **Shared with Wing Geometry.**
- `Atmos`: this app's calculations. `StdAtmos1976` (the model, a value type), `Roots` (Brent), `AtmosMethods` (the 41 formulas), `AtmosVerifiers`, `AtmosDatabase` (labels, units, tooltips, method order), `AtmosUnits`, `Atm76File`.
- `AtmosUI`: `AtmosDocument`, `AtmosView`, symbols and About text.
- `swift/Atmos76 Project`: the Xcode project (a text `project.xcproj`), Info.plist with the `.atm76` type, and the app icon. It references `../ParamTools` and `../../shared/resources` (the `help` folder is bundled as is).

## Rules

- **Shared Swift files are copies.** `Sources/ParamTools`, `Sources/ParamToolsUI` and `Tests/ParamToolsTests` exist byte for byte in `~/Programming/WingGeometry/swift/ParamTools` too. Keep them identical: when you change one, change the other (the sync skill `synch-swift-paramtools` does this).
- Formulas do their math in SI through the unit-checked readers (`try q[0].kelvins`), so display units never matter. Temperatures are always absolute: the Java `thetafn_T` fails on a typed temperature, the Swift one does not.
- Method order in `AtmosDatabase` matters (the first usable method wins) and matches `Atmos76.initParams`. Labels are also the keys in saved files, so don't rename them.
- `JavaReferenceData.swift` and `JavaModelData.swift` are generated from the Java program; don't edit them by hand. To regenerate, build the network in a throwaway Java class, print every parameter for each input case, and convert.
- Don't put the user's real e-mail address in commits; commits use the GitHub noreply address.
