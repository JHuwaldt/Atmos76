import XCTest
import ParamTools
import Atmos
@testable import AtmosUI

final class AtmosDocumentTests: XCTestCase {

    func testOpensTheJavaFile() throws {
        let url = URL(fileURLWithPath: #filePath)
            .deletingLastPathComponent().deletingLastPathComponent()
            .deletingLastPathComponent().deletingLastPathComponent()
            .deletingLastPathComponent().appendingPathComponent("shared/Example.atm76")
        let doc = try AtmosDocument(atm76Data: Data(contentsOf: url))
        XCTAssertEqual(try XCTUnwrap(doc.database["sigma"]?.value), 0.37472681599181096, accuracy: 1e-9)
    }

    func testSaveThenOpen() throws {
        let doc = AtmosDocument()
        try doc.enter(30000 * 0.3048 / 0.3048, into: try XCTUnwrap(doc.database["altitude"]), undoManager: nil)
        let data = try doc.snapshot(contentType: .atmos76)
        let again = try AtmosDocument(atm76Data: data)
        XCTAssertEqual(try XCTUnwrap(again.database["delta"]?.value), try XCTUnwrap(doc.database["delta"]?.value), accuracy: 1e-12)
    }

    func testUndoAndClearAll() throws {
        let doc = AtmosDocument()
        let undo = UndoManager()
        undo.groupsByEvent = false
        undo.beginUndoGrouping()
        try doc.enter(10000, into: try XCTUnwrap(doc.database["altitude"]), undoManager: undo)
        undo.endUndoGrouping()
        XCTAssertNotNil(doc.database["P"]?.value)
        undo.undo()
        XCTAssertNil(doc.database["altitude"]?.value)

        try doc.enter(10000, into: try XCTUnwrap(doc.database["altitude"]), undoManager: nil)
        try doc.clearAll(undoManager: nil)
        XCTAssertNil(doc.database["P"]?.value)
    }

    func testSymbolsCoverEveryParameter() {
        XCTAssertEqual(Set(AtmosSymbols.table.keys), Set(AtmosDatabase.labels))
    }
}

/// Set ATM76_OUT to a path to have this write a file for the Java app to read back.
final class WriteForJavaTests: XCTestCase {
    func testWriteSample() throws {
        guard let path = ProcessInfo.processInfo.environment["ATM76_OUT"] else { throw XCTSkip("ATM76_OUT not set") }
        let doc = AtmosDocument()
        try XCTUnwrap(doc.database["altitude"]).changeUnit(to: AtmosUnits.meters)
        try doc.enter(9144, into: try XCTUnwrap(doc.database["altitude"]), undoManager: nil)
        try doc.enter(0.8, into: try XCTUnwrap(doc.database["M"]), undoManager: nil)
        try doc.snapshot(contentType: .atmos76).write(to: URL(fileURLWithPath: path))
    }
}
