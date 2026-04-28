//
//  AsyncSingleBookPositionView.swift
//  AIChat
//
//  Created by blank on 2024/11/15.
//

import SwiftUI

struct SingleBookPositionInfoView: View {
    var body: some View {
        var book = Book(recommendInfo: "推荐", guideTag: "推荐", rollingCopyList: [], rankInfo: "推荐", price: 200.0, priceFormat: "推荐", spuCode: "推荐", spuType: 1, marketingTagList: [], title: "推荐", imgUrl: "推荐", soldOut: false, goodsInfo: "推荐")
        VStack(spacing: 0) {
            SingleBookElementView(book: book)
                .padding(EdgeInsets(top: .spacingS, leading: .spacingM, bottom: 0, trailing: .spacingM))
            SingleBookPositionItemView()
                .padding(0)
        }
        .background(Color.textIconWhite1)
        .cornerRadius(.radiusM)
        .overlay(
            RoundedRectangle(cornerRadius: .radiusM)
                .inset(by: 0.5)
                .stroke(Color.lineGray2, lineWidth: 1)
        )
        .padding(0)
        .onAppear {
        }
    }
}

struct SingleBookPositionItemView: View {
    
    private var topView: some View {
        VStack(alignment: .leading, spacing: .spacingNone) {
            HStack(alignment: .center, spacing: .spacingXs) {
                Text("店内位置")
                    .font(
                        Font.custom("PingFang SC", size: 12)
                            .weight(.medium)
                    )
                    .foregroundColor(.textIconBlack1)
                    .frame(maxWidth: .infinity, alignment: .topLeading)
                HStack(alignment: .center, spacing: .spacingXxs) {
                    Text("其他门店")
                        .font(Font.custom("PingFang SC", size: 12))
                        .multilineTextAlignment(.center)
                        .foregroundColor(.textIconBlack3)
                    Image("chevron_right_default")
                        .resizable()
                        .frame(width: 12, height: 12)
                }
                .padding(0)
            }
            .padding(0)
            .frame(maxWidth: .infinity, minHeight: .spacingL, maxHeight: .spacingL, alignment: .leading)
            
            Text("问闻书店（西西弗概念店）")
                .font(Font.custom("PingFang SC", size: 12))
                .foregroundColor(.textIconBlack2)
                .frame(maxWidth: .infinity, minHeight: .spacingL, maxHeight: .spacingL, alignment: .topLeading)
        }
        .padding(0)
    }
    
    private var bottomView: some View {
        // 显示位置
        VStack(alignment: .center, spacing: .spacingXxxs) {
            Text("图书在这个位置")
                .font(Font.custom("PingFang SC", size: 10))
                .foregroundColor(.textIconWhite1)
            
            HStack(alignment: .center, spacing: 4) {
                Text("B.001")
                    .font(
                        Font.custom("PingFang SC", size: 12)
                            .weight(.medium)
                    )
                    .foregroundColor(.textIconBlack1)
            }
            .padding(.horizontal, 10)
            .padding(.vertical, .spacingXxxs)
            .frame(maxWidth: .infinity, alignment: .center)
            .background(Color.backgroundWhite)
            .cornerRadius(.radiusXs)
        }
        .frame(width: 86)
        .padding(.horizontal, .spacingXs)
        .padding(.top, .spacingXxs)
        .padding(.bottom, .spacingXs)
        .background(Color.backgroundBrandPrimary6)
        .cornerRadius(.radiusS)
        .overlay(
            RoundedRectangle(cornerRadius: .radiusS)
                .inset(by: 0.5)
                .stroke(Color.white, lineWidth: 1)
        )
    }
    
    var body: some View {
           ZStack {
               Image("store_bg")
                   .resizable()
                   .frame(height: 128)
                   .overlay(
                       LinearGradient(
                           stops: [
                               Gradient.Stop(color: .white, location: 0.00),
                               Gradient.Stop(color: .white.opacity(0), location: 1.00),
                           ],
                           startPoint: UnitPoint(x: 0.5, y: 0),
                           endPoint: UnitPoint(x: 0.5, y: 1)
                       )
                       .frame(maxWidth: .infinity, maxHeight: .infinity)
                       .edgesIgnoringSafeArea(.all) // 忽略安全区域以覆盖整个屏幕
                   )
                   .padding(0)
               VStack(spacing: 0) {
                   topView
                   bottomView
                   Image("store_vector")
                       .resizable()
                       .frame(width: 12, height: 24)
                       .padding(.bottom, 4)
               }
               .padding(EdgeInsets(top: 0, leading: .spacingM, bottom: 0, trailing: .spacingM))
           }
           .frame(height: 128)
           .onAppear {
           }
       }
}

/// 单本图书店内位置显示
struct AsyncSingleBookPositionView: View {
    
    var scrollHandler: (() -> Void)?
    
    @Binding var message: Message
    
    var body: some View {
        ZStack {
            SingleBookPositionInfoView()
        }
        .padding(EdgeInsets(top: 0, leading: 0, bottom: 0, trailing: 0))
        .onAppear {
        }
    }
    
}
