import SwiftUI
import shared

struct ContentView: View {
    var body: some View {
        NavigationStack {
            ScrollView {
                LazyVStack(spacing: 16) {
                    ForEach(SampleData.shared.sampleItems, id: \.id) { item in
                        PlacardView(item: item)
                    }
                }
                .padding(.horizontal)
            }
            .navigationTitle("Placards")
            .background(Color(.systemGroupedBackground))
        }
    }
}

#Preview {
    ContentView()
}
