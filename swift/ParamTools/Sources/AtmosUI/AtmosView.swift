import SwiftUI
import ParamTools
import ParamToolsUI
import Atmos

/// The atmosphere window: header and the 18 parameter fields in three columns (one column on an
/// iPhone), as in the Java window.
public struct AtmosView: View {
    @ObservedObject var document: AtmosDocument
    @Environment(\.undoManager) private var undoManager
    @Environment(\.colorScheme) private var colorScheme
    @State private var alert: AlertInfo?
    #if os(iOS)
    @State private var showAbout = false
    #endif

    public init(document: AtmosDocument) {
        self.document = document
    }

    #if os(iOS)
    @Environment(\.horizontalSizeClass) private var sizeClass
    @Environment(\.verticalSizeClass) private var heightClass
    private var columnCount: Int { sizeClass == .compact ? 1 : 3 }
    /// True on an iPhone (either way up), where the header is cut to one line.
    private var isSmallScreen: Bool { sizeClass == .compact || heightClass == .compact }
    #else
    private var columnCount: Int { 3 }
    private var isSmallScreen: Bool { false }
    #endif

    public var body: some View {
        ScrollView {
            VStack(spacing: 0) {
                header
                Divider()
                LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 8, alignment: .top),
                                         count: columnCount),
                          alignment: .leading, spacing: 10) {
                    ForEach(AtmosDatabase.rows.flatMap { $0 }, id: \.self) { label in
                        if let param = document.database[label] {
                            ParamRowView(param: param, document: document, report: report)
                        }
                    }
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 10)
            }
        }
        .background(panelColor)
        .environment(\.paramSymbols, AtmosSymbols.table)
        .toolbar {
            #if os(iOS)
            ToolbarItem {
                Button { showAbout = true } label: { Label("About", systemImage: "info.circle") }
            }
            #endif
        }
        #if os(iOS)
        .sheet(isPresented: $showAbout) { AboutView(info: AtmosInfo.about) }
        #endif
        #if os(macOS)
        .frame(minWidth: 640, idealWidth: 700, minHeight: 360, idealHeight: 420)
        #endif
        .alert(alert?.title ?? "", isPresented: Binding(get: { alert != nil }, set: { if !$0 { alert = nil } }),
               presenting: alert) { _ in
            Button("OK", role: .cancel) {}
        } message: { info in
            Text(info.message)
        }
    }

    /// Light grey behind the fields, as in the Java window.
    private var panelColor: Color {
        colorScheme == .dark ? Color(white: 0.17) : Color(white: 0.925)
    }

    /// On a small screen the author and date are left to the About screen, to make room for
    /// more parameters.
    private var header: some View {
        HStack(alignment: isSmallScreen ? .firstTextBaseline : .top) {
            if isSmallScreen {
                Text("1976 Standard Atmosphere").font(.headline)
            } else {
                VStack(alignment: .leading, spacing: 5) {
                    Text("1976 Standard Atmosphere").font(.headline)
                    Text("\(AtmosInfo.name) Version \(AtmosInfo.version)")
                }
                VStack(alignment: .leading, spacing: 5) {
                    Text("Written by: \(AtmosInfo.author)")
                    Text(AtmosInfo.modDate)
                }
                .padding(.leading, 40)
            }
            Spacer()
            Button("Clear All") { clearAll() }
                .help("Resets all the parameters in this window.")
        }
        .font(.callout)
        .padding(.horizontal, 20)
        .padding(.vertical, isSmallScreen ? 6 : 10)
    }

    private func clearAll() {
        do {
            try document.clearAll(undoManager: undoManager)
        } catch {
            report("Update Error", error.localizedDescription)
        }
    }

    private func report(_ title: String, _ message: String) {
        alert = AlertInfo(title: title, message: message)
    }
}

struct AlertInfo: Identifiable {
    let id = UUID()
    let title: String
    let message: String
}

#if os(macOS)
/// Replaces the standard About menu item with our About window. Attach with `.commands { AtmosCommands() }`.
public struct AtmosCommands: Commands {
    @Environment(\.openWindow) private var openWindow

    public init() {}

    public var body: some Commands {
        CommandGroup(replacing: .appInfo) {
            Button("About \(AtmosInfo.name)") { openWindow(id: AboutView.windowID) }
        }
    }
}
#endif
