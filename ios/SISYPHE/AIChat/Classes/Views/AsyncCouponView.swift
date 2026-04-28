//
//  AsyncCouponView.swift
//  SISYPHE
//
//  Created by blank on 2024/11/21.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import SwiftUI

struct ChatCouponView: View {
    
    var dataArray: [QCouponModel]
    
    public var body: some View {
        ZStack(alignment: .topTrailing) {
            VStack(alignment: .center, spacing: .spacing_s) {
                Text("我的优惠券")
                    .font(
                        Font(UIFont.font_title_03_500())
                            .weight(.medium)
                    )
                    .foregroundColor(Color(.color_text_icon_black_1))
                    .frame(maxWidth: .infinity, alignment: .topLeading)
                ForEach(0..<dataArray.count, id: \.self) { index in
                    Button(action: {
                        userService.navigateToCouponList()
                    }) {
                        ChatCouponItemView(model: dataArray[index])
                    }
                }
                HStack(alignment: .center, spacing: .spacing_xs) {
                    Button(action: {
                        userService.navigateToCouponList()
                    }) {
                        Text("查看更多优惠券")
                            .font(Font(UIFont.font_label_02_400()))
                            .multilineTextAlignment(.center)
                            .foregroundColor(Color(.color_text_icon_black_1))
                    }
                }
                .padding(.horizontal, .spacing_m)
                .padding(.vertical, 0)
                .frame(maxWidth: .infinity, minHeight: 32, maxHeight: 32, alignment: .center)
                .cornerRadius(.radius_s)
                .overlay(
                    RoundedRectangle(cornerRadius: .radius_s)
                        .inset(by: 0.5)
                        .stroke(Color(.color_line_gray_2), lineWidth: 1)
                )
            }
            .padding(.horizontal, .spacing_m)
            .padding(.top, .spacing_s)
            .padding(.bottom, .spacing_m)
            .frame(alignment: .center)
            .background(
                LinearGradient(
                    stops: [
                        Gradient.Stop(color: .white, location: 0.00),
                        Gradient.Stop(color: Color(red: 0.93, green: 0.99, blue: 0.95), location: 1.00),
                    ],
                    startPoint: UnitPoint(x: 0.01, y: 0.99),
                    endPoint: UnitPoint(x: 0.98, y: 0.03)
                )
            )
            .cornerRadius(.radius_m)
            .overlay(
                RoundedRectangle(cornerRadius: .radius_m)
                    .inset(by: 0.25)
                    .stroke(Color(.color_line_gray_2), lineWidth: 0.5)
            )
            Image("ai_coupon")
                .resizable()
                .frame(width: 80.sfit, height: 80.sfit)
        }
        .padding(.horizontal, .spacing_m)
        
    }
}

struct ChatCouponItemView: View {
    var model: QCouponModel
    
    var body: some View {
        ZStack {
            HStack(spacing: 0) {
                Image("ai_coupon_left_bg")
                    .resizable()
                    .frame(width: 93.sfit, height: 72.sfit)
                ZStack(){
                    Image("ai_coupon_right_bg")
                        .resizable()
                        .frame(height: 72.sfit)
                    Image("ai_coupon_dash")
                        .resizable()
                        .frame(width: 2, height: 72.sfit - 24.sfit)
                        .position(x:0, y: 72.sfit/2.0)
                }
            }
            HStack(spacing: 0) {
                HStack(alignment: .firstTextBaseline, spacing: .spacing_xxxs) {
                    if model.conditionActivityType == .FULL_PRICE_MINUS_CASH ||
                        model.conditionActivityType == .CASH_VOUCHER {
                        //面值
                        Text("¥")
                            .font(
                                Font.custom("Barlow", size: 14.sfit)
                                    .weight(.bold)
                                    .italic()
                            )
                            .foregroundColor(Color(.color_text_icon_brand_primary))
                        Text(model.discount)
                            .font(
                                Font.custom("Barlow", size: 28.sfit)
                                    .weight(.bold)
                                    .italic()
                            )
                            .foregroundColor(Color(.color_text_icon_brand_primary))
                    } else if model.conditionActivityType == .NORMAL_DISCOUNT ||
                                model.conditionActivityType == .FULL_QUANTITY_DISCOUNT ||
                                model.conditionActivityType == .FIXED_QUANTITY_DISCOUNT {
                        //折扣
                        Text(model.discount)
                            .font(
                                Font.custom("Barlow", size: 32.sfit)
                                    .weight(.bold)
                                    .italic()
                            )
                            .foregroundColor(Color(.color_text_icon_brand_primary))
                        Text("折")
                            .font(
                                Font(UIFont.font_label_03_500())
                            )
                            .foregroundColor(Color(.color_text_icon_brand_primary))
                        
                    } else if model.conditionActivityType == .FULL_QUANTITY_FREE {
                        // "满免券"
                        Text(model.discount)
                            .font(
                                Font.custom("PingFang SC", size: 18.sfit)
                                    .weight(.medium)
                            )
                            .foregroundColor(Color(.color_text_icon_brand_primary))
                        
                    } else if model.conditionActivityType == .EXCHANGE {
                        // "兑换券"
                        Text("兑换券")
                            .font(
                                Font.custom("PingFang SC", size: 18.sfit)
                                    .weight(.medium)
                            )
                            .foregroundColor(Color(.color_text_icon_brand_primary))
                    } else {
                        Text("¥")
                            .font(
                                Font.custom("Barlow", size: 14.sfit)
                                    .weight(.bold)
                                    .italic()
                            )
                            .foregroundColor(Color(.color_text_icon_brand_primary))
                        Text(model.discount)
                            .font(
                                Font.custom("Barlow", size: 28.sfit)
                                    .weight(.bold)
                                    .italic()
                            )
                            .foregroundColor(Color(.color_text_icon_brand_primary))
                    }
                }
                .frame(width: 93.sfit)
                .padding(0)
                VStack(alignment: .leading, spacing: 2.sfit) {
                    Text(model.visibleName ?? "")
                        .lineLimit(2)
                        .multilineTextAlignment(.leading)
                        .font(
                            Font(UIFont.font_title_05_500())
                        )
                        .foregroundColor(Color(.color_text_icon_black_2))
                    Text(model.validityTime)
                        .multilineTextAlignment(.leading)
                        .font(Font(UIFont.font_label_05_400()))
                        .foregroundColor(Color(.color_text_icon_black_4))
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(EdgeInsets(top: 11.sfit, leading: 12.sfit, bottom: 11.sfit, trailing: 12.sfit))
            }
        }
        .frame(height: 72.sfit)
    }
}

struct AsyncCouponView: View {
    
    @Environment(\.scrollToBottom) private var scrollToBottom

    var message: Message
    
    @State var dataArray: [QCouponModel]?
    
    @State var memberCodeVError: UserSerivceError?
    
    var body: some View {
        ZStack {
            if let dataArray = message.data as? [QCouponModel] {
                if dataArray.count == 0 {
                    MessageNoDataView(content: "您还没有任何优惠券哟")
                } else {
                    ChatCouponView(dataArray: dataArray)
                }
            } else {
                if let memberCodeVError = memberCodeVError {
                    switch memberCodeVError {
                    case .responseError(_):
                        EmptyView()
                    case .notLoggedIn:
                        LogOnView()
                    }
                } else {
                    if let dataArray = dataArray {
                        if dataArray.count == 0 {
                            MessageNoDataView(content: "您还没有任何优惠券哟")
                        } else {
                            ChatCouponView(dataArray: dataArray)
                        }
                    } else {
                        ProgressView()
                    }
                }
            }
        }
        .padding(0)
        .onFirstAppear({
            getIntegral()
        })
    }
    private func getIntegral() {
        Task {
            print("searching user integral")
            do {
                let dataArray = try await userService.fetchCouponList()
                self.dataArray = dataArray
                self.message.data = dataArray
                print("searched user integral succ")
                scrollToBottom?()
            } catch {
                if let error = error as? UserSerivceError {
                    switch error {
                    case .notLoggedIn:
                        message.intent?.functions = [.logOn]
                    default:
                        break
                    }
                    memberCodeVError = error
                }
                scrollToBottom?()
                print("searched user integral fail")
            }
        }
    }
    
}
