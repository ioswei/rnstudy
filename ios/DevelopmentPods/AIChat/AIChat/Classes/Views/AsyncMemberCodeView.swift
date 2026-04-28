//
//  AsyncMemberCodeView.swift
//  AIChat
//
//  Created by blank on 2024/11/14.
//

import SwiftUI
import Kingfisher

struct MemberCodeInfoView: View {
    var userModel: MemberCodeModel
    var refresh: (() -> Void)?
    
    public var body: some View {
        VStack(alignment: .leading, spacing: .spacingNone) {
            // 头像
            ZStack {
                Image("member_code_top_bg")
                    .resizable()
                    .padding(.leading, 0)
                    .padding(.trailing, 0)
                    .padding(.bottom, 0)
                KFImage(URL(string: userModel.userHeaderUrl))
                    .resizable()
                    .aspectRatio(contentMode: .fill)
                    .frame(width: 64.sfit, height: 64.sfit)
                    .clipped()
                    .background(Color.white)
                    .cornerRadius(64.sfit/2.0)
                VStack {
                    Spacer()
                    HStack(alignment: .center, spacing: 10.sfit) {
                        Text(userModel.rightsPackagesName)
                            .font(Font(UIFont.font_label_05_400()))
                            .multilineTextAlignment(.center)
                            .foregroundColor(.textIconWhite1)
                    }
                    .padding(.horizontal, .spacingXxs)
                    .padding(.vertical, .spacingXxxs)
                    .background(Color.backgroundBrandPrimary6)
                    .cornerRadius(.radiusXs)
                    .overlay(
                        RoundedRectangle(cornerRadius: .radiusXs)
                            .inset(by: 0.5)
                            .stroke(Color.lineBrandPrimary, lineWidth: 1)
                    )
                }
                .padding(.bottom, 8.sfit)
            }
            .frame(height: 80.sfit)
            // 二维码 、 条形码
            VStack(spacing: .spacingXl) {
                // 二维码
                Image(uiImage: userService.createClearQRCodeImage(text: userModel.userCode, color: UIColor.black, scale: 10))
                    .resizable()
                    .frame(width: 180.sfit, height: 180.sfit)
                // 条形码
                VStack(alignment: .center, spacing: .spacingXxs) {
                    Image(uiImage: userService.generateBarCode(messgae: userModel.userCode, width: 24.sfit0, height: 56.sfit) ?? UIImage())
                        .resizable()
                        .frame(width: 240.sfit, height: 56.sfit)
                    Text(userModel.userCode)
                        .font(Font(UIFont.font_label_03_400()))
                        .multilineTextAlignment(.center)
                }
                .padding(0)
                // 刷新
                HStack(alignment: .center, spacing: .spacingXxs) {
                    Image(SUKitEnum.refresh().withTintColor(.color_text_icon_black_3))
                        .resizable()
                        .frame(width: 12.sfit, height: 12.sfit)
                    Text("点击刷新")
                        .font(Font(UIFont.font_label_03_400()))
                        .multilineTextAlignment(.center)
                        .foregroundColor(.textIconBlack3)
                }
                .padding(0)
                .onTapGesture {
                    refresh?()
                }
            }
            .frame(maxWidth: .infinity, alignment: .center)
            .padding(EdgeInsets(top: .spacingM, leading: 0, bottom: .spacingM, trailing: 0))
            .background(Color.backgroundWhite)
            HStack {
                Text("在线下门店消费时，出示二维码，可获得积分")
                    .font(Font(UIFont.font_label_05_400()))
                    .multilineTextAlignment(.center)
                    .foregroundColor(.textIconBlack4)
            }
            .padding(.vertical, .spacingXxs)
            .frame(maxWidth: .infinity, alignment: .center)
            .background(RoundedCorners(color: Color.backgroundGray1, tl: 0, tr: 0, bl: .radiusM, br: .radiusM))
        }
        .padding(EdgeInsets(top: .spacingM, leading: .spacingM, bottom: .spacingM, trailing: .spacingM))
        .background(Color.backgroundBrandPrimary6)
        .cornerRadius(8.sfit)
        .onTapGesture {
            userService.navigateToMemberCode()
        }
    }
}

struct AsyncMemberCodeView: View {
    
    var scrollHandler: (() -> Void)?
    
    @Binding var message: Message
    
    @State var userModel: MemberCodeModel?
    
    @State var memberCodeVError: UserSerivceError?
    
    var body: some View {
        ZStack {
            if let userModel = message.data as? MemberCodeModel {
                MemberCodeInfoView(userModel: userModel) {
                    getMemberCode()
                }
            } else {
                if let memberCodeVError = memberCodeVError {
                    switch memberCodeVError {
                    case .responseError(let string):
                        EmptyView()
                    case .notLoggedIn:
                        LogOnView()
                    }
                } else {
                    if let userModel = userModel {
                        MemberCodeInfoView(userModel: userModel) {
                            getMemberCode()
                        }
                    } else {
                        ProgressView()
                    }
                }
            }
        }
        .padding(EdgeInsets(top: 0, leading: .spacingM, bottom: 0, trailing: .spacingM))
        .onAppear {
            getMemberCode()
        }
    }
    
    private func getMemberCode() {
        Task { @MainActor in
            print("searching user member")
            do {
                let userModel = try await userService.serachMemberCode()
                self.userModel = userModel
                self.message.data = userModel
                print("searched user member succ")
                scrollHandler?()
            } catch {
                if let error = error as? UserSerivceError {
                    memberCodeVError = error
                }
                print("searched user member fail")
                scrollHandler?()
            }
        }
    }
}

struct RoundedCorners: View {
    var color: Color = .blue
    var tl: CGFloat = 0.0
    var tr: CGFloat = 0.0
    var bl: CGFloat = 0.0
    var br: CGFloat = 0.0
    
    var body: some View {
        GeometryReader { geometry in
            Path { path in
                
                let w = geometry.size.width
                let h = geometry.size.height
                
                // Make sure we do not exceed the size of the rectangle
                let tr = min(min(self.tr, h/2), w/2)
                let tl = min(min(self.tl, h/2), w/2)
                let bl = min(min(self.bl, h/2), w/2)
                let br = min(min(self.br, h/2), w/2)
                
                path.move(to: CGPoint(x: w / 2.0, y: 0))
                path.addLine(to: CGPoint(x: w - tr, y: 0))
                path.addArc(center: CGPoint(x: w - tr, y: tr), radius: tr, startAngle: Angle(degrees: -90), endAngle: Angle(degrees: 0), clockwise: false)
                path.addLine(to: CGPoint(x: w, y: h - br))
                path.addArc(center: CGPoint(x: w - br, y: h - br), radius: br, startAngle: Angle(degrees: 0), endAngle: Angle(degrees: 90), clockwise: false)
                path.addLine(to: CGPoint(x: bl, y: h))
                path.addArc(center: CGPoint(x: bl, y: h - bl), radius: bl, startAngle: Angle(degrees: 90), endAngle: Angle(degrees: 180), clockwise: false)
                path.addLine(to: CGPoint(x: 0, y: tl))
                path.addArc(center: CGPoint(x: tl, y: tl), radius: tl, startAngle: Angle(degrees: 180), endAngle: Angle(degrees: 270), clockwise: false)
            }
            .fill(self.color)
        }
    }
}
