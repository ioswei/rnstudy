//
//  SSTakeSweepWarnView.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import UIKit

///识别错误类型
enum QrErrorType {
case fail,other
}

class SSTakeSweepWarnView: UIView {
    
    //展示类型
    var errType: QrErrorType = .other {
        didSet{
            tipLbl.text = errType == .fail ? "暂时无法识别" : "暂未收录该图书"
            tipSecLbl.text = errType == .fail ? "请对准ISBN条码/门店查询台二维码" : "点击屏幕尝试重新扫码"
        }
    }
    
    ///是否隐藏 去补充
    public var hiddenBuChong: Bool = false {
        didSet{
            self.buChongView.isHidden = hiddenBuChong
        }
    }
    
    /// 去补充的回调
    var intoSuppleBookBlock: Function?
    
    lazy var tipImgView = UIImageView().then { imageView in
        imageView.image = R.image.sw_cerma_warn()
    }
    
    lazy var tipLbl = UILabel().then { label in
        label.textColor = .white
        label.textAlignment = .center
        label.text = "暂未收录该图书"
        label.font = .xSemibold(14)
    }
    
    lazy var tipSecLbl = UILabel().then { label in
        label.textColor = .white
        label.textAlignment = .center
        label.text = "点击屏幕尝试重新扫码"
        label.font = .xRegular(12)
    }
    
    /// 去补充内容view
    lazy var buChongView = UIView().then { view in
        view.backgroundColor = .white
        view.si.viewRadius(4)
    }
    
    lazy var markLbl = UILabel().then { label in
        label.text = "没搜到？告诉我们想找的书"
        label.textColor = .x181818
        label.font = .xRegular(12.fit)
    }
    
    lazy var goBuChongBt = NoHighlightButton().then { button in
        button.setTitle("提交反馈", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.backgroundColor = .x046626
        button.si.viewRadius(2)
        button.titleLabel?.font = .xMedium(12.fit)
        button.rx.tap.subscribe(onNext: { [weak self] (_) in
            //TODO: 去补充图书
            self?.intoSuppleBookClick()
        }).disposed(by: self.rx.disposeBag)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.4)
        initViews()
    }
    
    func initViews() {
        addSubviews([tipImgView,tipLbl,tipSecLbl,buChongView])
        tipImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(131)
        }
        
        tipLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(tipImgView.snp.bottom).offset(9)
        }
        
        tipSecLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(tipLbl.snp.bottom).offset(4)
        }
        
        buChongView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(tipSecLbl.snp.bottom).offset(24)
            make.size.equalTo(CGSize(width: 258.fit, height: 36.fit))
        }
        
        buChongView.addSubviews([markLbl,goBuChongBt])
        goBuChongBt.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 56.fit, height: 24.fit))
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(12)
        }
        
        markLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.centerY.equalToSuperview()
        }
    }
    
    //MARK: - 跳转去补充的事件
    func intoSuppleBookClick() {
        self.intoSuppleBookBlock?()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    

}
