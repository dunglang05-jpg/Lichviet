import LichVietData
import SwiftUI
import WidgetKit

@main
struct LichVietWidgets: WidgetBundle {
    var body: some Widget {
        NgayWidget()
        ChiTietWidget()
        TuanWidget()
        ThangWidget()
    }
}

// MARK: - Dữ liệu

struct Muc: TimelineEntry {
    let date: Date
    let ngay: WidgetDay
    let tuan: WidgetGrid
    let thang: WidgetGrid

    init(date: Date, jd: Int32) {
        self.date = date
        ngay = WidgetSource.shared.day(jd: jd, atSeconds: date.timeIntervalSince1970)
        tuan = WidgetSource.shared.week(jd: jd)
        thang = WidgetSource.shared.month(jd: jd)
    }
}

struct NguonLich: TimelineProvider {
    private func chonKho() {
        let nhom = NhomChung.tatCa
        WidgetSource.shared.use(group: nhom.first { WidgetShare.shared.hasData(group: $0) } ?? nhom.first)
    }

    private func bayGio() -> Muc { Muc(date: Date(), jd: WidgetSource.shared.todayJd()) }

    func placeholder(in context: Context) -> Muc { chonKho(); return bayGio() }

    func getSnapshot(in context: Context, completion: @escaping (Muc) -> Void) { completion(placeholder(in: context)) }

    func getTimeline(in context: Context, completion: @escaping (Timeline<Muc>) -> Void) {
        chonKho()
        WidgetSource.shared.refreshWeather { _ in
            DispatchQueue.main.async {
                // Hôm nay và hai ngày sau, mỗi ngày đổi đúng 0 giờ Việt Nam; có thời tiết thì xin cập nhật mỗi giờ.
                let jd = WidgetSource.shared.todayJd()
                var muc = [bayGio()]
                for i in Int32(1)...2 {
                    muc.append(Muc(date: Date(timeIntervalSince1970: WidgetSource.shared.startOfDay(jd: jd + i)), jd: jd + i))
                }
                let sau: TimelineReloadPolicy = WidgetSource.shared.hasWeather() ? .after(Date().addingTimeInterval(3600)) : .after(muc[1].date)
                completion(Timeline(entries: muc, policy: sau))
            }
        }
    }
}

// MARK: - Giao diện (cùng màu với widget Android)

private let chu = Color(red: 0x1F / 255, green: 0x1F / 255, blue: 0x1F / 255)
private let phu = Color(red: 0x55 / 255, green: 0x55 / 255, blue: 0x55 / 255)
private let doDam = Color(red: 0xB3 / 255, green: 0x26 / 255, blue: 0x1E / 255)
private let luc = Color(red: 0x2E / 255, green: 0x6B / 255, blue: 0x3A / 255)
private let mo = Color(red: 0xB0 / 255, green: 0xB0 / 255, blue: 0xB0 / 255)

private extension View {
    /// iOS 17 tự chừa lề và bắt khai báo nền; bản cũ hơn thì tự làm.
    @ViewBuilder func nen() -> some View {
        if #available(iOSApplicationExtension 17.0, *) {
            containerBackground(Color.white, for: .widget)
        } else {
            padding(14).frame(maxWidth: .infinity, maxHeight: .infinity).background(Color.white)
        }
    }

    func dong(_ size: CGFloat, _ color: Color, bold: Bool = false) -> some View {
        font(.system(size: size, weight: bold ? .bold : .regular)).foregroundColor(color).lineLimit(1).minimumScaleFactor(0.6)
    }
}

private func mauO(_ style: Int32) -> Color {
    switch style {
    case 1: return doDam
    case 2: return mo
    case 3: return .white
    default: return chu
    }
}

struct NgayView: View {
    let d: WidgetDay
    var body: some View {
        VStack(spacing: 1) {
            Text(d.weekday).dong(12, doDam, bold: true)
            Text(d.solarDay).dong(46, chu, bold: true)
            Text(d.monthYear).dong(11, phu)
            Text(d.lunarLine).dong(13, chu, bold: true).padding(.top, 3)
            Text(d.canChi).dong(11, phu)
            if let w = d.weather { Text(w).dong(11, chu) }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .nen()
    }
}

struct ChiTietView: View {
    let d: WidgetDay
    var body: some View {
        HStack(spacing: 12) {
            VStack(spacing: 1) {
                Text(d.weekday).dong(12, doDam, bold: true)
                Text(d.solarDay).dong(42, chu, bold: true)
                Text(d.lunar).dong(13, chu, bold: true)
                if let w = d.weather { Text(w).dong(11, chu) }
            }
            .frame(width: 88)
            VStack(alignment: .leading, spacing: 3) {
                Text(d.title).dong(14, chu, bold: true)
                Text(d.verdict).dong(12, doDam)
                Text(d.hours).font(.system(size: 11)).foregroundColor(phu).lineLimit(2)
                Text(d.nen).font(.system(size: 11)).foregroundColor(luc).lineLimit(2)
                Text(d.event).dong(11, phu)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .nen()
    }
}

struct TuanView: View {
    let g: WidgetGrid
    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(g.title).dong(14, chu, bold: true)
            Text(g.subtitle).dong(11, phu)
            HStack(spacing: 2) {
                ForEach(0..<g.cells.count, id: \.self) { i in
                    let c = g.cells[i], mau = mauO(c.style)
                    VStack(spacing: 1) {
                        Text(c.head).dong(10, mau)
                        Text(c.solar).dong(17, mau, bold: true)
                        Text(c.lunar).dong(10, mau)
                        if !c.icon.isEmpty {
                            Text(c.icon).dong(11, mau)
                            Text("\(c.max) \(c.min)").dong(9, mau)
                        }
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .background(RoundedRectangle(cornerRadius: 8).fill(c.style == 3 ? doDam : .clear))
                }
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
        .nen()
    }
}

struct ThangView: View {
    let g: WidgetGrid
    var body: some View {
        VStack(spacing: 2) {
            HStack(alignment: .firstTextBaseline) {
                Text(g.title).dong(16, chu, bold: true)
                Spacer()
                Text(g.subtitle).dong(12, phu)
            }
            HStack(spacing: 0) {
                ForEach(0..<7, id: \.self) { i in
                    Text(g.heads[i]).dong(11, g.heads[i] == "CN" ? doDam : phu, bold: true).frame(maxWidth: .infinity)
                }
            }
            ForEach(0..<6, id: \.self) { h in
                HStack(spacing: 0) {
                    ForEach(0..<7, id: \.self) { i in
                        let c = g.cells[h * 7 + i], mau = mauO(c.style)
                        VStack(spacing: 0) {
                            Text(c.solar).dong(16, mau, bold: true)
                            Text(c.lunar).dong(10, mau)
                        }
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                        .background(RoundedRectangle(cornerRadius: 8).fill(c.style == 3 ? doDam : .clear))
                    }
                }
            }
        }
        .nen()
    }
}

// MARK: - Bốn widget

struct NgayWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "ngay", provider: NguonLich()) { NgayView(d: $0.ngay) }
            .configurationDisplayName("Ngày")
            .description("Ngày dương, âm lịch, can chi và thời tiết hôm nay")
            .supportedFamilies([.systemSmall])
    }
}

struct ChiTietWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "chi-tiet", provider: NguonLich()) { ChiTietView(d: $0.ngay) }
            .configurationDisplayName("Chi tiết ngày")
            .description("Âm lịch, ngày tốt xấu, giờ hoàng đạo, việc nên làm")
            .supportedFamilies([.systemMedium])
    }
}

struct TuanWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "tuan", provider: NguonLich()) { TuanView(g: $0.tuan) }
            .configurationDisplayName("Tuần")
            .description("Lịch 7 ngày có âm lịch và thời tiết")
            .supportedFamilies([.systemMedium])
    }
}

struct ThangWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "thang", provider: NguonLich()) { ThangView(g: $0.thang) }
            .configurationDisplayName("Tháng")
            .description("Lịch tháng có âm lịch")
            .supportedFamilies([.systemLarge])
    }
}
