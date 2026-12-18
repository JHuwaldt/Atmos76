import SwiftUI
import UniformTypeIdentifiers
import ParamTools
import ParamToolsUI
import Atmos

public extension UTType {
    /// The `.atm76` file type. The identifier must match the "Exported Type Identifier" in the
    /// app's Info.plist.
    static let atmos76 = UTType(exportedAs: "com.huwaldt.atmos76.atm76", conformingTo: .xml)
}

/// One open atmosphere window: its parameter database, plus reading, writing and undo.
/// Replaces the Java app's per-window `_pdb`, `readFile` and `saveFile`.
public final class AtmosDocument: ReferenceFileDocument, ParamDocument {

    public typealias Snapshot = Data

    public static var readableContentTypes: [UTType] { [.atmos76] }
    public static var writableContentTypes: [UTType] { [.atmos76] }

    public let database: ParamDatabase

    /// A new, empty document.
    public init() {
        database = Self.makeDatabase()
    }

    /// A document loaded from the bytes of an `.atm76` file.
    public init(atm76Data data: Data) throws {
        let db = Self.makeDatabase()
        try Atm76File(data: data).apply(to: db)
        database = db
    }

    public convenience init(configuration: ReadConfiguration) throws {
        guard let data = configuration.file.regularFileContents else {
            throw CocoaError(.fileReadCorruptFile)
        }
        try self.init(atm76Data: data)
    }

    private static func makeDatabase() -> ParamDatabase {
        do {
            return try AtmosDatabase.make()
        } catch {
            preconditionFailure("The atmosphere parameter database could not be set up: \(error)")
        }
    }

    // MARK: Saving

    public func snapshot(contentType: UTType) throws -> Data {
        Atm76File.capture(database, appName: AtmosInfo.name, appVersion: AtmosInfo.version).encoded()
    }

    public func fileWrapper(snapshot: Data, configuration: WriteConfiguration) throws -> FileWrapper {
        FileWrapper(regularFileWithContents: snapshot)
    }

    // MARK: Editing (`enter` and `setManual` come from `ParamDocument`)

    /// The "Clear All" button.
    public func clearAll(undoManager: UndoManager?) throws {
        try replaceAll(with: Atm76File(), actionName: "Clear All", undoManager: undoManager)
    }

    /// Resets everything, then loads `file` (including the units it was saved with). Undoable.
    private func replaceAll(with file: Atm76File, actionName: String, undoManager: UndoManager?) throws {
        let previous = Atm76File.capture(database)
        try database.clearAll()
        try file.apply(to: database, restoreUnits: true)
        guard let undoManager else { return }
        undoManager.registerUndo(withTarget: self) { document in
            try? document.replaceAll(with: previous, actionName: actionName, undoManager: undoManager)
        }
        undoManager.setActionName(actionName)
    }
}
