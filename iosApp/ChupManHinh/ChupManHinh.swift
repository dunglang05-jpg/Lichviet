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

    func testChup() throws {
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
