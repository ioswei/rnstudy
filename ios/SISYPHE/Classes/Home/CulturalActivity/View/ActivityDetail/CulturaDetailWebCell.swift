//
//  CulturaDetailWebCell.swift
//  SISYPHE
//
//  Created by Link on 2021/9/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import class HandyJSON.JSONDeserializer
import class RxSwift.Observable
import SiSYPHEBase
import class SiSYPHEBase.DebugLogTool
import struct SiSYPHEUIKit.SpacingMacro
import UIKit
import WebKit
import SiSYPHEUIKit

class CulturaDetailWebCell: BaseCell {
    enum ActionType {
        case close
        case open
    }
    
    var url: String? {
        didSet {
            webVC.url = url
        }
    }
    
    var cellHeight: CGFloat = 0
    
    var refresh: ((ActionType) -> Void)?
    
    lazy var photoBrowserAnimator: PhotoBrowserAnimator = PhotoBrowserAnimator()
    
    var webVC = SIWebviewToolVC()
    
    var viewModel = ArticleViewModel()
    var lifeModel = LifeViewModel()
    
    var webView: WKWebView {
        return webVC.toolsWebView
    }
    
    lazy var groupView: UIView = {
        let groupView = UIView()
        groupView.backgroundColor = .white
        groupView.layer.cornerRadius = 4
        groupView.clipsToBounds = true
        return groupView
    }()
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.text = "活动详情"
        label.font = .sBold16
        label.textColor = .color_text_icon_black_1
        return label
    }()
    
    // MARK: - sys func
    
    override func didMoveToSuperview() {
        super.didMoveToSuperview()
        if let superVC = self.viewContainingController() {
            superVC.addChild(webVC)
            groupView.addSubview(webVC.view)
            webVC.view.snp.makeConstraints { make in
                make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_s)
                make.left.bottom.right.equalToSuperview()
            }
        }
    }
    
    // MARK: - viewLayout
    
    override func mounted() {
        backgroundColor = .color_background_gray_1
        selectionStyle = .none
        webVC.originPage = "文化活动详情页"
        webVC.addScriptMessages()
        webVC.delegate = self
        webVC.toolsWebView.scrollView.isScrollEnabled = false
        webVC.toolsWebView.scrollView.bounces = false
    }
    
    override func viewLayout() {
        contentView.addSubview(groupView)
        groupView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }
        
        groupView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
        }
    }
    
    override func bind() {
        // 文创商品SKU
        self.lifeModel.lifeSpuMainRelay.asObservable().bind { [weak self] lifeModel in
            guard lifeModel.appShowName != nil else { return }
            if lifeModel.spuStatus == 1 || lifeModel.spuStatus == 3 {
                SIToast.makeToast("商品已下架", .failure)
                return
            }
            let snapshotModel = SKUInfoModel()
            snapshotModel.spuName = lifeModel.appShowName ?? ""
            snapshotModel.imgUrl = lifeModel.appImgUrl ?? ""
            snapshotModel.salePrice = "\(lifeModel.salePrice)"
            snapshotModel.authorName = lifeModel.authorDisplayText
            snapshotModel.pressName = lifeModel.pressDisplayText
            snapshotModel.spuType = lifeModel.spuType
            SKUSheet.show(spuCode: lifeModel.spuCode,
                          usageChannel: .CART,
                          snapshotModel: snapshotModel)
            //            SKUComponent.show(from: self.si.getCurrentVC()!, lifeModel: lifeModel, actionStyle: .cart)
        }.disposed(by: rx.disposeBag)
    }
}

extension CulturaDetailWebCell: SIWebviewToolLoadDelegate {
    func webviewPageHeight(_ height: CGFloat) {
        if height == cellHeight {
            return
        }
        let actionType = height > cellHeight ? ActionType.open : ActionType.close
        if height > 0 {
            cellHeight = max(height, webView.scrollView.contentSize.height) + SpacingMacro.spacing_s * 3 + 22
        } else {
            cellHeight = 0
        }
        refresh?(actionType)
    }
}
