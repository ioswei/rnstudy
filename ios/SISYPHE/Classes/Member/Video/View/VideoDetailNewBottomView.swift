//
//  VideoDetailNewBottomView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/9/6.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import var SiSYPHEBase.isSafeHeight
import let SiSYPHEBase.QWidthScreen


import UIKit

class VideoDetailNewBottomView: UIView {
    // MARK: - system
    init(frame: CGRect, viewModel: VideoDetailViewModel) {
        super.init(frame: frame)
        self.viewModel = viewModel
        self.viewLayout()
    }
    
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.backgroundColor = .white
        self.bind()
        self.addShadow(ofColor: .xBlack(0.04), radius: 3, offset: CGSize(width: 0, height: -2), opacity: 1)
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        self.layer.shadowPath = UIBezierPath(rect: self.bounds).cgPath
    }
    
    // MARK: - makeConstraints
    func makeConstraints(buttonSpace: CGFloat) {
        
        self.addSubview(self.commentView)
        self.addSubview(self.collectionView)
        self.addSubview(self.thumbView)
        self.addSubview(self.buyView)
        self.addSubview(self.thumbCountLabel)
        self.addSubview(self.commentCountLabel)
        self.addSubview(self.collectionCountLabel)
        
        if isSafeHeight {
            self.thumbView.snp.remakeConstraints {
                $0.right.equalTo(-buttonSpace/2)
                $0.top.equalToSuperview()
                $0.height.equalTo(50)
            }
        } else {
            self.thumbView.snp.remakeConstraints {
                $0.right.equalTo(-buttonSpace/2)
                $0.top.equalToSuperview()
                $0.height.equalTo(50)
            }
        }
        self.thumbCountLabel.snp.remakeConstraints {
            $0.width.equalTo(80)
            $0.top.equalTo(thumbView.iconImageView.snp.top)
            $0.left.equalTo(thumbView.snp.right)
        }
        
        self.commentView.snp.remakeConstraints {
            $0.right.equalTo(thumbView.snp.left).offset(-buttonSpace)
            $0.centerY.height.width.equalTo(thumbView)
        }
        self.commentCountLabel.snp.remakeConstraints {
            $0.width.equalTo(80)
            $0.top.equalTo(commentView.iconImageView.snp.top)
            $0.left.equalTo(commentView.snp.right)
        }
        
        self.collectionView.snp.remakeConstraints {
            $0.right.equalTo(commentView.snp.left).offset(-buttonSpace)
            $0.centerY.height.width.equalTo(thumbView)
        }
        self.collectionCountLabel.snp.remakeConstraints {
            $0.width.equalTo(80)
            $0.top.equalTo(collectionView.iconImageView.snp.top)
            $0.left.equalTo(collectionView.snp.right)
        }
        
        self.buyView.snp.remakeConstraints {
            $0.left.equalTo(buttonSpace/2)
            $0.centerY.height.width.equalTo(thumbView)
        }
    }
    
    func bind() {
        self.buttonSpace = (QWidthScreen - 30 * 4) / 4
        // 展示 一键购买 按钮
        self.isShowBuyButton.asDriver()
            .filter { $0 != nil }
            .drive(onNext: { [weak self] (isShow) in
                Tracker.track(event: SysAnalyticsBookListDetailEventName.clickBookListDetailBuyAll.rawValue)
                guard let self = self else { return }
                if isShow! {
                    self.buttonSpace = (QWidthScreen - 30 * 4) / 4
                } else {
                    self.buttonSpace = (QWidthScreen - 30 * 3) / 3
                }
                self.makeConstraints(buttonSpace: self.buttonSpace)
            }).disposed(by: rx.disposeBag)
        
        // 点赞
        self.thumbView.synchronousNumberBlock = {  [weak self] (isAdd) in
            guard let self = self else { return }
            if  let detailModel = self.model {
                self.thumbView.selected = isAdd
                detailModel.isThumbsUp = isAdd
                if isAdd {
                    detailModel.thumbsUpNum = detailModel.thumbsUpNum + 1
                    self.thumbCountLabel.text = detailModel.getThumbsUpCountStr(number: detailModel.thumbsUpNum)
                    self.thumbCountLabel.textColor = .xE91331
                } else {
                    detailModel.thumbsUpNum = detailModel.thumbsUpNum - 1
                    self.thumbCountLabel.text = detailModel.getThumbsUpCountStr(number: detailModel.thumbsUpNum)
                    self.thumbCountLabel.textColor = .black
                }
            }
        }
        self.thumbView.clickBlock = { [weak self] (flag) in
            guard let self = self else { return }
            let videoId = self.model?.videoBaseFrontDTO.videoId ?? ""

            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            let oprType = (self.model?.isThumbsUp ?? false ? 1: 2)
            self.viewModel.videoThumbUp(videoId: videoId, oprType: oprType, actionBlock: nil)
        }
        
        // 收藏
        self.collectionView.synchronousNumberBlock = {  [weak self] (isAdd) in
            guard let self = self else { return }
            if  let detailModel = self.model {
                self.collectionView.selected = isAdd
                detailModel.isCollection = isAdd
                if isAdd {
                    detailModel.collectionNum = detailModel.collectionNum + 1
                    self.collectionCountLabel.text = detailModel.getCollectionCountStr(number: detailModel.collectionNum)
                    self.collectionCountLabel.textColor = .xE91331
                } else {
                    detailModel.collectionNum = detailModel.collectionNum - 1
                    self.collectionCountLabel.text = detailModel.getCollectionCountStr(number: detailModel.collectionNum)
                    self.collectionCountLabel.textColor = .black
                }
            }
        }
        self.collectionView.clickBlock = { [weak self] (flag) in
            guard let self = self else { return }
            let videoId = self.model?.videoBaseFrontDTO.videoId ?? ""
            
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            let oprType = self.model?.isCollection ?? false ? 1 : 2
            self.viewModel.videoCollection(videoId: videoId, oprType: oprType, actionBlock: nil)
        }
        
        // 评论
        self.commentView.clickBlock = { [weak self] (flag) in
            guard let self = self else { return }
            let videoId = self.model?.videoBaseFrontDTO.videoId ?? ""
            
            let listVC = CommentListVC()
            listVC.refTuple = (videoId, CommentRefType.video.rawValue)
            QLink.link(listVC)
        }

    }
    
    var isShowBuyButton = BehaviorRelay<Bool?>(value: nil)
    var buttonSpace: CGFloat = 0.0
    
    // MARK: - Properties
    var viewModel: VideoDetailViewModel!
    
    var model: VideoDetailModel? {
        didSet {
            if let videoDetailModel = self.model {
                // 收藏按钮状态
                self.collectionView.selected = videoDetailModel.isCollection
                self.collectionCountLabel.textColor = (videoDetailModel.isCollection ? .xE91331 : .black)
                // 点赞按钮状态
                self.thumbView.selected = videoDetailModel.isThumbsUp
                self.thumbCountLabel.textColor = (videoDetailModel.isThumbsUp ? .xE91331 : .black)
                // 赋值
                self.commentCountLabel.text = videoDetailModel.commentCountStr
                self.collectionCountLabel.text = videoDetailModel.collectionCountStr
                self.thumbCountLabel.text = videoDetailModel.thumbsUpCountStr
            }
        }
    }
    
    // MARK: 控件
    lazy var commentView: ArticleDetailBottomAnimationView = {
        let commentView = ArticleDetailBottomAnimationView()
        commentView.type = .comment
        return commentView
    }()
    
    lazy var commentCountLabel: UILabel = {
        let lable = UILabel()
        lable.font = .xRegular(12)
        lable.textAlignment = .left
        lable.textColor = .black
        return lable
    }()
    
    lazy var collectionView: ArticleDetailBottomAnimationView = {
        let collectionView = ArticleDetailBottomAnimationView()
        collectionView.type = .collection
        return collectionView
    }()
    
    lazy var collectionCountLabel: UILabel = {
        let lable = UILabel()
        lable.font = .xRegular(12)
        lable.textAlignment = .left
        lable.textColor = .black
        return lable
    }()
    
    lazy var thumbView: ArticleDetailBottomAnimationView = {
        let thumbView = ArticleDetailBottomAnimationView()
        thumbView.type = .thumb
        return thumbView
    }()
    
    lazy var thumbCountLabel: UILabel = {
        let lable = UILabel()
        lable.font = .xRegular(12)
        lable.textAlignment = .left
        lable.textColor = .black
        return lable
    }()
    
    lazy var buyView: ArticleDetailBottomAnimationView = {
        let buyView = ArticleDetailBottomAnimationView()
        buyView.type = .buy
        return buyView
    }()
}

