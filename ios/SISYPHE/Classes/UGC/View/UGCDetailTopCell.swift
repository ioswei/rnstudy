//
//  UGCDetailTopCell.swift
//  SISYPHE
//
//  Created by Link on 2022/12/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit
// import GrowingAutoTrackKit

class UGCDetailTopCell: CommentBaseCell {
    lazy var userInfoView = UGCUserInfoHeaderView()

    lazy var bookDetailView = BookDigestCommonView().then { view in
        view.cornerRadius = 4
    }
    
    private let infoTopContentView = UIView()
    private let infoContentView = UIView()
    
    lazy var digestModuleView = UGCDigestDetailModuleView() // 书摘，内容
    lazy var reviewModuleView = UGCReviewDetailModuleView() // 书评，内容
    //阅读月活动-动态
    lazy var tagReadModuleView = ReadMonthTagsDetailModuleView()
    lazy var topReadModuleView = ReadMonthTopModuleView()
    //更多推荐
    lazy var moreRecomView = UGCTopRecommendMoreView()
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
        backgroundColor = UIColor.white
        let longPressGes = UILongPressGestureRecognizer(target: self, action: #selector(longPressGestureClick(recognizer:)))
        longPressGes.minimumPressDuration = 0.5
        contentView.addGestureRecognizer(longPressGes)
        
        bookDetailView.addGestureRecognizer(UITapGestureRecognizer.init(target: self, action: #selector(jumpToBook)))
//        moduleView.iconViewTap.require(toFail: longPressGes)

//        let longPressContentGes = UILongPressGestureRecognizer(target: self, action: #selector(longPressGestureClick(recognizer:)))
//        moduleView.contentLabel.addGestureRecognizer(longPressContentGes)
    }

    @objc func longPressGestureClick(recognizer: UILongPressGestureRecognizer) {
        if recognizer.state == .began {
            moduleView.moreButton.sendActions(for: .touchUpInside)
        }
    }
    
    @objc func jumpToBook() {
        if model.0.reviewType == .readDynamic {
            let goods = GoodsLinkModel(spuType: model.0.readTrendsInfo.goodsInfo.spuType.int ?? -1, spuCode: model.0.readTrendsInfo.goodsInfo.spuCode)
            QLink.linkGoodsVC(from: goods)
        } else {
            let goods = GoodsLinkModel(spuType: model.0.currentDataInfo.reviewGoodsInfo.spuType.int ?? -1, spuCode: model.0.currentDataInfo.reviewGoodsInfo.spuCode)
            QLink.linkGoodsVC(from: goods)
        }
        
    }

    /// 点击开更多按钮
    var showMoreBlock: Function? {
        didSet {
            moduleView.showMoreBlock = showMoreBlock
        }
    }

    /// 点击排序
    var sortBlock: ((CommentListNetType) -> Void)?

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var model: (ReviewExcerptListModel, String, CommentRefType) = (ReviewExcerptListModel(), "", .bookDigest) {
        didSet {
            self.userInfoView.userInfo = model.0.reviewUser
            if model.0.reviewType == .readList {
                //阅读月书单
                self.userInfoView.desLabel.text = "发布了阅读动态"
            } else if model.0.reviewType == .readDynamic {
                //阅读月动态
                self.userInfoView.desLabel.text = "发布了阅读瞬间"
            }
            let currentModel = model.0.reviewType == .readDynamic ? model.0.readTrendsInfo : model.0.reviewType == .readList ? model.0.readBookInfo : model.0.currentDataInfo
            self.refType = model.2
            
            bookDetailView.backgroundColor = .adapterColor(ColorType.gray.getUGCBookColorString())
            bookDetailView.model = (model.0.reviewType == .readDynamic || model.0.reviewType == .readList) ? currentModel.goodsInfo : currentModel.reviewGoodsInfo
            
            if (model.0.reviewType == .readDynamic || model.0.reviewType == .readList) {
                if  currentModel.goodsInfo.spuCode.count > 0 {
                    // 书籍区域赋值
                    bookDetailView.isHidden = false
                } else {
                    //如果没有添加书本
                    bookDetailView.isHidden = true
                    bookDetailView.snp.updateConstraints { make in
                        make.height.equalTo(0)
                    }
                }
            }
            
//            var preString = "摘自"
//            if self.refType == .bookComment {
//                preString = "评"
//            }
            
            titleLbl.text = model.1
            ipAddressLabel.text = currentModel.showIpAddress
            
//            var pageString = "第\(currentModel.pageNum)页"
//            if currentModel.pageNum.count == 0 || self.refType == .bookComment{
//                pageString = ""
//            }
//            var titleString = "\(preString)《\(currentModel.reviewGoodsInfo.appShowName)》".masString(masString: "《\(currentModel.reviewGoodsInfo.appShowName)》", color: .adapterColor("#BB8B4D"), font: .sBold(14))
//            let titleLine = titleString.calculateLines(QWidthScreen-32)
//
//            titleString.append(NSAttributedString.init(string: pageString))
//            let allTitleLine = titleString.calculateLines(QWidthScreen-32)
//
//            if titleLine < allTitleLine {
//                titleString = "\(preString)《\(currentModel.reviewGoodsInfo.appShowName)》\n第\(currentModel.pageNum)页".masString(masString: "《\(currentModel.reviewGoodsInfo.appShowName)》", color: .adapterColor("#BB8B4D"), font: .sBold(14))
//            }
//
//            let stringWidth = NSString.size(withAttText: titleString, font: .xRegular(14), width: QWidthScreen).width + 24.5
//            if stringWidth < QWidthScreen-32 {
//                fromContentView.snp.updateConstraints { make in
//                    make.width.equalTo(stringWidth)
//                }
//            }else{
//                fromContentView.snp.updateConstraints { make in
//                    make.width.equalTo(QWidthScreen-32)
//                }
//            }
//            fromTitleLabel.attributedText = titleString

            if currentModel.createTime != 0 {
                timeLabel.text = QDate.timeTransTimeStringFormat(timeStamp: currentModel.createTime)
            } else{
                timeLabel.text = ""
            }
            
//            excerptLabel.setupLineHeigtContent(content: currentModel.reviewTitle, lineHeight: 22)
            
            // 内容
            if self.refType == .bookDigest {
                self.digestModuleView.configData(model: currentModel)
            } else if self.refType == .bookComment{
                self.reviewModuleView.configData(model: currentModel)
            } else if self.refType == .readMonth{
                //阅读-动态
                self.topReadModuleView.configData(model: currentModel)
                self.tagReadModuleView.updateLabel(string: currentModel.activityTitle)
            } else if self.refType == .bookList{
                //阅读-书单 数据
                if currentModel.goodsInfos.count != bookListView.bookArray.count {
                    self.bookListView.snp.remakeConstraints { make in
                        make.edges.equalToSuperview()
                        make.height.equalTo(currentModel.goodsInfos.count == 0 ? 0 : CGFloat(currentModel.goodsInfos.count)*ReviewDetailBookCell.height + ReviewDetailBookHeaderView.height +  ReviewDetailBookFooterView.height)
                    }
                    self.layoutIfNeeded()
                    UIView.performWithoutAnimation {
                        if let tableView = self.si.getTableView() {
                            tableView.performBatchUpdates {
                            }
                        }
                    }
                }
                self.bookTopView.model = currentModel
                self.bookListView.loadData(bookArray: currentModel.goodsInfos, activityTitle: currentModel.activityTitle)
            }
        }
    }
    
    var refType: CommentRefType? {
        didSet{
            if let type = refType {
                infoContentView.removeSubviews()
                infoTopContentView.removeSubviews()
                if type == .bookDigest { /// 书摘
                    infoContentView.addSubview(digestModuleView)
                    digestModuleView.snp.makeConstraints { make in
                        make.edges.equalToSuperview()
                    }
                } else if type == .bookComment { /// 书评
                    infoContentView.addSubview(reviewModuleView)
                    reviewModuleView.snp.makeConstraints { make in
                        make.edges.equalToSuperview()
                    }
                } else if type == .readMonth { /// 阅读动态
                    infoContentView.addSubview(tagReadModuleView)
                    tagReadModuleView.snp.makeConstraints { make in
                        make.edges.equalToSuperview()
                    }
                    
                    infoTopContentView.addSubview(topReadModuleView)
                    topReadModuleView.snp.makeConstraints { make in
                        make.edges.equalToSuperview()
                    }
                } else if type == .bookList { /// 书单
                    infoContentView.addSubview(bookListView)
                    bookListView.snp.makeConstraints { make in
                        make.edges.equalToSuperview()
                    }
                    
                    infoTopContentView.addSubview(bookTopView)
                    bookTopView.snp.makeConstraints { make in
                        make.edges.equalToSuperview()
                    }
                    
                    infoContentView.snp.remakeConstraints { make in
                        make.top.equalTo(infoTopContentView.snp.bottom).offset(14)
                        make.left.right.equalTo(bookDetailView)
                    }

                    bookDetailView.isHidden = true
                }
            }
        }
    }

    /// 设置count
    func setCommentCount(count: Int) {
        if count <= 0 {
            countLabel.text = ""
        } else {
            countLabel.text = "(\(count))"
        }
    }
 
    func viewLayout() {
        contentView.addSubview(infoTopContentView)
        contentView.addSubview(userInfoView)
//        contentView.addSubview(excerptLabel)
//        contentView.addSubview(reviewLabel)
        contentView.addSubview(bookDetailView)
        contentView.addSubview(infoContentView)
        
        contentView.addSubview(timeLabel)
        contentView.addSubview(ipAddressLabel)
        //v1.13.0 更多推荐
        contentView.addSubview(moreRecomView)
        
        userInfoView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(9)
            make.height.equalTo(40)
        }

//        fromContentView = UIView().then { view in
//            view.backgroundColor = .xF7F7F7
//            view.cornerRadius = 17
//        }
//        contentView.addSubview(fromContentView)
//        fromContentView.snp.makeConstraints { make in
//            make.left.equalTo(16)
//            make.width.equalTo(QWidthScreen-32)
//            make.top.equalTo(userInfoView.snp.bottom).offset(21)
//        }
//        fromContentView.addSubview(fromTitleLabel)
//        fromTitleLabel.snp.makeConstraints { make in
//            make.left.equalTo(12)
//            make.right.equalTo(-12)
//            make.top.equalTo(6)
//            make.bottom.equalTo(-6)
//        }
//        fromContentView.isUserInteractionEnabled = true
//        fromContentView.addGestureRecognizer(UITapGestureRecognizer.init(target: self, action: #selector(jumpToBook)))

//        excerptLabel.snp.makeConstraints { make in
//            make.left.equalTo(16)
//            make.right.equalTo(-16)
//            make.top.equalTo(fromContentView.snp.bottom).offset(15)
//        }
//
//        slicerLineView = UIView().then { lineView in
//            lineView.backgroundColor = .adapterColor("#E5E5E5")
//        }
//
//        contentView.addSubview(slicerLineView)
//        slicerLineView.snp.makeConstraints { make in
//            make.left.right.equalTo(excerptLabel)
//            make.height.equalTo(0.5)
//            make.top.equalTo(excerptLabel.snp.bottom).offset(10)
//        }
//
//        reviewLabel.snp.makeConstraints { make in
//            make.left.right.equalTo(excerptLabel)
//            make.top.equalTo(slicerLineView.snp.bottom).offset(8.fit)
//        }

        infoTopContentView.snp.makeConstraints { make in
            make.top.equalTo(userInfoView.snp.bottom).offset(12)
            make.left.right.equalTo(bookDetailView)
        }
        
        bookDetailView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(infoTopContentView.snp.bottom).offset(6)
            make.height.equalTo(BookDigestCommonView.viewH)
        }
        
        infoContentView.snp.makeConstraints { make in
            make.top.equalTo(bookDetailView.snp.bottom).offset(14)
            make.left.right.equalTo(bookDetailView)
        }

        timeLabel.snp.makeConstraints { make in
            make.left.equalTo(infoContentView)
            make.top.equalTo(infoContentView.snp.bottom).offset(12)
            make.height.equalTo(22)
        }

        ipAddressLabel.snp.makeConstraints { make in
            make.right.equalTo(infoContentView)
            make.centerY.equalTo(timeLabel)
            make.height.equalTo(22)
        }

        //更多推荐
        moreRecomView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(ipAddressLabel.snp.bottom).offset(20)
        }
        
        let nameSortContentView = UIView().then { view in
            view.backgroundColor = .xFAFAFA
        }
        contentView.addSubview(nameSortContentView)
        nameSortContentView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(moreRecomView.snp.bottom)
            make.height.equalTo(40)
        }
        nameSortContentView.addSubviews([titleLbl, countLabel, newButton, defaultButton])

        titleLbl.snp.remakeConstraints { make in
            make.top.equalTo(16)
            make.left.equalTo(16)
            make.height.equalTo(24)
        }

        countLabel.snp.remakeConstraints { make in
            make.centerY.equalTo(titleLbl)
            make.left.equalTo(titleLbl.snp.right).offset(4)
            make.height.equalTo(24)
        }

        newButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-6)
            make.width.equalTo(44)
            make.centerY.equalTo(titleLbl)
            make.height.equalTo(20)
            make.bottom.equalToSuperview()
        }

        defaultButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-50)
            make.width.equalTo(44)
            make.centerY.equalTo(titleLbl)
            make.height.equalTo(20)
        }
        
        lineView = UIView().then { lineView in
            lineView.backgroundColor = .adapterColor("#CCCCCC")
        }

        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.equalTo(defaultButton.snp.right)
            make.width.equalTo(0.5)
            make.height.equalTo(13)
            make.centerY.equalTo(titleLbl)
        }
    }
    
    /// 是否隐藏排序模块
    func hiddenSortModule(isHidden: Bool) {
        lineView.isHidden = isHidden
        defaultButton.isHidden = isHidden
        newButton.isHidden = isHidden
    }

    /// 点击事件
    @objc
    func sortButtonClick(button: UIButton) {
        if button == selectedButton {
            return
        }
        selectedButton?.isSelected = false
        button.isSelected = true
        selectedButton = button

        if sortBlock != nil {
            sortBlock!(CommentListNetType(rawValue: button.tag) ?? CommentListNetType.normal)
        }
    }

    lazy var titleLbl: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = UIColor.black
        titleLbl.numberOfLines = 0
        titleLbl.font = .sBold(16)
        return titleLbl
    }()

//    var fromContentView:UIView!
//
//    lazy var fromTitleLabel = UILabel().then { label in
//        label.numberOfLines = 0
//        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .x333333)
//    }
//
//    lazy var excerptLabel = UILabel().then { label in
//        label.numberOfLines = 0
//        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .x333333)
//    }
//
//    lazy var reviewLabel = UILabel().then { label in
//        label.numberOfLines = 0
//        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .x7A7A7A)
//    }

    lazy var timeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .adapterColor("#C4C4C4"))
    }

    lazy var ipAddressLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .adapterColor("#C4C4C4"))
    }

    lazy var countLabel: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = UIColor.black
        titleLbl.font = .sBold12
        return titleLbl
    }()

    var selectedButton: UIButton?

    var slicerLineView: UIView!
    
    var lineView: UIView!
    /// 默认按钮
    lazy var defaultButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "默认", fontColor: .adapterColor("#999999"))
        button.setTitleColor(UIColor.black, for: .selected)
        button.isSelected = true
        button.addTarget(self, action: #selector(sortButtonClick), for: .touchUpInside)
        button.tag = CommentListNetType.normal.rawValue
        selectedButton = button
    }

    /// 最新按钮
    lazy var newButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "最新", fontColor: .adapterColor("#999999"))
        button.setTitleColor(UIColor.black, for: .selected)
        button.addTarget(self, action: #selector(sortButtonClick), for: .touchUpInside)
        button.tag = CommentListNetType.new.rawValue
    }
    
    /// 书单
    lazy var bookListView: ReviewDetailBookListView = {
        let bookListView = ReviewDetailBookListView(frame: .zero)
        return bookListView
    }()
    
    lazy var bookTopView: BookTopModuleView = {
        let bookTopView = BookTopModuleView(frame: .zero)
        return bookTopView
    }()
    
}
