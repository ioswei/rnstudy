//
//  MyCommentSubjectView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/18.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import UIKit
import SwifterSwift
import SnapKit
import Then


let parentCommentTopMargin: CGFloat = 12

class MyCommentSubjectView: UIView, WriteOffLblProtocol {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // 内容view
    var contentView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xF0F0F0)
        view.cornerRadius = 2
        view.borderColor = UIColor(hex: 0xC1C1C1)
        view.borderWidth = 0.5
    }

    /// 将评论模型传入，根据当前评论判断并绘制响应的页面
    var myCommentModal: CommentListModel? {
        didSet {
            guard let model = myCommentModal else { return }
            videoCommentView.isHidden = true
            blockbusterView.isHidden = true
            if model.parentCode != "0" { // 子评论
                parentCommentView.isHidden = false
                commentModal = model.parentDTO
                contentView.borderWidth = 0
                contentView.snp.updateConstraints { make in
                    make.height.equalTo(model.parentDTO.parentCommentHeight + parentCommentTopMargin * 2)
                }
//                self.parentCommentLabel.sizeToFit()
            } else {
                contentView.snp.updateConstraints { make in
                    make.height.equalTo(50)
                }
                parentCommentView.isHidden = true
                self.model = model.appCommentMainDTO
                contentView.borderWidth = 0.5
            }
        }
    }

    /// 父评论点击
    var parentClickBlock: Function?

    /// 当是评论时
    var commentModal: CommentListParentModel? {
        didSet {
            guard let parentModel = commentModal else { return }
            self.writeOffLbl.isHidden = parentModel.status != .writeOff
            self.parentCommentLabel.text = parentModel.parentCommentContent.string
        }
    }

    /// 当非评论时
    var model: CommentSubjectModel? {
        didSet {
            guard let subjectModel = model else { return }
            self.subjectImageView.contentMode = .scaleAspectFill
            if subjectModel.refType == .video {
                //下架视频 不响应点击事件
                self.isUserInteractionEnabled = subjectModel.refId != nil
            }
            if subjectModel.refId != nil {
                // 未删除
                deleteView.isHidden = true
                subjectTitleLabel.text = subjectModel.title
                
                if subjectModel.refType.rawValue == 1 || subjectModel.refType.rawValue == 3 || subjectModel.refType.rawValue == 4 || model?.refType == .author || model?.refType == .activity || model?.refType == .video || model?.refType == .blockbuster{ // 文章 || 商品
                    overlayImageView.isHidden = false
                    // 文章
                    dayLabel.isHidden = true
                    subjectImageView.viewWithTag(9)?.isHidden = true
                    tagLabel.backgroundColor = UIColor(hex: 0xFFF9F2)
                    if subjectModel.refType.rawValue == 1 {
                        self.subjectImageView.contentMode = .scaleAspectFit
                        subjectImageView.si.loadImagePath(path: subjectModel.articleShowImgDTO?.showListImg?.first,
                                                       placeholder: R.image.store_goods_pld(),
                                                       true)
                        tagLabel.text = "文章"
                        tagLabel.backgroundColor = UIColor.adapterColor("#FFF9F2")
                        tagLabel.textColor = UIColor.adapterColor("#D7A462")
                        tagLabel.borderColor = UIColor.adapterColor("#DFA450")
                    } else if subjectModel.refType.rawValue == 3 {
                        self.subjectImageView.contentMode = .scaleAspectFit
                        subjectImageView.si.loadImagePath(path: subjectModel.goodsImg,
                                                       placeholder: R.image.store_goods_pld(),
                                                       true)
                        tagLabel.text = "商品"
                        tagLabel.textColor = .xC50000
                        tagLabel.borderColor = .xC50000
                        tagLabel.backgroundColor = UIColor.adapterColor("#FAF2F2")
                    } else if subjectModel.refType.rawValue == 4 {
                        subjectImageView.image = R.image.ic_comment_winwill_pld()
                        tagLabel.text = "天地千问"
                        tagLabel.backgroundColor = UIColor.adapterColor("#D6A65E", 0.1)
                        tagLabel.textColor = UIColor.adapterColor("#D6A65E")
                        tagLabel.borderColor = UIColor.adapterColor("#D6A65E")
                    } else if model?.refType == .author {
                        overlayImageView.isHidden = true
                        subjectImageView.si.loadImagePath(path: model?.goodsImg, placeholder: R.image.store_goods_pld(), true)
                        tagLabel.backgroundColor = UIColor.adapterColor("#FBF5EF")
                        tagLabel.textColor = UIColor.adapterColor("#D7A462")
                        tagLabel.borderColor = UIColor.adapterColor("#D7A462")
                        tagLabel.text = "作者"
                    } else if model?.refType == .activity {
                        subjectImageView.si.loadImagePath(path: model?.goodsImg, placeholder: R.image.store_goods_pld(), true)
                        tagLabel.backgroundColor = UIColor.adapterColor("#FFF9F2")
                        tagLabel.text = "文化活动"
                        tagLabel.backgroundColor = UIColor.adapterColor("#FBF5EF")
                        tagLabel.textColor = UIColor.adapterColor("#D7A462")
                        tagLabel.borderColor = UIColor.adapterColor("#D7A462")
                    } else if model?.refType == .video {
                        //TODO: 需要通过数据计算高度
                        updateContent()
                        videoCommentView.isHidden = false
                        videoCommentView.configData(model: model?.review ?? ReviewExcerptListModel())
                        videoCommentView.workCellHeight()
                    } else if model?.refType == .blockbuster {
                        blockbusterView.isHidden = false
                        blockbusterView.model = subjectModel
                    }
                 } else {
                    let dayTextColor = UIColor.white
                    // 阅历
                    dayLabel.isHidden = false
                     subjectImageView.si.loadImagePath(path: model?.goodsImg, placeholder: R.image.ic_comment_subject_pld(), true)
                    subjectImageView.viewWithTag(9)?.isHidden = false
                    tagLabel.text = "阅历"
                    tagLabel.textColor = UIColor.adapterColor("#046626")
                    tagLabel.borderColor = UIColor.adapterColor("#046626")
                    tagLabel.backgroundColor = UIColor.adapterColor("#EDF3EF")
                    dayLabel.attributedText = String.drawOutlineAttributedString(textStr: subjectModel.dayStr,
                                                                                 font: dayLabel.font,
                                                                                 fontFloat: 8,
                                                                                 alignment: .center,
                                                                                 textColor: dayTextColor,
                                                                                 stokeWidth: -2,
                                                                                 widthColor: dayTextColor)
                }
            } else {
                // 已删除
                if subjectModel.refType == .video {
                    contentView.snp.updateConstraints { make in
                        make.height.equalTo(69)
                    }
                    missImageView.snp.updateConstraints { make in
                        make.width.equalTo(105)
                    }
                    missImageView.image = R.image.video_comment_pla()
                } else {
                    contentView.snp.updateConstraints { make in
                        make.height.equalTo(50)
                    }
                    missImageView.snp.updateConstraints { make in
                        make.width.equalTo(28)
                    }
                    missImageView.image = R.image.store_goods_pld()
                }
                
                deleteView.isHidden = false
                if subjectModel.refType.rawValue == 3 {
                    deleteLabel.text = "该商品已失效"
                } else if subjectModel.refType == .video  {
                    deleteLabel.text = "该视频已被删除"
                } else {
                    deleteLabel.text = "该内容已被删除"
                }
            }
        }
    }

    //刷新cell 高度
    func updateContent() {
        videoCommentView.markHeightBlock = { [weak self] height in
            self?.contentView.snp.updateConstraints({ make in
                make.height.equalTo(height)
            })
        }
    
    }
    
    func viewLayout() {
        addSubview(contentView)
        contentView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
            maker.height.equalTo(50)
        }

        contentView.addSubview(subjectImageView)
        contentView.addSubview(overlayImageView)
        subjectImageView.snp.makeConstraints { maker in
            maker.leading.top.equalToSuperview().offset(4)
            maker.bottom.equalToSuperview().offset(-4)
            maker.width.equalTo(28)
        }

        overlayImageView.snp.makeConstraints { maker in
            maker.left.equalTo(self.subjectImageView.snp.right).offset(-1)
            maker.top.bottom.equalTo(self.subjectImageView)
            maker.width.equalTo(5)
        }

        contentView.addSubview(subjectTitleLabel)
        subjectTitleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.overlayImageView.snp.right).offset(8)
            maker.trailing.equalToSuperview().offset(-4)
            maker.top.equalToSuperview().offset(8)
        }

        contentView.addSubview(tagLabel)
        tagLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.subjectTitleLabel)
            maker.bottom.equalTo(self.overlayImageView.snp.bottom).offset(-2)
            maker.height.equalTo(14)
        }
        
        contentView.addSubview(blockbusterView)
        blockbusterView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        contentView.addSubview(deleteView)
        deleteView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }

        addSubview(parentCommentView)
        parentCommentView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        parentCommentView.addSubview(parentCommentLabel)
        parentCommentLabel.snp.makeConstraints { make in
            make.left.equalTo(parentCommentTopMargin)
            make.top.equalTo(parentCommentTopMargin)
            make.right.equalTo(-parentCommentTopMargin)
        }
        self.parentCommentView.addSubview(self.writeOffLbl)
        self.writeOffLbl.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(parentCommentTopMargin)
            make.top.equalToSuperview().offset(parentCommentTopMargin)
        }
        
        addSubview(videoCommentView)
        videoCommentView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    // 点击父级评论
    @objc func commentParentClick() {
        if commentModal != nil {
            if commentModal!.showStatus == 1 {
                QToast(message: commentModal!.hideReason)
                return
            }
        }

        if parentClickBlock != nil {
            parentClickBlock!()
        }
    }

    lazy var subjectTitleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
    }

    lazy var dayLabel = DateLable().then { label in
        label.font = R.font.fonteditor(size: 16)
        label.textColor = .white
        label.isHidden = true
    }

    lazy var tagLabel: PaddingLabel = {
        let view = PaddingLabel()
        view.font = .xRegular(10)
        view.text = "阅历"
        view.numberOfLines = 1
        view.cornerRadius = 2
        view.borderWidth = 0.5
        
        view.textColor = UIColor.adapterColor("#046626")
        view.borderColor = UIColor.adapterColor("#046626")
        view.backgroundColor = UIColor.adapterColor("#F2F7F4")
        
        view.clipsToBounds = true
        view.textAlignment = .center
        view.textInsets = UIEdgeInsets(top: 0, left: 8, bottom: 0, right: 8)
        return view
    }()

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

        imageView.addSubview(self.dayLabel)
        self.dayLabel.snp.makeConstraints { maker in
            maker.center.equalToSuperview()
        }
    }

    lazy var deleteLabel: UILabel = UILabel().then { deleteLabel in
        deleteLabel.font = .xRegular(12)
        deleteLabel.textColor = UIColor(hex: 0xBBBBBB)
        deleteLabel.text = "该内容已被删除"
    }

    lazy var overlayImageView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFit
        view.image = R.image.ic_subject_overlay()
        return view
    }()
    
    lazy var missImageView = UIImageView(image: R.image.store_goods_pld())

    lazy var deleteView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xFBFBFB)
        view.isHidden = true

        let imageView = missImageView
        imageView.contentMode = .scaleAspectFit
        view.addSubview(imageView)
        imageView.snp.makeConstraints { maker in
            maker.leading.top.equalToSuperview().offset(4)
            maker.bottom.equalToSuperview().offset(-4)
            maker.width.equalTo(28)
        }

        let verticalLine = UIView()
        verticalLine.backgroundColor = UIColor(hex: 0xD2D2D2)
        view.addSubview(verticalLine)
        verticalLine.snp.makeConstraints { maker in
            maker.top.bottom.equalToSuperview()
            maker.left.equalTo(imageView.snp.right).offset(4)
            maker.width.equalTo(0.5)
        }

        let describeView = UIView()
        view.addSubview(describeView)
        describeView.snp.makeConstraints { maker in
            maker.top.trailing.bottom.equalToSuperview()
            maker.left.equalTo(verticalLine.snp.right)
        }

        describeView.addSubview(deleteLabel)
        deleteLabel.snp.makeConstraints { maker in
            maker.center.equalToSuperview()
        }

        let leftLine = UIView()
        leftLine.backgroundColor = .xBlack(0.2)
        let rightLine = UIView()
        rightLine.backgroundColor = .xBlack(0.2)
        describeView.addSubview(leftLine)
        describeView.addSubview(rightLine)
        leftLine.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 10, height: 1))
            maker.centerY.equalTo(deleteLabel)
            maker.right.equalTo(deleteLabel.snp.left).offset(-4)
        }
        rightLine.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 10, height: 1))
            maker.centerY.equalTo(deleteLabel)
            maker.left.equalTo(deleteLabel.snp.right).offset(4)
        }
    }

    /// 父评论View
    lazy var parentCommentLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .adapterColor("#7A7A7A"))
        label.numberOfLines = 5
        label.lineBreakMode = .byTruncatingTail
//        label.si.setLineHeight(17)
    }

    lazy var parentCommentView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xF4F4F4)
        view.cornerRadius = 4
        view.isHidden = true
        let tapGes = UITapGestureRecognizer(target: self, action: #selector(commentParentClick))
        view.addGestureRecognizer(tapGes)
    }
    
    lazy var writeOffLbl = self.getWriteOffLbl()
    
    /// 当时视频模块时展示
    lazy var videoCommentView = CommentNewVideoQuoteItemView().then { view in
        view.isHidden = true
    }
    
    /// 重磅
    private lazy var blockbusterView = CommentBlockbusterView().then {
        $0.isHidden = true
        $0.backgroundColor = self.contentView.backgroundColor
        $0.cornerRadius = self.contentView.cornerRadius
        $0.borderColor = self.contentView.borderColor
        $0.borderWidth = self.contentView.borderWidth
        
    }
        
}
