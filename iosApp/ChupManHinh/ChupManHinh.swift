import XCTest

/// Mở từng màn hình trên máy ảo và lưu ảnh vào thư mục LV_ANH. Bấm theo tọa độ vì giao diện vẽ bằng Compose.
final class ChupManHinh: XCTestCase {
    private let app = XCUIApplication()
    private let out = ProcessInfo.processInfo.environment["LV_ANH"] ?? NSTemporaryDirectory()

    private func shot(_ name: String) throws {
        Thread.sleep(forTimeInterval: 3)
        XCTAssertEqual(app.state, .runningForeground, "Ứng dụng bị văng ở \(name)")
        let png = XCUIScreen.main.screenshot().pngRepresentation
        try png.write(to: URL(fileURLWithPath: out).appendingPathComponent(name + ".png"))
    }

    private func tap(_ x: Double, _ y: Double) {
        app.coordinate(withNormalizedOffset: CGVector(dx: x, dy: y)).tap()
    }

    private func tab(_ i: Int) { tap((Double(i) * 2 + 1) / 10, 0.93) }

    override func setUp() {
        continueAfterFailure = true
        app.launchEnvironment["LV_CHUP"] = "1"
        // Hồ sơ mẫu để các tiện ích có nội dung (ghi đè NSUserDefaults chỉ trong lần chạy này).
        for (k, v) in ["birthD": 15, "birthM": 8, "birthY": 1990, "birthYear": 1990, "birthHour": 9] {
            app.launchArguments += ["-settings.\(k)", "<integer>\(v)</integer>"]
        }
        app.launchArguments += ["-settings.userName", "Nguyễn An"]
    }

    private func find(_ label: String) -> XCUIElement {
        app.descendants(matching: .any).matching(NSPredicate(format: "label == %@", label)).firstMatch
    }

    /// Mở lần lượt mọi tiện ích, mỗi cái chụp một ảnh.
    func testTienIch() throws {
        let tools = ["Vận Hạn Năm", "Tình Duyên", "Lá Số Tử Vi", "Lá Số Bát Tự", "Tổng Quan Vận Mệnh", "Nổi Bật Hôm Nay",
                     "Xem Tuổi Hợp Nhau", "Tư Vấn Phong Thủy", "Gieo Quẻ Hỏi Việc", "Chọn Tên Hay", "Thành Viên Gia Đình", "Đổi Ngày",
                     "Thần Số Học", "Thông Tin Năm", "Giải Mã Ngày Sinh", "Cân Xương Tính Số", "Thời Tiết", "Nhắc Ngày Giỗ",
                     "Văn Khấn", "Sống Khỏe", "Tử Vi Hằng Ngày", "Gia Phả", "12 Cung Hoàng Đạo", "Tử Vi Trọn Đời",
                     "Bói Tình Duyên", "Thước Lỗ Ban", "La Bàn", "Xem Sao Hạn", "Câu Hỏi Thường Gặp"]
        app.launch()
        Thread.sleep(forTimeInterval: 4)
        tab(4)
        Thread.sleep(forTimeInterval: 1)
        let h = app.frame.height
        for (i, name) in tools.enumerated() {
            var el = find(name)
            var n = 0
            // Kéo chậm và giữ lại để không trôi quá; đang ở dưới thì kéo lên, ở trên thì kéo xuống.
            while !(el.exists && !el.frame.isEmpty && el.frame.midY > h * 0.18 && el.frame.midY < h * 0.85) && n < 14 {
                // phần tử khuất màn hình có khung rỗng: cứ cuộn xuống tìm tiếp
                let up = !el.exists || el.frame.isEmpty || el.frame.midY >= h * 0.85
                app.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: up ? 0.7 : 0.45))
                    .press(forDuration: 0.05, thenDragTo: app.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: up ? 0.45 : 0.7)),
                           withVelocity: .slow, thenHoldForDuration: 0.3)
                el = find(name); n += 1
            }
            guard el.exists else { XCTFail("Không thấy \(name)"); print(app.debugDescription.prefix(3000)); if i == 0 { return }; continue }
            if n >= 14 { XCTFail("Không cuộn tới được \(name)"); print("Vị trí \(name): \(el.frame)"); continue }
            app.coordinate(withNormalizedOffset: .zero).withOffset(CGVector(dx: el.frame.midX, dy: el.frame.midY)).tap()
            if name == "Thời Tiết" {
                Thread.sleep(forTimeInterval: 2)
                let ask = find("Cho phép vị trí")
                if ask.exists { ask.tap() } else { XCTFail("Không thấy nút xin quyền vị trí") }
                let allow = XCUIApplication(bundleIdentifier: "com.apple.springboard").buttons["Allow While Using App"]
                if allow.waitForExistence(timeout: 5) { allow.tap() } else { XCTFail("Không thấy hộp thoại xin quyền vị trí") }
                Thread.sleep(forTimeInterval: 12)
            }
            try shot(String(format: "t%02d", i + 1))
            tap(0.06, 0.09)
            Thread.sleep(forTimeInterval: 1)
            if !find("Gợi ý cho bạn").exists { app.terminate(); app.launch(); Thread.sleep(forTimeInterval: 3); tab(4); Thread.sleep(forTimeInterval: 1) }
        }
    }

    func testManHinh() throws {
        app.launch()
        Thread.sleep(forTimeInterval: 5)
        try shot("1-ngay")
        app.swipeUp()
        try shot("2-ngay-cuon")
        tab(1); try shot("3-thang")
        tab(2); try shot("4-trang")
        tab(3); try shot("5-su-kien")
        tab(4); try shot("6-tien-ich")
        tap(0.17, 0.35); try shot("7-mot-tien-ich")
        tap(0.06, 0.09); try shot("8-quay-lai")
        tab(0); Thread.sleep(forTimeInterval: 1)
        tap(0.94, 0.09); try shot("9-cai-dat")
    }
}
