//
//  UGCTopRecommendMoreView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/4/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// 书摘/书评 更多推荐


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import SiSYPHEUrlRoutes

import UIKit

class UGCTopRecommendMoreView: UIView {

    lazy var titleLbl = UILabel().then { label in
        label.text = "这本书的更多内容"
        label.textColor = UIColor(0x4F4F4F)
        label.font = .xMedium(14)
    }
    
    lazy var topLine = UIView().then { line in
        line.backgroundColor = .xFAFAFA
    }
    
    /// 推荐内容列表
    var itemViews = [UGCRecomMoreItemView]()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
     
        addSubviews([topLine,titleLbl])
        topLine.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(8)
        }

        titleLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(20)
            make.right.equalToSuperview().inset(16)
            make.height.equalTo(22)
        }

    }
    
    //数据
    func configData(model: UGCRecomMoreModel) {
        
        let range = (model.title as NSString).range(of: "的更多内容")
        let attributedText = NSMutableAttributedString(string: model.title, attributes: [.font: UIFont.xSemibold(14)])
        attributedText.setAttributes([.font: UIFont.xRegular(14)], range: range)
        titleLbl.attributedText = attributedText
        
        _ = itemViews.map({ $0.removeFromSuperview() })
        itemViews.removeAll()
        model.recommendResponse.forEach({
            let topView = UGCRecomMoreItemView()
            addSubview(topView)
            topView.configData(model: $0)
            topView.snp.makeConstraints { make in
                make.left.right.equalToSuperview()
                if itemViews.count == 0 {
                    make.top.equalTo(titleLbl.snp.bottom).offset(2)
                } else {
                    if let item = itemViews.last {
                        make.top.equalTo(item.snp.bottom)
                    } else {
                        topView.isHidden = true
                    }
                }
                if itemViews.count == model.recommendResponse.count - 1 {
                    make.height.equalTo(70)
                    make.bottom.equalToSuperview()
                } else {
                    make.height.equalTo(56)
                }
            }
            itemViews.append(topView)
        })
        //移除最后一个的底部分割线
        itemViews.last?.bottomLine.isHidden = true
        
        self.layoutIfNeeded()
        UIView.performWithoutAnimation {
            if let tableView = self.si.getTableView() {
                tableView.performBatchUpdates {
                }
            }
        }
        
    }
    
}

class UGCRecomMoreItemView: UIView {
    
    lazy var leftLbl = UILabel().then { label in
        label.text = "“"
        label.textColor = .x7A7A7A
        label.font = .xRegular(13)
    }
    
    lazy var rightLbl = UILabel().then { label in
        label.text = "”"
        label.textColor = .x7A7A7A
        label.font = .xRegular(13)
    }
    
    lazy var titleLbl = UILabel().then { label in
        label.text = "很喜欢《鲁滨逊漂流记》中的这三句话，改变了我许多改变了我许多"
        label.textColor = .x7A7A7A
        label.font = .xRegular(13)
    }
    
    lazy var descNameLbl = UILabel().then { label in
        label.text = "nolenolenz"
        label.textColor = UIColor(0xC4C4C4)
        label.font = .xMedium(12)
    }
    
    lazy var descBookRightLbl = UILabel().then { label in
        label.text = "》"
        label.textColor = UIColor(0xC4C4C4)
        label.font = .xMedium(12)
    }
    
    lazy var descLbl = UILabel().then { label in
        label.text = "nolenolenz 的书评 · 999+收藏  999+评论  999+点赞"
        label.textColor = UIColor(0xC4C4C4)
        label.font = .xRegular(12)
    }
    
    lazy var bottomLine = UIView().then { line in
        line.backgroundColor = UIColor(0xD4D4D4)
        line.alpha = 0.6
    }
    
    var reviewModel = ReviewExcerptListModel()
    
    //圆点分割
    lazy var gloabQute = NSTextAttachment().then { attachment in
        attachment.image = UIImage.init(named: "ugc_more_ring")
        attachment.bounds = CGRect(x: 0, y: 2, width: 3, height: 3)
    }
    lazy var gloabImageString = NSAttributedString(attachment: gloabQute)
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        addSubviews([leftLbl,rightLbl,titleLbl,descLbl,descNameLbl,descBookRightLbl,bottomLine])
        leftLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(8.5)
            make.height.equalTo(20)
        }
        leftLbl.setContentCompressionResistancePriority(.required, for: .horizontal)
        
        titleLbl.snp.makeConstraints { make in
            make.left.equalTo(leftLbl.snp.right)
            make.top.equalTo(leftLbl)
            make.height.equalTo(20)
        }
        titleLbl.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        
        rightLbl.snp.makeConstraints { make in
            make.left.equalTo(titleLbl.snp.right)
            make.top.equalTo(titleLbl)
            make.right.lessThanOrEqualToSuperview().inset(16)
            make.height.equalTo(20)
        }
        rightLbl.setContentCompressionResistancePriority(.required, for: .horizontal)
        
        descNameLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(titleLbl.snp.bottom).offset(2)
            make.height.equalTo(17)
        }
        descNameLbl.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        
        descBookRightLbl.snp.makeConstraints { make in
            make.left.equalTo(descNameLbl.snp.right)
            make.top.equalTo(titleLbl.snp.bottom).offset(2)
            make.height.equalTo(17)
        }
        descBookRightLbl.setContentCompressionResistancePriority(.required, for: .horizontal)
        
        descLbl.snp.makeConstraints { make in
            make.left.equalTo(descBookRightLbl.snp.right).offset(4)
            make.right.lessThanOrEqualToSuperview().inset(16)
            make.top.equalTo(titleLbl.snp.bottom).offset(2)
            make.height.equalTo(17)
        }
        descLbl.setContentCompressionResistancePriority(.required, for: .horizontal)
        
        bottomLine.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.bottom.equalToSuperview()
            make.height.equalTo(0.5)
        }
        
    }
    
    //跳转
    func bind() {
        self.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            if self.reviewModel.reviewType == .review { // 书评
                routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": self.reviewModel.currentDataInfo.reviewId, "refType": 8])
            } else if self.reviewModel.reviewType == .excerpt {
                routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": self.reviewModel.currentDataInfo.reviewId, "refType": 9])
            }

//            let vc = ReviewDetailVC()
//            if self.reviewModel.reviewType == .review { // 书评
//                vc.refTuple = (self.reviewModel.currentDataInfo.reviewId, 8)
//            } else if self.reviewModel.reviewType == .excerpt {
//                vc.refTuple = (self.reviewModel.currentDataInfo.reviewId, 9)
//            }
//            QLink.link(vc)
            
        }).disposed(by: self.rx.disposeBag)
    }
    
    //数据
    func configData(model: ReviewExcerptListModel) {
        reviewModel = model
        
        descBookRightLbl.text = model.moreIsBook ? "》" : ""
        
        let regexReturn = "\n+"
        let replacementReturn = ""
        var numStr = ""
        if model.reviewType == .review {
            //书评
            //隐藏“”
            configHiddenMark()
            var reviewContext = model.currentDataInfo.reviewContext
            do {
                // 处理 /n
                let RE = try NSRegularExpression(pattern: regexReturn, options: .caseInsensitive)
                reviewContext = RE.stringByReplacingMatches(in: reviewContext, options: .reportProgress, range: NSRange(location: 0, length: reviewContext.count), withTemplate: replacementReturn)
            } catch {
                
            }
            
            let mianTitle = model.currentDataInfo.reviewTitle.count < 1 ? reviewContext : "\(model.currentDataInfo.reviewTitle) \(reviewContext)"
            let mainAtt = mianTitle.masString(masString: model.currentDataInfo.reviewTitle, color: .black, font: .xRegular(13))
            mainAtt.addAttribute(.kern, value: 0.34, range: NSRange(location: 0, length: mainAtt.length))
            titleLbl.attributedText = mainAtt
            numStr = "的书评"
        } else if model.reviewType == .excerpt{
            //书摘
            var excerTitle = ""
            do {
                // 处理 /n
                let RE = try NSRegularExpression(pattern: regexReturn, options: .caseInsensitive)
                excerTitle = RE.stringByReplacingMatches(in: model.currentDataInfo.reviewTitle, options: .reportProgress, range: NSRange(location: 0, length: model.currentDataInfo.reviewTitle.count), withTemplate: replacementReturn)
            } catch {
                excerTitle = model.currentDataInfo.reviewTitle
            }
            
            titleLbl.attributedText = excerTitle.masString(masString: excerTitle, span: 0.34, color: .x666666, font: .xRegular(13))
            numStr = "的书摘"
        }
        descNameLbl.attributedText = model.moreTitle.masString(masString: model.moreTitle, color: UIColor(0xC4C4C4), font: .xMedium(12))
        
        if model.reviewToolDTO.collectCount > 0 {
            //收藏
            numStr = "\(numStr)  \(model.reviewToolDTO.collectCountStr) 收藏"
        }
        if model.reviewToolDTO.commentCount > 0 {
            //评论
            numStr = "\(numStr)  \(model.reviewToolDTO.commentCountStr) 评论"
        }
        if model.reviewToolDTO.thumbsCount > 0 {
            //点赞
            numStr = "\(numStr)  \(model.reviewToolDTO.thumbsUpCountStr) 点赞"
        }
        
        let numAtt = numStr.masString(masString: numStr, span: 0.34, color: UIColor(0xC4C4C4), font: .xRegular(12))
        if model.reviewToolDTO.collectCount > 0 || model.reviewToolDTO.commentCount > 0 || model.reviewToolDTO.thumbsCount > 0 {
            let nbsp = NSMutableAttributedString(string: "  ")
            numAtt.insert(nbsp, at: 3)
            numAtt.insert(gloabImageString, at: 5)
        }
        
        descLbl.attributedText = numAtt
        
    }
    
    //书评不显示“”
    func configHiddenMark() {
        leftLbl.snp.updateConstraints { make in
            make.left.equalToSuperview().offset(9)
        }
        rightLbl.snp.updateConstraints { make in
            make.right.lessThanOrEqualToSuperview().inset(9)
        }
        leftLbl.isHidden = true
        rightLbl.isHidden = true
    }
    
}
