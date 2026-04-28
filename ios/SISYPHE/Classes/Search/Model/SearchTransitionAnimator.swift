//
//  SearchTransitionAnimator.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/3/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Foundation

@objc class SearchTransitionAnimator: NSObject, UIViewControllerTransitioningDelegate {

    static let instance = SearchTransitionAnimator()

    func animationController(forPresented presented: UIViewController,
                             presenting: UIViewController,
                             source: UIViewController) -> UIViewControllerAnimatedTransitioning? {
        return SearchTransition()
    }

    func animationController(forDismissed dismissed: UIViewController) -> UIViewControllerAnimatedTransitioning? {
        return SearchTransition()
    }
}
