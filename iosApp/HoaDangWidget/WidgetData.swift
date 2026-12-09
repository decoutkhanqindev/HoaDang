import Foundation
import WidgetKit

struct WidgetFile: Decodable {
    let version: Int
    let entries: [WidgetItem]
}

struct WidgetItem: Decodable {
    let date: String
    let day: WidgetDay?
    let month: WidgetMonth?
    let countdown: WidgetCountdown?
    let styles: [String: WidgetStyle]
    let launches: [String: String]
}

struct WidgetStyle: Decodable {
    let background: String
    let opacity: Double
    let textColor: String
    let textScale: Double
    let isEventLineVisible: Bool
    let isQuoteLine: Bool

    enum CodingKeys: String, CodingKey {
        case background, opacity, textColor, textScale, isEventLineVisible, isQuoteLine
    }

    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        background = try container.decode(String.self, forKey: .background)
        opacity = try container.decode(Double.self, forKey: .opacity)
        textColor = try container.decode(String.self, forKey: .textColor)
        textScale = try container.decode(Double.self, forKey: .textScale)
        isEventLineVisible = try container.decodeFlag(.isEventLineVisible)
        isQuoteLine = try container.decodeFlag(.isQuoteLine)
    }
}

struct WidgetDay: Decodable {
    let weekday: String
    let solarDay: String
    let month: Int
    let year: Int
    let lunarDate: String
    let lunarDayMonth: String
    let yearCanChi: String
    let dayCanChi: String
    let goodHours: [String]
    let quote: String?
    let eventLine: String?
}

struct WidgetMonth: Decodable {
    let month: Int
    let year: Int
    let lunarMonths: String
    let yearCanChi: String
    let weeks: Int
    let cells: [WidgetCell]
}

struct WidgetCell: Decodable, Hashable {
    let solarDay: String
    let lunarDay: String
    let isInMonth: Bool
    let isToday: Bool
    let isMoonDay: Bool
    let hasMark: Bool

    enum CodingKeys: String, CodingKey {
        case solarDay, lunarDay, isInMonth, isToday, isMoonDay, hasMark
    }

    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        solarDay = try container.decode(String.self, forKey: .solarDay)
        lunarDay = try container.decode(String.self, forKey: .lunarDay)
        isInMonth = try container.decodeFlag(.isInMonth)
        isToday = try container.decodeFlag(.isToday)
        isMoonDay = try container.decodeFlag(.isMoonDay)
        hasMark = try container.decodeFlag(.hasMark)
    }
}

extension KeyedDecodingContainer {
    func decodeFlag(_ key: Key) throws -> Bool {
        if let flag = try? decode(Bool.self, forKey: key) { return flag }
        return try decode(Int.self, forKey: key) != 0
    }
}

struct WidgetCountdown: Decodable {
    let title: String
    let daysLeft: Int
    let lunarDate: String?
    let solarDate: String
}

enum WidgetKind {
    static let daySmall = "day_small"
    static let dayWide = "day_wide"
    static let month = "month"
    static let countdown = "countdown"
}

enum WidgetStore {
    static let appGroup = "group.com.decoutkhanqindev.hoadang"
    static let fileName = "widgets.json"

    static func load() -> WidgetFile? {
        guard let url = FileManager.default
            .containerURL(forSecurityApplicationGroupIdentifier: appGroup)?
            .appendingPathComponent(fileName),
            let data = try? Data(contentsOf: url)
        else { return nil }
        return try? JSONDecoder().decode(WidgetFile.self, from: data)
    }

    static func startOfDay(_ text: String) -> Date? {
        let formatter = DateFormatter()
        formatter.calendar = Calendar(identifier: .gregorian)
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.timeZone = .current
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.date(from: text)
    }
}

struct HoaDangEntry: TimelineEntry {
    let date: Date
    let item: WidgetItem?
    let kind: String

    var style: WidgetStyle? { item?.styles[kind] }

    var launchURL: URL? {
        var components = URLComponents()
        components.scheme = "hoadang"
        components.host = "widget"
        components.queryItems = [
            URLQueryItem(name: "type", value: kind),
            URLQueryItem(name: "target", value: item?.launches[kind]),
        ]
        return components.url
    }
}

struct HoaDangProvider: TimelineProvider {
    let kind: String

    func placeholder(in context: Context) -> HoaDangEntry {
        HoaDangEntry(date: .now, item: WidgetStore.load()?.entries.first, kind: kind)
    }

    func getSnapshot(in context: Context, completion: @escaping (HoaDangEntry) -> Void) {
        completion(currentEntries().first ?? HoaDangEntry(date: .now, item: nil, kind: kind))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<HoaDangEntry>) -> Void) {
        let entries = currentEntries()
        if entries.isEmpty {
            let tomorrow = Calendar.current.date(byAdding: .day, value: 1, to: Calendar.current.startOfDay(for: .now)) ?? .now
            completion(Timeline(entries: [HoaDangEntry(date: .now, item: nil, kind: kind)], policy: .after(tomorrow)))
        } else {
            completion(Timeline(entries: entries, policy: .atEnd))
        }
    }

    private func currentEntries() -> [HoaDangEntry] {
        let today = Calendar.current.startOfDay(for: .now)
        let entries = (WidgetStore.load()?.entries ?? []).compactMap { item -> HoaDangEntry? in
            guard let date = WidgetStore.startOfDay(item.date) else { return nil }
            return HoaDangEntry(date: date, item: item, kind: kind)
        }
        let current = entries.last { $0.date <= today }
        return (current.map { [$0] } ?? []) + entries.filter { $0.date > today }
    }
}
