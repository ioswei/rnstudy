//
//  QSVGManager.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/2/4.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Lottie

class QSVGManager: NSObject {
    @objc static var shared: QSVGManager {
        struct Static {
            static let instance: QSVGManager = QSVGManager()
        }
        return Static.instance
    }
    // MARK: - private
    private var hiddenCollectionSubView: UIView? {
        didSet {
            self.hiddenCollectionSubView?.isHidden = true
        }
    }
    private var hiddenLikeSubView: UIView? {
        didSet {
            self.hiddenLikeSubView?.isHidden = true
        }
    }
    private let collectionAnimationImageView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.animation = LottieAnimation.named("collection_data")
        imageView.loopMode = .playOnce

        return imageView
    }()

    private let likeAnimationImageView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.animation = LottieAnimation.named("like_data")
        imageView.loopMode = .playOnce

        return imageView
    }()

    // MARK: - public
    /// 收藏
    func playCollactionSVGAAnimation(topView: UIView?, _ doneBlock: ((Bool) -> Void)? = nil) {
        if let button = topView as?  UIButton {
            if let imageView = button.viewWithTag(1) {
                self.collectionAnimationImageView.frame = imageView.frame
                self.hiddenCollectionSubView = imageView
            } else {
                self.collectionAnimationImageView.frame = button.imageView?.frame ?? CGRect.zero
                self.hiddenCollectionSubView = button.imageView
            }
        } else {
            if let subView = topView?.subviews.first(where: {$0.isKind(of: UIButton.self)}),
               let button = subView as? UIButton,
               let imageView = button.imageView {
                self.hiddenCollectionSubView = imageView
                self.collectionAnimationImageView.frame = imageView.frame
            }
        }
        topView?.addSubview(self.collectionAnimationImageView)
        self.collectionAnimationImageView.play { [weak self](flag) in
            doneBlock?(flag)
            if flag  {
                self?.hiddenCollectionSubView?.isHidden = false
                self?.collectionAnimationImageView.removeFromSuperview()
            }
        }
    }
    
    /// 点赞
    func playThumbSVGAAnimation(topView: UIView?, _ doneBlock: ((Bool) -> Void)? = nil) {

        if let button = topView as?  UIButton {
            if let imageView = button.viewWithTag(1) {
                self.likeAnimationImageView.frame = imageView.frame
                self.hiddenLikeSubView = imageView
            } else {
                self.likeAnimationImageView.frame = button.imageView?.frame ?? CGRect.zero
                self.hiddenLikeSubView = button.imageView
            }
        } else {
            if let subView = topView?.subviews.first(where: {$0.isKind(of: UIButton.self)}),
               let button = subView as? UIButton,
               let imageView = button.imageView {
                imageView.isHidden = true
                self.likeAnimationImageView.frame = imageView.frame
                self.hiddenLikeSubView = imageView
            }
        }
        topView?.addSubview(self.likeAnimationImageView)
        self.likeAnimationImageView.play { [weak self](flag) in
            doneBlock?(flag)
            if flag {
                self?.hiddenLikeSubView?.isHidden = false
                self?.likeAnimationImageView.removeFromSuperview()
            }
        }
    }
}
