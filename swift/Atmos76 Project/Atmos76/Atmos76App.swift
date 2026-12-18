import SwiftUI
import AtmosUI
import ParamToolsUI

@main
struct Atmos76App: App {
    #if os(macOS)
    // No empty window beside the documents restored from the last quit.
    @NSApplicationDelegateAdaptor private var launchDelegate: LaunchDelegate
    #endif

    var body: some Scene {
        DocumentGroup(newDocument: { AtmosDocument() }) { file in
            AtmosView(document: file.document)
        }
        .commands {
            #if os(macOS)
            AtmosCommands()         // Mac: About menu item
            #endif
        }

        #if os(macOS)
        Window("About Atmos76", id: AboutView.windowID) {
            AboutView(info: AtmosInfo.about)
        }
        .windowResizability(.contentSize)
        #endif
    }
}
