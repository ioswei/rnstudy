//
//  PhotoBrowserAnimator.swift
//  SISYPHE
//
//  Created by AWL on 2020/10/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class PhotoBrowserAnimator: NSObject {
    var isPresented: Bool = false
}

extension PhotoBrowserAnimator: UIViewControllerTransitioningDelegate {

    //animateTransition(using transitionContext之前调用,保存isPresented状态,代理执行顺序从上往下
    func animationController(forPresented presented: UIViewController, presenting: UIViewController, source: UIViewController) -> UIViewControllerAnimatedTransitioning? {
        isPresented = true
        return self
    }

    func animationController(forDismissed dismissed: UIViewController) -> UIViewControllerAnimatedTransitioning? {
        isPresented = false
        return self
    }
}

extension PhotoBrowserAnimator: UIViewControllerAnimatedTransitioning {

    func transitionDuration(using transitionContext: UIViewControllerContextTransitioning?) -> TimeInterval {
        return 0.2
    }

    func animateTransition(using transitionContext: UIViewControllerContextTransitioning) {

        isPresented ? animationForPresentedView(transitionContext) : animationForDismissView(transitionContext)
    }

    func animationForPresentedView(_ transitionContext: UIViewControllerContextTransitioning) {
        // 1.取出弹出的View
        guard let presentedView = transitionContext.view(forKey: UITransitionContextViewKey.to) else { return  }
        // 2.将prensentedView添加到containerView中
        transitionContext.containerView.addSubview(presentedView)
        // 3.执行动画
        presentedView.alpha = 0.0
        UIView.animate(withDuration: transitionDuration(using: transitionContext), animations: { () -> Void in
            presentedView.alpha = 1.0
            }) { (_) -> Void in
                transitionContext.completeTransition(true)
        }
    }

    func animationForDismissView(_ transitionContext: UIViewControllerContextTransitioning) {
        // 1.取出消失的View
        guard let dismissView = transitionContext.view(forKey: UITransitionContextViewKey.from) else { return }

        // 2.执行动画
        UIView.animate(withDuration: transitionDuration(using: transitionContext), animations: { () -> Void in
            dismissView.alpha = 0.0
            }) { (_) -> Void in
                dismissView.removeFromSuperview()
                transitionContext.completeTransition(true)
        }
    }

}
