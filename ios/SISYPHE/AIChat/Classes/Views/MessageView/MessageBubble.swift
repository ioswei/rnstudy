//
//  MessageBubble.swift
//  ChatGPT
//
//  Created by LuoHuanyu on 2023/3/16.
//

import SiSYPHEUIKit
import SwiftUI
import UIKit

struct BubbleShape: Shape {
    var myMessage: Bool
    func path(in rect: CGRect) -> Path {
        let width = rect.width
        let height = rect.height

        let bezierPath = UIBezierPath()
        if !myMessage {
            bezierPath.move(to: CGPoint(x: 20, y: height))
            bezierPath.addLine(to: CGPoint(x: width - 15, y: height))
            bezierPath.addCurve(to: CGPoint(x: width, y: height - 15), controlPoint1: CGPoint(x: width - 8, y: height), controlPoint2: CGPoint(x: width, y: height - 8))
            bezierPath.addLine(to: CGPoint(x: width, y: 15))
            bezierPath.addCurve(to: CGPoint(x: width - 15, y: 0), controlPoint1: CGPoint(x: width, y: 8), controlPoint2: CGPoint(x: width - 8, y: 0))
            bezierPath.addLine(to: CGPoint(x: 20, y: 0))
            bezierPath.addCurve(to: CGPoint(x: 5, y: 15), controlPoint1: CGPoint(x: 12, y: 0), controlPoint2: CGPoint(x: 5, y: 8))
            bezierPath.addLine(to: CGPoint(x: 5, y: height - 10))
            bezierPath.addCurve(to: CGPoint(x: 0, y: height), controlPoint1: CGPoint(x: 5, y: height - 1), controlPoint2: CGPoint(x: 0, y: height))
            bezierPath.addLine(to: CGPoint(x: -1, y: height))
            bezierPath.addCurve(to: CGPoint(x: 12, y: height - 4), controlPoint1: CGPoint(x: 4, y: height + 1), controlPoint2: CGPoint(x: 8, y: height - 1))
            bezierPath.addCurve(to: CGPoint(x: 20, y: height), controlPoint1: CGPoint(x: 15, y: height), controlPoint2: CGPoint(x: 20, y: height))
        } else {
            bezierPath.move(to: CGPoint(x: width - 20, y: height))
            bezierPath.addLine(to: CGPoint(x: 15, y: height))
            bezierPath.addCurve(to: CGPoint(x: 0, y: height - 15), controlPoint1: CGPoint(x: 8, y: height), controlPoint2: CGPoint(x: 0, y: height - 8))
            bezierPath.addLine(to: CGPoint(x: 0, y: 15))
            bezierPath.addCurve(to: CGPoint(x: 15, y: 0), controlPoint1: CGPoint(x: 0, y: 8), controlPoint2: CGPoint(x: 8, y: 0))
            bezierPath.addLine(to: CGPoint(x: width - 20, y: 0))
            bezierPath.addCurve(to: CGPoint(x: width - 5, y: 15), controlPoint1: CGPoint(x: width - 12, y: 0), controlPoint2: CGPoint(x: width - 5, y: 8))
            bezierPath.addLine(to: CGPoint(x: width - 5, y: height - 12))
            bezierPath.addCurve(to: CGPoint(x: width, y: height), controlPoint1: CGPoint(x: width - 5, y: height - 1), controlPoint2: CGPoint(x: width, y: height))
            bezierPath.addLine(to: CGPoint(x: width + 1, y: height))
            bezierPath.addCurve(to: CGPoint(x: width - 12, y: height - 4), controlPoint1: CGPoint(x: width - 4, y: height + 1), controlPoint2: CGPoint(x: width - 8, y: height - 1))
            bezierPath.addCurve(to: CGPoint(x: width - 20, y: height), controlPoint1: CGPoint(x: width - 15, y: height), controlPoint2: CGPoint(x: width - 20, y: height))
        }
        return Path(bezierPath.cgPath)
    }
}

extension View {
    func bubbleStyle(isSender: Bool, horizontalPadding: CGFloat = .spacing_m) -> some View {
        modifier(Bubble(isSender: isSender, horizontalPadding: horizontalPadding))
    }

    func iMessageBubbleStyle(isSender: Bool) -> some View {
        modifier(IMessageBubble(isSender: isSender))
    }
    
    func logOnbubbleStyle() -> some View {
        modifier(LogOnBubble())
    }
}

struct LogOnBubble: ViewModifier {
    @State var lineWidth: CGFloat = 0.5
    @State var lineColor: Color = Color(.color_line_gray_2)
    @State var animationEnd: Bool = true
    func body(content: Content) -> some View {
        content
            .padding(.horizontal, SpacingMacro.spacing_m)
            .padding(.vertical, SpacingMacro.spacing_xs)
            .background(Color(.color_background_white))
            .cornerRadius(8, corners: [.topRight, .bottomLeft, .bottomRight])
            .foregroundColor(Color(.color_text_icon_black_2))
            .overlay(
                RoundedCorner(radius: 8, corners: [.topRight, .bottomLeft, .bottomRight])
                    .stroke(lineColor, lineWidth: lineWidth)
            ) 
            .onReceive(NotificationCenter.default.publisher(for: .promptToLogInAgain)) { _ in
                heavyFeedbackImpactor.impactOccurred()
                if !animationEnd {
                    return
                }
                lineColor = Color(.color_line_gray_2)
                lineWidth = 0.5
                animationEnd = false
                withAnimation(.easeInOut(duration: 1)) {
                    lineColor = Color(.color_line_brand_primary)
                    lineWidth = 1
                }
                // 动画完成后的操作
                DispatchQueue.main.asyncAfter(deadline: .now() + 1) {
                    lineColor = Color(.color_line_gray_2)
                    lineWidth = 0.5
                    animationEnd = true
                }
            }
    }
}

struct Bubble: ViewModifier {
    var isSender: Bool
    @State var horizontalPadding: CGFloat
    func body(content: Content) -> some View {
        if isSender {
            content
                .padding(.horizontal, SpacingMacro.spacing_m)
                .padding(.vertical, SpacingMacro.spacing_xs)
                .background(Color(red: 0.22, green: 0.54, blue: 0.33))
                .cornerRadius(8, corners: [.topLeft, .bottomLeft, .bottomRight])
                .foregroundColor(.white)
        } else {
            content
                .padding(.horizontal, horizontalPadding)
                .padding(.vertical, SpacingMacro.spacing_xs)
                .background(Color(.color_background_white))
                .cornerRadius(8, corners: [.topRight, .bottomLeft, .bottomRight])
                .foregroundColor(Color(.color_text_icon_black_2))
                .overlay(
                    RoundedCorner(radius: 8, corners: [.topRight, .bottomLeft, .bottomRight])
                        .stroke(Color(.color_line_gray_2), lineWidth: 0.5)
                )
        }
    }

    private var replyBackgroundColor: Color {
        Color(UIColor.systemGray6)
    }
}

struct IMessageBubble: ViewModifier {
    var isSender: Bool

    func body(content: Content) -> some View {
        if isSender {
            content
                .padding([.leading, .trailing])
                .padding(.vertical, 4)
                .background(Color(.systemBlue))
                .clipShape(BubbleShape(myMessage: true))
                .foregroundColor(.white)
                .overlay(
                    RoundedRectangle(cornerSize: .zero)
                        .inset(by: 0.25)
                        .stroke(Color(.color_line_gray_1), lineWidth: 0.5)
                )

        } else {
            content
                .padding([.leading, .trailing])
                .padding(.vertical, 4)
                .background(replyBackgroundColor)
                .clipShape(BubbleShape(myMessage: false))
                .foregroundColor(.primary)
                .overlay(
                    RoundedRectangle(cornerSize: .zero)
                        .inset(by: 0.25)
                        .stroke(Color(.color_line_gray_1), lineWidth: 0.5)
                )
        }
    }

    private var replyBackgroundColor: Color {
        Color(UIColor.systemGray6)
    }
}

struct MessageBubble_Previews: PreviewProvider {
    static var previews: some View {
        VStack {
            HStack {
                Spacer()
                Text("He has gone")
                    .bubbleStyle(isSender: true)
            }
            .padding(.leading, 55).padding(.vertical, 10)

            HStack {
                Spacer()
                Text("Here’s to the crazy ones, the misfits, the rebels, the troublemakers, the round pegs in the square holes… the ones who see things differently — they’re not fond of rules…")
                    .bubbleStyle(isSender: true)
            }
            .padding(.leading, 55).padding(.vertical, 10)

            HStack {
                Text("You can quote them, disagree with them, glorify or vilify them, but the only thing you can’t do is ignore them because they change things…")
                    .bubbleStyle(isSender: false)
                Spacer()
            }
            .padding(.trailing, 55).padding(.vertical, 10)

            HStack {
                Text("You can…")
                    .bubbleStyle(isSender: false)
                Spacer()
            }
            .padding(.trailing, 55).padding(.vertical, 10)
        }
        .padding(.horizontal, 16)
        .background(Color.gray.opacity(0.1))
    }
}
