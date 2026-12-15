import XCTest

final class SystemSheetsUITests: XCTestCase {
    private var app: XCUIApplication!

    override func setUp() {
        continueAfterFailure = false
        app = XCUIApplication()
        app.launchSkippingOnboarding()
    }

    func testSharingAFestivalOpensTheShareSheet() {
        app.element("Lễ Việt").tap()
        app.element(startingWith: "Tết ông Công ông Táo").tap()
        app.element("Chia sẻ").tap()

        XCTAssertTrue(app.otherElements["ActivityListView"].waitForExistence(timeout: 15))
    }

    func testExportingABackupOpensTheSavePicker() {
        openBackup()
        app.element("Xuất file").tap()

        XCTAssertTrue(app.otherElements["Browse View (Picker)"].waitForExistence(timeout: 15))
        XCTAssertTrue(app.buttons["DOCPicker.actionButton"].exists)
    }

    func testRestoringABackupOpensTheFilePicker() {
        openBackup()
        app.element("Chọn file").tap()

        XCTAssertTrue(app.otherElements["Browse View (Picker)"].waitForExistence(timeout: 15))
    }

    func testChoosingAPortraitOpensThePhotoPickerThenTheCropScreen() {
        app.element("Lịch").tap()
        app.element("Ngày giỗ & sự kiện").tap()
        app.element("Thêm ngày giỗ").tap()
        app.element("Chọn ảnh").tap()

        XCTAssertTrue(app.scrollViews["photosView_content_scroll_view"].waitForExistence(timeout: 15))
        app.images.matching(identifier: "PXGGridLayout-Info").firstMatch.tap()

        XCTAssertTrue(app.element("Canh khung ảnh").waitForExistence(timeout: 15))
        XCTAssertTrue(app.element("Dùng ảnh này").exists)
    }

    private func openBackup() {
        app.element("Cài đặt").tap()
        app.element("Sao lưu và khôi phục").tap()
    }
}
