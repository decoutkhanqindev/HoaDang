import XCTest

final class MainTabsUITests: XCTestCase {
    override func setUp() {
        continueAfterFailure = false
    }

    func testFestivalsTabShowsUpcomingOccasions() {
        let app = XCUIApplication()
        app.launchSkippingOnboarding()

        let tab = app.element("Lễ Việt")
        XCTAssertTrue(tab.waitForExistence(timeout: 15))
        tab.tap()

        XCTAssertTrue(app.element("Cả năm").waitForExistence(timeout: 10))
    }
}
