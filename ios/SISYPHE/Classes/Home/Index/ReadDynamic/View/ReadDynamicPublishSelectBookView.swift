//
//  ReadDynamicPublishSelectBookView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/3/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import UIKit
import class RxRelay.BehaviorRelay
import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible

import Foundation
import SnapKit


/// 发布阅读状态-选择图书View
class ReadDynamicPublishSelectBookView: UIView {
    let bookObservable = BehaviorRelay<GoodsResultModel?>(value: nil)
    
    var selectedViewHeightConstraint: Constraint?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setupUI()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    private func bind() {
        
        // 观察图书的变化
        bookObservable.asObservable().subscribe(on: MainScheduler.instance)
            .subscribe(onNext: {[weak self] (model) in
                self?.selectedBookView.isHidden = (model == nil)
                self?.noBookView.isHidden = (model != nil)
                
                if let goodsInfo = model {
                    // 选择了图书 赋值
                    self?.selectedBookView.iconImageView.si.loadBookImagePath(path: goodsInfo.appImgUrl, placeholder: R.image.store_goods_pld(), true)
                    self?.selectedBookView.nameLabel.text = goodsInfo.appShowName
                    self?.selectedBookView.authorLabel.text = goodsInfo.authorName
                    self?.selectedBookView.publishLabel.text = goodsInfo.pressInfo?.pressName ?? goodsInfo.pressName ?? ""
                    
                    self?.snp.updateConstraints({ make in
                        self?.selectedViewHeightConstraint?.deactivate()
                        make.height.equalTo(84)
                    })
                } else {
                    self?.snp.updateConstraints({ make in
                        self?.selectedViewHeightConstraint?.deactivate()
                        make.height.equalTo(58)
                    })
                }
                
            }).disposed(by: rx.disposeBag)
        
        // 去选择图书
        Observable.of(selectedBookView.coverView.rx.tap(), noBookView.rx.tap()).merge()
            .throttle(RxTimeInterval.seconds(1), scheduler: MainScheduler.instance)
            .subscribe(onNext:{ [weak self] in
                let searchView = UGCSearchView()
                searchView.resultClosure = { [weak self] (model) in  // GoodsResultModel
                    self?.bookObservable.accept(model)
                }
                searchView.show()
            }).disposed(by: rx.disposeBag)
        
        // 删除图书
        selectedBookView.deleteImageView.rx.tap()
            .throttle(RxTimeInterval.seconds(1), scheduler: MainScheduler.instance)
            .subscribe(onNext:{ [weak self] in
                self?.bookObservable.accept(nil)
            }).disposed(by: rx.disposeBag)
        
    }
    
    private func setupUI() {
        addSubview(noBookView)
        noBookView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16))
        }
        
        addSubview(selectedBookView)
        selectedBookView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16))
        }
    }

    private lazy var noBookView = NoBookView()
    private lazy var selectedBookView = SelectedBookView()
}

/// 发布阅读状态-未选择图书View
private class NoBookView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        setupUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    func setupUI() {
        self.layer.cornerRadius = 4
        self.layer.borderColor = UIColor.adapterColor("#82B292").cgColor
        self.layer.borderWidth = 0.5
        self.clipsToBounds = true
        
        addSubview(iconImageView)
        iconImageView.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalTo(12)
            make.width.height.equalTo(32)
        }
        
        addSubview(leftLabel)
        leftLabel.snp.makeConstraints { make in
            make.left.equalTo(iconImageView.snp.right).offset(4)
            make.top.equalTo(18)
        }
        
        addSubview(rightLabel)
        rightLabel.snp.makeConstraints { make in
            make.top.equalTo(20)
            make.right.equalTo(-12)
        }
    }
    
    let iconImageView = UIImageView().then{
        $0.image = R.image.publish_bookComment()
    }
    
    let leftLabel = UILabel().then{
        $0.font = .xRegular(14)
        $0.textColor = .adapterColor("#046626")
        $0.text = "添加书籍"
    }
    
    let rightLabel = UILabel().then{
        $0.font = .xRegular(12)
        $0.textColor = .adapterColor("#999999")
        $0.text = "0/1"
    }
}


/// 发布阅读状态-已选择图书View
private class SelectedBookView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        setupUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func setupUI() {
        backgroundColor = .adapterColor("#F0F0F0")
        layer.cornerRadius = 4
        clipsToBounds = true
        
        addSubview(iconImageView)
        iconImageView.snp.makeConstraints { make in
            make.left.top.bottom.equalTo(0)
            make.width.equalTo(56)
        }
        
        addSubview(nameLabel)
        nameLabel.snp.makeConstraints { make in
            make.left.equalTo(iconImageView.snp.right).offset(10)
            make.top.equalTo(10)
            make.right.equalTo(-48)
        }
        
        addSubview(authorLabel)
        authorLabel.snp.makeConstraints { make in
            make.left.equalTo(iconImageView.snp.right).offset(10)
            make.top.equalTo(nameLabel.snp.bottom).offset(2)
            make.right.equalTo(-48)
        }
        
        addSubview(publishLabel)
        publishLabel.snp.makeConstraints { make in
            make.left.equalTo(iconImageView.snp.right).offset(10)
            make.top.equalTo(authorLabel.snp.bottom).offset(2)
            make.right.equalTo(-48)
        }
        
        addSubview(deleteImageView)
        deleteImageView.snp.makeConstraints { make in
            make.right.equalTo(-12)
            make.top.equalTo(32)
            make.width.height.equalTo(20)
        }
        
        addSubview(coverView)
        coverView.snp.makeConstraints { make in
            make.left.top.bottom.equalTo(0)
            make.right.equalTo(-40)
        }
    }
    
    let iconImageView = UIImageView().then{
        $0.layer.cornerRadius = 4
        $0.clipsToBounds = true
        $0.contentMode = .scaleAspectFill
        $0.backgroundColor = .clear
        $0.image = R.image.activityListicon()
    }
    
    let nameLabel = UILabel().then{
        $0.font = .xSemibold(14)
        $0.textColor = .adapterColor("#000000")
    }
    
    let authorLabel = UILabel().then{
        $0.font = .xRegular(11)
        $0.textColor = .adapterColor("#7A7A7A")
    }
    
    let publishLabel = UILabel().then{
        $0.font = .xRegular(11)
        $0.textColor = .adapterColor("#7A7A7A")
    }
    
    let deleteImageView = UIImageView().then {
        $0.image = R.image.publish_delete()
    }
    // 添加一个coverview用于点击事件响应
    let coverView = UIView().then {
        $0.backgroundColor = .clear
    }
}

