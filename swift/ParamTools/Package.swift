// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "ParamTools",
    platforms: [.macOS(.v13), .iOS(.v16)],
    products: [
        .library(name: "ParamTools", targets: ["ParamTools"]),
        .library(name: "ParamToolsUI", targets: ["ParamToolsUI"]),
    ],
    targets: [
        // Generic parameter engine (no app knowledge, no UI). Shared with Wing Geometry.
        .target(name: "ParamTools"),
        // Generic SwiftUI pieces: parameter row, help, About, launch behavior. Shared with Wing Geometry.
        .target(name: "ParamToolsUI", dependencies: ["ParamTools"]),
        .testTarget(name: "ParamToolsTests", dependencies: ["ParamTools"]),
        .testTarget(name: "ParamToolsUITests", dependencies: ["ParamToolsUI", "ParamTools"]),
    ]
)
