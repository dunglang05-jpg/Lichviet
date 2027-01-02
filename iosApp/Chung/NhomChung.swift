import Foundation

/// Tìm nhóm ứng dụng (App Group) để ứng dụng và widget dùng chung dữ liệu.
/// Bản cài bằng ESign được ký bằng chứng chỉ của người dùng nên tên nhóm không biết trước: đọc ngay trong hồ sơ ký đi kèm.
/// Chứng chỉ không có nhóm nào thì danh sách rỗng và widget chỉ hiện phần lịch.
enum NhomChung {
    static let tatCa: [String] = (trongHoSoKy() + ["group.vn.lichviet.app"]).filter {
        FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: $0) != nil
    }

    private static func trongHoSoKy() -> [String] {
        guard let url = Bundle.main.url(forResource: "embedded", withExtension: "mobileprovision"),
              let data = try? Data(contentsOf: url),
              let a = data.range(of: Data("<plist".utf8)),
              let b = data.range(of: Data("</plist>".utf8), in: a.lowerBound..<data.endIndex),
              let plist = try? PropertyListSerialization.propertyList(from: data.subdata(in: a.lowerBound..<b.upperBound), format: nil),
              let quyen = (plist as? [String: Any])?["Entitlements"] as? [String: Any],
              let nhom = quyen["com.apple.security.application-groups"] as? [String] else { return [] }
        return nhom.filter { !$0.contains("*") }.sorted()
    }
}
