//
//  CommentTopSubjectView.swift
//  SISYPHE
//
//  Created by 我心永恒 on 2020/9/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit


class CommentTopSubjectView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    /// 分享类型(书籍分享、主题分享,文章分享)
    enum ShareType {
        case book, subject, article, calendary, comment
    }
    /// 是否供分享使用
    var isUseShare: Bool = false
    var type: ShareType? {
        didSet {
            if type == .comment {
                subjectTitleLabel.textColor = .black
                videoCommentView.videoTitleLabel.textColor = .black
            }
        }
    }
    var model: CommentSubjectModel? {
        didSet {
            videoCommentView.isHidden = true
            let dayTextColor = UIColor.white
            monthLabel.text = (model?.monthStr ?? "") + "/"
            monthLabel.textColor = dayTextColor
            weekLabel.text = model?.weekDayStr
            dayLabel.attributedText = String.drawOutlineAttributedString(textStr: model?.dayStr,
                                                               font: self.dayLabel.font,
                                                               fontFloat: 8,
                                                               alignment: .center,
                                                               textColor: dayTextColor,
                                                               stokeWidth: -1,
                                                               widthColor: dayTextColor)
            subjectTitleLabel.text = model?.title
            if model?.refId == nil || model?.refId == "-1" {//已删除
                if model?.refType == .video {
                    videoCommentView.isHidden = false
                    videoCommentView.videoImageView.image = R.image.video_comment_top_pla()
                    videoCommentView.videoTitleLabel.isHidden = true
                    videoCommentView.videoTagLabel.isHidden = true
                    videoCommentView.deleteView.isHidden = false
                    videoCommentView.playIcon.isHidden = true
                }else{
                    subjectImgLineView.isHidden = false
                    leftLineView.isHidden = false
                    rightLineView.isHidden = false
                    centerLabel.isHidden = false
                    tagLabel.isHidden = true
                    subjectTitleLabel.isHidden = true
                    dayLabel.isHidden = true
                    weekLabel.isHidden = true
                    monthLabel.isHidden = true
                    overlayImageView.isHidden = true
                    subjectImageView.contentMode = .scaleAspectFit
                    subjectImageView.image = R.image.pld_subject_empty()
                    subjectImageView.snp.remakeConstraints {
                        $0.top.equalTo(26)
                        $0.bottom.equalTo(-26)
                        $0.left.equalToSuperview().offset(13)
                        $0.right.equalTo(subjectImgLineView.snp.left).offset(-12)
                    }

                    if let subjectModel = model {
                        if subjectModel.refType.rawValue == 3 {
                            centerLabel.text = "该商品已失效"
                        } else {
                            centerLabel.text = "该内容已被删除"
                        }
                    }
                    if model?.refType == .winWill {
                        self.backgroundColor = UIColor.adapterColor("#7C6752")
                        self.layer.borderWidth = 0.5
                        self.layer.borderColor = UIColor.adapterColor("#B3A68E").cgColor
                        centerLabel.textColor = UIColor.adapterColor("#DFD3C3")
                        leftLineView.backgroundColor = UIColor.adapterColor("#DFD3C3")
                        rightLineView.backgroundColor = UIColor.adapterColor("#DFD3C3")
                        subjectImageView.image = R.image.pld_subject_empty_winwill()
                        subjectImageView.snp.remakeConstraints { (make) in
                            make.top.left.bottom.equalToSuperview()
                            make.width.equalTo(60)
                        }
                        subjectImageView.contentMode = .center
                        subjectImageView.backgroundColor = UIColor.black.withAlphaComponent(0.4)
                        subjectImgLineView.backgroundColor = UIColor.adapterColor("#B3A68E")
                    }
                }
            } else if model?.refType == .article || model?.refType == .goods || model?.refType == .winWill || model?.refType == .shareWinWill || model?.refType == .author || model?.refType == .activity || model?.refType == .video {//文章 || 商品
                subjectImageView.snp.remakeConstraints { (make) in
                    make.top.left.bottom.equalToSuperview()
                    make.width.equalTo(60)
                }
                overlayImageView.snp.remakeConstraints { (make) in
                    make.left.equalTo(subjectImageView.snp.right).offset(-1)
                    make.centerY.equalTo(subjectImageView)
                    make.width.equalTo(8)
                    make.height.equalTo(subjectImageView)
                }
                subjectImgLineView.isHidden = true
                dayLabel.isHidden = true
                weekLabel.isHidden = true
                monthLabel.isHidden = true
                overlayImageView.isHidden = false
                leftLineView.isHidden = true
                rightLineView.isHidden = true
                centerLabel.isHidden = true
                tagLabel.isHidden = false
                overlayImageView.isHidden = false
                subjectImageView.contentMode = .scaleAspectFill
                if model?.refType == .article {
                    subjectImageView.contentMode = .scaleAspectFit
                    subjectImageView.si.loadImagePath(path: model?.articleShowImgDTO?.showListImg?.first, placeholder: R.image.store_goods_pld(), true)
                    tagLabel.backgroundColor = UIColor.adapterColor("#FFF9F2")
                    tagLabel.textColor = UIColor.adapterColor("#D7A462")
                    tagLabel.borderColor = UIColor.adapterColor("#DFA450")
                    tagLabel.text = "文章"
                } else if model?.refType == .goods {
                    subjectImageView.contentMode = .scaleAspectFit
                    subjectImageView.si.loadImagePath(path: model?.goodsImg, placeholder: R.image.store_goods_pld(), true)
                    tagLabel.backgroundColor = UIColor.adapterColor("#FAF2F2")
                    tagLabel.textColor = .xC50000
                    tagLabel.text = "商品"
                    tagLabel.borderColor = .xC50000
                } else if model?.refType == .winWill {
                    self.backgroundColor = UIColor.adapterColor("#7C6752")
                    self.layer.borderWidth = 0.5
                    self.layer.borderColor = UIColor.adapterColor("#B3A68E").cgColor
                    overlayImageView.image = R.image.ic_winwill_overlay()
                    subjectImageView.image = R.image.ic_comment_winwill_pld()
                    subjectImageView.layer.borderWidth = 0.5
                    subjectImageView.layer.borderColor = UIColor.adapterColor("#B3A68E").cgColor

                    tagLabel.backgroundColor = UIColor.adapterColor("#D6A65E", 0.1)
                    tagLabel.textColor = UIColor.adapterColor("#D6A65E")
                    tagLabel.text = "天地千问"
                    tagLabel.borderColor = UIColor.adapterColor("#D6A65E")
                    subjectTitleLabel.textColor = UIColor.adapterColor("#DFD3C3")
                } else if model?.refType == .shareWinWill {
                    self.layer.borderWidth = 0.5
                    self.layer.borderColor = UIColor.adapterColor("#B3A68E").cgColor
                    subjectImageView.image = R.image.ic_comment_winwill_pld()
                    subjectImageView.layer.borderWidth = 0.5
                    subjectImageView.layer.borderColor = UIColor.adapterColor("#8E8E8E").cgColor

                    tagLabel.backgroundColor = UIColor.adapterColor("#D7A462", 0.1)
                    tagLabel.textColor = UIColor.adapterColor("#D7A462")
                    tagLabel.text = "天地千问"
                    tagLabel.borderColor = UIColor.adapterColor("#D7A462")
                } else if model?.refType == .author {
                    overlayImageView.isHidden = true
                    subjectImageView.si.loadImagePath(path: model?.goodsImg, placeholder: R.image.store_goods_pld(), true)
                    tagLabel.backgroundColor = UIColor.adapterColor("#FBF5EF")
                    tagLabel.textColor = UIColor.adapterColor("#D7A462")
                    tagLabel.borderColor = UIColor.adapterColor("#D7A462")
                    tagLabel.text = "作者"
                } else if model?.refType == .activity {
                    subjectImageView.si.loadImagePath(path: model?.goodsImg, placeholder: R.image.store_goods_pld(), true)
                    tagLabel.backgroundColor = UIColor.adapterColor("#FBF5EF")
                    tagLabel.textColor = UIColor.adapterColor("#D7A462")
                    tagLabel.borderColor = UIColor.adapterColor("#D7A462")
                    tagLabel.text = "文化活动"
                } else if model?.refType == .video {
                    videoCommentView.isHidden = false
                    videoCommentView.videoTitleLabel.isHidden = false
                    videoCommentView.videoTagLabel.isHidden = false
                    videoCommentView.deleteView.isHidden = true
                    videoCommentView.playIcon.isHidden = false
                    videoCommentView.videoImageView.si.loadImagePath(path: model?.articleShowImgDTO?.showHomeImg?.first, placeholder: R.image.video_comment_top_pla(), true)
                }

                guard let desc = model?.title else {
                    return
                }
                
                var label = subjectTitleLabel
                if model?.refType == .video {
                    label = videoCommentView.videoTitleLabel
                }
                
                label.isHidden = false
                label.text = desc
                let contentStr = NSString.init(format: "\(desc)" as NSString)
                let attributedString = NSMutableAttributedString(string: desc)
                let paragraphStyle = NSMutableParagraphStyle()
                paragraphStyle.lineSpacing = (label.font.lineHeight-label.font.pointSize)/2
                let length = contentStr.length
                attributedString.addAttribute(NSAttributedString.Key.paragraphStyle, value: paragraphStyle, range: NSRange(location: 0, length: length))
                attributedString.addAttributes([NSAttributedString.Key.font: UIFont.xRegular(14)], range: NSRange(location: 0, length: length))
                label.attributedText = attributedString

                label.lineBreakMode = .byTruncatingTail
            } else if model?.refType.rawValue == 2 {//阅历
                subjectImageView.si.loadImagePath(path: model?.goodsImg, placeholder: R.image.ic_comment_subject_pld(), true)
                subjectImageView.viewWithTag(9)?.isHidden = false
                subjectImageView.snp.remakeConstraints { (make) in
                    make.left.top.bottom.equalToSuperview()
                    make.width.equalTo(60)
                }
                overlayImageView.snp.remakeConstraints { (make) in
                    make.left.equalTo(subjectImageView.snp.right).offset(-1)
                    make.centerY.equalTo(subjectImageView)
                    make.width.equalTo(8)
                    make.height.equalTo(86)
                }

                subjectImgLineView.isHidden = true
                leftLineView.isHidden = true
                rightLineView.isHidden = true
                centerLabel.isHidden = true
                tagLabel.isHidden = false
                dayLabel.isHidden = false
                weekLabel.isHidden = false
                monthLabel.isHidden = false
                overlayImageView.isHidden = false
                tagLabel.text = "阅历"
                guard let desc = model?.title else {
                    return
                }
                subjectTitleLabel.isHidden = false
                subjectTitleLabel.text = desc
                let contentStr = NSString.init(format: "\(desc)" as NSString)
                let attributedString = NSMutableAttributedString(string: desc)
                let paragraphStyle = NSMutableParagraphStyle()
                paragraphStyle.lineSpacing = (subjectTitleLabel.font.lineHeight-subjectTitleLabel.font.pointSize)/2
                let length = contentStr.length
                attributedString.addAttribute(NSAttributedString.Key.paragraphStyle, value: paragraphStyle, range: NSRange(location: 0, length: length))
                attributedString.addAttributes([NSAttributedString.Key.font: UIFont.xRegular(14)], range: NSRange(location: 0, length: length))
                subjectTitleLabel.attributedText = attributedString
                subjectTitleLabel.lineBreakMode = .byTruncatingTail
            } else if model?.refType == .blockbuster {
                /// 重磅发售
                subjectImageView.contentMode = .scaleAspectFit
                subjectImageView.si.loadImagePath(path: model?.resourceUrl, placeholder: R.image.store_goods_pld(), true)
                subjectImageView.snp.remakeConstraints { (make) in
                    make.left.top.bottom.equalToSuperview()
                    make.width.equalTo(subjectImageView.snp.height).multipliedBy(1)
                }
                overlayImageView.snp.remakeConstraints { (make) in
                    make.left.equalTo(subjectImageView.snp.right).offset(-1)
                    make.centerY.equalTo(subjectImageView)
                    make.width.equalTo(8)
                    make.height.equalTo(86)
                }

                subjectImgLineView.isHidden = true
                leftLineView.isHidden = true
                rightLineView.isHidden = true
                centerLabel.isHidden = true
                tagLabel.isHidden = false
                dayLabel.isHidden = true
                weekLabel.isHidden = true
                monthLabel.isHidden = true
                overlayImageView.isHidden = true
                tagLabel.isHidden = true
                guard let desc = model?.title else {
                    return
                }
                subjectTitleLabel.isHidden = false
                subjectTitleLabel.text = desc
                let contentStr = NSString.init(format: "\(desc)" as NSString)
                let attributedString = NSMutableAttributedString(string: desc)
                let paragraphStyle = NSMutableParagraphStyle()
                paragraphStyle.lineSpacing = (subjectTitleLabel.font.lineHeight-subjectTitleLabel.font.pointSize)/2
                let length = contentStr.length
                attributedString.addAttribute(NSAttributedString.Key.paragraphStyle, value: paragraphStyle, range: NSRange(location: 0, length: length))
                attributedString.addAttributes([NSAttributedString.Key.font: UIFont.xRegular(14)], range: NSRange(location: 0, length: length))
                subjectTitleLabel.attributedText = attributedString
                subjectTitleLabel.lineBreakMode = .byTruncatingTail
            }
        }
    }

    func viewLayout() {
        cornerRadius = 4
        borderColor = .xCBCBCB
        borderWidth = 0.5
        addSubview(subjectImageView)
        addSubview(overlayImageView)
        // 头部活动信息内容View
        let topInfoCell = UITableViewCell()
        let topContentView = topInfoCell.contentView
        topContentView.addSubviews([subjectTitleLabel, tagLabel])
        addSubview(topContentView)

        subjectImageView.addSubview(monthLabel)
        subjectImageView.addSubview(weekLabel)
        subjectImageView.addSubview(dayLabel)

        // 主体已删除模块
        addSubview(centerLabel)
        addSubview(leftLineView)
        addSubview(rightLineView)
        addSubview(subjectImgLineView)

        subjectImageView.snp.makeConstraints { (make) in
            make.left.top.bottom.equalToSuperview()
            make.width.equalTo(60)
        }

        monthLabel.snp.makeConstraints { (make) in
            make.top.equalTo(18)
            make.left.equalToSuperview().offset(12)
            make.height.equalTo(14)
        }

        weekLabel.snp.makeConstraints { (make) in
            make.bottom.equalTo(monthLabel.snp.bottom)
            make.left.equalTo(monthLabel.snp.right).offset(4)
            make.height.equalTo(14)
            make.centerY.equalTo(monthLabel.snp.centerY)
        }

        dayLabel.snp.makeConstraints { (make) in
            make.top.equalTo(weekLabel.snp.bottom).offset(8)
            make.centerX.equalToSuperview()
            make.bottom.equalTo(-18)
        }

        overlayImageView.snp.makeConstraints { (make) in
            make.left.equalTo(subjectImageView.snp.right).offset(10)
            make.centerY.equalTo(subjectImageView)
            make.top.equalTo(6)
            make.bottom.equalTo(-6)
        }

        topContentView.snp.makeConstraints { (make) in
            make.centerY.equalToSuperview()
            make.left.equalTo(overlayImageView.snp.right).offset(9)
            make.right.equalToSuperview().offset(-8)
        }
        
        subjectTitleLabel.snp.makeConstraints { (make) in
            make.top.left.right.equalToSuperview()
        }

        tagLabel.snp.makeConstraints { (make) in
            make.left.equalToSuperview()
            make.top.equalTo(subjectTitleLabel.snp.bottom).offset(8)
            make.height.equalTo(14)
            make.bottom.equalToSuperview()
        }

        // 主体已删除布局
        subjectImgLineView.snp.makeConstraints {
            $0.width.equalTo(1)
            $0.top.bottom.equalToSuperview()
            $0.left.equalToSuperview().offset(60)
        }

        centerLabel.snp.makeConstraints {
            $0.centerY.equalToSuperview()
            $0.right.equalTo(rightLineView.snp.left).offset(-4)
        }

        leftLineView.snp.makeConstraints {
            $0.centerY.equalToSuperview()
            $0.right.equalTo(centerLabel.snp.left).offset(-4)
            $0.height.equalTo(1)
            $0.width.equalTo(10)
        }
        let rightOffset = (QWidthScreen - 32 - 61 - 20 - 8 - 101)/2
        rightLineView.snp.makeConstraints {
            $0.centerY.equalToSuperview()
            $0.right.equalToSuperview().offset(-rightOffset)
            $0.height.width.equalTo(leftLineView)
        }

        addSubview(videoCommentView)
        videoCommentView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    // MARK: - lazy propertiesQOrderDetailInfoCell
    lazy var subjectTitleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = .x999999
        view.numberOfLines = 2
        view.lineBreakMode = .byTruncatingTail
        return view
    }()

    lazy var monthLabel: UILabel = {
        let view = UILabel()
        view.font = .xSemibold(9)
        view.textColor = .white
        view.text = "" + "/"
        view.numberOfLines = 1
        return view
    }()

    lazy var weekLabel: UILabel = {
         let view = UILabel()
         view.font = .xRegular(10)
         view.textColor = .white
         view.text = "Tuesday"
         view.numberOfLines = 1
         view.adjustsFontSizeToFitWidth = true
         return view
     }()

    lazy var dayLabel: DateLable = {
        let view = DateLable()
        view.font = R.font.fonteditor(size: 30)
        view.textColor = .white
        view.text = "27"
        view.textAlignment = .center
        view.numberOfLines = 1
        return view
    }()

    lazy var tagLabel: PaddingLabel = {
        let view = PaddingLabel()
        view.font = .xRegular(10)
        view.textColor = UIColor.adapterColor("#046626")
        view.text = "阅历"
        view.numberOfLines = 1
        view.cornerRadius = 2
        view.borderWidth = 0.5
        view.borderColor = UIColor.adapterColor("#046626")
        view.clipsToBounds = true
        view.backgroundColor = UIColor.adapterColor("#F2F7F4")
        view.textAlignment = .center
        view.textInsets = UIEdgeInsets(top: 0, left: 8, bottom: 0, right: 8)
        return view
    }()

    lazy var subjectImageView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.cornerRadius = 4
        view.clipsToBounds = true
        view.image = R.image.store_goods_pld()

        let maskView = UIView()
        maskView.tag = 9
        maskView.backgroundColor = UIColor.black.withAlphaComponent(0.4)
        maskView.isHidden = true
        view.addSubview(maskView)
        maskView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        return view
    }()

    lazy var overlayImageView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleToFill
        view.image = R.image.ic_subject_overlay()
        return view
    }()

    // 主体已删除控件
    lazy var subjectImgLineView = UIView().then {
        $0.backgroundColor = .xCBCBCB
        $0.isHidden = true
    }

    lazy var leftLineView = UIView().then {
        $0.backgroundColor = .xBlack(0.3)
        $0.isHidden = true
    }

    lazy var rightLineView = UIView().then {
        $0.backgroundColor = .xBlack(0.3)
        $0.isHidden = true
    }

    lazy var centerLabel = UILabel().then {
        $0.font = .xRegular(14)
        $0.textColor = .xBlack(0.3)
        $0.isHidden = true
        $0.text = "该内容已被删除"
        $0.isHidden = true
    }
    
    lazy var videoCommentView = VideoCommentTopSubjectView().then { view in
        view.isHidden = true
    }
}
