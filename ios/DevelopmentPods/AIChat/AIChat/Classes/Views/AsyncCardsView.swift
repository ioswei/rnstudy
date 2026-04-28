//
//  AsyncCardsView.swift
//  AIChat
//
//  Created by blank on 2024/11/15.
//

import SwiftUI

struct CardsInfoView: View {
    
    var cardsModel: AIChatUserInfoModel
    
    public var body: some View {
        ZStack(alignment: .topTrailing) {
            VStack(alignment: .center, spacing: .spacingXxl) {
                Text("我的卡包余额")
                    .font(
                        Font(UIFont.font_title_03_500())
                    )
                    .foregroundColor(.textIconBlack1)
                    .frame(maxWidth: .infinity, alignment: .topLeading)
                HStack(alignment: .firstTextBaseline, spacing: .spacingXs) {
                    Text("总余额")
                      .font(Font(UIFont.font_label_03_400()))
                      .foregroundColor(.textIconBrandPrimary)
                    Text(cardsModel.balance.formattedWithCommas())
                        .font(Font(UIFont.xMedium(32.sfit)))
                        .foregroundColor(.textIconBrandPrimary)
                    Text("元")
                        .font(Font(UIFont.font_label_03_400()))
                        .foregroundColor(.textIconBrandPrimary)
                }
                .padding(0)
                HStack(alignment: .top, spacing: 12.sfit) {
                    HStack(alignment: .center, spacing: .spacingXs) {
                        Text("查看卡包")
                            .font(Font(UIFont.font_label_02_400()))
                            .multilineTextAlignment(.center)
                            .foregroundColor(.textIconBlack1)
                    }
                    .padding(.horizontal, .spacingM)
                    .padding(.vertical, 0)
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
                    .cornerRadius(.radiusS)
                    .overlay(
                        RoundedRectangle(cornerRadius: .radiusS)
                            .inset(by: 0.5)
                            .stroke(Color.lineGray2, lineWidth: 1)
                    ).onTapGesture {
                        userService.navigateToCardPackage()
                    }
                    HStack(alignment: .center, spacing: .spacingXs) {
                        Text("绑定新卡")
                            .font(Font(UIFont.font_label_02_400()))
                            .multilineTextAlignment(.center)
                            .foregroundColor(.textIconBlack1)
                    }
                    .padding(.horizontal, .spacingM)
                    .padding(.vertical, 0)
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
                    .cornerRadius(.radiusS)
                    .overlay(
                        RoundedRectangle(cornerRadius: .radiusS)
                            .inset(by: 0.5)
                            .stroke(Color.lineGray2, lineWidth: 1)
                    ).onTapGesture {
                        userService.navigateToCardPackage()
                    }
                }
                .padding(0)
                .frame(maxWidth: .infinity, minHeight: 32.sfit, maxHeight: 32.sfit, alignment: .topLeading)
            }
            .padding(.horizontal, .spacingM)
            .padding(.vertical, .spacingS)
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
            .cornerRadius(.radiusM)
            .overlay(
                RoundedRectangle(cornerRadius: .radiusM)
                    .inset(by: 0.5)
                    .stroke(Color.lineGray2, lineWidth: 1)
            )
            Image("card_default")
                .resizable()
                .frame(width: 80.sfit, height: 80.sfit)
        }
    }
}

struct AsyncCardsView: View {
    
    var scrollHandler: (() -> Void)?
    
    @Binding var message: Message

    @State var integralModel: AIChatUserInfoModel?
    
    @State var memberCodeVError: UserSerivceError?
    
    var body: some View {
        ZStack {
            if let integralModel = message.data as? AIChatUserInfoModel {
                CardsInfoView(cardsModel: integralModel)
            } else {
                if let memberCodeVError = memberCodeVError {
                    switch memberCodeVError {
                    case .responseError(let string):
                        EmptyView()
                    case .notLoggedIn:
                        LogOnView()
                    }
                } else {
                    if let integralModel = integralModel {
                        CardsInfoView(cardsModel: integralModel)
                    } else {
                        ProgressView()
                    }
                }
            }
        }
        .padding(EdgeInsets(top: 0, leading: .spacingM, bottom: 0, trailing: .spacingM))
        .onAppear {
            getIntegral()
        }
    }
    private func getIntegral() {
        Task { @MainActor in
            print("searching user integral")
            do {
                let integralModel = try await userService.fetchUserInfo()
                self.integralModel = integralModel
                self.message.data = integralModel
                print("searched user integral succ")
                scrollHandler?()
            } catch {
                if let error = error as? UserSerivceError {
                    memberCodeVError = error
                }
                scrollHandler?()
                print("searched user integral fail")
            }
        }
    }
    
}

extension Double {
    func formattedWithTwoDecimals() -> String {
        let formatter = NumberFormatter()
        formatter.minimumFractionDigits = 2
        formatter.maximumFractionDigits = 2
        formatter.numberStyle = .decimal
        return formatter.string(from: NSNumber(value: self)) ?? ""
    }
    
    func formattedWithCommas() -> String {
        let formatter = NumberFormatter()
        formatter.numberStyle = .decimal
        return formatter.string(from: NSNumber(value: self)) ?? ""
    }
    
}
