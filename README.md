<p align="center">
  <img src="shared/art/SplashScreen.png" alt="Atmos76: 1976 Standard Atmosphere, Engineering Analysis Program" width="545">
</p>

# Atmos76

Atmos76 calculates the properties of the U.S. 1976 Standard Atmosphere to an altitude of 1000 km. Type whichever values you know, such as altitude, a pressure ratio, an airspeed or the Mach number, in any of a wide choice of units. The other parameters are calculated as soon as there is enough information, in any order you like.

The 18 parameters are altitude (*h*), static density (*ρ*), pressure (*P*) and temperature (*T*), speed of sound (*a*), Mach number (*M*), true, equivalent and calibrated airspeed (*V*<sub>T</sub>, *V*<sub>E</sub>, *V*<sub>C</sub>), dynamic pressure (*q̄*), total density, pressure and temperature (*ρ*<sub>T</sub>, *P*<sub>T</sub>, *T*<sub>T</sub>), dynamic viscosity (*μ*), Reynolds number per unit length (*R*<sub>e</sub>/*l*) and the density, pressure and temperature ratios (*σ*, *δ*, *θ*). Every parameter has a help page with the equations used to find it.

Source code: <https://github.com/JHuwaldt/Atmos76>. Downloads for macOS, Windows and Linux are on the [Releases page](https://github.com/JHuwaldt/Atmos76/releases).

## Screen shots

Altitude and Mach number typed in, with the results shown in English units:

![Atmos76 with altitude 30000 ft and Mach 0.8 entered](shared/art/Screen_Shots/Example1.png)

Mach number and dynamic pressure typed in, with the altitude found from them and the results shown in SI units:

![Atmos76 with Mach 0.8 and dynamic pressure entered](shared/art/Screen_Shots/Example2.png)

## Two versions

Both versions read and write the same `.atm76` files.

| Folder | What it is |
| --- | --- |
| [`java/`](java) | The original Swing application, "Atmos76 (Java)". Needs Java 11 or later. Built with Ant or NetBeans. |
| [`swift/`](swift) | A SwiftUI version for macOS 13+ and iOS 16+. |
| [`shared/`](shared) | Files used by both: the help pages, an example `.atm76` file, the original artwork and the notes deriving the equations. |

## Building

Java, from `java/`:

```bash
ant compile        # classes only
ant macosbundle    # dist/Atmos76 (Java).app
```

Swift, from `swift/ParamTools/`:

```bash
swift test
```

The Swift app is the Xcode project in `swift/Atmos76 Project/`.

See [`CLAUDE.md`](CLAUDE.md) for more detail on the layout and the rules for working in this repository.

## License

Atmos76 is free software, released under the GNU General Public License, version 3 or later. The `jahuwaldt` library code it uses is released under the GNU Lesser General Public License, version 3 or later. The license texts are in [`java/Licenses`](java/Licenses).
