//
//  CartStockAmountTipsView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/1/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit


private var _coverKey = "alertCoverKey"
private var _constraintsClosureKey = "constraintsClosureKey"
protocol AlertSystemAnimationProtocol {
    func present()
    func dismiss()
    func constrains(_ closure: @escaping (ConstraintMaker) -> Void)
}

extension AlertSystemAnimationProtocol where Self: UIView {
    
    private var _alertCover: UIView {
        set {
            objc_setAssociatedObject(self, &_coverKey, newValue, .OBJC_ASSOCIATION_RETAIN_NONATOMIC)
        }
        get {
            return ((objc_getAssociatedObject(self, &_coverKey) as? UIView) ?? UIView())
        }
    }
    
    private var _constrainsClosure: ((ConstraintMaker) -> Void)? {
        set {
            objc_setAssociatedObject(self, &_constraintsClosureKey, newValue, .OBJC_ASSOCIATION_RETAIN_NONATOMIC)
        }
        get {
            guard let closure = objc_getAssociatedObject(self, &_constraintsClosureKey) as? ((ConstraintMaker) -> Void) else {
                return nil
            }
            return closure
        }
    }
    
    func constrains(_ closure: @escaping (ConstraintMaker) -> Void) {
        _constrainsClosure = closure
    }
    
    func present() {
        let cover = UIView()
        cover.frame = UIScreen.main.bounds
        cover.backgroundColor = UIColor.black.withAlphaComponent(0.25)
        cover.addSubview(self)
        
        if let constraintsClosure = _constrainsClosure {
            self.snp.makeConstraints(constraintsClosure)
        } else {
            self.snp.makeConstraints { make in
                make.center.equalToSuperview()
                //UI要求 宽度固定270
                let padding = (QWidthScreen - 270)/2.0
                make.height.equalTo((QWidthScreen-padding*2)*412/270)
                make.left.equalTo(padding)
                make.right.equalTo(-padding)
            }
        }
        cover.alpha = 0
        self.alpha = 0.5
        guard let window = QMainWindow else { return }
        window.addSubview(cover)
        cover.layoutIfNeeded()
        
        self.transform = CGAffineTransform(scaleX: 1.1, y: 1.1)
        UIView.animate(withDuration: 0.2, delay: 0, options: .curveEaseInOut) {
            cover.alpha = 1
            self.alpha = 1
            self.transform = CGAffineTransform.identity
        }
        _alertCover = cover
    }
    
    func dismiss() {
        UIView.animate(withDuration: 0.2, delay: 0, options: .curveEaseInOut) {
            self._alertCover.alpha = 0
        } completion: { isCompleted in
            if isCompleted {
                self.removeFromSuperview()
                self._alertCover.removeFromSuperview()
            }
        }
    }
}


class CartStockAmountTipsView: UIView, AlertSystemAnimationProtocol {
    lazy var lineView = UIView().then { (view) in
        view.backgroundColor = .xF0F0F0
    }
    
    lazy var closeButton = QButton().then { (button) in
        button.setTitle("我知道了", for: .normal)
        button.contentVerticalAlignment = .center
        button.contentHorizontalAlignment = .center
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(UIColor(hex: 0x046626)!, for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var tableView: UITableView = {
        let tableView = UITableView(frame: CGRect.zero, style: .grouped)
        tableView.register(cellWithClass: CartStockAmountTpisCell.self)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.si.tableViewDefault(true)
        tableView.separatorStyle = .none
        tableView.backgroundColor = .white
        return tableView
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var purchasingAmountGoods: [ConfirmOrderPurchasingGoodsListModel] = [ConfirmOrderPurchasingGoodsListModel]() {
        didSet {
            self.tableView.reloadData()
        }
    }
    
    var stockAmountGoods: [ConfirmOrderPurchasingGoodsListModel] = [ConfirmOrderPurchasingGoodsListModel]() {
        didSet {
            self.tableView.reloadData()
        }
    }
    
    func viewLayout() {
        self.backgroundColor = .white
        self.si.viewRadius(12)
        self.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(16)
            make.bottom.equalTo(-42)
        }
        
        self.addSubview(self.closeButton)
        self.closeButton.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(42)
        }
        
        self.addSubview(self.lineView)
        self.lineView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.closeButton.snp.top)
            make.height.equalTo(0.5)
        }
    }
}


extension CartStockAmountTipsView: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return self.purchasingAmountGoods.count
        }
        return self.stockAmountGoods.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: CartStockAmountTpisCell.self, for: indexPath)
        if indexPath.section == 0 {
            let cartSku = self.purchasingAmountGoods[indexPath.row]
            cell.config(cartSku)
        } else {
            let cartSku = self.stockAmountGoods[indexPath.row]
            cell.config(cartSku)
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            if self.purchasingAmountGoods.count > 0 {
                return 48.0
            }
        } else {
            if self.stockAmountGoods.count > 0 {
                return 48.0
            }
        }
        return 0.01
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let headerView = CartStockAmountTpisHeaderView()
        headerView.section = section
        return headerView
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return nil
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 0.01
    }
}

class CartStockAmountTpisCell: UITableViewCell {
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        
        self.contentView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.height.equalTo(61.fit)
            make.width.equalTo(40.fit)
            make.top.equalToSuperview()
            make.bottom.equalTo(-12)
        }
        
        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.coverImageView.snp.top)
            maker.left.equalTo(coverImageView.snp.right).offset(8)
            maker.right.equalTo(-16)
        }
        
        self.contentView.addSubview(specsLabel)
        self.specsLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.left)
            make.top.equalTo(titleLabel.snp.bottom).offset(6)
            make.height.equalTo(22)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(_ sku: ConfirmOrderPurchasingGoodsListModel) {
        if sku.spuType == 1 || sku.spuType == 4{
            self.coverImageView.exp_loadImagePath(path: sku.imgUrl, placeholder: R.image.store_goods_pld(), true)
        } else {
            self.coverImageView.exp_loadImagePath(path: sku.imgUrl)
        }
        self.titleLabel.text = sku.appShowName
        self.titleLabel.si.lineHeight(17, .justified, lineBreakMode: .byTruncatingTail)
        self.specsLabel.text = "  " + sku.aggregateName + "  "
        self.specsLabel.si.lineHeight(22, .justified, lineBreakMode: .byTruncatingTail)
        self.specsLabel.isHidden = sku.aggregateName.isEmpty
        self.advanceBuyLabel.isHidden = sku.advanceSale == 0
    }
    
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        shadowBaseView.addSubview(self.advanceBuyLabel)
    }
    
    lazy var titleLabel = UILabel().then { (maker) in
        maker.textColor = .xBlack(0.9)
        maker.font = .sBold(12)
        maker.numberOfLines = 1
        maker.text = "我是这本书的名字我有一点我是这本书的名字我有一点"
        maker.si.lineHeight(17, .justified, lineBreakMode: .byTruncatingTail)
        maker.lineBreakMode = .byTruncatingTail
    }
    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
    
    // 规格label
    lazy var specsLabel = UILabel().then { (maker) in
        maker.textColor = .x7A7A7A
        maker.font = .xLight(10)
        maker.numberOfLines = 1
        maker.text = "规格名称"
        maker.textAlignment = .center
        maker.backgroundColor = .xF0F0F0
        maker.layer.cornerRadius = 2
        maker.layer.masksToBounds = true
        maker.si.lineHeight(22, .justified, lineBreakMode: .byTruncatingTail)
        maker.lineBreakMode = .byTruncatingTail
    }
}


//头部
class CartStockAmountTpisHeaderView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var section: Int = 0 {
        didSet {
            if self.section == 0 {
                self.tipLabel.setTitle("以下商品加购数超限购数量，请重新选择:", for: .normal)
            } else {
                self.tipLabel.setTitle("以下商品加购数超库存数量，请重新选择:", for: .normal)
            }
        }
    }
    
    func viewLayout() {
        self.clipsToBounds = true
        self.addSubview(self.tipLabel)
        self.tipLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(0)
            make.height.equalTo(36)
            make.right.equalTo(-16)
        }
    }
    
    lazy var tipLabel = UIButton().then { (label) in
        label.setTitle("以下商品加购数超库存数量，请重新选择:", for: .normal)
        label.isUserInteractionEnabled = false
        label.setTitleColor(UIColor(hex: 0xD6333A)!, for: .normal)
        label.titleLabel?.font = .xLight(12)
        label.contentVerticalAlignment = .center
        label.contentHorizontalAlignment = .center
        label.backgroundColor = UIColor(hex: 0xFFEFEF)!
        label.layer.borderColor = UIColor(hex: 0xD6333A)!.cgColor
        label.layer.borderWidth = 0.5
        label.si.viewRadius(2)
    }
}
