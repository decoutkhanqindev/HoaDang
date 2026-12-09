import Shared
import WidgetKit

final class AppWidgetCenter: WidgetCenterBridge {
    func reloadAllTimelines() {
        WidgetCenter.shared.reloadAllTimelines()
    }

    func currentKinds(completion: @escaping ([String]) -> Void) {
        WidgetCenter.shared.getCurrentConfigurations { result in
            completion((try? result.get())?.map(\.kind) ?? [])
        }
    }
}
