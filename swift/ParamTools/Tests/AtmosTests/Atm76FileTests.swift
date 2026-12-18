import XCTest
import ParamTools
@testable import Atmos

final class Atm76FileTests: XCTestCase {

    /// A file the Java app's own writer made (30000 ft and Mach 0.8), kept at shared/Example.atm76.
    private var exampleURL: URL {
        URL(fileURLWithPath: #filePath)
            .deletingLastPathComponent().deletingLastPathComponent()      // AtmosTests, Tests
            .deletingLastPathComponent().deletingLastPathComponent()      // ParamTools, swift
            .deletingLastPathComponent().appendingPathComponent("shared/Example.atm76")
    }

    func testReadsJavaFile() throws {
        let file = try Atm76File(data: Data(contentsOf: exampleURL))
        XCTAssertEqual(file.comments.count, 2)
        XCTAssertEqual(file.inputs.map(\.label), ["altitude", "M"])
        XCTAssertEqual(file.outputs.count, 16)
        XCTAssertEqual(file.inputs[0].unit, "ft")
        XCTAssertEqual(file.outputs.first { $0.label == "rho" }?.unit, "slug/ft³")
    }

    /// Opening the Java file gives the same outputs Java saved in it.
    func testApplyGivesTheOutputsJavaSaved() throws {
        let file = try Atm76File(data: Data(contentsOf: exampleURL))
        let db = try AtmosDatabase.make()
        try file.apply(to: db)
        for e in file.outputs {
            let p = try XCTUnwrap(db[e.label])
            let unit = try XCTUnwrap(UnitSymbols.unit(for: e.unit), e.unit)
            let have = try XCTUnwrap(p.quantity).value(in: unit)
            XCTAssertEqual(have, e.value, accuracy: abs(e.value) * 1e-9 + 1e-300, e.label)
            XCTAssertFalse(p.isManuallyInput, e.label)
        }
        XCTAssertTrue(try XCTUnwrap(db["altitude"]).isManuallyInput)
        XCTAssertTrue(try XCTUnwrap(db["M"]).isManuallyInput)
    }

    func testEveryUnitSymbolRoundTrips() throws {
        for unit in AtmosUnits.allUnits + [UnitRatio.unity] {
            XCTAssertTrue(UnitSymbols.unit(for: UnitSymbols.symbol(for: unit)) === unit, unit.symbol)
        }
        XCTAssertTrue(UnitSymbols.unit(for: "°C") === AtmosUnits.celsius)
    }

    func testWriteThenReadKeepsInputsAndOutputs() throws {
        let db = try AtmosDatabase.make()
        try XCTUnwrap(db["altitude"]).changeUnit(to: AtmosUnits.kilometers)
        XCTAssertNil(try XCTUnwrap(db["altitude"]).enter(9.144))
        XCTAssertNil(try XCTUnwrap(db["M"]).enter(0.8))

        let data = Atm76File.capture(db).encoded()
        let back = try Atm76File(data: data)
        XCTAssertEqual(back.inputs.map(\.label), ["altitude", "M"])
        XCTAssertEqual(back.inputs[0].unit, "km")

        let db2 = try AtmosDatabase.make()
        try back.apply(to: db2, restoreUnits: true)
        XCTAssertEqual(try XCTUnwrap(db2["altitude"]).unit.symbol, "km")
        XCTAssertEqual(try XCTUnwrap(db2["VT"]?.value), try XCTUnwrap(db["VT"]?.value), accuracy: 1e-9)
    }

    func testRejectsGarbage() {
        XCTAssertThrowsError(try Atm76File(data: Data("<Inputs><Param label=\"x\"><Parameter value=\"abc\" unit=\"\"/></Param>".utf8)))
    }
}
