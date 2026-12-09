import SwiftUI
import WidgetKit

struct WidgetPalette {
    let text: Color
    let muted: Color
    let primary: Color
    let accent: Color

    static func of(_ style: WidgetStyle, scheme: ColorScheme) -> WidgetPalette {
        switch style.textColor {
        case "light":
            return WidgetPalette(text: WidgetColor.lightText, muted: WidgetColor.lightMuted, primary: WidgetColor.lightPrimary, accent: WidgetColor.lightAccent)
        case "dark":
            return WidgetPalette(text: WidgetColor.darkText, muted: WidgetColor.darkMuted, primary: WidgetColor.darkPrimary, accent: WidgetColor.darkAccent)
        default:
            return scheme == .dark
                ? WidgetPalette(text: WidgetColor.lightText, muted: WidgetColor.lightMuted, primary: WidgetColor.lightPrimary, accent: WidgetColor.lightAccent)
                : WidgetPalette(text: WidgetColor.darkText, muted: WidgetColor.darkMuted, primary: WidgetColor.darkPrimary, accent: WidgetColor.darkAccent)
        }
    }
}

enum WidgetColor {
    static let lightText = Color(hex: 0xEAF0F8)
    static let lightMuted = Color(hex: 0x9CA8BB)
    static let lightPrimary = Color(hex: 0xC3D5F7)
    static let lightAccent = Color(hex: 0xF7A49D)
    static let darkText = Color(hex: 0x161B26)
    static let darkMuted = Color(hex: 0x4E5768)
    static let darkPrimary = Color(hex: 0x163B78)
    static let darkAccent = Color(hex: 0xA6211E)
    static let todayDay = Color(hex: 0x1F4E9E)
    static let todayNight = Color(hex: 0x86AAEE)

    static func today(scheme: ColorScheme) -> Color {
        scheme == .dark ? todayNight : todayDay
    }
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
    func widgetFont(_ size: Double, scale: Double, isBold: Bool = false) -> Text {
        font(.system(size: size * scale, weight: isBold ? .bold : .medium))
    }
}

struct WidgetSurface<Content: View>: View {
    @Environment(\.colorScheme) private var scheme
    let entry: HoaDangEntry
    @ViewBuilder let content: (WidgetItem, WidgetStyle, WidgetPalette) -> Content

    var body: some View {
        Group {
            if let item = entry.item, let style = entry.style {
                content(item, style, WidgetPalette.of(style, scheme: scheme))
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
                    .containerBackground(.background, for: .widget)
            } else {
                Text("Mở Hoa Đăng để xem lịch")
                    .font(.system(size: 13, weight: .medium))
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .containerBackground(.background, for: .widget)
            }
        }
        .widgetURL(entry.launchURL)
    }
}
