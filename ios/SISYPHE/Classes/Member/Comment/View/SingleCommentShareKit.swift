//
//  SingleCommentShareKit.swift
//  SISYPHE
//
//  Created by 我心永恒 on 2020/9/24.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import func SiSYPHEBase.QSafeHeightBottom
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit


enum ShareType {
    case singleComment
}

class SingleCommentShareKit: UIView {
    init(frame: CGRect, _ shareType: ShareType = .singleComment) {
        super.init(frame: frame)
        self.shareType = shareType
        self.viewLayout()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.shareType = .singleComment
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - Private Methods
    private func resetShareActionView() {
        let viewStyle = ImageShareViewStyle.singleCommentCardShareChannal
        self.shareActionView = ImageShareActionView.initWithStyle(viewStyle: viewStyle, show: false,
                                                                  actionEventBlock: { (_, _) in
            self.close()
        }, shareModel: nil, shareSuccessBlock: { [weak self](eventType, _, flag) in
            if flag && eventType != .savePhotos {
                self?.shareSuccess?()
            }
        })
    }
    private func shareCloseImageViewClick() {
        shareCloseImageView.rx.tap().subscribe(onNext: {
            self.close()
        }).disposed(by: rx.disposeBag)
    }
    private func close() {
        contentView.removeFromSuperview()
        UIView.animate(withDuration: 0.25, animations: {
            self.shareCloseImageView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
            self.shareActionView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
            self.scrollView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
            self.titleLabel.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
        }, completion: { _ in
            self.removeFromSuperview()
        })
    }
    //布局
    func singleShareViewLayout() {
        contentView.backgroundColor = .white
        si.getCurrentVC()?.view.insertSubview(contentView, at: 0)
        contentView.snp.makeConstraints {
            $0.top.left.right.equalToSuperview()
            $0.width.equalTo(QWidthScreen)
            $0.height.equalTo(QWidthScreen*520.0/335.0)
        }
    }
    func show() {
        self.scrollView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
        self.shareCloseImageView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
        self.titleLabel.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
        self.shareActionView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
        UIView.animate(withDuration: 0.25, animations: { [weak self] in
            guard let self = self else { return }
            self.scrollView.transform = CGAffineTransform.identity
            self.shareCloseImageView.transform = CGAffineTransform.identity
            self.titleLabel.transform = CGAffineTransform.identity
            self.shareActionView.transform = CGAffineTransform.identity
        }, completion: { [weak self] (_) in
            guard let self = self else { return }
            let imageModel = ShareModel()
            imageModel.cardImage = self.shotImageView.image
            self.shareImageModel = imageModel
            self.shareActionView.shareModel = self.shareImageModel
        })
    }
    // MARK: - model
    var appCommentMainDTO: CommentSubjectModel? {
        didSet {
            contentView.mainInfo = appCommentMainDTO
        }
    }
    var shareImageModel: ShareModel?
    var shareModel: CommentListModel? {
        didSet {
            contentView.shareModel = shareModel
            if appCommentMainDTO?.refType == .article {
                if appCommentMainDTO?.articleShowImgDTO?.showListImg?.first?.count ?? 0 <= 0 {
                    bgImageView.image = R.image.lib_read_calendar_bg()
                }else{
                    bgImageView.si.loadImagePath(path:appCommentMainDTO?.articleShowImgDTO?.showListImg?.first)
                    bgImageView.si.addCoverBlur()
                }
            } else if appCommentMainDTO?.refType == .goods || appCommentMainDTO?.refType == .activity || appCommentMainDTO?.refType == .author {
                if appCommentMainDTO?.goodsImg.count ?? 0 <= 0 {
                    bgImageView.image = R.image.lib_read_calendar_bg()
                }else{
                    bgImageView.si.loadImagePath(path: appCommentMainDTO?.goodsImg)
                    bgImageView.si.addCoverBlur()
                }
            } else if appCommentMainDTO?.refType == .calendar || appCommentMainDTO?.refType == .blockbuster {
                bgImageView.image = R.image.lib_read_calendar_bg()!
            } else if appCommentMainDTO?.refType == .shareWinWill {
                bgImageView.image = R.image.share_winwill_blur_bg()
            } else if appCommentMainDTO?.refType == .video {
                bgImageView.image = R.image.lib_read_calendar_bg()
            }
            
            contentView.snp.updateConstraints { make in
                make.height.equalTo(contentView.contentTextHeight)
            }
            
            self.shotImageView.snp.updateConstraints {
                $0.height.equalTo(contentView.contentTextHeight*(QWidthScreen - 32)/QWidthScreen)
            }
            layoutIfNeeded()
            
            self.scrollView.contentSize = CGSize(width: 0, height: shotImageView.bottom+240-QSafeHeightBottom())
        }
    }
    var shareType: ShareType?
    var newCalendaryImage: UIImage?
    private var shareActionView: ImageShareActionView!
    // MARK: - viewLayout
    func viewLayout() {
        self.size = CGSize(width: QWidthScreen, height: QHeightScreen)
        self.resetShareActionView()
        self.addSubview(self.bgImageView)
        self.addSubviews([self.scrollView,  titleLabel, shareCloseImageView])
        self.scrollView.addSubview(self.shotImageView)
        self.addSubview(self.shareActionView)
        self.shareCloseImageViewClick()

        self.bgImageView.snp.makeConstraints {
            $0.edges.equalToSuperview()
        }
        
        self.shareActionView.snp.remakeConstraints {
            $0.left.right.bottom.equalToSuperview()
            $0.height.equalTo(180-(QHeightBottom > 0 ? 34 : 24)+QHeightBottom)
        }
        
        self.scrollView.snp.remakeConstraints { maker in
            maker.top.equalTo(NavBarHeight + ImageViewShareKit.kScroNavMargin)
            maker.leading.equalTo(16)
            maker.right.equalTo(-16)
            maker.bottom.equalTo(QiPhoneX ? 0 : (-146))
        }
        
        self.shotImageView.snp.makeConstraints {
            $0.top.equalToSuperview()
            $0.centerX.equalToSuperview()
            $0.width.equalTo(QWidthScreen - 32)
            $0.height.equalTo((QWidthScreen - 32)*520.0/335.0)
        }
        
        shareCloseImageView.snp.makeConstraints { (make) in
            make.right.equalTo(-kMargin)
            make.top.equalTo(QHeightStatus + ImageViewShareKit.kCloseMargin)
            make.width.height.equalTo(20)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalTo(shareCloseImageView)
        }
        
    }
     // MARK: - 按钮点击事件
    private var shareSuccess: Function?
    // MARK: - Properites
    lazy var contentView = SingleCommentShareView()
    lazy var shareCloseImageView = UIImageView().then {
        $0.image = R.image.shareClose()
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
    }
    
    lazy var titleLabel = UILabel.label(.xRegular(16), textColor: .white, text: "生成分享海报")

    private lazy var subjectView = CommentTopSubjectView().then {
        $0.isUseShare = true
    }
    private lazy var scrollView = UIScrollView().then {
        $0.backgroundColor = .clear
        $0.bounces = false
        if #available(iOS 11.0, *) {
            $0.contentInsetAdjustmentBehavior = .never
        }
        $0.showsVerticalScrollIndicator = false
        $0.showsHorizontalScrollIndicator = false
    }
    private lazy var bgImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFill
        let maskView = UIView()
        maskView.isHidden = true
        maskView.tag = 99
        maskView.backgroundColor = UIColor.black.withAlphaComponent(0.1)
        $0.addSubview(maskView)
        maskView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    lazy var shotImageView = UIImageView().then {
        $0.si.viewRadius(8)
        $0.backgroundColor = .white
    }
}
