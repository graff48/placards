import SwiftUI
import shared

struct PlacardView: View {
    let item: HouseholdItem
    @State private var isFavorite = false

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            // Item image placeholder
            ZStack {
                RoundedRectangle(cornerRadius: 12)
                    .fill(Color(.secondarySystemBackground))
                    .frame(height: 180)

                Text(item.category.displayName)
                    .font(.title2)
                    .foregroundColor(.secondary)
            }

            // Title and Favorite
            HStack {
                Text(item.title)
                    .font(.headline)
                    .fontWeight(.bold)
                    .lineLimit(2)

                Spacer()

                Button(action: { isFavorite.toggle() }) {
                    Text(isFavorite ? "♥" : "♡")
                        .font(.title2)
                        .foregroundColor(isFavorite ? .red : .primary)
                }
            }

            // Price and Condition
            HStack {
                Text(String(format: "$%.2f", item.price))
                    .font(.title2)
                    .fontWeight(.bold)
                    .foregroundColor(.accentColor)

                Spacer()

                ConditionBadge(condition: item.condition)
            }

            // Description
            Text(item.description_)
                .font(.subheadline)
                .foregroundColor(.secondary)
                .lineLimit(3)

            // Seller info
            HStack(spacing: 8) {
                // Avatar
                ZStack {
                    Circle()
                        .fill(Color.accentColor.opacity(0.2))
                        .frame(width: 32, height: 32)

                    Text(String(item.seller.name.prefix(1)))
                        .font(.caption)
                        .fontWeight(.medium)
                        .foregroundColor(.accentColor)
                }

                VStack(alignment: .leading, spacing: 2) {
                    Text(item.seller.name)
                        .font(.caption)
                        .fontWeight(.medium)

                    Text("\(item.seller.location) · ★ \(String(format: "%.1f", item.seller.rating))")
                        .font(.caption2)
                        .foregroundColor(.secondary)
                }
            }

            // Action buttons
            HStack(spacing: 8) {
                Button(action: { shareItem() }) {
                    Text("Share")
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.bordered)

                Button(action: { contactSeller() }) {
                    Text("Contact Seller")
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.borderedProminent)
            }
            .padding(.top, 4)
        }
        .padding()
        .background(Color(.systemBackground))
        .cornerRadius(16)
        .shadow(color: Color.black.opacity(0.1), radius: 4, x: 0, y: 2)
    }

    private func shareItem() {
        // Share functionality
    }

    private func contactSeller() {
        // Contact seller functionality
    }
}

struct ConditionBadge: View {
    let condition: ItemCondition

    var backgroundColor: Color {
        // Use the enum's name property to determine the condition
        switch condition.name {
        case "NEW":
            return Color(red: 0.298, green: 0.686, blue: 0.314) // #4CAF50
        case "LIKE_NEW":
            return Color(red: 0.545, green: 0.765, blue: 0.290) // #8BC34A
        case "GOOD":
            return Color(red: 1.0, green: 0.757, blue: 0.027)   // #FFC107
        case "FAIR":
            return Color(red: 1.0, green: 0.596, blue: 0.0)     // #FF9800
        case "POOR":
            return Color(red: 0.957, green: 0.263, blue: 0.212) // #F44336
        default:
            return .gray
        }
    }

    var body: some View {
        Text(condition.displayName)
            .font(.caption2)
            .fontWeight(.medium)
            .foregroundColor(backgroundColor)
            .padding(.horizontal, 8)
            .padding(.vertical, 4)
            .background(backgroundColor.opacity(0.2))
            .cornerRadius(4)
    }
}

#Preview {
    PlacardView(item: SampleData.shared.sampleItem)
        .padding()
        .background(Color(.systemGroupedBackground))
}
