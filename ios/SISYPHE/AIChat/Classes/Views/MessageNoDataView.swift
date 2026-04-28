//
//  MessageNoDataView.swift
//  SISYPHE
//
//  Created by blank on 2024/11/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUIKit
import SwiftUI

struct MessageNoDataView: View {
    @State var content: String = ""
    var body: some View {
        HStack(spacing: 0) {
            Text(content)
                .font(Font(UIFont.font_body_02_400()))
                .foregroundColor(Color(.color_text_icon_black_2))
                .frame(minHeight: 24.sfit, alignment: .leading)
                .bubbleStyle(isSender: false)
                .padding(.leading, SpacingMacro.spacing_m)
            Spacer(minLength: SpacingMacro.spacing_m)
        }
        .frame(maxWidth: .infinity)
        .padding(0)
    }
    
}

#Preview {
    MessageNoDataView()
}
