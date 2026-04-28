//
//  SearchTransition.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/3/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SearchTransition: NSObject, UIViewControllerAnimatedTransitioning {

    func transitionDuration(using transitionContext: UIViewControllerContextTransitioning?) -> TimeInterval {
        return 0.25
    }

    func animateTransition(using transitionContext: UIViewControllerContextTransitioning) {
        guard let fromVC = transitionContext.viewController(forKey: .from),
              let toVC = transitionContext.viewController(forKey: .to)
        else { return }
        let containerView = transitionContext.containerView
        let isPresent = toVC.presentingViewController == fromVC
        if isPresent {
            containerView.addSubview(toVC.view)
            toVC.view.alpha = 0
            UIView.animate(withDuration: self.transitionDuration(using: transitionContext), animations: {
                toVC.view.alpha = 1
            }, completion: { (_) in
                fromVC.view.isHidden = true
                transitionContext.completeTransition(true)
            })
        } else {
            toVC.view.isHidden = false
            UIView.animate(withDuration: self.transitionDuration(using: transitionContext), animations: {
                fromVC.view.alpha = 0
            }, completion: { (_) in
                transitionContext.completeTransition(true)
            })
        }

    }
}
