//
//  NewSResultCommonCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/9/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import class RxSwift.DisposeBag
import UIKit
import SiSYPHEUIKit
import class SiSYPHEBase.BaseCell

class NewSResultCommonCell: BaseCell {

    enum NSCommonStyle {
        case top
        case only
        case bottom
        case none
    }
    
    var cellStyle: NSCommonStyle = .none

    lazy var nameLabel = UILabel().then { (label) in
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_1
        label.text = "阿莱"
    }

    lazy var tagNameLabel = UILabel().then { (label) in
        label.font = .xRegular(20)
        label.textColor = .white
        label.text = "阿"
        label.cornerRadius = 24.sfit
        label.backgroundColor = .adapterColor("#4D4D4D")
        label.textAlignment = .center
    }

    lazy var briefLabel = UILabel().then { (label) in
        label.font = .font_body_03_400()
        label.textColor = .color_text_icon_black_4
        label.text = "作者，主要作品《尘埃落定》《空山》"
    }
    
    ///功能图标
    lazy var featureImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.contentMode = .scaleAspectFill
        imgView.cornerRadius = 24.sfit
        imgView.isHidden = true
        return imgView
    }()
    
    // 作者
    var authorModel = BestAuthorModel() {
        didSet {
            featureImgView.isHidden = true
            if authorModel.authorName.count > 0 {
                tagNameLabel.text = String(authorModel.authorName.prefix(1))
            }
            nameLabel.text = authorModel.authorName

            var authorStr = ""
            if authorModel.authorType == 1 {
                authorStr = "作者，"
            }else if authorModel.authorType == 2 {
                authorStr = "译者，"
            }else if authorModel.authorType == 3 {
                authorStr = "编者，"
            }else if authorModel.authorType == 4 {
                authorStr = "插画作家，"
            }else if authorModel.authorType == 5 {
                authorStr = "责任编辑，"
            }else if authorModel.authorType == 6 {
                authorStr = "编著，"
            }else if authorModel.authorType == 7 {
                authorStr = "校注，"
            }else if authorModel.authorType == 8 {
                authorStr = "注释，"
            }
            briefLabel.text = authorStr + authorModel.masterpiece

        }
    }

    // 出版社
    var pressModel = BestPressModel() {
        didSet {
            featureImgView.isHidden = true
            nameLabel.text = pressModel.pressSearchName
            if pressModel.pressSearchName.count > 0 {
                tagNameLabel.text = String(pressModel.pressSearchName.prefix(1))
            }
            briefLabel.text = pressModel.pressSearchType
        }
    }

    /// 搜索功能
    var featureModel: SearchFeatureModel? {
        didSet {
            featureImgView.isHidden = false
            featureImgView.si.loadImagePath(path: featureModel?.imgUrl)
            nameLabel.text = featureModel?.title ?? ""
            briefLabel.text = featureModel?.subTitle ?? ""
        }
    }
    
    lazy var arrowButton = NoHighlightButton().then { (button) in
        button.setImage(SIKitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_black_4), for: .normal)
        button.isUserInteractionEnabled = false
    }

    lazy var bgView: UIView = {
        let mainView = UIView()
        mainView.backgroundColor = .white
        return mainView
    }()
    
    var actionClosure: ((NewSResultCommonCell) -> Swift.Void)?

    override func layoutSubviews() {
        super.layoutSubviews()
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
            switch self.cellStyle {
            case .top:
                self.bgView.si.roundCorners([.topLeft, .topRight], radius: .radius_m)
            case .only:
                self.bgView.cornerRadius = SpacingMacro.radius_m
            case .bottom:
                self.bgView.si.roundCorners([.bottomLeft, .bottomRight], radius: .radius_m)
            case .none:
                break
            }
            
        }

    }

    override func viewLayout() {
        contentView.backgroundColor = .clear
        backgroundColor = .clear
        contentView.addSubview(bgView)
        bgView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_s, bottom: 0, right: SpacingMacro.spacing_s))
        }
        
        bgView.addSubview(tagNameLabel)
        tagNameLabel.snp.makeConstraints { maker in
            maker.left.equalTo(SpacingMacro.spacing_s)
            maker.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            maker.width.height.equalTo(48.sfit)
        }

        bgView.addSubview(arrowButton)
        arrowButton.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-SpacingMacro.spacing_m)
            maker.centerY.equalTo(tagNameLabel)
            maker.height.width.equalTo(20.sfit)
        }
        
        bgView.addSubview(nameLabel)
        nameLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(tagNameLabel.snp.right).offset(SpacingMacro.spacing_s)
            maker.top.equalTo(tagNameLabel.snp.top).offset(SpacingMacro.spacing_xxs)
            maker.right.equalTo(arrowButton.snp.left).offset(-SpacingMacro.spacing_s)
            maker.height.equalTo(UIFont.font_title_04_500().slineHeight)
        }

        bgView.addSubview(briefLabel)
        briefLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(nameLabel)
            maker.top.equalTo(nameLabel.snp.bottom).offset(SpacingMacro.spacing_xxxs)
            maker.height.equalTo(UIFont.font_body_03_400().slineHeight)
        }
        
        tagNameLabel.addSubview(featureImgView)
        featureImgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
    }

    override func bind() {
        arrowButton.rx
            .tap
            .throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] (_) in
                guard let `self` = self else { return }
                if QLink.hasJumpLogin() {
                    self.actionClosure?(self)
                }
            }).disposed(by: disposeBag)
    }

    public func remarkSnpContent(_ style: NSCommonStyle) {
        cellStyle = style
    }
    
}
