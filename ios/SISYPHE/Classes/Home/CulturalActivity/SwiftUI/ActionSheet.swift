//
//  ActionSheet.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SwiftUI
import SiSYPHEUIKit

extension UIViewController {
    func showActionSheet<Content: View>(title: String, content: @escaping () -> Content, confirmAction: (() -> Void)? = nil) {
        let actionSheet = ActionSheet(title: title, content: content, confirmAction: confirmAction)
        let hostingController = UIHostingController(rootView: actionSheet)
        hostingController.view.backgroundColor = .clear
        hostingController.modalPresentationStyle = .overFullScreen
        hostingController.rootView.hostingController = hostingController
        present(hostingController, animated: false, completion: nil)
    }
}

class ActionSheetStates: ObservableObject {
    @Published var isSubmitting: Bool = false
    @Published var isConfirmButtonEnabled: Bool = false
    @Published var confirmButtonTitle: String = "确定"
    @Published var shouldDismiss: Bool = true
    
    var dimissActionSheet: (() -> Void)?
    var confirmAction: (() -> Void)?
}

struct ActionSheet<Content: View>: View {
    
    @StateObject var actionSheetStates = ActionSheetStates()
    
    
    @State var isPresented = false
    var title: String
    var content: () -> Content
    var confirmAction: (() -> Void)?
    var topPadding: CGFloat = 200
    var hostingController: UIHostingController<ActionSheet<Content>>?
    
    var body: some View {
        ZStack(alignment: .bottom) {
            Color.black.opacity(0.5)
                .materialBackground()
                .edgesIgnoringSafeArea(.all)
                .opacity(isPresented ? 1 : 0)
                .onTapGesture {
                    dismiss()
                }
            VStack {
                Spacer(minLength: topPadding)
                VStack(spacing: 0) {
                    ZStack {
                        HStack(alignment: .center, spacing: 0) {
                            Text(title)
                                .font(
                                    Font.custom("PingFang SC", size: 16)
                                        .weight(.medium)
                                )
                                .multilineTextAlignment(.center)
                                .foregroundColor(Color(.color_text_icon_black_1))
                        }
                        .padding(.horizontal, SpacingMacro.spacing_m)
                        .padding(.vertical, 0)
                        .frame(width: .infinity, height: 44, alignment: .center)
                        HStack {
                            Spacer()
                            Image(systemName: "xmark")
                                .frame(width: 24, height: 24)
                                .padding(.trailing, SpacingMacro.spacing_m)
                        }
                        .onTapGesture {
                            dismiss()
                        }
                    }
                    content()
                    Button {
                        actionSheetStates.isSubmitting = true
                        confirmAction?()
                        actionSheetStates.isSubmitting = false
                        if actionSheetStates.shouldDismiss {
                            dismiss()
                        }
                    } label: {
                        HStack(alignment: .center, spacing: SpacingMacro.spacing_xs) {
                            Text(actionSheetStates.confirmButtonTitle)
                                .font(
                                    Font.custom("PingFang SC", size: 16)
                                        .weight(.medium)
                                )
                                .multilineTextAlignment(.center)
                                .foregroundColor(actionSheetStates.isConfirmButtonEnabled.boxButtonTextColor)
                        }
                        .frame(maxWidth: .infinity, minHeight: 40, maxHeight: 40, alignment: .center)
                        .background(actionSheetStates.isConfirmButtonEnabled.boxButtonBackgroundColor)
                        .cornerRadius(SpacingMacro.radius_s)
                        .padding(.horizontal, SpacingMacro.spacing_m)
                        .padding(.vertical, SpacingMacro.spacing_s)
                    }
                    .disabled(!actionSheetStates.isConfirmButtonEnabled)
                    HStack {
                        
                    }
                    .frame(height: 21)
                }
                .frame(width: .infinity)
                .background(Color.white)
                .cornerRadius(12, corners: [.topLeft, .topRight])
                .offset(y: isPresented ? 0 : UIScreen.main.bounds.height)
            }
            .ignoresSafeArea(edges: [.top,.bottom])
            
        }
        .onAppear() {
            withAnimation {
                isPresented = true
            }
            actionSheetStates.dimissActionSheet = dismiss
        }
        .environmentObject(actionSheetStates)
    }
    
    
    func dismiss() {
        withAnimation {
            isPresented = false
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
            hostingController?.dismiss(animated: false)
        }
    }
    
}

extension Bool {
    
    var boxButtonBackgroundColor: Color {
        self ? Color(.color_background_brand_primary_6) : Color(.color_background_gray_3)
    }
    
    var boxButtonTextColor: Color {
        self ? .white : Color(.color_text_icon_black_5)
    }
}

#Preview {
    ZStack {
        Image("winwill-introduce-4")
        ActionSheet(title: "本次报名需要进行答题验证") {
            ActivityRegistrationVerificationView()
        }
    }
}
