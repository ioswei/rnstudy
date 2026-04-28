//
//  ArticleDetailBottomAnimationView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/26.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import Lottie
import class RxSwift.MainScheduler
import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import UIKit

enum AnimationItemViewType {
    case buy, collection, comment, thumb
}

class ArticleDetailBottomAnimationView: UIView {
    // MARK: - system

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.type = .comment
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var type: AnimationItemViewType = .comment {
        didSet {
            switch type {
            case .buy:
                self.titleLabel.text = "一键加购"
                self.iconImageView.image = R.image.one_purchase()
                self.iconImageView.isHidden = false
            case .collection:
                self.titleLabel.text = "收藏"
                self.animationView.isHidden = false
                self.animationView.animation = LottieAnimation.named("collection_data_new")
                self.animationView.snp.remakeConstraints {
                    $0.width.equalTo(24)
                    $0.bottom.equalTo(titleLabel.snp.top).offset(-5)
                    $0.centerX.equalToSuperview()
                    $0.top.equalTo(iconImageView)
                }
            case .comment:
                self.titleLabel.text = "评论"
                self.iconImageView.image = R.image.ic_comment()
                self.iconImageView.isHidden = false
                self.iconImageView.snp.remakeConstraints {
                    $0.height.width.equalTo(24)
                    $0.bottom.equalTo(titleLabel.snp.top).offset(-5)
                    $0.centerX.equalToSuperview()
                }
            case .thumb:
                self.titleLabel.text = "点赞"
                self.animationView.isHidden = false
                self.animationView.animation = LottieAnimation.named("articleThumbs_new")
                self.animationView.snp.remakeConstraints {
                    $0.width.equalTo(24)
                    $0.bottom.equalTo(titleLabel.snp.top).offset(-5)
                    $0.top.centerX.equalToSuperview()
                }
            }
        }
    }

    var clickBlock: ((Bool) -> Void)?
    var synchronousNumberBlock: ((Bool) -> Void)?
    var selected: Bool = false {
        didSet {
            if self.selected != oldValue {
                if self.type == .collection ||
                    self.type == .thumb {
                    if self.selected == true {
                        if self.upSelectedDelay == false {
                            self.animationView.currentProgress = 1
                        } else {
                            self.upSelectedDelay = false
                        }
                    } else {
                        self.animationView.currentProgress = 0
                    }
                }
            }
        }
    }

    /// 动画开始，不使用刷新UI
    var upSelectedDelay = false

    // MARK: - viewLayout

    func viewLayout() {
        self.addSubview(self.titleLabel)
        self.addSubview(self.iconImageView)
        self.addSubview(self.animationView)
        self.addSubview(self.backButton)
        self.addSubview(self.touchButton)

        self.titleLabel.snp.makeConstraints {
            $0.centerX.equalToSuperview()
            $0.bottom.equalToSuperview().offset(5)
            $0.height.equalTo(10)
        }
        self.iconImageView.snp.makeConstraints {
            $0.width.height.equalTo(24)
            $0.bottom.equalTo(titleLabel.snp.top).offset(-5)
            $0.centerX.equalToSuperview()
        }

        self.touchButton.snp.makeConstraints {
            $0.edges.equalToSuperview()
        }
        self.backButton.snp.makeConstraints {
            $0.edges.equalToSuperview()
        }
        self.touchButton.si.setEnlargeEdge(top: 0, bottom: 20, left: 20, right: 20)
        self.backButton.si.setEnlargeEdge(top: 0, bottom: 20, left: 20, right: 20)
        self.touchButton.rx.tap.asObservable().throttle(RxTimeInterval.milliseconds(500),
                                                        latest: false,
                                                        scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            if self?.type == .comment || self?.type == .buy {
                self?.clickBlock?(true)
            } else {
                if !SiSYPHEAuth.isSignIn {
                    QLink.linkLogin()
                    return
                }
                if self?.selected ?? true {
                    self?.synchronousNumberBlock?(false)
                    self?.clickBlock?(true)
                } else {
                    self?.upSelectedDelay = true
                    self?.synchronousNumberBlock?(true)
                    self?.clickBlock?(false)
                    self?.play(block: { _ in })
                }
            }
        }).disposed(by: rx.disposeBag)
    }

    // MARK: - func private

    private func play(block: ((Bool) -> Void)? = nil) {
        if self.type == .collection ||
            self.type == .thumb {
            self.animationView.play { flag in
                block?(flag)
            }
        }
    }

    // MARK: - lazy

    lazy var iconImageView: UIImageView = {
        let iconImageView = UIImageView()
        iconImageView.isHidden = true
        return iconImageView
    }()

    lazy var titleLabel: UILabel = {
        let lable = UILabel()
        lable.font = .xRegular(10)
        lable.textColor = .black
        lable.textAlignment = .center
        return lable
    }()

    lazy var animationView: LottieAnimationView = {
        let view = LottieAnimationView()
        view.loopMode = .playOnce
        view.isHidden = true
        return view
    }()

    lazy var touchButton: UIButton = {
        let view = UIButton()
        view.isHighlighted = false
        view.backgroundColor = .clear
        return view
    }()

    lazy var backButton: UIButton = {
        let view = UIButton()
        view.backgroundColor = .clear
        return view
    }()
}
