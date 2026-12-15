import XCTest

extension XCUIApplication {
    func launchSkippingOnboarding() {
        launch()
        let skip = element("Bỏ qua")
        let tabBar = element("Lịch")
        let deadline = Date().addingTimeInterval(20)
        while Date() < deadline {
            if skip.exists {
                skip.tap()
                return
            }
            if tabBar.exists {
                return
            }
            usleep(300_000)
        }
    }

    func element(_ label: String) -> XCUIElement {
        descendants(matching: .any).matching(identifier: label).firstMatch
    }

    func element(startingWith prefix: String) -> XCUIElement {
        descendants(matching: .any).matching(NSPredicate(format: "label BEGINSWITH %@", prefix)).firstMatch
    }
}
