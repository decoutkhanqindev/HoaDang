import SwiftUI
import WidgetKit

struct WidgetPalette {
    let text: Color
    let muted: Color
    let primary: Color
    let primaryLight: Color
    let primaryDeep: Color
    let accent: Color
    let accentDeep: Color
    let onPrimary: Color
    let line: Color

    static let paper = WidgetPalette(
        text: Color(hex: 0x2A2A1E),
        muted: Color(hex: 0x6B6650),
        primary: Color(hex: 0x4A7550),
        primaryLight: Color(hex: 0x6E9468),
        primaryDeep: Color(hex: 0x2F5537),
        accent: Color(hex: 0xB4574A),
        accentDeep: Color(hex: 0x9A4236),
        onPrimary: Color(hex: 0xFBF3DC),
        line: Color(hex: 0xC09423).opacity(0.22)
    )

    static let background = Color(hex: 0xFCF8EE)
}

extension Color {
    init(hex: UInt32) {
        self.init(
            red: Double((hex >> 16) & 0xFF) / 255,
            green: Double((hex >> 8) & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255
        )
    }
}

extension Text {
    func number(_ size: Double, scale: Double, tracking: Double = 0) -> Text {
        font(.custom("Lora-Bold", fixedSize: size * scale)).tracking(size * scale * tracking)
    }

    func body(_ size: Double, _ weight: Font.Weight, scale: Double, tracking: Double = 0) -> Text {
        let name = switch weight {
        case .bold: "Lora-Bold"
        case .semibold: "Lora-SemiBold"
        default: "Lora-Medium"
        }
        return font(.custom(name, fixedSize: size * scale)).tracking(size * scale * tracking)
    }
}

struct WidgetIcon: View {
    let name: String
    let size: Double
    let color: Color

    var body: some View {
        Image(name)
            .resizable()
            .renderingMode(.template)
            .frame(width: size, height: size)
            .foregroundColor(color)
    }
}

struct WidgetSurface<Content: View>: View {
    let entry: HoaDangEntry
    @ViewBuilder let content: (WidgetItem, WidgetStyle, WidgetPalette) -> Content

    var body: some View {
        Group {
            if let item = entry.item, let style = entry.style {
                content(item, style, WidgetPalette.paper)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else {
                Text("Mở Hoa Đăng để xem lịch")
                    .body(13, .medium, scale: 1)
                    .foregroundColor(WidgetPalette.paper.text)
                    .multilineTextAlignment(.center)
                    .padding(16)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            }
        }
        .containerBackground(WidgetPalette.background, for: .widget)
        .widgetURL(entry.launchURL)
    }
}

struct LockSurface<Content: View>: View {
    let entry: HoaDangEntry
    @ViewBuilder let content: (WidgetDay) -> Content

    var body: some View {
        Group {
            if let day = entry.item?.day {
                content(day)
            } else {
                Text("Mở Hoa Đăng")
            }
        }
        .containerBackground(.clear, for: .widget)
        .widgetURL(entry.launchURL)
    }
}
