//
//  WinWillQuestionDetailCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/5/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//  天地千问详情页cell

import class SiSYPHEUIKit.FSPagerViewCell
import class RxSwift.PublishSubject
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import class SiSYPHEUIKit.FSPagerView


let kWinWillQuestionMaxLeft: CGFloat = 41
let kWinWillQuestionMinLeft: CGFloat = 24

class WinWillQuestionDetailCell: FSPagerViewCell {
    
    let kCardMagin: CGFloat = 25
    
    var disposeBag = DisposeBag()
    var commentViewModel: NewIndexViewModel = NewIndexViewModel()
    
    public override init(frame: CGRect) {
        super.init(frame: frame)
        commonInit()
    }
    
    public required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
        commonInit()
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }
    
    open override var isHighlighted: Bool {
        get {
            return false
        }
        set {// swiftlint:disable:this unused_setter_value
            return
        }
    }
    
    open override var isSelected: Bool {
        get {
            return false
        }
        set {// swiftlint:disable:this unused_setter_value
            return
        }
        
    }
    /// 问 No
    let numberBGImageView = UIImageView().setWinWillImage("winwill_question_number")
    /// ""
    let introductionImageView = UIImageView().setWinWillImage("winWill_question_introduction")
    /// 评论图标
    let commentImageView = UIImageView().then { (imageView) in
        imageView.setWinWillImage("winwill_question_comment")
        imageView.isUserInteractionEnabled = true
    }
    let contentImageView = UIImageView().then { (imageView) in
        imageView.isHidden = true
        imageView.contentMode = .scaleAspectFit
    }
    
    lazy var firstNumberIMG = UIImageView(image: EFIconFontSisypheTool.imageIconFont((EFIconFontSisyphe.iconQuestion(number: 0)), 22, UIColor.adapterColor("#B87132")))
    lazy var secondNumberIMG = UIImageView(image: EFIconFontSisypheTool.imageIconFont((EFIconFontSisyphe.iconQuestion(number: 1)), 22, UIColor.adapterColor("#B87132")))
    lazy var thirdNumberIMG = UIImageView(image: EFIconFontSisypheTool.imageIconFont((EFIconFontSisyphe.iconQuestion(number: 3)), 22, UIColor.adapterColor("#B87132")))
    lazy var actionButton = UIButton(type: .custom)
    ///评论数
    lazy var commentNubmerLbl: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = UIColor.adapterColor("#000000", 0.5)
        view.text = "0"
        view.textAlignment = .right
        return view
    }()
    ///内容
    lazy var contentLbl: UILabel = {
        let view = UILabel()
        view.font = .xRegular(18)
        view.numberOfLines = 0
        view.textColor = UIColor.adapterColor("#000000")
        view.text = ""
        view.textAlignment = .justified
        
        return view
    }()
    
    func commonInit() {
        
        QNotification.addObserver(self, selector: #selector(commentCountRefresh),
                                  name: QNotificationKey.commentCountRefresh.name, object: nil)
        
        self.cornerRadius = 12
        self.clipsToBounds = true
        
        textLabel?.isHidden = true
        textLabel?.superview?.isHidden = true
        
        addSubview(contentImageView)
        addSubview(numberBGImageView)
        addSubview(introductionImageView)
        addSubview(commentImageView)
        addSubview(firstNumberIMG)
        addSubview(secondNumberIMG)
        addSubview(thirdNumberIMG)
        
        addSubview(commentNubmerLbl)
        addSubview(contentLbl)
        
        addSubview(actionButton)
        
        contentLbl.snp.remakeConstraints { (make) in
            make.centerX.centerY.equalToSuperview()
            make.left.equalTo(24)
            make.right.equalTo(-24)
        }
        
        numberBGImageView.snp.makeConstraints { (make) in
            make.top.equalTo(kMargin)
            make.left.equalToSuperview()
            make.width.equalTo(76)
            make.height.equalTo(30)
        }
        
        introductionImageView.snp.makeConstraints { (make) in
            make.width.equalTo(53)
            make.height.equalTo(47)
            make.left.equalToSuperview()
            make.bottom.equalTo(contentLbl.snp.top).offset(16)
        }
        
        commentNubmerLbl.setContentHuggingPriority(.required, for: .horizontal)
        commentNubmerLbl.setContentHuggingPriority(.required, for: .vertical)
        commentNubmerLbl.snp.makeConstraints { (make) in
            make.right.equalTo(-kMargin)
            make.bottom.equalTo(-38)
        }
        
        commentImageView.snp.makeConstraints { (make) in
            make.right.equalTo(commentNubmerLbl.snp.left).offset(-4)
            make.width.height.equalTo(16)
            make.centerY.equalTo(commentNubmerLbl).offset(-1)
        }
        
        firstNumberIMG.snp.makeConstraints { (make) in
            make.bottom.equalTo(numberBGImageView).offset(-7)
            make.left.equalTo(38)
        }
        
        secondNumberIMG.snp.makeConstraints { (make) in
            make.bottom.equalTo(firstNumberIMG)
            make.left.equalTo(firstNumberIMG.snp.right).offset(-10)
        }
        
        thirdNumberIMG.snp.makeConstraints { (make) in
            make.bottom.equalTo(firstNumberIMG)
            make.left.equalTo(secondNumberIMG.snp.right).offset(-10)
        }
        
        imageView?.removeSubviews()
        imageView?.setWinWillImage("winwill_question_bg")
        
        actionButton.snp.makeConstraints { (make) in
            make.left.equalTo(commentImageView).offset(-6)
            make.top.bottom.equalTo(commentImageView)
            make.right.equalTo(commentNubmerLbl).offset(6)
        }
        
        bind()
    }
    
    func bind() {
        
        self.commentViewModel.indexCardCommentCountPublishSubject.subscribe(onNext: { [weak self] (element) in
            guard let self = self else { return }
            self.commentNubmerLbl.text = element > 999 ? "999+" : "\(element)"
        }).disposed(by: self.rx.disposeBag)
        
        self.actionButton.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            guard let self = self else { return }
            
            self.jumpToCommentVC()
        }).disposed(by: self.rx.disposeBag)
    }
    
    @objc func commentCountRefresh() {
        
        self.commentViewModel.getCommentTotalCount(refId: model.id, refType: String(CommentRefType.winWill.rawValue))
        
    }
    
    func jumpToCommentVC() {
        let listVC = CommentListVC()
        listVC.refTuple = ( self.model.id, CommentRefType.winWill.rawValue)
        QLink.link(listVC)
    }
    
    var model = WinWillQuestionModel() {
        didSet {
            //第一次进来请求当前评论 || 或currentQuestionRelay为空
            self.commentNubmerLbl.text = "0"
            
            let code = Int(model.code) ?? 0
            
            let firstNumber = code / 100
            let secondNumber = code / 10 % 10
            let thirdNumber = code / 1 % 10
            firstNumberIMG.image = EFIconFontSisypheTool.imageIconFont((EFIconFontSisyphe.iconQuestion(number: firstNumber)), 22, UIColor.adapterColor("#B87132"))
            secondNumberIMG.image = EFIconFontSisypheTool.imageIconFont((EFIconFontSisyphe.iconQuestion(number: secondNumber)), 22, UIColor.adapterColor("#B87132"))
            thirdNumberIMG.image = EFIconFontSisypheTool.imageIconFont((EFIconFontSisyphe.iconQuestion(number: thirdNumber)), 22, UIColor.adapterColor("#B87132"))
            
            //测试数据
            //            if code == 0 {
            //                contentLbl.text = "如果万物皆流，永恒真的存在吗?如果如如果万"
            //            } else if code == 1 {
            //                contentLbl.text = "如果万物皆流，永恒真的存在吗?如如果万如果如如"
            //            } else if code == 2 {
            //                contentLbl.text = "如果万物皆流，永恒真的存在吗?如果如如果万果万果万果"
            //            } else if code == 3 {
            //                contentLbl.text = "如果万物皆流，永恒真的存在吗?如果如如果万如果万如果万"
            //            }
            
            contentLbl.text = model.content
            let maxtuples = contentLbl.si.calculateMaxLines(actualWidth: QWidthScreen - (kWinWillQuestionMaxLeft + kCardMagin) * 2, actualFont: .xRegular(18), singleHeight: 27)
            let mintuples = contentLbl.si.calculateMaxLines(actualWidth: QWidthScreen - (kWinWillQuestionMinLeft + kCardMagin) * 2, actualFont: .xRegular(14), singleHeight: 21)
            
            if model.image.count > 0 {
                contentImageView.si.loadImagePath(path: model.image, placeholder: R.image.winwill_question_placeholder(), true, isAddPercentEncoding: false)
                contentImageView.isHidden = false
                contentImageView.snp.remakeConstraints { (make) in
                    make.width.equalTo(252)
                    make.height.equalTo(140)
                    make.centerX.equalToSuperview()
                    make.centerY.equalToSuperview().offset(-65)
                }
            } else {
                contentImageView.isHidden = true
            }
            
            if maxtuples.0 > 3 {
                contentLbl.font = .xRegular(14)
                contentLbl.si.lineHeight(21)
                contentLbl.snp.remakeConstraints { (make) in
                    if model.image.count > 0 {
                        make.top.equalTo(contentImageView.snp.bottom).offset(3)
                    } else {
                        make.centerY.equalToSuperview()
                    }
                    make.left.equalTo(kWinWillQuestionMinLeft)
                    make.right.equalTo(-kWinWillQuestionMinLeft)
                    make.height.equalTo(mintuples.1 + 1)
                }
                
            } else {
                contentLbl.font = .xRegular(18)
                contentLbl.si.lineHeight(27)
                contentLbl.snp.remakeConstraints { (make) in
                    
                    if model.image.count > 0 {
                        make.top.equalTo(contentImageView.snp.bottom).offset(3)
                    } else {
                        make.centerY.equalToSuperview()
                    }
                    
                    make.left.equalTo(kWinWillQuestionMaxLeft)
                    make.right.equalTo(-kWinWillQuestionMaxLeft)
                    make.height.equalTo(maxtuples.1 + 1)
                }
            }
            self.setNeedsLayout()
            self.layoutIfNeeded()
            contentLbl.textAlignment = .justified
        }
    }
    
}
