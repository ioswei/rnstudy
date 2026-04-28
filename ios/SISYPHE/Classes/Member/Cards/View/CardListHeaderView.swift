//
//  CardListHeaderView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/4/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit


class CardListHeaderView: UIView {
    var directionsBlock: Function?
    static let fixedFrame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 273)
    private let currentTotalLable = UILabel().then { label in
        label.font = UIFont.sBold(20)
        label.textColor = UIColor.x046626
        label.textAlignment = .center
    }
    
    private let preLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.text = "总余额"
        label.textAlignment = .center
    }
    
    private let lastLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.textAlignment = .center
    }
    
    let desLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .x7A7A7A
        label.numberOfLines = 0
        label.textAlignment = .center
        label.text = "* 卡包内所有信息、数据均来自西西弗线下门店， \n阅读卡、礼品卡仅限线下门店使用"
        label.si.lineHeight(14, .center, lineBreakMode: .byTruncatingTail)
    }
    
    let headerbackground = UIImageView(ossImageName: "cards_header_bg").then { view in
        view.contentMode = .scaleAspectFill
        
        let subBgView = UIImageView()
        subBgView.tag = 100
        subBgView.image = R.image.cards_header_subBg()
        view.addSubview(subBgView)
        subBgView.snp.makeConstraints { make in
            make.left.equalTo(11)
            make.right.equalTo(-16)
            make.bottom.equalToSuperview()
        }
    }
    
    private lazy var bottomView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    lazy var directionsButton = UIButton().then { button in
        button.setTitle("使用说明", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.titleLabel?.font = UIFont.xRegular(10)
        button.contentHorizontalAlignment = .right
        button.setImage(R.image.mine_card_des(), for: .normal)
        button.addTarget(self, action: #selector(directionsButtonAction), for: .touchUpInside)
    }
    
    override var frame: CGRect {
        get {
            return super.frame
        }
        set {
            super.frame = Self.fixedFrame
        }
    }
    
    var isOpenFamily = false {
        didSet {
            setupTotal()
        }
    }
    
    var total: Double = 0.00 {
        didSet {
            setupTotal()
        }
    }
    
    func setupTotal() {
        let totalAmountStr = String(format: "%.2f", self.total)
        var notice = "（不含亲情卡）"
        if isOpenFamily == false {
            notice = ""
        }
        currentTotalLable.text = totalAmountStr
        let totalStr = "元\(notice)"
        self.lastLabel.attributedText = totalStr.masStringArray(masStrings: [notice], colors: [UIColor.x7A7A7A], fonts: [UIFont.xRegular(8)])
    }
    override func layoutSubviews() {
        super.layoutSubviews()
        self.bottomView.si.roundCorners([.topLeft, .topRight], radius: 20)
    }
    
    override init(frame: CGRect) {
        super.init(frame: Self.fixedFrame)
        self.backgroundColor = .clear
        self.addSubview(self.headerbackground)
        self.addSubview(self.bottomView)
        self.addSubview(self.desLabel)
        self.addSubview(self.currentTotalLable)
        self.addSubview(self.preLabel)
        self.addSubview(self.lastLabel)
        self.addSubview(self.directionsButton)
        self.headerbackground.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(240)
        }
        self.bottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(54)
        }
        self.desLabel.snp.makeConstraints { make in
            make.bottom.equalTo(self.bottomView.snp.top).offset(-48)
            make.centerX.equalToSuperview()
        }
        self.currentTotalLable.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.bottom.equalTo(self.desLabel.snp.top).offset(-7)
        }
        preLabel.snp.makeConstraints { make in
            make.right.equalTo(currentTotalLable.snp.left).offset(-4)
            make.bottom.equalTo(currentTotalLable).offset(-2.5)
        }
        lastLabel.snp.makeConstraints { make in
            make.left.equalTo(currentTotalLable.snp.right).offset(4)
            make.bottom.equalTo(currentTotalLable).offset(-2.5)
        }
        
        self.directionsButton.snp.makeConstraints { make in
            make.right.equalTo(-32)
            make.bottom.equalTo(-67)
        }
        self.directionsButton.si.imagePosition(at: .right, space: 4)
        self.directionsButton.si.setEnlargeEdge(top: 12, bottom: 12, left: 50, right: 12)
    }
    
    @objc func directionsButtonAction() {
        self.directionsBlock?()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

