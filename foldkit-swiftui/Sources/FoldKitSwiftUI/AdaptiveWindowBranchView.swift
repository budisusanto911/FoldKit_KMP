import FoldKitCore
import SwiftUI

/// Non-opinionated SwiftUI branching view driven purely by FoldKit's `AdaptiveWindowState`.
///
/// Gives developers complete layout freedom without imposing navigation styles or design systems.
public struct AdaptiveWindowBranch<CompactContent: View, MediumContent: View, ExpandedContent: View>: View {
    private let windowState: AdaptiveWindowState
    private let compact: (AdaptiveWindowState) -> CompactContent
    private let medium: (AdaptiveWindowState) -> MediumContent
    private let expanded: (AdaptiveWindowState) -> ExpandedContent

    public init(
        windowState: AdaptiveWindowState,
        @ViewBuilder compact: @escaping (AdaptiveWindowState) -> CompactContent,
        @ViewBuilder medium: @escaping (AdaptiveWindowState) -> MediumContent,
        @ViewBuilder expanded: @escaping (AdaptiveWindowState) -> ExpandedContent
    ) {
        self.windowState = windowState
        self.compact = compact
        self.medium = medium
        self.expanded = expanded
    }

    public var body: some View {
        switch windowState.widthSizeClass {
        case .compact:
            compact(windowState)
        case .medium:
            medium(windowState)
        case .expanded:
            expanded(windowState)
        default:
            compact(windowState)
        }
    }
}
