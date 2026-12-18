import XCTest
import ParamTools
@testable import Atmos

/// Replays inputs through the Swift parameter network and compares every parameter with the
/// values the Java solver gave (see `JavaReferenceData.swift`).
///
/// The Java version can't take a typed temperature (it fails with "°F is non-linear, cannot
/// convert"), so those cases aren't in the data; `AtmosNetworkTests` covers them.
final class JavaReferenceTests: XCTestCase {

    /// The units the data names its inputs in.
    private func unit(named name: String) -> Dimension {
        switch name {
        case "ft": return AtmosUnits.feet
        case "m": return AtmosUnits.meters
        case "km": return AtmosUnits.kilometers
        case "mi": return AtmosUnits.miles
        case "kn": return AtmosUnits.knots
        case "fps": return AtmosUnits.feetPerSecond
        case "ms": return AtmosUnits.metersPerSecond
        case "psf": return AtmosUnits.poundsForcePerSquareFoot
        case "Pa": return AtmosUnits.newtonsPerSquareMeter
        case "atm": return AtmosUnits.atmospheres
        case "slugft3": return AtmosUnits.slugsPerCubicFoot
        case "kgm3": return AtmosUnits.kilogramsPerCubicMeter
        case "F": return AtmosUnits.fahrenheit
        case "R": return AtmosUnits.rankine
        case "K": return AtmosUnits.kelvin
        case "C": return AtmosUnits.celsius
        case "1": return UnitRatio.unity
        default: fatalError("unknown unit \(name)")
        }
    }

    /// Relative tolerance. Altitudes found by the root solver are only as exact as its 0.1 m
    /// stopping rule, so a different last digit in `pow` or `exp` can move them a little.
    private func tolerance(for label: String, solvedForAltitude: Bool) -> Double {
        solvedForAltitude ? 2e-6 : 1e-9
    }

    func testEveryCaseMatchesJava() throws {
        XCTAssertGreaterThan(javaReferenceCases.count, 60)
        var compared = 0
        for c in javaReferenceCases {
            let db = try AtmosDatabase.make()
            for (label, value, unitName) in c.inputs {
                let param = try XCTUnwrap(db[label], "\(c.name): no parameter \(label)")
                try param.load(Quantity(value: value, unit: unit(named: unitName)))
            }
            // Cases where the altitude came from a root solve, not from a typed altitude.
            let solved = !c.inputs.contains { $0.0 == "altitude" }

            for (label, typed, expected, symbol) in c.expected {
                let param = try XCTUnwrap(db[label], "\(c.name): no parameter \(label)")
                let tag = "\(c.name) \(label)"

                XCTAssertEqual(param.isManuallyInput, typed || param.isManualOnly, "\(tag): typed or calculated")
                XCTAssertEqual(param.unit.symbol, symbol, "\(tag): unit")

                guard let expected else {
                    XCTAssertNil(param.value, "\(tag): should be undefined")
                    continue
                }
                guard let actual = param.value else {
                    XCTFail("\(tag): is undefined, Java gave \(expected)")
                    continue
                }
                let tol = tolerance(for: label, solvedForAltitude: solved)
                let scale = max(abs(expected), 1e-300)
                XCTAssertEqual(actual, expected, accuracy: tol * scale + 1e-300, "\(tag) [\(c.name)]")
                compared += 1
            }
        }
        XCTAssertGreaterThan(compared, 400)
    }
}
