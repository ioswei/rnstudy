//
//  TransitionAnimator.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/2/7.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SiSYPHEBase
import UIKit

class TransitionAnimator: NSObject, UIViewControllerAnimatedTransitioning {

    public enum TransitionType {
        case push
        case pop
    }

    var transitionType: TransitionType!


    init(transitionType: TransitionType) {
        self.transitionType = transitionType
    }

    func transitionDuration(using transitionContext: UIViewControllerContextTransitioning?) -> TimeInterval {
        return 0.25
    }

    func animateTransition(using transitionContext: UIViewControllerContextTransitioning) {
        debugPrint("转场➡️➡️➡️➡️➡️➡️")
        switch self.transitionType {
        case .push:
            self.pushTransition(using: transitionContext)
        case .pop:
            self.popTransition(using: transitionContext)
        default:
            break
        }
    }

}

extension TransitionAnimator {

    func pushTransition(using transitionContext: UIViewControllerContextTransitioning) {
        guard let toView = transitionContext.view(forKey: .to),
              let fromView = transitionContext.view(forKey: .from) else { return }
        toView.isUserInteractionEnabled = false
        fromView.isUserInteractionEnabled = false
        let containerView = transitionContext.containerView
        containerView.backgroundColor = .black
        containerView.addSubview(fromView)
        containerView.addSubview(toView)
        toView.transform.tx = QWidthScreen
        UIView.animate(withDuration: 0.5) {
            toView.transform.tx = 0
            fromView.transform = CGAffineTransform(scaleX: 0.9, y: 0.9)
        } completion: { (_) in
            transitionContext.completeTransition(true)
            toView.isUserInteractionEnabled = true
            fromView.transform = .identity
            fromView.isUserInteractionEnabled = true
        }

    }

    func popTransition(using transitionContext: UIViewControllerContextTransitioning) {
        guard let toView = transitionContext.view(forKey: .to),
              let fromView = transitionContext.view(forKey: .from) else { return }
        toView.isUserInteractionEnabled = false
        fromView.isUserInteractionEnabled = false
        let containerView = transitionContext.containerView
        containerView.addSubview(toView)
        containerView.addSubview(fromView)
        toView.transform = CGAffineTransform(scaleX: 0.9, y: 0.9)
        UIView.animate(withDuration: 0.5) {
            toView.transform = .identity
            fromView.transform.tx = QWidthScreen
        } completion: { (_) in
            transitionContext.completeTransition(true)
            toView.isUserInteractionEnabled = true
        }
    }
}
