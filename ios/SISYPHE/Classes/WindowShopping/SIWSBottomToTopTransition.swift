//
//  SIWSBottomToTopTransition.swift
//  SISYPHE
//
//  Created by yh on 2025/4/25.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.SZHNavigationVC
import UIKit

public class SIWSBottomToTopTransition: NSObject {
    /// 动画时间
    public var duration = 0.25
    
    /// 动画类型
    public var animationStyle: SIWSTransitionAnimationStyle = .present
    
    /// 遮罩背景颜色
    public var maskColor: UIColor = UIColor.clear
    
    /// 遮罩视图
    public var maskView: UIView?
//    
//    public var effectView: UIBlurEffect?
//   
//    public var blurView: UIView?
    
    public convenience init(animationStyle: SIWSTransitionAnimationStyle) {
        self.init()
        self.animationStyle = animationStyle
    }
}

// MARK: private

extension SIWSBottomToTopTransition {
    
    /// present转场
    private func presentTransition(transitionContext: UIViewControllerContextTransitioning) {
        /// 获取源控制器的view和目标控制器的view
        guard let fromController = transitionContext.viewController(forKey: .from), let toController = transitionContext.viewController(forKey: .to), let fromView = fromController.view, let toView = toController.view else { return }
        
        /// 获取内容视图
        let contentView = transitionContext.containerView
        
        /// 视图的tintColor属性返回完全未修改的视图着色颜色
        fromView.tintAdjustmentMode = .normal
        
        /// 禁用用户交互
        fromView.isUserInteractionEnabled = false
        toView.isUserInteractionEnabled = false
        
        /// 添加目标视图
        contentView.addSubview(toView)
        
        let maskView = UIView(frame: fromView.bounds)
        maskView.backgroundColor = .clear
        maskView.alpha = 0
        
//        /// 背景蒙版
//        let effect = UIBlurEffect(style: .light)
//        let effectView = UIVisualEffectView(effect: effect)
//        effectView.cornerRadius = 0.9
//        effectView.clipsToBounds = true
//        effectView.alpha = 1
//        
//        maskView.addSubview(effectView)
//        effectView.snp.makeConstraints { (make) in
//            make.edges.equalToSuperview()
//        }
//        
//        let blurView = effectView.contentView
//        blurView.backgroundColor = maskColor
//        blurView.si.addGradientColor(colors: [UIColor(white: 0, alpha: 1).cgColor, UIColor.black.cgColor],
//                                     locations: [0, 1], start: CGPoint(x: 0.5, y: 0.04),
//                                     end: CGPoint(x: 1, y: 1))
//        blurView.backgroundColor = .xBlack(0.17)
        
        /// 添加背景的遮罩视图
        fromView.addSubview(maskView)
        self.maskView = maskView
//        self.effectView = effect
//        self.blurView = blurView
        
        /// 根据动画弹出位置，计算目标视图开始动画前的frame
        toView.frame = CGRect(x: 0, y: 0, width: contentView.bounds.size.width, height: contentView.bounds.size.height)

        toView.alpha = 0
        
        if let navigationVC = toController as? SZHNavigationVC, let vc = navigationVC.viewControllers.first as? SIWindowShoppingVC {
            vc.dismissAnimation(progress: 1)
        }
        /// 动画转场，确定目标视图最后的frame
        UIView.animate(withDuration: duration, animations: {
            maskView.alpha = 1
            toView.alpha = 1
            if let navigationVC = toController as? SZHNavigationVC, let vc = navigationVC.viewControllers.first as? SIWindowShoppingVC {
                vc.cancelDismissAnimation()
            }
        }) { _ in
            /// 开启用户交互
            fromView.isUserInteractionEnabled = true
            toView.isUserInteractionEnabled = true
            
            /// 动画完成提交
            transitionContext.completeTransition(true)
        }
    }
    
    /// dismiss转场
    private func dismissTransition(transitionContext: UIViewControllerContextTransitioning) {
        /// 获取源控制器的view和目标控制器的view
        guard let fromController = transitionContext.viewController(forKey: .from), let toController = transitionContext.viewController(forKey: .to), let fromView = fromController.view, let toView = toController.view else { return }
                
        /// 视图的tintColor属性返回完全未修改的视图着色颜色
        toView.tintAdjustmentMode = .normal
        
        /// 禁用用户交互
        fromView.isUserInteractionEnabled = false
        toView.isUserInteractionEnabled = false
        
        UIView.animate(withDuration: duration, animations: {
            self.maskView?.alpha = 0
            fromView.alpha = 0
            if let navigationVC = toController as? SZHNavigationVC, let vc = navigationVC.viewControllers.first as? SIWindowShoppingVC {
                vc.dismissAnimation(progress: 1)
            }
        }) { _ in
            
            /// 移除相关视图
            self.maskView?.removeFromSuperview()
            fromView.removeFromSuperview()
            
            /// 开启用户交互
            toView.isUserInteractionEnabled = true
            
            /// 动画完成提交
            transitionContext.completeTransition(!transitionContext.transitionWasCancelled)
        }
    }
}

// MARK: UIViewControllerAnimatedTransitioning

extension SIWSBottomToTopTransition: UIViewControllerAnimatedTransitioning {
    public func transitionDuration(using transitionContext: UIViewControllerContextTransitioning?) -> TimeInterval {
        return duration
    }
    
    public func animateTransition(using transitionContext: UIViewControllerContextTransitioning) {
        switch animationStyle {
        case .present:
            presentTransition(transitionContext: transitionContext)
            
        case .dismiss:
            dismissTransition(transitionContext: transitionContext)
        }
    }
}

class SIWSBottomToTopInteractiveTransition: UIPercentDrivenInteractiveTransition, UIGestureRecognizerDelegate {
    var isInteracting = false
    private var shouldCompleteTransition = false
    private weak var toViewController: UIViewController?
    private weak var formViewController: UIViewController?
    private weak var navigationController: UINavigationController?
    
    func attachToViewController(_ navigationController: UINavigationController, _ formViewController: UIViewController) {
        self.navigationController = navigationController
        toViewController = formViewController
        let edgePanGesture = UIScreenEdgePanGestureRecognizer(target: self, action: #selector(handleGesture(_:)))
        edgePanGesture.edges = .left // 侧滑手势从屏幕左侧开始
//        edgePanGesture.delegate = self // 设置代理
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
        // 设置透明度或其他动画效果
        if let transitioningDelegate = navigationController?.transitioningDelegate as? SIWSBottomToTopTransitioningDelegate {
            /// 禁用用户交互
            fromView.isUserInteractionEnabled = false
            toView.isUserInteractionEnabled = false
//            transitioningDelegate.transitionAnimator.blurView?.alpha = 0.9 * (1 - progress)
            transitioningDelegate.transitionAnimator.maskView?.alpha = min(1 - progress + 0.5, 1)
            fromView.alpha = 1 - progress
            if let vc = formViewController as? SIWindowShoppingVC {
                vc.dismissAnimation(progress: progress)
            }
        }
    }
    
    // 修改的 cancel 动画，使其和 presentTransition 保持一致
    private func cancelDismissAnimation() {
        guard let fromView = formViewController?.view, let toView = toViewController?.view else { return }
        if let transitioningDelegate = navigationController?.transitioningDelegate as? SIWSBottomToTopTransitioningDelegate {
            /// 禁用用户交互
            fromView.isUserInteractionEnabled = false
            toView.isUserInteractionEnabled = false
            /// 动画转场，确定目标视图最后的frame
            UIView.animate(withDuration: 0.2, animations: {
//                transitioningDelegate.transitionAnimator.blurView?.alpha = 0.9
                transitioningDelegate.transitionAnimator.maskView?.alpha = 1
                fromView.alpha = 1
                if let vc = self.formViewController as? SIWindowShoppingVC {
                    vc.cancelDismissAnimation()
                }
            }) { _ in
                /// 开启用户交互
                fromView.isUserInteractionEnabled = true
                toView.isUserInteractionEnabled = true
            }
        }
    }
    
//    // MARK: - UIGestureRecognizerDelegate
//    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldRecognizeSimultaneouslyWith otherGestureRecognizer: UIGestureRecognizer) -> Bool {
//        // 允许两个手势同时识别
//        return true
//    }
//    
//    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldRequireFailureOf otherGestureRecognizer: UIGestureRecognizer) -> Bool {
//        // 如果需要，可以阻止某个手势在另一个手势失败时才被识别
//        return false
//    }
}

class SIWSBottomToTopTransitioningDelegate: NSObject, UIViewControllerTransitioningDelegate {
    
    lazy var transitionAnimator: SIWSBottomToTopTransition = {
        let transitionAnimator = SIWSBottomToTopTransition(animationStyle: .present)
//        transitionAnimator.maskColor = .black.withAlphaComponent(0.75)
        return transitionAnimator
    }()
    
    var animated: Bool = true
    
    func animationController(forPresented presented: UIViewController, presenting: UIViewController, source: UIViewController) -> UIViewControllerAnimatedTransitioning? {
        transitionAnimator.duration = animated ? 0.25 : 0.0
        transitionAnimator.animationStyle = .present
        return transitionAnimator
    }
    
    func animationController(forDismissed dismissed: UIViewController) -> UIViewControllerAnimatedTransitioning? {
        transitionAnimator.duration = 0.25
        transitionAnimator.animationStyle = .dismiss
        return transitionAnimator
    }
    
    let interactiveTransition = SIWSBottomToTopInteractiveTransition()
    
    func interactionControllerForDismissal(using animator: UIViewControllerAnimatedTransitioning) -> UIViewControllerInteractiveTransitioning? {
        return interactiveTransition.isInteracting ? interactiveTransition : nil
    }
}

extension UIViewController {
    
    /// 逛店高斯模糊 present效果
    /// - Parameters:
    ///   - transitioningDelegate: transitioningDelegate
    ///   - viewController: 目标vc
    func ws_GaussianBlurPresent(_ transitioningDelegate: SIWSBottomToTopTransitioningDelegate, to viewController: UIViewController, animated: Bool = true) {
        let navigationController = SZHNavigationVC(rootViewController: viewController)
        navigationController.modalPresentationStyle = .custom
        transitioningDelegate.animated = animated
        transitioningDelegate.interactiveTransition.attachToViewController(navigationController, self)
        navigationController.transitioningDelegate = transitioningDelegate
        self.present(navigationController, animated: true)
    }
}
