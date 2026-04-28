//
//  ChatViewTransitonAnimator.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/27.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ChatViewTransitonAnimator: NSObject, UIViewControllerAnimatedTransitioning {
    private let isPresenting: Bool

    init(isPresenting: Bool) {
        self.isPresenting = isPresenting
    }

    func transitionDuration(using transitionContext: UIViewControllerContextTransitioning?) -> TimeInterval {
        isPresenting ? 0.5 : 0.3
    }

    func animateTransition(using transitionContext: UIViewControllerContextTransitioning) {

        
        let containerView = transitionContext.containerView

        if isPresenting {
            guard let toView = transitionContext.view(forKey: .to) else {
                transitionContext.completeTransition(false)
                return
            }
            // 初始设置
            containerView.addSubview(toView)
            toView.transform = CGAffineTransform(scaleX: 0.2, y: 0.2)
            toView.center = CGPoint(x: containerView.bounds.midX, y: containerView.bounds.height)
            toView.alpha = 0

            // 动画
            UIView.animate(
                withDuration: transitionDuration(using: transitionContext),
                delay: 0,
                usingSpringWithDamping: 0.8,
                initialSpringVelocity: 0.5,
                options: .curveEaseInOut,
                animations: {
                    toView.transform = .identity
                    toView.center = containerView.center
                    toView.alpha = 1
                },
                completion: { _ in
                    transitionContext.completeTransition(true)
                }
            )
        } else {
            guard let fromView = transitionContext.view(forKey: .from) else {
                transitionContext.completeTransition(false)
                return
            }

            // 动画最终位置：视图移出屏幕底部
            let finalTransform = CGAffineTransform(translationX: 0, y: containerView.bounds.height)

            // 开始动画
            UIView.animate(
                withDuration: transitionDuration(using: transitionContext),
                delay: 0,
                options: [.curveEaseInOut], // 系统动画曲线
                animations: {
                    fromView.transform = finalTransform
//                    fromView.alpha = 0.0 // 渐隐
                },
                completion: { _ in
                    if transitionContext.transitionWasCancelled {
                        fromView.transform = .identity
                        fromView.alpha = 1.0
//                        // 关键代码：手动让 SwiftUI HostingController 重新加载交互
//                        DispatchQueue.main.asyncAfter(deadline: .now() + 0.05) {
//                            fromView.setNeedsLayout()
//                            fromView.layoutIfNeeded()
//                        }
                    } else {
                        fromView.removeFromSuperview()
                    }
                    transitionContext.completeTransition(!transitionContext.transitionWasCancelled)
                }
            )
        }
    }
}

class ChatViewTransitioningDelegate: NSObject, UIViewControllerTransitioningDelegate {
    func animationController(forPresented presented: UIViewController, presenting: UIViewController, source: UIViewController) -> UIViewControllerAnimatedTransitioning? {
        return ChatViewTransitonAnimator(isPresenting: true)
    }

    func animationController(forDismissed dismissed: UIViewController) -> UIViewControllerAnimatedTransitioning? {
        return ChatViewTransitonAnimator(isPresenting: false)
    }
    
    let interactiveTransition = ChatViewInteractiveTransition()

    func interactionControllerForDismissal(using animator: UIViewControllerAnimatedTransitioning) -> UIViewControllerInteractiveTransitioning? {
        return interactiveTransition.isInteracting ? interactiveTransition : nil
    }
}
