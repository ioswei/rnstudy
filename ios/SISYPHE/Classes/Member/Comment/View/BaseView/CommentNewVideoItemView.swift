//
//  CommentNewVideoItemView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/3/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit


/// 视频列表中的 视频视图
class CommentNewVideoItemView: UIView {
    
    /// 标题
    lazy var titleLbl = UILabel().then { label in
        label.textColor = .black
        label.font = .xRegular(14)
        label.text = "她比诗歌更有诗意，对话一个奇妙的人"
        label.numberOfLines = 0
    }
    
    /// 描述
    lazy var descLbl = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(14)
        label.text = "她的诗具有自然力般的作用，复苏了一个大陆的命运与梦想，她的诗具有自然力般的作用。"
        label.numberOfLines = 0
    }
    
    /// 视频内容
    lazy var videContent = UIView().then { view in
        view.backgroundColor = .white
        view.si.viewRadius(4)
    }
    
    /// 视频封面图
    lazy var videoImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
    }
    
    /// 视频封面图 覆盖
    lazy var videoCoverView = UIView().then { view in
        view.backgroundColor = .xBlack(0.4)
    }
    
    /// 视频封面图 play
    lazy var videoPlayImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.image = R.image.pub_share_play()
    }
    
    /// 视频时间
    lazy var timeLbl = UILabel().then { label in
        label.textColor = .white
        label.font = .xRegular(12)
        label.text = "40:00"
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        addSubviews([titleLbl,descLbl,videContent])
        titleLbl.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
        }
        
        descLbl.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(titleLbl.snp.bottom).offset(2)
        }
        
        videContent.snp.makeConstraints { make in
            make.width.equalTo(214.fit)
            make.height.equalTo(120.fit)
            make.left.equalToSuperview()
            make.top.equalTo(descLbl.snp.bottom).offset(12)
            make.bottom.equalToSuperview()
        }
        
        videContent.addSubviews([videoImgView,videoCoverView,videoPlayImgView,timeLbl])
        videoImgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        videoCoverView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        videoPlayImgView.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
        
        timeLbl.snp.makeConstraints { make in
            make.bottom.equalToSuperview().inset(6)
            make.right.equalToSuperview().inset(6)
        }
        
    }
    
    //赋值
    func configData(model:ReviewVideoCategoryModel) {
        videoImgView.si.loadImagePath(path: model.videoImgUrl, placeholder: R.image.mall_banner_placeholder(), true)
        titleLbl.text = model.videoTitle
        descLbl.text = model.videoDescribe
        timeLbl.text = QTools.dealDurationTime(time: model.videoDuration)
    }
    
    
}

//引用的样式
class CommentNewVideoQuoteItemView: UIView {
 
    var markHeightBlock: ((CGFloat) -> Void)?
    
    lazy var quoteLbl = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
    }
    
    lazy var videoView = CommentNewVideoItemView().then { view in
        view.backgroundColor = UIColor(0xF0F0F0)
        view.titleLbl.font = .xMedium(12)
        view.descLbl.font = .xLight(12)
        view.titleLbl.textColor = .x7A7A7A
    }
    
    var nickName = "" {
        didSet{
            let attributedPrice = NSMutableAttributedString(string: "\(nickName) 的视频：")
            attributedPrice.addAttribute(.font, value: UIFont.xMedium(12), range: NSRange(location: 0, length: nickName.count))
            quoteLbl.attributedText = attributedPrice
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = UIColor(0xF0F0F0)
        initViews()
        
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        
        addSubviews([quoteLbl,videoView])
        quoteLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.top.equalToSuperview().offset(12)
            make.right.equalToSuperview().inset(12)
        }
        
        videoView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.right.equalToSuperview().inset(12)
            make.top.equalTo(quoteLbl.snp.bottom).offset(4)
            make.bottom.equalToSuperview().inset(12)
        }
        
    }
    
    //赋值
    func configData(model:ReviewExcerptListModel) {
        if model.reviewUser.userCode == SiSYPHEAuth.userCode {
            quoteLbl.text = "我的视频："
        } else {
            nickName = model.reviewUser.nickName
        }
        videoView.configData(model: model.reviewVideo)
    }
    
    //计算高度
    func workCellHeight() {
        let titleHeight = videoView.titleLbl.text?.si.labelHeightForComment(font: videoView.titleLbl.font, width: QWidthScreen-104) ?? 0
        let subHeight = videoView.descLbl.text?.si.labelHeightForComment(font: videoView.descLbl.font, width: QWidthScreen-104) ?? 0
        let qutoHeoght = quoteLbl.text?.si.labelHeightForComment(font: quoteLbl.font, width: QWidthScreen-104) ?? 0
        let totalHeight = titleHeight + subHeight + qutoHeoght + 120.fit + 24 + 18
        markHeightBlock?(totalHeight)
    }
    
}



//重磅引用的样式
class CommentBlockbusterView: UIView {

    lazy var subjectImageView = UIImageView().then { imageView in
        imageView.cornerRadius = 2
        imageView.contentMode = .scaleAspectFill

        let maskView = UIView()
        maskView.tag = 9
        maskView.backgroundColor = UIColor.black.withAlphaComponent(0.4)
        maskView.isHidden = true
        imageView.addSubview(maskView)
        maskView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

    }
    
    lazy var subjectTitleLabel = UILabel().then { label in
        label.numberOfLines = 2
        label.font = .xMedium(12)
        label.textColor = .x999999
    }

    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
        
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    
    var model: CommentSubjectModel? {
        didSet {
            guard let subjectModel = model else { return }
            subjectTitleLabel.text = subjectModel.title
            subjectImageView.si.loadImagePath(path: subjectModel.resourceUrl,
                                           placeholder: R.image.store_goods_pld(),
                                           true)
        }
    }
    
    func initViews() {
        
       addSubviews([subjectImageView, subjectTitleLabel])
        subjectImageView.snp.makeConstraints { make in
            make.width.height.equalTo(42)
            make.left.equalTo(8)
            make.centerY.equalToSuperview()
        }
        subjectTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(subjectImageView.snp.right).offset(8)
            make.right.equalTo(-10)
            make.centerY.equalToSuperview()
        }
    }
    

    

    
}
