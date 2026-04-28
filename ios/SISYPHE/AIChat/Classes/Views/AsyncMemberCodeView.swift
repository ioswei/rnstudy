//
//  AsyncMemberCodeView.swift
//  AIChat
//
//  Created by blank on 2024/11/14.
//

import CoreImage.CIFilterBuiltins
import Kingfisher
import SiSYPHEUIKit
import SwiftUI

struct BarcodeGenerator {
    let context = CIContext()
    let generator = CIFilter.code128BarcodeGenerator()
    func generateBarcode(text: String) -> Image {
        let generator = CIFilter.code128BarcodeGenerator()
        generator.message = Data(text.utf8)
        if let outputImage = generator.outputImage, let cgImage = context.createCGImage(outputImage, from: outputImage.extent) {
            let uiImage = UIImage(cgImage: cgImage)
            return Image(uiImage: uiImage)
        }
        return Image(uiImage: UIImage())
    }
}

struct MemberCodeInfoView: View {
    var userModel: MemberCodeModel
    var refresh: (() -> Void)?
    
    @State private var timer: Timer? = nil
    @State private var onDisappear: Bool = true

    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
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
                            .foregroundColor(Color(.color_text_icon_white_1))
                    }
                    .padding(.horizontal, SpacingMacro.spacing_xxs)
                    .padding(.vertical, SpacingMacro.spacing_xxxs)
                    .background(Color(.color_background_brand_primary_6))
                    .cornerRadius(SpacingMacro.radius_xs)
                    .overlay(
                        RoundedRectangle(cornerRadius: SpacingMacro.radius_xs)
                            .inset(by: 0.5)
                            .stroke(Color(.color_line_brand_primary), lineWidth: 1)
                    )
                }
                .padding(.bottom, 8.sfit)
            }
            .frame(height: 80.sfit)
            // 二维码 、 条形码
            VStack(spacing: SpacingMacro.spacing_xl) {
                // 二维码
                Image(uiImage: userService.createClearQRCodeImage(text: userModel.userCode, color: UIColor.black, scale: 10))
                    .resizable()
                    .frame(width: 180.sfit, height: 180.sfit)
                // 条形码
                VStack(alignment: .center, spacing: SpacingMacro.spacing_xxs) {
                    BarcodeGenerator().generateBarcode(text: userModel.userCode)
                        .resizable()
                        .frame(width: 240.sfit, height: 56.sfit)
                    //                    Image(uiImage: userService.generateBarCode(messgae: userModel.userCode, width: 24.sfit, height: 56.sfit) ?? UIImage())
                    //                        .resizable()
                    //                        .frame(width: 240.sfit, height: 56.sfit)
                    Text(userModel.userCode)
                        .font(Font(UIFont.font_label_03_400()))
                        .multilineTextAlignment(.center)
                }
                .padding(0)
                // 刷新
                HStack(alignment: .center, spacing: SpacingMacro.spacing_xxs) {
                    Image(uiImage: SIKitIcon(.refresh).si.imageWithTintColor(color: UIColor.color_text_icon_black_3))
                        .resizable()
                        .frame(width: 12.sfit, height: 12.sfit)
                    Text("点击刷新")
                        .font(Font(UIFont.font_label_03_400()))
                        .multilineTextAlignment(.center)
                        .foregroundColor(Color(.color_text_icon_black_3))
                }
                .padding(0)
                .onTapGesture {
                    refresh?()
                    startTimer()
                }
            }
            .frame(maxWidth: .infinity, alignment: .center)
            .padding(EdgeInsets(top: SpacingMacro.spacing_m, leading: 0, bottom: SpacingMacro.spacing_m, trailing: 0))
            .background(Color(.color_background_white))
            HStack {
                Text("在线下门店消费时，出示二维码，可获得积分")
                    .font(Font(UIFont.font_label_05_400()))
                    .multilineTextAlignment(.center)
                    .foregroundColor(Color(.color_text_icon_black_4))
            }
            .padding(.vertical, SpacingMacro.spacing_xxs)
            .frame(maxWidth: .infinity, alignment: .center)
            .background(RoundedCorners(color: Color(.color_background_gray_1), tl: 0, tr: 0, bl: SpacingMacro.radius_m, br: SpacingMacro.radius_m))
        }
        .padding(EdgeInsets(top: SpacingMacro.spacing_m, leading: SpacingMacro.spacing_m, bottom: SpacingMacro.spacing_m, trailing: SpacingMacro.spacing_m))
        .background(Color(.color_background_brand_primary_6))
        .cornerRadius(8.sfit)
        .padding(.horizontal, SpacingMacro.spacing_m)
        .onFirstAppear({
            startTimer()
        }, {
            onDisappear = false
        })
        .onReceive(NotificationCenter.default.publisher(for: UIApplication.userDidTakeScreenshotNotification)) { _ in
            if !onDisappear {
                SIToast.makeToast("识别到截图行为，会员码已刷新", .prompt)
                refresh?()
            }
        }
        .onDisappear {
            onDisappear = true
            timer?.invalidate()
        }
        
    }
    
    private func startTimer() {
        timer?.invalidate()
        timer = Timer.scheduledTimer(withTimeInterval: 60, repeats: true) { _ in
            self.refresh?()
        }
    }
    
}

struct AsyncMemberCodeView: View {
    @Environment(\.scrollToBottom) private var scrollToBottom

    var message: Message
    
    @State var userModel: MemberCodeModel?
    
    @State var memberCodeVError: UserSerivceError?
    
    var body: some View {
        ZStack {
            if let userModel = message.data as? MemberCodeModel {
                MemberCodeInfoView(userModel: userModel) {
                    getMemberCode(scrollBottom: false)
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
                    if let userModel = userModel {
                        MemberCodeInfoView(userModel: userModel) {
                            getMemberCode(scrollBottom: false)
                        }
                    } else {
                        ProgressView()
                    }
                }
            }
        }
        .padding(0)
        .onFirstAppear({
            getMemberCode()
        })
    }
    
    private func getMemberCode(scrollBottom: Bool = true) {
        Task(priority: .background) {
            print("searching user member")
            do {
                let userModel = try await userService.serachMemberCode()
                await MainActor.run {
                    self.userModel = userModel
                    self.message.data = userModel
                    debugPrint("searched user member succ")
                    if scrollBottom {
                        DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                            scrollToBottom?()
                        }
                    }
                }
            } catch {
                await MainActor.run {
                    if let error = error as? UserSerivceError {
                        switch error {
                        case .notLoggedIn:
                            message.intent?.functions = [.logOn]
                        default:
                            break
                        }
                        memberCodeVError = error
                    }
                    debugPrint("searched user member fail")
                    if scrollBottom {
                        DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                            scrollToBottom?()
                        }
                    }
                }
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
                
                path.move(to: CGPoint(x: w/2.0, y: 0))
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
