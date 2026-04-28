//
//  ShareBottomView.swift
//  SISYPHE
//
//  Created by 我心永恒 on 2020/9/19.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit

class ShareBottomView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        actionImageBackgroundView.si.roundCorners([.topLeft, .topRight], radius: 12)
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.addSubview(actionImageBackgroundView)
        actionImageBackgroundView.snp.makeConstraints { (maker) in
            maker.left.right.bottom.equalToSuperview()
            maker.height.equalTo(180-(QHeightBottom > 0 ? 34 : 24)+QHeightBottom)
        }
        actionImageBackgroundViewLayout()
    }
    private func actionImageBackgroundViewLayout() {
        // 每次布局前先移除actionImageBackgroundView上的视图
        // 因为不同类型的分享按钮数量、大小不一样
        for view in actionImageBackgroundView.subviews as [UIView] {
            view.removeFromSuperview()
        }
        actionImageBackgroundView.addSubview(shareBottomViewTitleLabel)

        shareBottomViewTitleLabel.snp.makeConstraints { (maker) in
            maker.centerX.equalToSuperview()
            maker.top.equalTo(20)
            maker.height.equalTo(22)
        }

        let count: Int = actionImageArray.count
        let eachActionImg = R.image.weChat()
        let actionImageViewWidth: CGFloat = (eachActionImg?.size.width) ?? 0.0
        let actionImageViewPadding: CGFloat = (QWidthScreen - CGFloat(count) * actionImageViewWidth) / CGFloat(count+1)
        if QiPhoneX {

        } else {

        }

        for idx in 0..<count {
            let imageView = UIImageView().then {
                $0.contentMode = .scaleAspectFit
                $0.clipsToBounds = true
                $0.image = actionImageArray[idx]
                $0.tag = idx+1
                $0.rx.tapGesture().when(.recognized).subscribe(onNext: { _ in
                    self.actionImageOperation(selected: idx)
                }).disposed(by: rx.disposeBag)
            }
            let titleLabel = UILabel().then {
                $0.textColor = .x999999
                $0.font = .xLight(12)
                $0.textAlignment = .center
            }
            switch idx {
            case 0:
                titleLabel.text = "微信好友"
            case 1:
                titleLabel.text = "朋友圈"
            case 2:
                titleLabel.text = "微博"
            default:
                titleLabel.text = "保存到相册"
            }
            actionImageBackgroundView.addSubview(imageView)
            imageView.snp.makeConstraints { (maker) in
                maker.top.equalTo(58)
                maker.left.equalTo(self).offset(actionImageViewPadding + (actionImageViewPadding + actionImageViewWidth) * CGFloat(idx))
            }

            actionImageBackgroundView.addSubview(titleLabel)
            titleLabel.snp.makeConstraints { (maker) in
                maker.top.equalTo(imageView.snp.bottom).offset(12)
                maker.centerX.equalTo(imageView.snp.centerX)
                maker.height.equalTo(12)
            }
        }
    }

    // MARK: - Perproites
    private lazy var actionImageBackgroundView = UIView().then {
        $0.backgroundColor = .white
    }
    lazy var shareBottomViewTitleLabel = UILabel().then {
        $0.text = "分享"
        $0.font = .xMedium(14)
        $0.textAlignment = .center
        $0.textColor = .black
    }
    private lazy var actionImageArray: [UIImage] = [R.image.weChat()!, R.image.friendCircle()!, R.image.sina()!, R.image.shareDownload()!]
    private var actionHeight = 146
    private var shareSuccess: Function?
    var captureLongImage: UIImage?
    // MARK: - private Methon
    func close(withDuration: TimeInterval, isPass: Bool) {
        if !isPass {
            QNotification.post(name: NSNotification.Name(rawValue: "closeShareVC"), object: nil)
        }
        UIView.animate(withDuration: withDuration, animations: {
            self.actionImageBackgroundView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
        }, completion: { _ in
//            self.removeFromSuperview()
        })
    }
    func show(captureLongImage: UIImage?) {
        self.captureLongImage = captureLongImage
        self.actionImageBackgroundView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
        UIView.animate(withDuration: 0.5, animations: {
            self.actionImageBackgroundView.transform = CGAffineTransform.identity
        })
    }
    // MARK: - 按钮点击事件
    private func actionImageOperation(selected index: Int) {
        ///埋点
        QAnalyticsPublicEventFunction.eventShareChannelAnalytics(index: index, shareEventCategory: .allCommentCardShareChannal, shareModel: nil)

        var image: UIImage!
        guard let tempImage = captureLongImage else {
            return
        }
        image = tempImage
        self.close(withDuration: 0.0, isPass: false)
        switch index {
        case 0:
            QWeixin.share.exp_shareImage(image: image, thumImage: R.image.ic_login_logo()!, isTimeline: false) { (flag, _) in
                if flag {
                    self.shareSuccess?()
                }
            }
        case 1:
            QWeixin.share.exp_shareImage(image: image, thumImage: R.image.ic_login_logo()!, isTimeline: true) { (flag, _) in
                if flag {
                    self.shareSuccess?()
                }
            }
        case 2:
            SinaWeibo.share.shareImage(image: image) { (flag, _) in
                if flag {
                    self.shareSuccess?()
                }
            }
        case 3:
            UIImageWriteToSavedPhotosAlbum(image, self, #selector(save(image:didFinishSavingWithError:contextInfo:)), nil)

        default:
            break
        }
    }
    @objc func save(image: UIImage, didFinishSavingWithError: NSError?, contextInfo: AnyObject) {
        if didFinishSavingWithError == nil {
            QToast(message: "保存到相册成功")
        } else {
            QToast(message: "保存到相册失败")
        }
    }

}
