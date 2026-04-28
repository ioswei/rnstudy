//
//  AsyncCardsView.swift
//  AIChat
//
//  Created by blank on 2024/11/15.
//

import SwiftUI
import SiSYPHEUIKit

struct CardsInfoView: View {
    
    var cardsModel: AIChatUserInfoModel
    
    public var body: some View {
        if cardsModel.balance == 0 {
            MessageNoDataView(content: "你暂时还没有余额哦")
        } else {
            ZStack(alignment: .topTrailing) {
                VStack(alignment: .center, spacing: SpacingMacro.spacing_xxl) {
                    Text("我的卡包余额")
                        .font(
                            Font(UIFont.font_title_03_500())
                        )
                        .foregroundColor(Color(.color_text_icon_black_1))
                        .frame(maxWidth: .infinity, alignment: .topLeading)
                    HStack(alignment: .firstTextBaseline, spacing: SpacingMacro.spacing_xs) {
                        Text("总余额")
                            .font(Font(UIFont.font_label_03_400()))
                            .foregroundColor(Color(.color_text_icon_brand_primary))
                        Text(cardsModel.balance.formattedWithCommas())
                            .font(
                                Font(UIFont.xMedium(32.sfit))
                            )
                            .foregroundColor(Color(.color_text_icon_brand_primary))
                        Text("元")
                            .font(Font(UIFont.font_label_03_400()))
                            .foregroundColor(Color(.color_text_icon_brand_primary))
                    }
                    .padding(0)
                    HStack(alignment: .top, spacing: 12.sfit) {
                        HStack(alignment: .center, spacing: SpacingMacro.spacing_xs) {
                            Text("查看卡包")
                                .font(Font(UIFont.font_label_02_400()))
                                .multilineTextAlignment(.center)
                                .foregroundColor(Color(.color_text_icon_black_1))
                        }
                        .padding(.horizontal, SpacingMacro.spacing_m)
                        .padding(.vertical, 0)
                        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
                        .cornerRadius(SpacingMacro.radius_s)
                        .overlay(
                            RoundedRectangle(cornerRadius: SpacingMacro.radius_s)
                                .inset(by: 0.5)
                                .stroke(Color(.color_line_gray_2), lineWidth: 1)
                        ).onTapGesture {
                            userService.navigateToCardPackage(false)
                        }
                        HStack(alignment: .center, spacing: SpacingMacro.spacing_xs) {
                            Text("绑定新卡")
                                .font(Font(UIFont.font_label_02_400()))
                                .multilineTextAlignment(.center)
                                .foregroundColor(Color(.color_text_icon_black_1))
                        }
                        .padding(.horizontal, SpacingMacro.spacing_m)
                        .padding(.vertical, 0)
                        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
                        .cornerRadius(SpacingMacro.radius_s)
                        .overlay(
                            RoundedRectangle(cornerRadius: SpacingMacro.radius_s)
                                .inset(by: 0.5)
                                .stroke(Color(.color_line_gray_2), lineWidth: 1)
                        ).onTapGesture {
                            userService.navigateToCardPackage(true)
                        }
                    }
                    .padding(0)
                    .frame(maxWidth: .infinity, minHeight: 32, maxHeight: 32, alignment: .topLeading)
                }
                .padding(.horizontal, SpacingMacro.spacing_m)
                .padding(.top, SpacingMacro.spacing_s)
                .padding(.bottom, SpacingMacro.spacing_m)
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
                .cornerRadius(SpacingMacro.radius_m)
                .overlay(
                    RoundedRectangle(cornerRadius: SpacingMacro.radius_m)
                        .inset(by: 0.5)
                        .stroke(Color(.color_line_gray_2), lineWidth: 0.5)
                )
                Image("card_default")
                    .resizable()
                    .frame(width: 80.sfit, height: 80.sfit)
            }
            .padding(.horizontal, SpacingMacro.spacing_m)
            .onTapGesture {
                userService.navigateToCardPackage(false)
            }
        }
    }
}

struct AsyncCardsView: View {
    
    @Environment(\.scrollToBottom) private var scrollToBottom

    var message: Message
    
    @State var dataModel: AIChatUserInfoModel?
    
    @State var memberCodeVError: UserSerivceError?
    
    var body: some View {
        ZStack {
            if let dataModel = message.data as? AIChatUserInfoModel {
                CardsInfoView(cardsModel: dataModel)
            } else {
                if let memberCodeVError = memberCodeVError {
                    switch memberCodeVError {
                    case .responseError(_):
                        EmptyView()
                    case .notLoggedIn:
                        LogOnView()
                    }
                } else {
                    if let dataModel = dataModel {
                        CardsInfoView(cardsModel: dataModel)
                    } else {
                        ProgressView()
                    }
                }
            }
        }
        .padding(0)
        .onFirstAppear({
            getData()
        })
    }
    
    private func getData() {
        Task {
            print("searching user integral")
            do {
                let dataModel = try await userService.fetchUserInfo()
                self.dataModel = dataModel
                self.message.data = dataModel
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
