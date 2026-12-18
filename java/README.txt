README for:  Atmos76 (1976 Standard Atmosphere)
Written by:  Joseph A. Huwaldt <jhuwaldt@mac.com>
Version:  2.0.0
Date:  December 18, 2026
Web site:  http://thehuwaldtfamily.org/java/Applications/StdAtmosphere/StdAtmosphere.html


This Java program models the U.S. 1976 Standard Atmosphere properties to an altitude of 1000 km with an easy to use interface.  Simply type in the parameters that you know (such as altitude) with the appropriate units, and the other properties will be calculated automatically.  Parameters can be entered in any order in a wide variety of units.  As soon as enough information has been entered, the remaining parameters will be updated automatically.

Installation Instructions:

macOS:
You should have received this application as a compressed disk image file (Atmos76_Java_#.#.#_MacOS.dmg). This disk image file, when mounted (by double-clicking on it), should contain the application icon (Atmos76 (Java)), this readme file (README.txt), and some license related legalese.

To install this program, simply drag the Atmos76 (Java) icon to a convenient location on your hard drive. In macOS this is usually the "Applications" directory, but you are free to put it anywhere you want.

The application file should work properly on macOS 14.5 and later right out of the box. No additional software required (you do not need to have Java installed).

On macOS the security settings will prevent you from being able to run these programs since they were downloaded from the internet and do not have an Apple Developer ID signature (I am not an "identified developer").  After trying to run one for the first time and dismissing the warnings, you will need to do the following:

1) Open System Settings
2) Open Privacy & Security
3) Scroll down to "Security"
4) Find a message saying that Atmos76 was prevented from running because it is from an unknown developer and click the "Open Anyway" button.

You should be able to run Atmos76 from then on.

Alternatively, you can remove the quarantine flag that macOS puts on downloaded files, using the Terminal.  Copy the application to its final location first, then open Terminal and run the command for the version you installed (adjust the path if you put the application somewhere other than "Applications"):

    xattr -dr com.apple.quarantine "/Applications/Atmos76.app"
    xattr -dr com.apple.quarantine "/Applications/Atmos76 (Java).app"

After that the application should start with a double-click.  You can also drag the application icon onto the Terminal window after typing "xattr -dr com.apple.quarantine " (with a trailing space) to fill in the path.


Windows:
You will first have to make sure that you have a Java 11 or later Java Runtime Environment (JRE) installed on your computer.  If you do not, you can get it from: https://www.java.com or an open source version from http://azul.com.

You should have received this application as a ZIP archive file (Atmos76_#.#.#_Windows.zip). Uncompress this archive.  It contains an double-clickable JAR file named "Atmos76.jar", this readme file and some license information.

To install this program, simply drag the Atmos76.jar file to a convenient location on your hard drive.  It should work from anywhere.


Linux (and many flavors of UNIX):
You will first have to make sure that you have a Java 11 or later JRE installed on your computer and on your search path.  If you do not, you can get it from: https://www.java.com or an open source version from http://azul.com.

You should have received this application as a compressed archive file (Atmos76_#.#.#_Linux_and_Others.tgz). After decompressing this file using "tar -xvzf Atmos76_#.#.#_Linux_and_Others.tgz", you will get a file named Atmos76.jar, this read me file and some license information.  This is a "double-clickable" jar file, or you can run it from the command line using:

java -jar Atmos76.jar

You may want to create a shell script to do this for you.


Revision History:
Version: 2.0.0 18-DEC-2026
* Added a SwiftUI version of Atmos76 for macOS and iOS that reads and writes the same .atm76 files. This Java application is now called "Atmos76 (Java)".
* Changed the license to the GNU General Public License version 3 or later (the library code is under the GNU Lesser General Public License version 3 or later).
* Fixed a bug where typing in a temperature in degrees Fahrenheit or Celsius would fail.
* Fixed a bug where files containing a Reynolds number per unit length (1/ft) could not be read back in.
* Made the help pages more concise and equations easier to read.

Version: 1.6.5c 26-NOV-2026
* Fixed an issue with running on macOS 27.2. Other OS versions are unchanged.

Version: 1.6.5b 05-FEB-2025
* Fixed an issue with running on MacOS 15.1. Other OS versions are unchanged.

Version: 1.6.5 13-APR-2024
* Fixed a bug where setting dynamic pressure to a very small value and Mach number to large values would fail to give the correct altitude.

Version: 1.6.4 14-DEC-2023
* Fixed a but on on-MacOS platforms that was introduced with the last update.

Version: 1.6.3 08-DEC-2023
* Modified to remove the seriously out of date MRJAdapter and Bare Bones Browser Launcher libraries and replaced them with the now standard java.awt.Desktop class.
* Modified MacOS application bundle to work better on modern versions of MacOS.
* The MacOS version has a Java 11 compatible JRE bundled with the application (you do not need to have Java installed to run this version).

Version: 1.6.2 09-OCT-2020
Fixed a bug with an underlying library (MRJAdapter) that wasn't compatible with recent versions of Java (Java 15 in particular).

Version 1.6.1     17-JUN-2015
This update fixes a serious bug in the calculation of temperature and pressure at altitudes between 120 and 500 km that resulted in erroneous results in that altitude range.

Version 1.6.0     08-FEB-2014
This update adds support for saving atmosphere parameters to a file and reading them back in.  This allows the user to save off a set of inputs and recall them at a later time.  This version now requires Java 1.6 or later.

Version 1.5.1     30-JUN-2012
Fixed a bug that prevented the user from entering a number that started with a minus sign or decimal point.

Version 1.5.0     18-FEB-2012
Updated to extend the altitude range for the atmosphere model from the previous limit of 86 km to a new limit of 1000 km.  Above 1000 km, it is recommended that the value at 1000 km be used.

Version 1.4.0     30-JUL-2011
This is a minor update that modernizes much of the code base, changes the package used for units, and fixes a number of user interface bugs.  This is also the first release that does not require an installer on Windows and Linux/UNIX.

Version: 1.3.3    27-JAN-2008
Fixed a bug with MacOS X 10.5 and picked up some minor improvements to underlying libraries.

Version: 1.3.2    05-JUL-2005
Updated to new versions of underlying libraries fixing some minor user interface glitches.  Added pop-up descriptions for each parameter.

Version 1.3.1    22-MAY-2004
Switched to a new installer program that will work under Windows XP.  No other significant changes.

Version 1.3.0    01-MAY-2004
No significant functional changes for Windows & Unix users.  Picked up new low level libraries that make the program better behaved on MacOS X.  It is now difficult to tell this program apart from a native MacOS X program.

Version 1.2.0	20-OCT-2003
Improved ability to find required image resources on various platforms.  Can now only enter numbers in text fields (text is validated as entered).  Picked up latest versions of underlying libraries with numerous small improvements.

Version 1.1.5	22-MAY-2002
Minor code cleanups in preparation for the 1st public release of the source code.

Version 1.1.4
Began tracking the revision history for this program. This release (1.1.4) fixed a bug with the "Clear" button not clearing everything. Also picks up new versions of some underlying libraries and adds support for MacOS X application bundles for resource storage.


Legal Notice:
Atmos76 is a program for calculating the properties of a U.S. 1976 Standard Atmosphere.
Copyright (C) 1998-2025  Joseph A. Huwaldt

This program is free software; you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation; either version 3 of the License, or (at your option) any later version.

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more details.

You should have received a copy of the GNU General Public License along with this program.  If not, see <https://www.gnu.org/licenses/>.

The source code for this program is available for download here:
http://thehuwaldtfamily.org/java/Applications/StdAtmosphere/StdAtmosphere.html

Feel free to contact me if you have any problems or questions about this program.

Ad astra,

Joseph A. Huwaldt
jhuwaldt@mac.com
