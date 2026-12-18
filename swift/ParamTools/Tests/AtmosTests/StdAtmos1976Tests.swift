import XCTest
@testable import Atmos

final class StdAtmos1976Tests: XCTestCase {

    /// The model at altitudes on and around every layer boundary, against the Java model.
    func testMatchesJavaModel() throws {
        for r in javaModelRows where r.z > 0 {   // Java skips its calculation at exactly 0 m (the preset is exactly 1).
            let m = try StdAtmos1976(altitude: r.z)
            let tag = "z=\(r.z)"
            XCTAssertEqual(m.theta, r.theta, accuracy: abs(r.theta) * 1e-12, "theta \(tag)")
            XCTAssertEqual(m.delta, r.delta, accuracy: abs(r.delta) * 1e-12, "delta \(tag)")
            XCTAssertEqual(m.sigma, r.sigma, accuracy: abs(r.sigma) * 1e-12, "sigma \(tag)")
            XCTAssertEqual(m.speedOfSoundRatio, r.cs, accuracy: abs(r.cs) * 1e-12, "cs \(tag)")
        }
    }

    func testSeaLevel() throws {
        let m = try StdAtmos1976(altitude: 0)
        XCTAssertEqual(m.theta, 1, accuracy: 1e-6)
        XCTAssertEqual(m.delta, 1, accuracy: 1e-6)
    }

    func testOutOfRangeThrows() {
        XCTAssertThrowsError(try StdAtmos1976(altitude: -1))
        XCTAssertThrowsError(try StdAtmos1976(altitude: 1_000_001))
    }
}
