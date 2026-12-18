import XCTest
import ParamTools
@testable import Atmos

/// Checks the Java version can't pass (it fails on typed temperatures), and what the Swift
/// version does differently on purpose.
final class AtmosNetworkTests: XCTestCase {

    private func make() throws -> ParamDatabase { try AtmosDatabase.make() }

    private func enter(_ db: ParamDatabase, _ label: String, _ value: Double) throws -> String? {
        try XCTUnwrap(db[label]).enter(value)
    }

    /// The Java sea-to-30000 ft check: sigma 0.374727, delta 0.297544, theta 0.794029.
    func testAltitudeCheckValues() throws {
        let db = try make()
        XCTAssertNil(try enter(db, "altitude", 30000))
        XCTAssertEqual(try XCTUnwrap(db["sigma"]?.value), 0.374727, accuracy: 1e-6)
        XCTAssertEqual(try XCTUnwrap(db["delta"]?.value), 0.297544, accuracy: 1e-6)
        XCTAssertEqual(try XCTUnwrap(db["theta"]?.value), 0.794029, accuracy: 1e-6)
    }

    /// Typing the temperature works in every unit (Java threw "°F is non-linear").
    func testTypedTemperatureInEveryUnit() throws {
        let t = -47.83112691772271                      // °F at 30000 ft
        let want = 0.794028751837859
        for (unit, value) in [(AtmosUnits.fahrenheit, t),
                              (AtmosUnits.kelvin, (t + 459.67) * 5 / 9),
                              (AtmosUnits.rankine, t + 459.67),
                              (AtmosUnits.celsius, (t - 32) * 5 / 9)] as [(Dimension, Double)] {
            let db = try make()
            let p = try XCTUnwrap(db["T"])
            p.changeUnit(to: unit)
            XCTAssertNil(try p.enter(value), unit.symbol)
            XCTAssertEqual(try XCTUnwrap(db["theta"]?.value), want, accuracy: 1e-9, unit.symbol)
            XCTAssertEqual(try XCTUnwrap(db["altitude"]?.value), 30000, accuracy: 0.5, unit.symbol)
        }
    }

    /// Total temperature and Mach number give the static temperature.
    func testTotalTemperatureWithMach() throws {
        let db = try make()
        _ = try enter(db, "M", 0.8)
        _ = try enter(db, "TT", 4.884248836808808)      // °F, from the 30000 ft / M 0.8 file
        XCTAssertEqual(try XCTUnwrap(db["T"]?.value), -47.83112691772271, accuracy: 1e-6)
    }

    /// Changing the units shown does not change the answer.
    func testDisplayUnitsDoNotMatter() throws {
        let a = try make(), b = try make()
        let alt = try XCTUnwrap(b["altitude"])
        alt.changeUnit(to: AtmosUnits.kilometers)
        let p = try XCTUnwrap(b["P"])
        p.changeUnit(to: AtmosUnits.atmospheres)
        XCTAssertNil(try enter(a, "altitude", 30000))
        XCTAssertNil(try alt.enter(30000 * 0.3048 / 1000))
        XCTAssertEqual(try XCTUnwrap(a["P"]?.quantity).value(in: UnitPressure.newtonsPerMetersSquared),
                       try XCTUnwrap(p.quantity).value(in: UnitPressure.newtonsPerMetersSquared), accuracy: 1e-6)
    }

    /// Out-of-range input is corrected, with the ratios corrected silently.
    func testVerifiers() throws {
        let db = try make()
        let message = try enter(db, "altitude", -100)
        XCTAssertNotNil(message)
        XCTAssertEqual(try XCTUnwrap(db["altitude"]?.value), 0)

        let db2 = try make()
        XCTAssertNil(try enter(db2, "theta", 1.5))
        XCTAssertEqual(try XCTUnwrap(db2["theta"]?.value), 1)
    }

    func testEveryParameterHasHelpAndSummary() throws {
        let db = try make()
        XCTAssertEqual(db.map(\.label), AtmosDatabase.labels)
        for p in db {
            XCTAssertNotNil(p.helpPage, p.label)
            XCTAssertFalse((p.summary ?? "").isEmpty, p.label)
        }
        XCTAssertEqual(Set(AtmosDatabase.rows.flatMap { $0 }), Set(AtmosDatabase.labels))
    }
}
