//
//  WinWillHotTopicHeaderView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import UIKit
import RxCocoa


class WinWillHotTopicHeaderView: UIView {
    var actionClosure: ((WinWillTagModel) -> Swift.Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.bind()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    func bind() {
        self.moreButton.rx.tap.throttle(RxTimeInterval.milliseconds(100),
                                        latest: false,
                                        scheduler: MainScheduler.instance).subscribe(onNext: { [weak self](_) in
            if let itemModel = self?.model {
                self?.actionClosure?(itemModel)
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    var model: WinWillTagModel? {
        didSet {
            self.titleLabel.text = model?.tagName
        }
    }
    
    func viewLayout() {
        self.backgroundColor = .clear
        self.addSubview(self.titleLabel)
        self.addSubview(self.moreButton)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(16)
            maker.height.equalTo(22)
            maker.bottom.equalTo(-12)
            maker.right.equalTo(moreButton.snp.left).offset(-12)
        }
        self.moreButton.snp.makeConstraints { (maker) in
            maker.right.equalTo(-16)
            maker.height.equalTo(20)
            maker.centerY.equalTo(titleLabel)
            maker.width.equalTo(45)
        }
        self.moreButton.si.setEnlargeEdge(top: 30, bottom: 30, left: 30, right: 16)
    }
    
    // MARK: Properties
    lazy var moreButton: UIButton = {
        let button = UIButton()
        button.setTitle("更多", for: .normal)
        button.si.viewRadius(10)
        button.layer.borderColor = UIColor.adapterColor("#C8C8C8").cgColor
        button.layer.borderWidth = 0.5
        button.setTitleColor(.x333333, for: .normal)
        button.titleLabel?.font = .xRegular(12)
        return button
    }()
    
    lazy var titleLabel = UILabel().then { (maker) in
        maker.textColor = UIColor.black
        maker.font = .xSemibold(16)
        maker.numberOfLines = 1
        maker.textAlignment = .justified
        maker.text = "新书区"
    }
}

