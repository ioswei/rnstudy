//
//  IntegralGoodsDetailVC.swift
//  SISYPHE
//
//  Created by Link on 2021/10/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import func SiSYPHEBase.QSafeHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen
import var SiSYPHEBase.QHeightBottom
import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import Kingfisher
import SiSYPHEUIKit

class IntegralGoodsDetailVC: SBaseViewController {
    
    var goodsModel: IntegralGoodsModel?
    // 图片高度数组
    var imageHeightArr = [CGFloat]()
    
    lazy var tableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.tableHeaderView = tableHeaderView
        tableView.register(cellWithClass: IntegralGoodsDetailCell.self)
        tableView.register(cellWithClass: IntegralGoodsImagesCell.self)
        tableView.register(cellWithClass: IntegralGoodsBlankCell.self)
        tableView.accessibilityValue = kContentListValue
        tableView.empty_verticalOffset = -40
    }
    lazy var tableHeaderView = InteralGoodsDetailHeaderView(
        frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QWidthScreen + 116)
    )
    lazy var topView = IntegralGoodsDetailTopView().then { view in
        view.backBlock = { [weak self] in
            self?.leftAction()
        }
    }
    
    ///底部
    lazy var bottomView = UIView().then { view in
        view.backgroundColor = .white
        view.addSubviews([cartButton, exchangeButton, changeRuleLabel])
        cartButton.snp.makeConstraints { make in
            make.centerY.equalTo(exchangeButton).offset(1.sfit)
            make.width.equalTo(68.sfit)
            make.height.equalTo(48.sfit)
        }
        
        exchangeButton.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(68.sfit)
            make.trailing.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.height.equalTo(48.sfit)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_m - QHeightBottom - UIFont.font_body_03_400().slineHeight)
        }
        
        changeRuleLabel.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(UIFont.font_body_03_400().slineHeight)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_xs - QHeightBottom)
        }
        
    }
    
    ///加入兑换按钮
    lazy var exchangeButton = SIBoxButton(type: .solid, size: .L, block: true).then { button in
        button.setTitle("加入兑换袋", .normal)
        button.addTarget(self, action: #selector(exchangeClick), for: .touchUpInside)
        button.isUserInteractionEnabled = false
        button.loading()
    }
    
    ///兑换袋按钮
    lazy var cartButton = NoHighlightButton(type: .custom).then { button in
        button.setTitle("兑换袋", for: .normal)
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.titleLabel?.font = .font_label_03_400()
        button.setImage(SIKitIcon(.mall_bag), for: .normal)
        button.addTarget(self, action: #selector(openCreditsExchange), for: .touchUpInside)
        button.si.setEnlargeEdge(top: 20, bottom: 20, left: 0, right: 0)
        button.addSubview(badgeView)
        badgeView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(-6.sfit)
            make.right.equalToSuperview().inset(12.sfit)
        }
    }
    
    ///兑换规则
    lazy var changeRuleLabel = UILabel().then { label in
        label.text = ""
        label.textColor = .color_text_icon_black_2
        label.font = .font_body_03_400()
        label.textAlignment = .center
    }
    
    ///数量
    lazy var badgeView = SIBadgeView(type: .num)
    
    let skeletonView = IntegralGoodsDetailSkeletonView()
    
    let viewModel = IntegralMallViewModel()
    
    ///兑换袋model
    let creditsModel = SICEViewModel()
    
    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        cartButton.si.imagePosition(at: .top, space: SpacingMacro.spacing_xxs)
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        SICEViewModel.share.fetchScreditsExchangeAllCount()
        ///需要刷新限制条件描述
        guard let model = self.goodsModel else { return }
        self.viewModel.fetchGoodsDetail(model)
        
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .white
        view.addSubviews([tableView, topView, bottomView])
        // 设置UI
        bottomView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
        }
        
        topView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(NavBarHeight)
        }
        
        tableView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.bottom.equalTo(bottomView.snp.top)
        }
        
        view.bringSubviewToFront(topView)
        view.insertSubview(skeletonView, belowSubview: topView)
        skeletonView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        // 数据绑定
        bind()
    }
    
    func bind() {
        ///兑换袋数量
        SICEViewModel.share.goodsCount.asDriver().skip(1).drive(onNext: { [weak self] num in
            guard let self = self else { return }
            self.badgeView.updateText("\(num)")
            self.badgeView.isHidden = num == 0
            SILoading.dismiss(.window)
        }).disposed(by: rx.disposeBag)
        SICEViewModel.share.fetchScreditsExchangeAllCount()
        
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .next(let sender):
                guard var viewControllers = self.navigationController?.viewControllers, let orderCode = sender as? String else {
                    return
                }
                viewControllers.removeLast()
                let successVC = SIIntegralExchangeResultsVC()
                successVC.entranceType = PayEntranceType.integral
                successVC.orderCode = orderCode
                viewControllers.append(successVC)
                self.navigationController?.setViewControllers(viewControllers, animated: true)
            case .refresh(let sender):
                if self.tableView.tableHeaderView == nil {
                    self.tableView.tableHeaderView = self.tableHeaderView
                }
                self.bottomView.isHidden = false
                self.skeletonView.isHidden = true
                guard let model = sender as? IntegralGoodsModel else { return }
                self.goodsModel = model
                self.calculateIconHeight()
                //                self.setup()
                self.exchangeButton.isUserInteractionEnabled = true
            case .failed:
                self.skeletonView.isHidden = true
                self.tableView.tableHeaderView = nil
                self.bottomView.isHidden = true
                //                self.goodsModel?.detailDTOs?.removeAll()
                self.tableView.si.reloadDataWithStyle()
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        guard let model = self.goodsModel else { return }
        self.viewModel.fetchGoodsDetail(model)
    }
    
    // 计算图片高度
    private func calculateIconHeight() {
        if let model = self.goodsModel {
            let group = DispatchGroup() //用一个组，当多个图片下载完成后，再回调
            for urlStr in model.productDetailImages {
                if let url = URL(string: urlStr) {
                    group.enter()
                    KingfisherManager.shared.retrieveImage(with: url) { result in
                        switch result {
                        case .success(let imageResult):
                            if imageResult.image.size.width > QWidthScreen - 32 {
                                let h = imageResult.image.size.height / (imageResult.image.size.width / (QWidthScreen - 32))
                                self.imageHeightArr.append(h)
                            } else if imageResult.image.size.width < QWidthScreen - 32 {
                                let h = (QWidthScreen - 32) * imageResult.image.size.height / imageResult.image.size.width
                                self.imageHeightArr.append(h)
                            } else {
                                self.imageHeightArr.append(imageResult.image.size.height)
                            }
                        default:
                            break
                        }
                        group.leave()
                    }
                }
            }
            // 完成请求回调
            group.notify(queue: DispatchQueue.main, execute: {
                self.setup()
            })
        }
    }
    
    /// 点击兑换功能
    @objc func exchangeClick() {
        
        if self.goodsModel?.isCouponProduct == true { // 券商品
            guard let model = self.goodsModel, let stateInfo = model.stateInfoDTO else { return }
            if stateInfo.display.description.isEmpty {
                if (stateInfo.needValue.double() ?? 0) >
                    (IntegralStatisticsModel.instance.validAmount.double() ?? 0)  {
                    self.view.si.makeToast("您的可用积分不足", .failure)
                    return
                }
                let needValue = stateInfo.needValue
                let integral = needValue.contains(".") ?
                String(format: "是否消耗%.2f积分兑换此商品", needValue.double() ?? 0) :
                "是否消耗\(needValue)积分兑换此商品"
                
                ///二次确认
                let alert = SIDialog(title: "确认兑换", content: integral)
                let comfirmAction = SiDialogAction(title: "确定", style: .confirm) { [weak self] in
                    guard let self = self, let model = self.goodsModel else { return }
                    // 兑换虚拟商品
                    self.viewModel.exchangeGoods(model)
                }
                let cancleAction = SiDialogAction(title: "取消", style: .cancle) {
//                    self.view.si.makeToast("点击取消")
                }
                alert.alertActions = [cancleAction,comfirmAction]
                alert.showAlert()
                
            } else {
                QToast(message: stateInfo.display.description)
            }
        } else { // 实物商品
            guard let model = self.goodsModel, let stateInfo = model.stateInfoDTO else { return }
            if stateInfo.isSellOut == true { // 已抢光
                self.view.si.makeToast("暂无库存", .failure)
                return
            }
            
            if stateInfo.shelfStatus == .DOWN { // 已下架
                return
            }
            
            if (stateInfo.needValue.double() ?? 0) > (IntegralStatisticsModel.instance.validAmount.double() ?? 0)  {
                self.view.si.makeToast("您的可用积分不足", .failure)
                return
            }
            
            SILoading.loading(.white, .window)
            creditsModel.fetchAddIntegralProduct(productCode: model.productCode, productName: model.productName, productType: model.productType, ruleId: stateInfo.ruleId)
            
        }
    }
    
    func setup() {
        guard let model = self.goodsModel, let stateInfo = model.stateInfoDTO else { return }
        
        self.tableHeaderView.goodsModel = model
        let nameHeight = model.productName.si.size(
            for: .font_label_01_500(),
            size: CGSize(width: QWidthScreen - (SpacingMacro.spacing_xxl), height: .greatestFiniteMagnitude)
        ).height
        let height = max(80.sfit, nameHeight + 56.sfit)
        self.tableHeaderView.titleContentView.snp.updateConstraints { make in
            make.height.equalTo(height)
        }
        self.tableHeaderView.frame = CGRect(
            x: 0, y: 0, width: QWidthScreen, height: QWidthScreen + height + 46.sfit
        )
        self.tableView.si.reloadDataWithStyle()
        
        ///是否为券商品 ---  true：是卷商品  false：不是卷商品
        if model.isCouponProduct {
            if stateInfo.display.title.isEmpty {
                exchangeButton.setTitle("立即兑换", .normal)
            } else {
                exchangeButton.setTitle(stateInfo.display.title, .normal)
            }
            cartButton.isHidden = true
            exchangeButton.snp.updateConstraints { make in
                make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            }
        } else {
            if stateInfo.display.title.isEmpty {
                exchangeButton.setTitle("加入兑换袋", .normal)
            } else {
                exchangeButton.setTitle(stateInfo.display.title, .normal)
            }
            cartButton.isHidden = false
            exchangeButton.snp.updateConstraints { make in
                make.left.equalToSuperview().offset(68.sfit)
            }
        }
        changeRuleLabel.text = model.tooltipMsg
        exchangeButton.isEnabled = stateInfo.display.title.isEmpty
        
        if model.tooltipMsg.isEmpty {
            exchangeButton.snp.updateConstraints { make in
                make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_xs - QHeightBottom)
            }
        }
    }
    
    //打开兑换袋
    @objc func openCreditsExchange() {
        let actionView = SICExchangeActionSheetView()
        actionView.totalCount = SICEViewModel.share.goodsCount.value
        actionView.show()
    }
}

extension IntegralGoodsDetailVC: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        if self.goodsModel?.productDetailImages.count ?? 0 > 0 && self.goodsModel?.desc.count ?? 0 > 0 {
            return 2
        }
        return 1
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if self.goodsModel?.productDetailImages.count ?? 0 > 0 && self.goodsModel?.desc.count ?? 0 > 0 {
            if section == 0 {
                return 1
            } else {
                return self.goodsModel?.productDetailImages.count ?? 0
            }
        } else if self.goodsModel?.productDetailImages.count ?? 0 > 0 && self.goodsModel?.desc.count == 0 {
            return self.goodsModel?.productDetailImages.count ?? 0
        } else {
            return 1
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if self.goodsModel?.productDetailImages.count ?? 0 > 0 && self.goodsModel?.desc.count ?? 0 > 0 {
            //            return indexPath.section == 0 ? UITableView.automaticDimension : imageHeightArr[indexPath.row]
            return indexPath.section == 0 ? UITableView.automaticDimension : (imageHeightArr.count > 0 ? imageHeightArr[indexPath.row] : 0.01)
        } else if self.goodsModel?.productDetailImages.count ?? 0 > 0 && self.goodsModel?.desc.count == 0 {
            //            return imageHeightArr[indexPath.row]
            return imageHeightArr.count > 0 ? imageHeightArr[indexPath.row] : 0.01
        } else if self.goodsModel?.productDetailImages.count == 0 && self.goodsModel?.desc.count ?? 0 > 0 {
            return UITableView.automaticDimension
        } else {
            return 200
        }
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return UIView()
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return SpacingMacro.spacing_s
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            if self.goodsModel?.productDetailImages.count == 0 && self.goodsModel?.desc.count == 0 {
                let cell = tableView.dequeueReusableCell(withClass: IntegralGoodsBlankCell.self)
                return cell
            } else if self.goodsModel?.productDetailImages.count ?? 0 > 0 && self.goodsModel?.desc.count == 0 {
                let cell = tableView.dequeueReusableCell(withClass: IntegralGoodsImagesCell.self)
                if let model = self.goodsModel {
                    cell.config(model.productDetailImages[indexPath.row])
                }
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: IntegralGoodsDetailCell.self)
                if let model = self.goodsModel {
                    cell.config(model)
                }
                return cell
            }
        } else {
            let cell = tableView.dequeueReusableCell(withClass: IntegralGoodsImagesCell.self)
            if let model = self.goodsModel {
                cell.config(model.productDetailImages[indexPath.row])
            }
            return cell
        }
    }
}

extension IntegralGoodsDetailVC {
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        topView.tableOffSetY = scrollView.contentOffset.y
    }
}

