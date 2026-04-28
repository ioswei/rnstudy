//
//  ChatViewInteractiveTransition.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/27.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ChatViewInteractiveTransition: UIPercentDrivenInteractiveTransition {
    var isInteracting = false
    var shouldCompleteTransition = false
    private weak var toViewController: UIViewController?
    private weak var formViewController: UIViewController?
    private weak var navigationController: UINavigationController?
    
    func attachToViewController(_ navigationController: UINavigationController, _ formViewController: UIViewController) {
        self.navigationController = navigationController
        toViewController = formViewController
        let edgePanGesture = UIScreenEdgePanGestureRecognizer(target: self, action: #selector(handleGesture(_:)))
        edgePanGesture.edges = .left // 侧滑手势从屏幕左侧开始
        navigationController.view.addGestureRecognizer(edgePanGesture)
    }
    
    @objc private func handleGesture(_ gesture: UIScreenEdgePanGestureRecognizer) {
        guard let view = gesture.view else { return }
        let velocity = gesture.velocity(in: view).x
        let translation = gesture.translation(in: view)
        
        // 计算手势的进度，确保在 0 到 1 之间
        let progress = max(0, min(translation.x / view.bounds.width, 1)) // 限制范围 0 到 1
        switch gesture.state {
        case .began:
            isInteracting = true
            toViewController?.view.endEditing(true)
        case .changed:
            // 根据手势进度动态更新dismiss动画进度
            update(progress) // 动态更新进度，控制dismiss动画的进行
            
            // 开始自定义的dismiss动画，并根据手势的进度更新
            startDismissAnimation(withProgress: progress)  // 初始的dismiss动画
            
            // 判断是否完成dismiss转场（如果进度达到一半或手势速度足够快）
            shouldCompleteTransition = progress > 0.5 || velocity > 500
        case .ended, .cancelled:
            isInteracting = false
            // 根据是否达到完成条件，决定是完成还是取消dismiss动画
            if shouldCompleteTransition {
                completionSpeed = 0.66
                finish() // 完成dismiss动画
                if let fromView = formViewController?.view, let toView = toViewController?.view  {
                    fromView.isUserInteractionEnabled = true
                    toView.isUserInteractionEnabled = true
                }
                navigationController?.dismiss(animated: true, completion: nil) // 触发转场动画
                ChatViewModel.shared.startNewConversation()
            } else {
                cancel() // 取消dismiss动画
                // 如果取消手势，可以恢复到原来的状态
                cancelDismissAnimation() // 取消自定义的dismiss动画
            }
            formViewController = nil
        default:
            break
        }
    }
    
    // 修改的 dismiss 动画，使其和 dismissTransition 保持一致
    private func startDismissAnimation(withProgress progress: CGFloat) {
        let count = navigationController?.viewControllers.count ?? 0
        if count == 0 {
            return
        }
        self.formViewController = navigationController?.viewControllers[safe: 0]
        guard let fromView = formViewController?.view, let toView = toViewController?.view else { return }
        /// 禁用用户交互
        fromView.isUserInteractionEnabled = false
        toView.isUserInteractionEnabled = false
        /// 根据动画弹出位置，计算源视图动画完成后的frame
        fromView.frame = CGRect(x: 0, y: fromView.bounds.size.height * progress, width: fromView.bounds.size.width, height: fromView.bounds.size.height)
    }
    
    // 修改的 cancel 动画，使其和 presentTransition 保持一致
    private func cancelDismissAnimation() {
        guard let fromView = formViewController?.view, let toView = toViewController?.view else { return }
        /// 禁用用户交互
        fromView.isUserInteractionEnabled = false
        toView.isUserInteractionEnabled = false
        /// 动画转场，确定目标视图最后的frame
        UIView.animate(withDuration: 0.2, animations: {
            fromView.frame = CGRect(x: 0, y: 0, width: fromView.bounds.size.width, height: fromView.bounds.size.height)
        }) { _ in
            /// 开启用户交互
            fromView.isUserInteractionEnabled = true
            toView.isUserInteractionEnabled = true
        }
    }
}
