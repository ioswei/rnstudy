//
//  InputISBNErrorTipView.swift
//  SISYPHE
//
//  Created by awl on 2023/11/29.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// //MARK: - 输入ISBN错误弹窗

import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit


class InputISBNErrorTipView: UIView {

    /// 点击移除回调
    var dissBlock: Function?
    
    /// 展示类型
    var errType: inputErrType = .empty {
        didSet{
            switch self.errType {
            case .noIncluded:
                self.height = 96
                self.markLbl.text = "暂未收录该书，可尝试输入其它条码"
                self.tipView.isHidden = false
                break
            case .ruleErr:
                self.height = 48
                self.markLbl.text = "ISBN条码格式不正确，请重新输入"
                self.tipView.isHidden = true
                break
            default:
                self.height = 48
                self.markLbl.text = "你还未输入ISBN条码"
                self.tipView.isHidden = true
                break
            }
        }
    }
    
    /// 去补充的回调
    var intoSuppleBookBlock: Function?
    
    lazy var triangleView = UIImageView().then { view in
        view.image = R.image.triangle_index()?.si.imageWithTintColor(color: .xDDDDDD)
        view.layer.shadowRadius = 10
        view.layer.shadowColor = UIColor(red: 0.76, green: 0.76, blue: 0.76, alpha: 0.60).cgColor
        view.layer.shadowOffset = CGSize(width: 4, height: 4)
    }
    
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .xDDDDDD
        view.si.viewRadius(4)
        view.addShadow(ofColor: .black, radius: 4, offset: CGSize(width: 4, height: 4), opacity: 0.08)
    }
    
    lazy var markLbl = UILabel().then { label in
        label.text = "ISBN条码格式不正确，请重新输入"
        label.textColor = .black
        label.font = .xRegular(14)
    }
    
    lazy var tipView = UIView().then { view in
        view.backgroundColor = .white
        view.si.viewRadius(2)
    }
    
    lazy var tipLbl = UILabel().then { label in
        label.text = "没搜到？告诉我们想找的书"
        label.textColor = UIColor(hex:0x181818)!
        label.font = .xRegular(12)
    }
    
    lazy var buChongBt = NoHighlightButton().then { sender in
        sender.setTitle("提交反馈", for: .normal)
        sender.setTitleColor(.white, for: .normal)
        sender.backgroundColor = .x046626
        sender.si.viewRadius(2)
        sender.titleLabel?.font = .xMedium(12)
        sender.rx.tap.subscribe(onNext: { [weak self] (_) in
            ///去补充-跳转补充书本
            //TODO: 去补充-跳转补充书本
            self?.intoSuppleBookClick()
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var closeBt = NoHighlightButton().then { sender in
        sender.setImage(R.image.sw_err_close(), for: .normal)
        sender.si.setEnlargeEdge(top: 4, bottom: 4, left: 4, right: 4)
        sender.rx.tap.subscribe(onNext: { [weak self] (_) in
            ///移除
            self?.diss()
        }).disposed(by: self.rx.disposeBag)
    }
    
    override init(frame: CGRect) {
        super.init(frame:frame)
        initViews()
    }
    
    func initViews() {
        addSubviews([triangleView,contentView])
        triangleView.snp.makeConstraints { make in
            make.top.equalTo(0)
            make.left.equalToSuperview().offset(24)
            make.height.equalTo(6)
        }
        
        contentView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 6, left: 0, bottom: 0, right: 0))
        }
        
        contentView.addSubviews([markLbl,tipView,closeBt])
        markLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.top.equalToSuperview()
            make.height.equalTo(42)
        }
        
        closeBt.snp.makeConstraints { make in
            make.centerY.equalTo(markLbl)
            make.right.equalToSuperview().inset(12)
        }
        
        tipView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(13)
            make.bottom.equalToSuperview().inset(12)
            make.right.equalToSuperview().inset(40)
            make.height.equalTo(36)
        }
        
        tipView.addSubviews([tipLbl,buChongBt])
        tipLbl.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(12)
        }
        
        buChongBt.snp.makeConstraints { make in
            make.right.equalToSuperview().inset(12)
            make.size.equalTo(CGSize(width: 56, height: 24))
            make.centerY.equalToSuperview()
        }
        
    }
    
    //MARK: - 跳转去补充的事件
    func intoSuppleBookClick() {
        self.intoSuppleBookBlock?()
    }
    
    //MARK: - 展示Show 去补充 提示
    func show(){
        self.alpha = 1
        let originAnchorPoint = self.layer.anchorPoint as CGPoint
        let offetPoint = CGPoint(x: 27.0/(QWidthScreen-64) - originAnchorPoint.x, y: 0 - originAnchorPoint.y)
        let offetX = (offetPoint.x)*(QWidthScreen-64)
        let offetY = (offetPoint.y)*self.height

        self.layer.anchorPoint = CGPoint.init(x: 27.0/(QWidthScreen-64), y: 0)

        self.layer.position = CGPoint(x: self.layer.position.x + offetX, y: self.layer.position.y + offetY)
        
        self.transform = CGAffineTransform(scaleX: 0.001, y: 0.001)
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.transform = CGAffineTransform.identity
        })
    }
    
    //MARK: - 移除 去补充 提示
    func diss() {
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.transform =  CGAffineTransform(scaleX: 0.001, y: 0.001)
        }) { (_) in
            self.alpha = 0
            self.transform = CGAffineTransform.identity
            self.dissBlock?()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
