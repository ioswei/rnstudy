//
//  OrderMessageView.swift
//  AIChat
//
//  Created by 张传海 on 2024/11/14.
//

import SwiftUI
import SiSYPHEUIKit

struct OrderMessageView: View {
    
    @Environment(\.scrollToBottom) private var scrollToBottom

    var message: Message
    
    @State var dataModel: AIChatUserInfoModel?
    
    @State var memberCodeVError: UserSerivceError?
    
    var body: some View {
        ZStack {
            if let dataModel = message.data as? AIChatUserInfoModel {
                OrderMessageContentView(dataModel: dataModel)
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
                        OrderMessageContentView(dataModel: dataModel)
                    } else {
                        ProgressView()
                    }
                }
            }
        }
        .padding(.horizontal, .spacing_m)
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

struct OrderMessageContentView: View {
    var dataModel: AIChatUserInfoModel
    var body: some View {
        
        VStack {
            Text("我的订单")
                .font(
                    Font(UIFont.font_title_03_500())
                )
                .foregroundColor(Color(.color_text_icon_black_1))
                .frame(maxWidth: .infinity, alignment: .topLeading)
            HStack(spacing: 0) {
                Button(action: {
                    userService.navigateToOrder(orderType: 0)
                }) {
                    OrderMessageItemView(icon: "icon_order_wp", title: "待付款", number: dataModel.orderWaitPay)
                }
                Button(action: {
                    userService.navigateToOrder(orderType: 1)
                }) {
                    OrderMessageItemView(icon: "icon_order_wf", title: "待发货", number: dataModel.orderWaitDeliver)
                }
                Button(action: {
                    userService.navigateToOrder(orderType: 2)
                }) {
                    OrderMessageItemView(icon: "icon_order_ws", title: "待收货", number: dataModel.orderWaitReceiving)
                }
                Button(action: {
                    userService.navigateToOrder(orderType: 3)
                }) {
                    OrderMessageItemView(icon: "icon_order_sh", title: "售后", number: dataModel.afterSaleCount)
                }
                Button(action: {
                    userService.navigateToOrder(orderType: 4)
                }) {
                    OrderMessageItemView(icon: "icon_order_all", title: "全部订单", number: 0)
                }
            }
            .padding(.top, .spacing_s)
            
        }
        .padding(.horizontal, .spacing_m)
        .padding(.vertical, .spacing_s)
        .background(
            ZStack(alignment: .topTrailing, content: {
                LinearGradient(
                    stops: [
                        Gradient.Stop(color: .white, location: 0.00),
                        Gradient.Stop(color: Color(red: 0.93, green: 0.99, blue: 0.95), location: 1.00),
                    ],
                    startPoint: UnitPoint(x: 0.01, y: 0.99),
                    endPoint: UnitPoint(x: 0.98, y: 0.03)
                )
                
                Image("order_default")
                    .resizable()
                    .frame(width: 80.sfit, height: 80.sfit)
            })
        )
        .cornerRadius(.radius_m)
        .overlay(
            RoundedRectangle(cornerRadius: .radius_m)
                .inset(by: 0.25)
                .stroke(Color(.color_line_gray_2), lineWidth: 0.5)
        )
        .onTapGesture {
            userService.navigateToOrder(orderType: 4)
        }
    }
}
struct OrderMessageItemView: View {
    
    var icon: String
    
    var title: String
    
    @State var number: Int
    
    @State private var isShowing = true // 控制视图显示隐藏的状态
    
    var body: some View {
        ZStack {
            
            VStack(spacing: .spacing_xxs) {
                Image(icon)
                    .resizable()
                    .frame(width: 24.sfit, height: 24.sfit)
                
                Text(title)
                    .font(Font(UIFont.font_label_03_400()))
                    .multilineTextAlignment(.center)
                    .foregroundColor(Color(.color_text_icon_black_3))
                    .frame(maxWidth: .infinity, minHeight: 18.sfit, alignment: .center)
            }
            
            if number > 0 {
                VStack(alignment: .center, spacing: 0) {
                    Text("\(number)")
                        .font(Font(UIFont.font_label_04_400()))
                        .foregroundColor(.white)
                }
                .padding(.horizontal, 4)
                .padding(.vertical, 0)
                .frame(minWidth: 16.sfit, minHeight: 16.sfit, alignment: .center)
                .background(Color(.color_background_brand_tertiary_6))
                .cornerRadius(16.sfit/2.0)
                .overlay(
                    RoundedRectangle(cornerRadius: .radius_m)
                        .inset(by: -0.5)
                        .stroke(.white, lineWidth: 1)
                )
                .position(x: 48.8.sfit, y: 0)
            }
        }
    }
}

#Preview {
    OrderMessageView(message: Message(sender: .user, content: "Hello", time: Date()))
}
