#!/bin/sh
# Builds the Release app and the macOS disk image in swift/dist.
# Run it from the swift folder. It needs a login session (Finder sets the icon size).
set -e

# Version number, from the Xcode project.
PROJ="Atmos76 Project/Atmos76.xcodeproj"
VERSION=$(sed -n 's/.*"MARKETING_VERSION": "\([^"]*\)".*/\1/p' "$PROJ/project.xcproj" | head -1)

NAME="Atmos76_Swift_${VERSION}_MacOS"
BUILD=$(mktemp -d)
STAGE="dist/$NAME"
mkdir -p dist

# Build the Release app in a scratch folder (xcodebuild must not see the shell's LD, CC or CXX).
env -u LD -u CC -u CXX xcodebuild -project "$PROJ" -scheme Atmos76 -configuration Release \
    -destination 'platform=macOS' -derivedDataPath "$BUILD" build | tail -3

# Collect the disk image contents.
rm -rf "$STAGE"
mkdir -p "$STAGE/Licenses"
cp -R "$BUILD/Build/Products/Release/Atmos76.app" "$STAGE/"
cp ../java/Licenses/*.* "$STAGE/Licenses/"
cp README.txt "$STAGE/"
cp ../shared/Example.atm76 "$STAGE/"
ln -s /Applications "$STAGE/Applications"

../scripts/makeDmg.sh "$STAGE" "Atmos76" "dist/$NAME.dmg" "Atmos76.app"
rm -rf "$STAGE" "$BUILD"
hdiutil verify "dist/$NAME.dmg" | tail -1
ls -l "dist/$NAME.dmg"
