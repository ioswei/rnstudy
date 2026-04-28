//
//  VideoDetailCommentCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.PublishSubject
import UIKit
import Lottie


class VideoDetailCommentCell: UITableViewCell, WriteOffLblProtocol {
    
    var upSelectedDelay = false
    var timeSetp:CGFloat = 0
    
    var currentModel = CommentList()
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .white
    
        contentView.addSubview(headIcon)
        contentView.addSubview(nameLabel)
        contentView.addSubview(writeOffLbl)
        contentView.addSubview(infoLabel)
        contentView.addSubview(lineView)
        contentView.addSubview(timeLabel)
        contentView.addSubview(locationLabel)
        contentView.addSubview(likeBtn)
        contentView.addSubview(likeLabel)
        contentView.addSubview(likeAnimationImageView)
    }
    
    func configData(model: CommentList) {
        currentModel = model
        
        headIcon.si.loadImagePath(path: model.avatarUrl, placeholder: R.image.pld_avatar_male(), true)
        nameLabel.text = model.name
        infoLabel.text = model.content
        timeLabel.text = QDate.timeTransRule(timeStamp: model.createTimeLong)
        locationLabel.text = model.showIpAddress
        likeLabel.text = thumbsUpLikeStr(thumbsUp: model.thumbsUp)
        // 是否点赞： 0点赞 1未点赞
        if model.hasThumbsUp == 1 {
            selectedLike = false
            likeAnimationImageView.currentProgress = 0
            likeLabel.textColor = .black
        } else {
            selectedLike = true
            likeAnimationImageView.currentProgress = 1
            likeLabel.textColor = .adapterColor("#E91331")
        }
        
        if model.status == .writeOff {
            headIcon.image = R.image.ic_writeoff()
            nameLabel.isHidden = true
            writeOffLbl.isHidden = false
        } else {
            headIcon.si.loadImagePath(path: model.avatarUrl, placeholder: model.deaultImage, true)
            nameLabel.isHidden = false
            nameLabel.text = model.name
            nameLabel.si.nikeNameOfficialLogo(isAdd: model.isOfficialAccount, logoUrlString: model.officialIdentityImageUrl)
            writeOffLbl.isHidden = true
        }
    }
    
    var selectedLike: Bool = false {
        didSet {
            if selectedLike != oldValue {
                if selectedLike == true {
                    if upSelectedDelay == false {
                        likeAnimationImageView.currentProgress = 1
                    } else {
                        upSelectedDelay = false
                    }
                } else {
                    likeAnimationImageView.currentProgress = 0
                }
            }
        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        headIcon.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(16)
            make.width.height.equalTo(36)
        }
        
        nameLabel.snp.makeConstraints { make in
            make.left.equalTo(headIcon.snp.right).offset(8)
            make.centerY.equalTo(headIcon)
        }
        
        writeOffLbl.snp.makeConstraints { make in
            make.left.equalTo(headIcon.snp.right).offset(8)
            make.centerY.equalTo(headIcon)
        }
        
        infoLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel.snp.left)
            make.top.equalTo(nameLabel.snp.bottom).offset(5)
            make.right.equalToSuperview().offset(-16)
        }
        
        timeLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel.snp.left)
            make.bottom.equalToSuperview().offset(-15)
        }
        
        locationLabel.snp.makeConstraints { make in
            make.left.equalTo(timeLabel.snp.right).offset(4)
            make.centerY.equalTo(timeLabel)
        }
     
        likeBtn.snp.makeConstraints { make in
            make.right.equalTo(likeLabel.snp.left).offset(-3)
            make.bottom.equalToSuperview().offset(-16)
            make.width.height.equalTo(16)
        }
        likeBtn.si.setEnlargeEdge(top: 20, bottom: 20, left: 20, right: 5)
        
        likeLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.centerY.equalTo(likeBtn).offset(1)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.height.equalTo(1)
            make.bottom.equalToSuperview()
        }

        likeAnimationImageView.snp.makeConstraints { make in
            make.edges.equalTo(likeBtn)
        }
    }
    
    @objc func likeEvents(_ btn: UIButton) {
        
        let timeOff = Date().timeIntervalSince1970 - timeSetp
        if timeOff < 0.25 {
            return
        }
        timeSetp = Date().timeIntervalSince1970
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }

        if currentModel.hasThumbsUp == 0 { // 是否点赞 0点赞 1未点赞 -> 需要取消点赞
            currentModel.hasThumbsUp = 1
            currentModel.thumbsUp = currentModel.thumbsUp - 1
            let number = currentModel.thumbsUp
            likeLabel.textColor = .black
            likeLabel.text = thumbsUpLikeStr(thumbsUp: number)
            selectedLike = false
            self.commentThumbup(currentModel.commentCode, 2)
        } else {
            currentModel.hasThumbsUp = 0
            currentModel.thumbsUp = currentModel.thumbsUp + 1
            let number = currentModel.thumbsUp
            likeLabel.textColor = UIColor.adapterColor("#E91331")
            likeLabel.text = thumbsUpLikeStr(thumbsUp: number)
            self.commentThumbup(currentModel.commentCode, 1)
            selectedLike = true
            likeAnimationImageView.play()
        }
    }
    
    ///接口返回后页面对应操作
    let resultObject = PublishSubject<QResultAction>()
    //oprType 操作类型 1点赞 2取消点赞
    func commentThumbup(_ commentCode: String, _ oprType: Int) {//点赞
        var params = [String: Any]()
        params["commentCode"] = commentCode
        params["oprType"] = oprType
        QNetworking.request(QCommentApi.commentThumbup(params: params).mapi) { (model) in
            if model.code == .netLost { return }
            if model.code == .success {

            } else {
                self.resultObject.onNext(.toast(model.message ?? "操作失败"))
            }
        }
    }

    // 点赞数 数据处理
    func thumbsUpLikeStr(thumbsUp: Int = 0) -> String? {
        if thumbsUp <= 0 {
            return ""
        }
        return String(describing: thumbsUp)
    }
    
    //MARK: 控件
    private let headIcon: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.activityListicon()
        imgView.layer.cornerRadius = 18
        imgView.layer.masksToBounds = true
        return imgView
    }()
    
    private let nameLabel: UILabel = {
        let label = UILabel()
        label.font = .xMedium(14)
        label.textColor = .x999999
        label.text = "李俊杰"
        return label
    }()
    
    private let infoLabel: UILabel = {
        let label = UILabel()
        label.font = .xLight(14)
        label.textColor = .black
        label.lineBreakMode = .byTruncatingTail
        label.numberOfLines = 5
        return label
    }()
    
    private let timeLabel: UILabel = {
        let label = UILabel()
        label.font = .xLight(12)
        label.textColor = .x999999
        label.text = "2天前"
        return label
    }()
    
    private let locationLabel: UILabel = {
        let label = UILabel()
        label.font = .xLight(12)
        label.textColor = .x999999
        label.text = "来自辽宁"
        return label
    }()
    
    // 用户已注销
    lazy var writeOffLbl = self.getWriteOffLbl()
 
    // 点赞 按钮
    private lazy var likeBtn: UIButton = {
        let btn = UIButton()
        btn.addTarget(self, action: #selector(likeEvents(_:)), for: .touchUpInside)
        return btn
    }()
    
    private let likeLabel = UILabel().then { label in
        label.text = ""
        label.textColor = .x999999
        label.font = .xLight(12)
    }
    
    let lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#F0F0F0")
        return view
    }()
    
    // 点赞Lottie动画
    lazy var likeAnimationImageView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.loopMode = .playOnce
        imageView.animation = LottieAnimation.named("like_data")
        imageView.isUserInteractionEnabled = false
        return imageView
    }()
}
