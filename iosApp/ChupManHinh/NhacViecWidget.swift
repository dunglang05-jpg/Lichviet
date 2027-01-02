import XCTest

/// Thử trên máy ảo: thông báo nhắc việc có được đặt và hiện ra không; widget có trong thư viện và vẽ đúng không.
final class NhacViecWidget: XCTestCase {
    private let app = XCUIApplication()
    private let home = XCUIApplication(bundleIdentifier: "com.apple.springboard")
    private let out = ProcessInfo.processInfo.environment["LV_ANH"] ?? NSTemporaryDirectory()

    override func setUp() { continueAfterFailure = true }

    private func shot(_ name: String) throws {
        Thread.sleep(forTimeInterval: 1.5)
        try XCUIScreen.main.screenshot().pngRepresentation.write(to: URL(fileURLWithPath: out).appendingPathComponent(name + ".png"))
    }

    private func co(_ text: String) -> XCUIElement {
        home.descendants(matching: .any).matching(NSPredicate(format: "label CONTAINS %@", text)).firstMatch
    }

    func test1NhacViec() throws {
        app.launchEnvironment["LV_NHAC"] = "1"
        app.launch()
        let allow = home.buttons["Allow"]
        XCTAssertTrue(allow.waitForExistence(timeout: 20), "Không thấy hộp thoại xin quyền thông báo")
        try shot("n1-xin-quyen")
        allow.tap()
        let note = co("Đang chờ")
        XCTAssertTrue(note.waitForExistence(timeout: 30), "Thông báo không hiện")
        try shot("n2-thong-bao")
        print("THÔNG BÁO: \(note.label)")
        XCTAssertTrue(note.label.contains("Đang chờ 60"), "Số lời nhắc đặt sẵn không đúng: \(note.label)")
    }

    func test2Widget() throws {
        // Dữ liệu mẫu để biết widget có đọc được của ứng dụng không: sự kiện riêng và tuần bắt đầu Chủ nhật.
        let c = Calendar.current.dateComponents([.day, .month], from: Date().addingTimeInterval(5 * 86400))
        app.launchArguments = ["-settings.mondayFirst", "<false/>", "-events.list",
            "<string>[{\"id\":1,\"title\":\"Sinh nhật Mẹ\",\"day\":\(c.day!),\"month\":\(c.month!),\"isLunar\":false}]</string>"]
        app.launch()
        Thread.sleep(forTimeInterval: 4)
        XCUIDevice.shared.press(.home)
        Thread.sleep(forTimeInterval: 2)
        // Giữ vào chỗ trống trên màn hình chính để vào chế độ sửa.
        home.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.72)).press(forDuration: 2.5)
        try shot("w1-sua")
        let edit = home.buttons["Edit"]
        if edit.waitForExistence(timeout: 5) { edit.tap() }
        let add = home.buttons["Add Widget"]
        if add.waitForExistence(timeout: 5) { add.tap() }
        let search = home.searchFields.firstMatch
        guard search.waitForExistence(timeout: 10) else {
            try shot("w2-loi"); print(home.debugDescription)
            return XCTFail("Không mở được thư viện widget")
        }
        search.tap()
        search.typeText("Lich Viet")
        try shot("w2-tim")
        // Hệ thống có thể cần thêm thời gian để nhận widget mới cài: xóa rồi gõ lại.
        for _ in 0..<4 where home.staticTexts.matching(NSPredicate(format: "label BEGINSWITH 'No Results'")).firstMatch.exists {
            Thread.sleep(forTimeInterval: 8)
            home.buttons["Clear text"].tap()
            search.typeText("Lich Viet")
            Thread.sleep(forTimeInterval: 2)
        }
        let cell = home.cells.matching(NSPredicate(format: "label CONTAINS 'Lịch Việt'")).firstMatch
        let muc = cell.waitForExistence(timeout: 5) ? cell : home.staticTexts["Lịch Việt"].firstMatch
        guard muc.waitForExistence(timeout: 5) else {
            print(home.debugDescription)
            return XCTFail("Không thấy Lịch Việt trong thư viện widget")
        }
        muc.tap()
        Thread.sleep(forTimeInterval: 6)
        for i in 1...4 {
            try shot("w3-\(i)")
            // Chữ trong ảnh xem trước của thư viện không đọc được bằng máy: xem ảnh w3-2 phải có "Còn 5 ngày: Sinh nhật Mẹ", w3-4 tháng bắt đầu Chủ nhật.
            if i < 4 { home.swipeLeft(); Thread.sleep(forTimeInterval: 2) }
        }
        // Thêm widget Tháng ra màn hình chính rồi chụp.
        let them = home.buttons.matching(NSPredicate(format: "label CONTAINS 'Add Widget'")).firstMatch
        if them.exists { them.tap() } else { print(home.debugDescription); XCTFail("Không thấy nút thêm widget") }
        Thread.sleep(forTimeInterval: 3)
        XCUIDevice.shared.press(.home)
        Thread.sleep(forTimeInterval: 4)
        try shot("w4-man-hinh-chinh")
    }
}
