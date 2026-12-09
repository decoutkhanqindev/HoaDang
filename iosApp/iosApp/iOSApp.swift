import Shared
import SwiftUI

@main
struct iOSApp: App {
    init() {
        MainViewControllerKt.doInitKoinIos(widgetCenter: AppWidgetCenter())
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .onOpenURL { url in
                    MainViewControllerKt.openWidgetUrl(url: url.absoluteString)
                }
        }
    }
}
