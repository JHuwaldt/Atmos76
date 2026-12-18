import SwiftUI
import ParamToolsUI

/// The program's name, version and credits (Java: appName, appVersion, appAuthor, appModDate and
/// `AboutBoxText.html`).
public enum AtmosInfo {
    public static let name = "Atmos76"
    public static let version = "2.0.0" // keep equal to MARKETING_VERSION in the Xcode project
    public static let author = "Joseph A. Huwaldt"
    public static let modDate = "December 18, 2026"

    /// What the About window shows.
    public static var about: AppInfo {
        AppInfo(name: name, version: version, modDate: modDate, author: author,
                authorEmail: "jhuwaldt@mac.com",
                tagline: "Program for calculating the properties of a U.S./ICAO 1976 Standard Atmosphere",
                homepage: URL(string: "https://github.com/JHuwaldt/Atmos76")!,
                homepageText: "github.com/JHuwaldt/Atmos76",
                splash: PackageImage.load("Splash", ext: "png", bundle: .module))
    }
}
