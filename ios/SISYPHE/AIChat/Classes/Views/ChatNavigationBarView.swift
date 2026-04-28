//
//  ChatNavigationBarView.swift
//  SISYPHE
//
//  Created by blank on 2024/12/4.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import SwiftUI

struct ChatNavigationBarView<LeftItem: View, RightItem: View>: View {
    @State var title: String = ""

    let leftItem: () -> LeftItem
    let rightItem: () -> RightItem

    init(title: String = "", @ViewBuilder leftItem: @escaping () -> LeftItem = { EmptyView() }, @ViewBuilder rightItem: @escaping () -> RightItem = { EmptyView() }) {
        self.title = title
        self.leftItem = leftItem
        self.rightItem = rightItem
    }

    var body: some View {
        ZStack(alignment: .center) {
            Text(title)
                .font(
                    Font(UIFont.font_title_03_500())
                )
                .multilineTextAlignment(.center)
                .foregroundColor(Color(.color_text_icon_black_1))
            HStack {
                leftItem()
                Spacer()
                rightItem()
            }
        }
        .frame(width: QWidthScreen - .spacing_xxl, height: 44, alignment: .center)
        .padding(.horizontal, .spacing_m)
    }
}

#Preview {
    ChatNavigationBarView()
}
