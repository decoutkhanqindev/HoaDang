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

    static func of(scheme: ColorScheme) -> WidgetPalette {
        scheme == .dark
            ? WidgetPalette(
                text: Color(hex: 0xEAF0F8),
                muted: Color(hex: 0x9CA8BB),
                primary: Color(hex: 0x86AAEE),
                primaryLight: Color(hex: 0xA9C3F4),
                primaryDeep: Color(hex: 0xC3D5F7),
                accent: Color(hex: 0xF2867E),
                accentDeep: Color(hex: 0xF7A49D),
                onPrimary: Color(hex: 0x0E1522),
                line: Color.white.opacity(0.1)
            )
            : WidgetPalette(
                text: Color(hex: 0x161B26),
                muted: Color(hex: 0x4E5768),
                primary: Color(hex: 0x1F4E9E),
                primaryLight: Color(hex: 0x4A74BD),
                primaryDeep: Color(hex: 0x163B78),
                accent: Color(hex: 0xC62828),
                accentDeep: Color(hex: 0xA6211E),
                onPrimary: Color.white,
                line: Color(hex: 0x1F4E9E).opacity(0.14)
            )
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
    func number(_ size: Double, scale: Double, tracking: Double = 0) -> Text {
        font(.custom("ArchivoExtraCondensed-ExtraBold", fixedSize: size * scale)).tracking(size * scale * tracking)
    }

    func body(_ size: Double, _ weight: Font.Weight, scale: Double, tracking: Double = 0) -> Text {
        let name = switch weight {
        case .bold: "Archivo-Bold"
        case .semibold: "Archivo-SemiBold"
        default: "Archivo-Medium"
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
    @Environment(\.colorScheme) private var scheme
    let entry: HoaDangEntry
    @ViewBuilder let content: (WidgetItem, WidgetStyle, WidgetPalette) -> Content

    var body: some View {
        Group {
            if let item = entry.item, let style = entry.style {
                content(item, style, WidgetPalette.of(scheme: scheme))
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else {
                Text("Mở Hoa Đăng để xem lịch")
                    .body(13, .medium, scale: 1)
                    .multilineTextAlignment(.center)
                    .padding(16)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            }
        }
        .containerBackground(.background, for: .widget)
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
