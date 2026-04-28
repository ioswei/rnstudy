//
//  ReadDynamicPublishPhotoView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/3/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import UIKit
import class RxRelay.BehaviorRelay
import class RxSwift.MainScheduler
import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible

import Foundation
import Lantern

/// 发布阅读状态-选择图片View
class ReadDynamicPublishPhotoView: UIView {
    let photoObservable = BehaviorRelay<UIImage?>(value: nil)
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        setupUI()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func bind() {
        // 监听图片变化
        photoObservable.subscribe(on: MainScheduler.instance).subscribe(onNext: { [weak self] image in
            self?.photoImageView.image = image ?? R.image.read_dynamic_publish_add()
            self?.deleteBtn.isHidden = image == nil
        }).disposed(by: self.rx.disposeBag)
        
        // 点击图片
        photoImageView.rx.tap().subscribe(onNext: { [weak self] _ in
            if let image = self?.photoObservable.value {
                // 图片存在，去预览
                let lantern = Lantern()
                lantern.numberOfItems = { 1 }
                lantern.reloadCellAtIndex = { context in
                    let lanternCell = context.cell as? LanternImageCell
                    lanternCell?.imageView.image = image
                }
                lantern.show()
            } else {
                // 图片不存在，去选择图片
                self?.photoSheet.show()
            }
        }).disposed(by: self.rx.disposeBag)
        
        // 点击删除按钮
        deleteBtn.rx.tap().subscribe(onNext: { [weak self] _ in
            let alertController = CommonAlertView(title: "要删除这张照片吗？",
                                                  message: nil)
            let cancelAction = CommonAlertAction(title: "取消", type: .cancel)
            let confirmAction = CommonAlertAction(title: "删除", handler: {
                self?.photoObservable.accept(nil)
            })
            alertController.actions = [cancelAction, confirmAction]
            alertController.show()
        }).disposed(by: self.rx.disposeBag)
    }
    
    
    private func setupUI() {
        addSubview(photoImageView)
        photoImageView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(16)
            make.width.height.equalTo(110)
        }
        
        addSubview(deleteBtn)
        deleteBtn.snp.makeConstraints { make in
            make.top.equalTo(20)
            make.left.equalTo(102)
            make.width.height.equalTo(20)
        }
    }
    
    private let photoImageView = UIImageView().then{
        $0.layer.cornerRadius = 4
        $0.clipsToBounds = true
        $0.contentMode = .scaleAspectFill
    }
    
    private let deleteBtn = UIButton().then {
        $0.backgroundColor = .clear
        $0.setImage(R.image.read_dynamic_publish_delete(), for: .normal)
    }
    
    lazy private var photoSheet = QAvatarView().then{
        $0.resultClosure = { [weak self] images in
            self?.photoObservable.accept(images.first)
        }
    }
}
