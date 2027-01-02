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

    /// Mở lần lượt mọi tiện ích (tên theo enum Tool), mỗi cái chụp một ảnh. Không cuộn lưới vì khung phần tử Compose không cập nhật khi cuộn.
    func testTienIch() throws {
        let tools = ["VAN_HAN", "TINH_DUYEN", "LA_SO_TU_VI", "BAT_TU", "TONG_QUAN_VAN_MENH", "NOI_BAT",
                     "HOP_NHAU", "PHONG_THUY", "GIEO_QUE", "CHON_TEN", "THANH_VIEN", "DOI_NGAY",
                     "THAN_SO", "THONG_TIN", "GIAI_MA_NGAY_SINH", "CAN_XUONG", "THOI_TIET", "NHAC_GIO",
                     "VAN_KHAN", "SONG_KHOE", "TU_VI_NGAY", "GIA_PHA", "HOANG_DAO_12", "TU_VI_TRON_DOI",
                     "BOI_TINH_DUYEN", "LO_BAN", "LA_BAN", "XEM_SAO", "FAQ"]
        for (i, name) in tools.enumerated() {
            app.launchEnvironment["LV_MO"] = name
            app.launch()
            Thread.sleep(forTimeInterval: 1)
            if name == "THOI_TIET" {
                let ask = find("Cho phép vị trí")
                if ask.waitForExistence(timeout: 5) { ask.tap() } else { XCTFail("Không thấy nút xin quyền vị trí") }
                let allow = XCUIApplication(bundleIdentifier: "com.apple.springboard").buttons["Allow While Using App"]
                if allow.waitForExistence(timeout: 5) { allow.tap() } else { XCTFail("Không thấy hộp thoại xin quyền vị trí") }
                Thread.sleep(forTimeInterval: 12)
            }
            try shot(String(format: "t%02d", i + 1))
        }
    }

    /// Lá số tử vi toàn màn hình: mở, chạm một cung, phóng to.
    func testLaSoToanManHinh() throws {
        app.launchEnvironment["LV_MO"] = "LA_SO_TU_VI"
        app.launchEnvironment["LV_LASO"] = "1"
        app.launch()
        try shot("t30")
        tap(0.12, 0.5); try shot("t31")
        tap(0.95, 0.67) // ẩn chi tiết (nếu lệch thì ảnh sau vẫn cho thấy)
        tap(0.72, 0.098); tap(0.72, 0.098); try shot("t32") // nút +
        app.coordinate(withNormalizedOffset: CGVector(dx: 0.8, dy: 0.4))
            .press(forDuration: 0.05, thenDragTo: app.coordinate(withNormalizedOffset: CGVector(dx: 0.2, dy: 0.25)))
        try shot("t33") // kéo
        app.pinch(withScale: 0.4, velocity: -2); try shot("t34") // chụm thu nhỏ
        app.pinch(withScale: 3, velocity: 3); try shot("t35") // chụm phóng to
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
