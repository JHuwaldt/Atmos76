#!/bin/sh
# Script used to collect together and archive the various distributions.
# Run it from the java folder after "ant jar" and "ant macosbundle".

# The MacOS distribution can only be created on a MacOS platform
# but this can be commented out for running this on other platforms.

# The Source distribution is made from the whole Git repository at HEAD, so
# commit your changes first.

# Version number, from build.xml.
VERSION=$(sed -n 's/.*name="version" value="\([^"]*\)".*/\1/p' build.xml | head -1)

# Folder holding the original developer's third-party sources.
MYJAVALIB=../../Java/MyJavaLib

# The jar file that "ant jar" builds.
JAR=jars/Atmos76.jar

# Build the windows distribution.
DEST_FILE_PFX="Atmos76_${VERSION}_Windows"
DEST_DIR="dist/$DEST_FILE_PFX"
rm -rf "$DEST_DIR"
mkdir -p "$DEST_DIR"
mkdir "$DEST_DIR/Licenses"
cp Licenses/*.* "$DEST_DIR/Licenses/."
cp "$JAR" "$DEST_DIR/."
cp README.txt "$DEST_DIR/."
fold -s "$DEST_DIR/README.txt" > "$DEST_DIR/tmp.txt"
unix2dos -n "$DEST_DIR/tmp.txt" "$DEST_DIR/README.txt"
rm "$DEST_DIR/tmp.txt"
(cd dist && rm -f "$DEST_FILE_PFX.zip" && zip -9 -l -r "$DEST_FILE_PFX.zip" "$DEST_FILE_PFX")

# Build the Linux distribution.
DEST_FILE_PFX="Atmos76_${VERSION}_Linux_and_Others"
DEST_DIR="dist/$DEST_FILE_PFX"
rm -rf "$DEST_DIR"
mkdir -p "$DEST_DIR"
mkdir "$DEST_DIR/Licenses"
cp Licenses/*.* "$DEST_DIR/Licenses/."
cp "$JAR" "$DEST_DIR/."
cp README.txt "$DEST_DIR/."
tar -cvzf "dist/$DEST_FILE_PFX.tgz" -C dist "$DEST_FILE_PFX"

# Build the source code distribution.
DEST_FILE_PFX="Atmos76_${VERSION}_Source"
DEST_DIR="dist/$DEST_FILE_PFX"
rm -rf "$DEST_DIR"
mkdir -p "$DEST_DIR"
(cd .. && git archive HEAD) | tar -x -C "$DEST_DIR"
mkdir -p "$DEST_DIR/java/dist"
cp "$JAR" "$DEST_DIR/java/dist/."
mkdir "$DEST_DIR/Third_Party"
cp -r "$MYJAVALIB/JARs/jscience-4.3" "$DEST_DIR/Third_Party/."
rm -rf "$DEST_DIR/Third_Party/jscience-4.3/api"
cp -r "$MYJAVALIB/JARs/JSR-275_0.9.4_mod" "$DEST_DIR/Third_Party/."
cp -r "$MYJAVALIB/NativeJavaApplicationStub" "$DEST_DIR/Third_Party/."
cp -r "$MYJAVALIB/universal_jre-main" "$DEST_DIR/Third_Party/."
cp -r "$MYJAVALIB/JarBundler-master" "$DEST_DIR/Third_Party/."
find "$DEST_DIR/Third_Party" -name .DS_Store -delete
(cd dist && rm -f "$DEST_FILE_PFX.zip" && zip -9 -r "$DEST_FILE_PFX.zip" "$DEST_FILE_PFX")

# Build the MacOS distribution.
DEST_FILE_PFX="Atmos76_Java_${VERSION}_MacOS"
DEST_DIR="dist/$DEST_FILE_PFX"
rm -rf "$DEST_DIR"
mkdir -p "$DEST_DIR"
mkdir "$DEST_DIR/Licenses"
cp Licenses/*.* "$DEST_DIR/Licenses/."
cp -R "dist/Atmos76 (Java).app" "$DEST_DIR/Atmos76 (Java).app"
cp README.txt "$DEST_DIR/."
ln -s /Applications "$DEST_DIR/Applications"
rm -f "dist/$DEST_FILE_PFX.dmg"
hdiutil create "dist/$DEST_FILE_PFX.dmg" -srcfolder "$DEST_DIR" -fs HFS+ -format UDZO -volname "Atmos76 (Java)" -ov
