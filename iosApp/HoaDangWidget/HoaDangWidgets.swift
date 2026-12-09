import SwiftUI
import WidgetKit

@main
struct HoaDangWidgetBundle: WidgetBundle {
    var body: some Widget {
        DaySmallWidget()
        DayWideWidget()
        MonthWidget()
        CountdownWidget()
    }
}

struct DaySmallWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: WidgetKind.daySmall, provider: HoaDangProvider(kind: WidgetKind.daySmall)) { entry in
            WidgetSurface(entry: entry) { item, style, palette in
                if let day = item.day {
                    VStack(alignment: .leading, spacing: 0) {
                        HStack {
                            Text(day.weekday.uppercased()).widgetFont(11, scale: style.textScale, isBold: true).foregroundColor(palette.primary)
                            Spacer()
                            Text("\(day.month) · \(String(day.year))").widgetFont(11, scale: style.textScale).foregroundColor(palette.muted)
                        }
                        Text(day.solarDay).widgetFont(46, scale: style.textScale, isBold: true).foregroundColor(palette.primary)
                        Text("\(day.lunarDayMonth) âm").widgetFont(14, scale: style.textScale, isBold: true).foregroundColor(palette.accent)
                        Text(day.yearCanChi).widgetFont(11, scale: style.textScale).foregroundColor(palette.muted)
                    }
                }
            }
        }
        .configurationDisplayName("Ngày nhỏ")
        .description("Ngày dương, ngày âm và năm can chi")
        .supportedFamilies([.systemSmall])
    }
}

struct DayWideWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: WidgetKind.dayWide, provider: HoaDangProvider(kind: WidgetKind.dayWide)) { entry in
            WidgetSurface(entry: entry) { item, style, palette in
                if let day = item.day {
                    VStack(alignment: .leading, spacing: 6) {
                        HStack(alignment: .top, spacing: 14) {
                            VStack(alignment: .leading, spacing: 0) {
                                Text(day.weekday.uppercased()).widgetFont(12, scale: style.textScale, isBold: true).foregroundColor(palette.primary)
                                Text(day.solarDay).widgetFont(54, scale: style.textScale, isBold: true).foregroundColor(palette.primary)
                                Text("tháng \(day.month), \(String(day.year))").widgetFont(11, scale: style.textScale).foregroundColor(palette.muted)
                            }
                            VStack(alignment: .leading, spacing: 0) {
                                Text(day.lunarDate).widgetFont(17, scale: style.textScale, isBold: true).foregroundColor(palette.accent).lineLimit(1)
                                Text("năm \(day.yearCanChi) · ngày \(day.dayCanChi)").widgetFont(11, scale: style.textScale).foregroundColor(palette.muted).lineLimit(2)
                                if style.isQuoteLine, let quote = day.quote {
                                    Text(quote).widgetFont(12, scale: style.textScale).foregroundColor(palette.text).lineLimit(3).padding(.top, 6)
                                } else {
                                    Text("GIỜ HOÀNG ĐẠO").widgetFont(9, scale: style.textScale, isBold: true).foregroundColor(palette.muted).padding(.top, 6)
                                    Text(day.goodHours.joined(separator: " · ")).widgetFont(12, scale: style.textScale, isBold: true).foregroundColor(palette.primary).lineLimit(2)
                                }
                            }
                            .frame(maxWidth: .infinity, alignment: .leading)
                        }
                        if style.isEventLineVisible, let event = day.eventLine {
                            Text(event).widgetFont(11, scale: style.textScale).foregroundColor(palette.text).lineLimit(1)
                        }
                    }
                }
            }
        }
        .configurationDisplayName("Ngày ngang")
        .description("Ngày âm, can chi, giờ hoàng đạo hoặc câu mỗi ngày")
        .supportedFamilies([.systemMedium])
    }
}

struct MonthWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: WidgetKind.month, provider: HoaDangProvider(kind: WidgetKind.month)) { entry in
            WidgetSurface(entry: entry) { item, style, palette in
                if let month = item.month {
                    MonthGridView(month: month, style: style, palette: palette)
                }
            }
        }
        .configurationDisplayName("Tháng")
        .description("Lưới tháng có ngày âm, mùng 1, rằm, ngày giỗ")
        .supportedFamilies([.systemLarge])
    }
}

struct MonthGridView: View {
    @Environment(\.colorScheme) private var scheme
    let month: WidgetMonth
    let style: WidgetStyle
    let palette: WidgetPalette

    var body: some View {
        VStack(spacing: 0) {
            HStack {
                Text("THÁNG \(month.month) · \(String(month.year))").widgetFont(13, scale: style.textScale, isBold: true).foregroundColor(palette.primary)
                Spacer()
                Text("\(month.lunarMonths) âm · \(month.yearCanChi)").widgetFont(10, scale: style.textScale).foregroundColor(palette.muted)
            }
            HStack(spacing: 0) {
                ForEach(["T2", "T3", "T4", "T5", "T6", "T7", "CN"], id: \.self) { label in
                    Text(label).widgetFont(9, scale: style.textScale, isBold: true).foregroundColor(palette.muted).frame(maxWidth: .infinity)
                }
            }
            .padding(.top, 6)
            ForEach(Array(stride(from: 0, to: month.cells.count, by: 7)), id: \.self) { start in
                HStack(spacing: 0) {
                    ForEach(month.cells[start..<min(start + 7, month.cells.count)], id: \.self) { cell in
                        cellView(cell)
                    }
                }
                .frame(maxHeight: .infinity)
            }
        }
    }

    private func cellView(_ cell: WidgetCell) -> some View {
        let today = WidgetColor.today(scheme: scheme)
        let dayColor = cell.isToday ? WidgetColor.lightText : (cell.isInMonth ? palette.text : palette.muted)
        let lunarColor = cell.isToday ? WidgetColor.lightText : (cell.isInMonth && (cell.isMoonDay || cell.hasMark) ? palette.accent : palette.muted)
        return VStack(spacing: 0) {
            Text(cell.solarDay).widgetFont(12, scale: style.textScale, isBold: cell.isInMonth).foregroundColor(dayColor)
            Text(cell.lunarDay).widgetFont(8, scale: style.textScale, isBold: cell.isMoonDay).foregroundColor(lunarColor)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(RoundedRectangle(cornerRadius: 8).fill(cell.isToday ? today : .clear))
    }
}

struct CountdownWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: WidgetKind.countdown, provider: HoaDangProvider(kind: WidgetKind.countdown)) { entry in
            WidgetSurface(entry: entry) { item, style, palette in
                if let countdown = item.countdown {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(countdown.title.uppercased()).widgetFont(11, scale: style.textScale, isBold: true).foregroundColor(palette.primary).lineLimit(2)
                        if countdown.daysLeft == 0 {
                            Text("hôm nay").widgetFont(26, scale: style.textScale, isBold: true).foregroundColor(palette.accent)
                        } else {
                            HStack(alignment: .lastTextBaseline, spacing: 4) {
                                Text(String(countdown.daysLeft)).widgetFont(44, scale: style.textScale, isBold: true).foregroundColor(palette.accent)
                                Text("ngày nữa").widgetFont(12, scale: style.textScale, isBold: true).foregroundColor(palette.accent)
                            }
                        }
                        Text(countdown.lunarDate.map { "\($0) âm · \(countdown.solarDate)" } ?? countdown.solarDate)
                            .widgetFont(10, scale: style.textScale)
                            .foregroundColor(palette.muted)
                            .lineLimit(2)
                    }
                } else {
                    Text("Chưa có việc sắp tới").widgetFont(13, scale: style.textScale).foregroundColor(palette.muted)
                }
            }
        }
        .configurationDisplayName("Đếm ngược")
        .description("Số ngày tới ngày giỗ, dịp lễ hoặc mùng 1")
        .supportedFamilies([.systemSmall])
    }
}
