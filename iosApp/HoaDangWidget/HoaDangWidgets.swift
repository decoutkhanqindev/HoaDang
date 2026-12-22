import SwiftUI
import WidgetKit

@main
struct HoaDangWidgetBundle: WidgetBundle {
    var body: some Widget {
        DaySmallWidget()
        DayWideWidget()
        MonthWidget()
        CountdownWidget()
        LockInlineWidget()
        LockRectWidget()
    }
}

struct DaySmallWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: WidgetKind.daySmall, provider: HoaDangProvider(kind: WidgetKind.daySmall)) { entry in
            WidgetSurface(entry: entry, watermarkArea: 0.8) { item, style, palette in
                if let day = item.day {
                    DaySmallView(day: day, scale: style.textScale, palette: palette)
                }
            }
        }
        .configurationDisplayName("Ngày nhỏ")
        .description("Ngày dương, ngày âm và năm can chi")
        .supportedFamilies([.systemSmall])
        .contentMarginsDisabled()
    }
}

struct DaySmallView: View {
    let day: WidgetDay
    let scale: Double
    let palette: WidgetPalette

    var body: some View {
        GeometryReader { geometry in
            let height = geometry.size.height
            let weekday = day.weekday.uppercased()
            let monthYear = "\(day.month) · \(String(day.year))"
            let stripSize = min(
                height * 0.085 * scale,
                (geometry.size.width - 32) / (Double(weekday.count) * 0.7 + Double(monthYear.count) * 0.57)
            )
            VStack(spacing: 0) {
                HStack {
                    Text(weekday).number(stripSize, scale: 1, tracking: 0.08)
                    Spacer()
                    Text(monthYear).number(stripSize, scale: 1, tracking: 0.06)
                }
                .lineLimit(1)
                .minimumScaleFactor(0.8)
                .foregroundColor(palette.onPrimary)
                .padding(.horizontal, 12)
                .frame(height: height * 0.2)
                .background(
                    LinearGradient(
                        colors: palette.strip,
                        startPoint: .top,
                        endPoint: .bottom
                    )
                )
                VStack(spacing: 2) {
                    Text(day.solarDay)
                        .number(height * 0.46, scale: scale)
                        .foregroundColor(palette.primaryDeep)
                        .frame(height: height * 0.46 * scale)
                    HStack(spacing: 6) {
                        Text("\(day.lunarDayMonth) âm").body(height * 0.09, .bold, scale: scale).foregroundColor(palette.accentDeep)
                        Text(day.yearCanChi).body(height * 0.085, .medium, scale: scale).foregroundColor(palette.muted)
                    }
                    .lineLimit(1)
                    .minimumScaleFactor(0.8)
                }
                .frame(maxHeight: .infinity)
            }
        }
    }
}

struct DayWideWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: WidgetKind.dayWide, provider: HoaDangProvider(kind: WidgetKind.dayWide)) { entry in
            WidgetSurface(entry: entry) { item, style, palette in
                if let day = item.day {
                    DayWideView(day: day, style: style, palette: palette)
                }
            }
        }
        .configurationDisplayName("Ngày ngang")
        .description("Ngày âm, can chi, giờ hoàng đạo hoặc câu mỗi ngày")
        .supportedFamilies([.systemMedium])
        .contentMarginsDisabled()
    }
}

struct DayWideView: View {
    let day: WidgetDay
    let style: WidgetStyle
    let palette: WidgetPalette

    var body: some View {
        let scale = style.textScale
        HStack(spacing: 0) {
            VStack(spacing: 0) {
                Text(day.weekday.uppercased()).number(14, scale: scale, tracking: 0.08).foregroundColor(palette.primary)
                Text(day.solarDay).number(78, scale: scale).foregroundColor(palette.primaryDeep).frame(height: 76 * scale)
                Text("tháng \(day.month), \(String(day.year))").body(12.5, .semibold, scale: scale).foregroundColor(palette.muted)
            }
            .lineLimit(1)
            .minimumScaleFactor(0.8)
            .frame(width: 104)
            Line()
                .stroke(palette.primary.opacity(0.3), style: StrokeStyle(lineWidth: 2, dash: [0.1, 4], dashPhase: 0))
                .frame(width: 2)
                .padding(.vertical, 14)
            VStack(alignment: .leading, spacing: 0) {
                Text(day.lunarDate).body(21, .bold, scale: scale).foregroundColor(palette.accentDeep)
                Text("năm \(day.yearCanChi) · ngày \(day.dayCanChi)").body(12.5, .medium, scale: scale).foregroundColor(palette.muted)
                if style.isQuoteLine, let quote = day.quote {
                    Text(quote)
                        .body(14, .medium, scale: scale)
                        .foregroundColor(palette.text)
                        .lineLimit(3)
                        .padding(.top, 8)
                } else {
                    HStack(spacing: 4) {
                        WidgetIcon(name: "HdHours", size: 13, color: palette.muted)
                        Text("GIỜ HOÀNG ĐẠO").body(11, .semibold, scale: scale, tracking: 0.06).foregroundColor(palette.muted)
                    }
                    .padding(.top, 8)
                    HStack(spacing: 7) {
                        ForEach(day.goodHours, id: \.self) { hour in
                            Text(hour).body(12, .bold, scale: scale).foregroundColor(palette.primaryDeep)
                        }
                    }
                    .padding(.top, 2)
                }
                if style.isEventLineVisible, let event = day.eventLine {
                    Text(event)
                        .body(11, .semibold, scale: scale)
                        .foregroundColor(palette.text)
                        .padding(.top, 6)
                }
            }
            .lineLimit(1)
            .minimumScaleFactor(0.8)
            .padding(.horizontal, 14)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
}

struct Line: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()
        path.move(to: CGPoint(x: rect.midX, y: rect.minY))
        path.addLine(to: CGPoint(x: rect.midX, y: rect.maxY))
        return path
    }
}

struct MonthWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: WidgetKind.month, provider: HoaDangProvider(kind: WidgetKind.month)) { entry in
            WidgetSurface(entry: entry) { item, style, palette in
                if let month = item.month {
                    MonthGridView(month: month, scale: style.textScale, palette: palette)
                        .padding(.vertical, 12)
                        .padding(.horizontal, 10)
                }
            }
        }
        .configurationDisplayName("Tháng")
        .description("Lưới tháng có ngày âm, mùng 1, rằm, ngày giỗ")
        .supportedFamilies([.systemLarge])
        .contentMarginsDisabled()
    }
}

struct MonthGridView: View {
    let month: WidgetMonth
    let scale: Double
    let palette: WidgetPalette

    var body: some View {
        VStack(spacing: 0) {
            HStack(alignment: .firstTextBaseline) {
                Text("THÁNG \(month.month) · \(String(month.year))").number(17, scale: scale, tracking: 0.06).foregroundColor(palette.primaryDeep)
                Spacer()
                Text("\(month.lunarMonths) âm · \(month.yearCanChi)").body(11.5, .semibold, scale: scale).foregroundColor(palette.muted)
            }
            .padding(.horizontal, 6)
            HStack(spacing: 0) {
                ForEach(Array(["T2", "T3", "T4", "T5", "T6", "T7", "CN"].enumerated()), id: \.offset) { index, label in
                    Text(label)
                        .number(11, scale: scale, tracking: 0.04)
                        .foregroundColor(index == 6 ? palette.accent : palette.muted)
                        .frame(maxWidth: .infinity)
                }
            }
            .padding(.top, 8)
            .padding(.bottom, 4)
            ForEach(Array(stride(from: 0, to: month.cells.count, by: 7)), id: \.self) { start in
                VStack(spacing: 0) {
                    Rectangle().fill(palette.line).frame(height: 1)
                    HStack(spacing: 0) {
                        ForEach(start..<min(start + 7, month.cells.count), id: \.self) { index in
                            cellView(month.cells[index], isSunday: index % 7 == 6)
                        }
                    }
                    .padding(.vertical, 1)
                }
                .frame(maxHeight: .infinity)
            }
        }
    }

    private func cellView(_ cell: WidgetCell, isSunday: Bool) -> some View {
        let isNewMoon = cell.isInMonth && cell.isMoonDay && cell.lunarDay.contains("/")
        let isFullMoon = cell.isInMonth && cell.isMoonDay && !isNewMoon
        let dayColor = cell.isToday ? palette.primaryDeep : (!cell.isInMonth ? palette.muted : (isSunday ? palette.accent : palette.text))
        let lunarColor = cell.isToday ? palette.primaryDeep : (cell.isInMonth && cell.isMoonDay ? palette.primary : palette.muted)
        return VStack(spacing: 0) {
            Text(cell.solarDay).number(15, scale: scale).foregroundColor(dayColor)
            HStack(spacing: 3) {
                if isNewMoon {
                    Circle().strokeBorder(palette.primary, lineWidth: 1.5).frame(width: 6, height: 6)
                } else if isFullMoon {
                    Circle().fill(palette.primary).frame(width: 6, height: 6)
                }
                Text(cell.lunarDay).body(10, cell.isMoonDay && cell.isInMonth ? .bold : .medium, scale: scale).foregroundColor(lunarColor)
            }
        }
        .lineLimit(1)
        .minimumScaleFactor(0.8)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background {
            if cell.isToday {
                RoundedRectangle(cornerRadius: 14)
                    .fill(LinearGradient(colors: palette.today, startPoint: .top, endPoint: .bottom))
                    .overlay(RoundedRectangle(cornerRadius: 14).strokeBorder(palette.todayBorder, lineWidth: 1.2))
            }
        }
        .overlay(alignment: .topTrailing) {
            if cell.isInMonth && cell.hasAnniversary {
                Petal().fill(palette.accent).frame(width: 8, height: 10).padding(.top, 4).padding(.trailing, 4)
            }
        }
    }
}

struct Petal: Shape {
    func path(in rect: CGRect) -> Path {
        let w = rect.width / 10
        let h = rect.height / 12
        var path = Path()
        path.move(to: CGPoint(x: 5 * w, y: 0))
        path.addCurve(to: CGPoint(x: 5 * w, y: 12 * h), control1: CGPoint(x: 9 * w, y: 3 * h), control2: CGPoint(x: 9 * w, y: 8 * h))
        path.addCurve(to: CGPoint(x: 5 * w, y: 0), control1: CGPoint(x: 1 * w, y: 8 * h), control2: CGPoint(x: 1 * w, y: 3 * h))
        path.closeSubpath()
        return path
    }
}

struct CountdownWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: WidgetKind.countdown, provider: HoaDangProvider(kind: WidgetKind.countdown)) { entry in
            WidgetSurface(entry: entry) { item, style, palette in
                CountdownView(countdown: item.countdown, scale: style.textScale, palette: palette)
            }
        }
        .configurationDisplayName("Đếm ngược")
        .description("Số ngày tới ngày giỗ, dịp lễ hoặc mùng 1")
        .supportedFamilies([.systemSmall])
        .contentMarginsDisabled()
    }
}

struct CountdownView: View {
    let countdown: WidgetCountdown?
    let scale: Double
    let palette: WidgetPalette

    var body: some View {
        GeometryReader { geometry in
            let height = geometry.size.height
            VStack(alignment: .leading, spacing: 2) {
                if let countdown {
                    HStack(spacing: 4) {
                        WidgetIcon(name: icon(countdown.kind), size: 14, color: palette.muted)
                        Text(countdown.title.uppercased()).body(12, .bold, scale: scale, tracking: 0.05).foregroundColor(palette.muted)
                    }
                    .lineLimit(2)
                    if countdown.daysLeft == 0 {
                        Text("Hôm nay").body(26, .bold, scale: scale).foregroundColor(palette.accentDeep)
                    } else {
                        HStack(alignment: .firstTextBaseline, spacing: 6) {
                            Text(String(countdown.daysLeft)).number(height * 0.4, scale: scale).foregroundColor(palette.accentDeep)
                            Text("ngày nữa").body(14, .bold, scale: scale).foregroundColor(palette.accentDeep)
                        }
                    }
                    Text(countdown.lunarDate.map { "\($0) âm · \(countdown.solarDate)" } ?? countdown.solarDate)
                        .body(12.5, .medium, scale: scale)
                        .foregroundColor(palette.muted)
                } else {
                    Text("Chưa có việc sắp tới").body(13, .medium, scale: scale).foregroundColor(palette.muted)
                }
            }
            .lineLimit(1)
            .minimumScaleFactor(0.7)
            .padding(.vertical, 12)
            .padding(.horizontal, 14)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
        }
    }

    private func icon(_ kind: String) -> String {
        switch kind {
        case "memorial": "HdPortrait"
        case "festival": "HdFestival"
        case "moon_new": "HdMoonNew"
        case "moon_full": "HdMoonFull"
        default: "HdCalendar"
        }
    }
}

struct LockInlineWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: WidgetKind.lockInline, provider: HoaDangProvider(kind: WidgetKind.lockInline, source: WidgetKind.daySmall)) { entry in
            LockSurface(entry: entry) { day in
                Text("\(day.lunarDayMonth) âm · \(day.yearCanChi)")
            }
        }
        .configurationDisplayName("Ngày âm trên giờ")
        .description("Ngày âm và năm can chi ở dòng trên đồng hồ")
        .supportedFamilies([.accessoryInline])
    }
}

struct LockRectWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: WidgetKind.lockRect, provider: HoaDangProvider(kind: WidgetKind.lockRect, source: WidgetKind.daySmall)) { entry in
            LockSurface(entry: entry) { day in
                ZStack {
                    AccessoryWidgetBackground()
                    VStack(alignment: .leading, spacing: 0) {
                        HStack(spacing: 5) {
                            Image("HdMoonNew").resizable().renderingMode(.template).frame(width: 15, height: 15)
                            Text("\(day.lunarDate) âm").font(.system(size: 14, weight: .bold))
                        }
                        Text(day.eventLine ?? "ngày \(day.dayCanChi)").font(.system(size: 12.5))
                    }
                    .lineLimit(1)
                    .minimumScaleFactor(0.8)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 8)
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
            }
        }
        .configurationDisplayName("Ngày âm")
        .description("Ngày âm và việc sắp tới trên màn hình khoá")
        .supportedFamilies([.accessoryRectangular])
    }
}
