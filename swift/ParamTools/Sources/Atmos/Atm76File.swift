import Foundation
#if canImport(FoundationXML)
import FoundationXML
#endif
import ParamTools

public enum Atm76Error: Error, LocalizedError {
    case malformed(String)
    case unknownParameter(String)
    case unknownUnit(String, parameter: String)
    case incompatibleUnit(String, parameter: String)

    public var errorDescription: String? {
        switch self {
        case .malformed(let why):
            return "This is not a valid Atmos76 file (\(why))."
        case .unknownParameter(let label):
            return "Parameter \(label) not found in database."
        case .unknownUnit(let unit, let parameter):
            return "Unknown unit \"\(unit)\" for parameter \(parameter)."
        case .incompatibleUnit(let unit, let parameter):
            return "The unit \"\(unit)\" can't be used for parameter \(parameter)."
        }
    }
}

/// The contents of a `.atm76` file: a few comment lines, the manually-input parameters
/// ("Inputs") and the calculated ones ("Outputs"). Same XML layout the Java app reads and writes.
///
/// Like the Java reader, `apply` uses ONLY the inputs; the outputs are recalculated.
/// Note that a `.atm76` file is a *sequence* of top-level elements (no single root), which
/// XMLParser rejects, so `init(data:)` wraps the text in a root element first.
public struct Atm76File: Equatable {

    public struct Entry: Equatable {
        public var label: String
        public var value: Double
        public var unit: String             // e.g. "ft", "psf", "°F", "slug/ft³", "" (dimensionless)
        public init(label: String, value: Double, unit: String) {
            self.label = label; self.value = value; self.unit = unit
        }
    }

    public static let fileExtension = "atm76"

    public var comments: [String]
    public var inputs: [Entry]
    public var outputs: [Entry]

    public init(comments: [String] = [], inputs: [Entry] = [], outputs: [Entry] = []) {
        self.comments = comments
        self.inputs = inputs
        self.outputs = outputs
    }

    // MARK: Reading

    public init(data: Data) throws {
        guard var text = String(data: data, encoding: .utf8) else {
            throw Atm76Error.malformed("the file is not UTF-8 text")
        }
        if text.hasPrefix("\u{FEFF}") { text.removeFirst() }
        if let decl = text.range(of: #"^\s*<\?xml[^>]*\?>"#, options: .regularExpression) {
            text.removeSubrange(decl)
        }
        let wrapped = "<Atm76File>" + text + "</Atm76File>"

        let reader = Reader()
        let parser = XMLParser(data: Data(wrapped.utf8))
        parser.delegate = reader
        guard parser.parse(), reader.failure == nil else {
            let why = reader.failure ?? parser.parserError?.localizedDescription ?? "unreadable XML"
            throw Atm76Error.malformed(why)
        }
        self.init(comments: reader.comments, inputs: reader.inputs, outputs: reader.outputs)
    }

    private final class Reader: NSObject, XMLParserDelegate {
        enum Section { case none, comments, inputs, outputs }
        var section = Section.none
        var comments: [String] = []
        var inputs: [Entry] = []
        var outputs: [Entry] = []
        var currentLabel: String?
        var failure: String?

        func parser(_ parser: XMLParser, didStartElement elementName: String, namespaceURI: String?,
                    qualifiedName qName: String?, attributes attributeDict: [String: String] = [:]) {
            switch elementName {
            case "Comments": section = .comments
            case "Inputs":   section = .inputs
            case "Outputs":  section = .outputs
            case "String":
                if section == .comments { comments.append(attributeDict["value"] ?? "") }
            case "Param":
                currentLabel = attributeDict["label"]
            case "Parameter":
                guard let label = currentLabel else { return }
                guard let text = attributeDict["value"], let number = Double(text) else {
                    failure = "bad value for parameter \(label)"
                    parser.abortParsing()
                    return
                }
                let entry = Entry(label: label, value: number, unit: attributeDict["unit"] ?? "")
                switch section {
                case .inputs:  inputs.append(entry)
                case .outputs: outputs.append(entry)
                default: break
                }
            default: break
            }
        }
    }

    // MARK: Writing

    public func encoded() -> Data {
        var out = "<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"
        out += "<Comments>\n"
        for c in comments { out += "\t<String value=\"\(Self.escape(c))\"/>\n" }
        out += "</Comments>\n"
        for (name, list) in [("Inputs", inputs), ("Outputs", outputs)] {
            out += "<\(name)>\n"
            for e in list {
                out += "\t<Param label=\"\(Self.escape(e.label))\">\n"
                out += "\t\t<Parameter value=\"\(e.value)\" unit=\"\(Self.escape(e.unit))\"/>\n"
                out += "\t</Param>\n"
            }
            out += "</\(name)>\n"
        }
        return Data(out.utf8)
    }

    private static func escape(_ s: String) -> String {
        s.replacingOccurrences(of: "&", with: "&amp;")
         .replacingOccurrences(of: "<", with: "&lt;")
         .replacingOccurrences(of: ">", with: "&gt;")
         .replacingOccurrences(of: "\"", with: "&quot;")
    }

    // MARK: Database <-> file

    /// Snapshot of a database for saving: manually-input parameters go in `inputs`, the rest in
    /// `outputs`, each in the database's order and in the unit currently shown. Undefined
    /// parameters are left out (Java would have written them with no usable value).
    public static func capture(_ db: ParamDatabase, date: Date = Date(),
                               appName: String = "Atmos76", appVersion: String = "2.0.0") -> Atm76File {
        let day = DateFormatter(); day.dateStyle = .medium; day.timeStyle = .none
        let time = DateFormatter(); time.dateStyle = .none; time.timeStyle = .medium
        var file = Atm76File(comments: [
            "File created by:  \(appName), \(appVersion)",
            "Date written:  \(day.string(from: date)) at \(time.string(from: date))",
        ])
        for p in db {
            guard let v = p.value else { continue }
            let entry = Entry(label: p.label, value: v, unit: UnitSymbols.symbol(for: p.unit))
            if p.isManuallyInput { file.inputs.append(entry) } else { file.outputs.append(entry) }
        }
        return file
    }

    /// Loads the inputs into `db` (which should be empty/cleared), exactly as the Java reader does:
    /// each becomes a manual input, converted into the parameter's current unit, and dependents
    /// recalculate. With `restoreUnits`, the units shown in the file are also restored for every
    /// parameter in the file, inputs and outputs (the Java version ignores them).
    public func apply(to db: ParamDatabase, restoreUnits: Bool = false) throws {
        func resolve(_ e: Entry) throws -> (Param, Dimension) {
            guard let param = db[e.label] else { throw Atm76Error.unknownParameter(e.label) }
            guard let unit = UnitSymbols.unit(for: e.unit) else {
                throw Atm76Error.unknownUnit(e.unit, parameter: e.label)
            }
            guard unit.isCompatible(with: param.unit) else {
                throw Atm76Error.incompatibleUnit(e.unit, parameter: e.label)
            }
            return (param, unit)
        }

        for e in inputs {
            let (param, unit) = try resolve(e)
            if restoreUnits { param.changeUnit(to: unit) }
            try param.load(Quantity(value: e.value, unit: unit))
        }
        if restoreUnits {
            for e in outputs {
                let (param, unit) = try resolve(e)
                param.changeUnit(to: unit)
            }
        }
    }
}

/// Unit names as they appear in `.atm76` files: what the Java units library prints for each unit
/// (`Unit.toString()`), plus a few spellings that are easier to type by hand.
enum UnitSymbols {
    private static let aliases: [String: [String]] = [
        "℃": ["°C", "C"],
        "°R": ["R"],
        "°F": ["F"],
        "1/ft": ["ft⁻¹", "1/foot"],
        "1/m": ["m⁻¹"],
        "1/in": ["in⁻¹"],
        "1/cm": ["cm⁻¹"],
    ]

    private static let table: [(symbols: [String], unit: Dimension)] =
        (AtmosUnits.allUnits + [UnitRatio.unity]).map { unit in
            ([unit.symbol] + (aliases[unit.symbol] ?? []), unit)
        }

    static func unit(for symbol: String) -> Dimension? {
        table.first { $0.symbols.contains(symbol) }?.unit
    }

    static func symbol(for unit: Dimension) -> String {
        table.first { $0.unit == unit }?.symbols[0] ?? unit.symbol
    }
}
