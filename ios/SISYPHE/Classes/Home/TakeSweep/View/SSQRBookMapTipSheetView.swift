//
//  SSQRBookMapTipSheetView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/1/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import UIKit

class SSQRBookMapTipSheetView: QModalView {

    /// 总内容高度
    private static let kViewHeight = 438.fit
    
    /// 点击知道了 事件回调
    var dismissBlock: Function?
    
    lazy var markLbl = UILabel().then { label in
        label.textColor = .x181818
        label.font = .xMedium(18)
        label.text = "查找更多图书在店位置"
    }
    
    lazy var sureBt = NoHighlightButton().then { button in
        button.setTitle("知道了", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.backgroundColor = .x046626
        button.si.viewRadius(4)
        button.rx.tap.subscribe(onNext: { [weak self] (_) in
            //TODO: 返回
            QData.cache.set(string: "1", forKey: QKeys.takeOpenMapAlert.rawValue)
            self?.dismiss()
            self?.dismissBlock?()
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var tipView = UIView().then { view in
        
        let tipImgView = UIImageView().then { imgView in
            imgView.image = R.image.fb_loca_tip()
        }
        
        let centerLbl = UILabel().then { label in
            label.text = "试试"
            label.textColor = .x181818
            label.font = .xMedium(18)
        }
        
        let rightLbl = UILabel().then { label in
            label.text = "「门店找书」"
            label.textColor = .x905B16
            label.font = .xMedium(18)
        }
        
        view.addSubviews([tipImgView,centerLbl,rightLbl])
        tipImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 26, height: 26))
            make.left.centerY.equalToSuperview()
        }
        
        centerLbl.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(34)
        }
        
        rightLbl.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(centerLbl.snp.right)
            make.right.equalToSuperview()
        }
    }
    
    lazy var centerTipImgView = UIImageView().then { imgView in
        imgView.image = R.image.sw_book_tip()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backViewHeight = Self.kViewHeight
        closeButton.isHidden = true
        initViews()
        bind()
    }

    func initViews() {
        backView.addSubviews([markLbl,tipView,centerTipImgView,sureBt])
        
        markLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(32)
            make.height.equalTo(25)
        }
        
        tipView.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(2.5)
            make.top.equalToSuperview().offset(60)
            make.height.equalTo(26)
        }
        
        centerTipImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(-5.5)
            make.top.equalToSuperview().offset(118)
            make.size.equalTo(CGSize(width: 325, height: 220))
        }
        
        sureBt.snp.makeConstraints { make in
            make.height.equalTo(44)
            make.bottom.equalToSuperview().inset(36)
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
        }
        
    }
    
    func bind() {
        
    }
    
}
