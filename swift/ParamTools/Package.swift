// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "ParamTools",
    platforms: [.macOS(.v13), .iOS(.v16)],
    products: [
        .library(name: "ParamTools", targets: ["ParamTools"]),
        .library(name: "ParamToolsUI", targets: ["ParamToolsUI"]),
        .library(name: "Atmos", targets: ["Atmos"]),
    ],
    targets: [
        // Generic parameter engine (no app knowledge, no UI). Shared with Wing Geometry.
        .target(name: "ParamTools"),
        // Generic SwiftUI pieces: parameter row, help, About, launch behavior. Shared with Wing Geometry.
        .target(name: "ParamToolsUI", dependencies: ["ParamTools"]),
        // The atmosphere model, formulas, parameter database and file format.
        .target(name: "Atmos", dependencies: ["ParamTools"]),
        .testTarget(name: "ParamToolsTests", dependencies: ["ParamTools"]),
        .testTarget(name: "AtmosTests", dependencies: ["Atmos", "ParamTools"]),
        .testTarget(name: "ParamToolsUITests", dependencies: ["ParamToolsUI", "ParamTools"]),
    ]
)
