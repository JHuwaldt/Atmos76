README for:  Atmos76 (1976 Standard Atmosphere), SwiftUI version
Written by:  Joseph A. Huwaldt
Version:  2.0.0
Date:  December 18, 2026


Atmos76 calculates the properties of the U.S. 1976 Standard Atmosphere to an altitude of 1000 km. Type in the parameters that you know (such as altitude) with the appropriate units, and the other properties are calculated automatically, in any order. Press the "?" button next to a parameter for the equations used to calculate it.

Atmos76 reads and writes the same .atm76 files as the Java version, "Atmos76 (Java)". Example.atm76 is a sample file (30000 ft at Mach 0.8) that you can open from the application.


Installation Instructions:

You should have received this application as a compressed disk image file (Atmos76_Swift_#.#.#_MacOS.dmg). This disk image file, when mounted (by double-clicking on it), should contain the application icon (Atmos76), this readme file (README.txt), a sample file (Example.atm76), and some license related legalese.

To install this program, simply drag the Atmos76 icon to a convenient location on your hard drive. In macOS this is usually the "Applications" directory, but you are free to put it anywhere you want.

This version requires macOS 13 or later.

On macOS the security settings will prevent you from being able to run this program since it was downloaded from the internet and does not have an Apple Developer ID signature (I am not an "identified developer").  After trying to run it for the first time and dismissing the warnings, you will need to do the following:

1) Open System Settings
2) Open Privacy & Security
3) Scroll down to "Security"
4) Find a message saying that Atmos76 was prevented from running because it is from an unknown developer and click the "Open Anyway" button.

You should be able to run Atmos76 from then on.

Alternatively, you can remove the quarantine flag that macOS puts on downloaded files, using the Terminal.  Copy the application to its final location first, then open Terminal and run the following command (adjust the path if you put the application somewhere other than "Applications"):

    xattr -dr com.apple.quarantine "/Applications/Atmos76.app"

After that the application should start with a double-click.  You can also drag the application icon onto the Terminal window after typing "xattr -dr com.apple.quarantine " (with a trailing space) to fill in the path.


License:

This program is free software; you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation; either version 3 of the License, or (at your option) any later version.

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more details.

You should have received a copy of the GNU General Public License along with this program.  If not, see <https://www.gnu.org/licenses/>.
