//
//  SKUComponent.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/9.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.

import protocol SiSYPHEBase.BaseCellDelegate
import func SiSYPHEBase.QSafeHeightBottom
import let SiSYPHEBase.QHeightZero
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import Differentiator
import IQKeyboardManagerSwift
import RxDataSources
import RxKeyboard
import SnapKit
import UIKit

import SiSYPHEUIKit

/**
 # 图书spu，无组合：
 不显示
 
 # 图书spu，有组合组合：
 选中spu：显示商品spu名称，【已选：商品spu名称】
 选中组合：显示组合名称，【已选：组合名称】
 
 # 文创spu-无销售属性，无组合：
 不显示
 
 # 文创spu-无销售属性，有组合：
 选中spu：显示商品spu名称，【已选：商品spu名称】
 选中组合：显示组合名称，【已选：组合名称】
 
 # 文创spu-有销售属性：
 选中规格：显示销售属性值，格式：【已选：属性1 属性2 属性3】
 未选中规格：显示，请选择规格，格式：【已选：请选择规格】
 
 # 聚合：
 选中某个sku：显示聚合规格展示名称，格式：【已选：xxxxx】
 未选中某个sku：显示，请选择规格，格式：【已选：请选择规格】
 
 # 组合：
 选中组合：显示组合名称
 */
class SKUComponent: SKUComponentBaseView {
    
    enum SKUPageChannel: String {
        /// 商品详情
        case goodsDetail
        /// h5商品详情
        case h5goodsDetail
        /// 重磅立即购买，埋点需要单独加一个枚举
        case h5blockbuster
        /// 其他(列表相关)
        case other
        /// 新人专区
        case newUser
    }
    
    enum ActionStyle {
        /// 购物车修改sku
        case modify
        /// 文章一键购买修改sku
        case articleModify
        /// 选择规格
        case select
        /// 立即购买
        case buy
        /// 加入购物车
        case cart
        /// 营销活动详情加入购物车
        case activityPageToCart
        /// (列表加入购物车弹窗出现预售sku) 预售进入商品详情
        case advanceGoodsDetail
        /// 兑换
        case exchange
    }
    
    enum SKUComponentSectionType: String {
        case gift = "好友赠送"
        case sku = "规格选择"
        case skuGoodsGroup = "优惠组合"
        case skuCounter = "数量选择"
        case activity = "活动"
    }
    
    /// 当前是否为 规格选择弹窗->1.9.1版本，增加立即购买逻辑，为减少旧逻辑修改，.select替换为.buy走流程
    private var isSelect: Bool = false {
        didSet {
            kConfirmText = isSelect ? "立即购买" : "确 定"
        }
    }
    
    lazy var selectedProperties = Array(repeating: "", count: self.lifeModel.skuPrimaryProperty.count)
    lazy var updateSelectedProperties = Array(repeating: "", count: self.lifeModel.skuPrimaryProperty.count)
    var updateSelectedSku: LifeSkuModel?
    
    /// 选中的sku
    var selectedSku: LifeSkuModel?
    /// 选中的组合商品
    var selectedCombSku: GroupGoodsModel?
    
    lazy var comboPreSelectedProperties = Array(repeating: "", count: self.lifeModel.skuPrimaryProperty.count)
    
    var goodsCombCell = SKUGoodsGroupCell()
    
    var tempGoodsGroupList: [GroupGoodsModel]? { // 商品组信息
        didSet {
            if let tempGoodsGroupList = tempGoodsGroupList {
                goodsCombCell.groupGoodsList = tempGoodsGroupList
            }
        }
    }
    
    // 是否选择商品组合
    var isChoseComb = false
    
    // 重磅详情页id
    var blockbusterID = ""
    
    var saveActionStyle = ActionStyle.cart
    var actionStyle = ActionStyle.cart
    
    ///单品
    var selectedSingleActivity: ProductActivityModel? {
        didSet{
            selectedSingleActivity?.giftStatus = selectedSingleGiftModels?.count ?? 0 > 0 ? 1 : 0
        }
    }
    
    var selectedActivity: ProductActivityModel? {
        didSet{
            //            if selectedActivity == oldValue {
            //                return
            //            }
            //            getCalcActivePrice()
        }
    }
    
    var giftServiceCell = SKUGiftServiceCell()
    
    var stock = 1 {
        didSet {
            if stock != oldValue {
                let indexPath = IndexPath(item: 0, section: lifeModel.skuPrimaryProperty.count + 2)
                if let counterCell = collectionView.cellForItem(at: indexPath) as? SKUCounterCell {
                    counterCell.counter.maxNumber = min(999, max(0, stock))
                }
            }
        }
    }
    
    /// 外部传入的当前弹窗选购数量
    var amount = 1 {
        didSet {
            if self.amount != oldValue {
                self.updateAmount()
            }
        }
    }
    
    weak var parent: UIViewController?
    var selectionUpdated: ((SKUUpdateModel) -> Void)?
    var updatedMainInfo: ((SKUUpdateModel) -> Void)?
    var amountUpdated: ((Int) -> Void)?
    var skuUpdated: ((LifeSkuModel, Int) -> Void)?
    var activityPageCode: String?
    let viewModel = SKUComponentViewModel()
    let lifeViewModel = LifeViewModel()
    var selectedGiftModels: [CartAddModel]?
    var userCancelAll: Int = 0
    
    /// 单品满赠 - 商品
    var selectedSingleGiftModels: [CartAddModel]?
    var userCancelSingleAll: Int = 0
    
    var isUserActivityChoose = false // 用户是否已选择活动
    var skuPageChannel: SKUPageChannel = .other
    lazy var activityModel = GoodsActivityModel()
    
    var sectionModel: [SectionModel<SKUComponentSectionType, Any>] {
        var array: [SectionModel<SKUComponentSectionType, Any>] = [SectionModel<SKUComponentSectionType, Any>]()
        array.append(SectionModel(model: SKUComponentSectionType.gift, items: [""]))
        
        let skuList = lifeModel.skuPrimaryProperty.map({ model -> SectionModel<SKUComponentSectionType, Any> in
            return SectionModel(model: SKUComponentSectionType.sku, items: model.propertyValues)
        })
        
        array.append(contentsOf: skuList)
        array.append(SectionModel(model: SKUComponentSectionType.skuGoodsGroup, items: [""]))
        array.append(SectionModel(model: SKUComponentSectionType.skuCounter, items: [""]))
        if actionStyle == .buy || actionStyle == .select {
            //TODO: 增加单品赠送的显示判断
            
            if let singleModel = self.selectedSingleActivity {
                giftView.setupGiftModel(singleModel)
                self.updateGift(show: true)
            } else {
                self.updateGift(show: false)
            }
            
            if let sku = selectedSku, isChoseComb == false {
                if let activities = sku.goodsActivityDTOS, !activities.isEmpty {
                    array.append(SectionModel(model: SKUComponentSectionType.activity, items: [""]))
                } else {
                    array.append(SectionModel(model: SKUComponentSectionType.activity, items: []))
                    
                }
            } else if let combSku = selectedCombSku, isChoseComb == true {
                if let activities = combSku.goodsActivityDTOS, !activities.isEmpty {
                    array.append(SectionModel(model: SKUComponentSectionType.activity, items: [""]))
                } else {
                    array.append(SectionModel(model: SKUComponentSectionType.activity, items: []))
                    
                }
            } else {
                if let activities = lifeModel.goodsActivityDTOS, !activities.isEmpty {
                    array.append(SectionModel(model: SKUComponentSectionType.activity, items: [""]))
                } else {
                    array.append(SectionModel(model: SKUComponentSectionType.activity, items: []))
                }
            }
        } else {
            updateGift(show: false)
            array.append(SectionModel(model: SKUComponentSectionType.activity, items: []))
        }
        return array
    }
    
    // MARK: - Init
    
    convenience init(from viewController: UIViewController?,
                     lifeModel: LifeModel,
                     amount: Int = 1,
                     selectedSkuCode: String? = nil,
                     selectedSku: LifeSkuModel? = nil,
                     selectionUpdated: ((SKUUpdateModel) -> Void)? = nil,
                     amountUpdated: ((Int) -> Void)? = nil,
                     skuUpdated: ((LifeSkuModel, Int) -> Void)? = nil,
                     popActionStyle: ActionStyle? = nil) {
        self.init(frame: .zero)
        if let viewController = viewController {
            parent = viewController
        } else {
            parent = self.si.getCurrentVC()
        }
        self.lifeModel = lifeModel
        if let popActionStyle = popActionStyle {
            // 是否为选择规格
            isSelect = popActionStyle == .select
            actionStyle = isSelect ? .buy : popActionStyle
            if popActionStyle == .modify || popActionStyle == .articleModify {
                stock = amount
            }
        }
        self.amount = amount
        self.selectionUpdated = selectionUpdated
        self.amountUpdated = amountUpdated
        self.skuUpdated = skuUpdated
        self.selectedSku = SKUComponent.confirmSelectedSku(lifeModel: lifeModel,
                                                           selectedSku: selectedSku,
                                                           selectedSkuCode: selectedSkuCode)
        self.layoutUI()
        if lifeModel.spuType == 1 || lifeModel.spuType == 4 {
            coverImageView.snp.updateConstraints { maker in
                maker.size.equalTo(CGSize(width: 90, height: 135))
            }
        } else {
            coverImageView.snp.updateConstraints { maker in
                maker.size.equalTo(CGSize(width: 135, height: 135))
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        collectionView.dataSource = self
        collectionView.delegate = self
        titleLabel.isHidden = true
        bind()
        QNotification.addObserver(self, selector: #selector(baseLoginSucessDataRefresh),
                                  name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name,
                                  object: nil)
        QNotification.addObserver(self, selector: #selector(buyActionActivityExpired), name: QNotificationKey.activityExpired.name, object: nil)
    }
    
    // MARK: - Method
    
    private func bind() {
        //查询换购/满赠
        lifeViewModel.goodsActivityGiftsListVariable.skip(1).subscribe(onNext: { [weak self] giftsListModel in
            guard let self = self else { return }
            if let selectedActivity = self.selectedActivity {
                self.selectedGiftModels = ActivityGiftsVC.giftModelsConversionCartAddModels(activityCode: selectedActivity.activityCode, models: giftsListModel.gifts)
                self.resetActivity(giftStatus: ((self.selectedGiftModels?.count ?? 0) > 0).int)
            }
        }).disposed(by: rx.disposeBag)
        
        /// 查询单品满赠
        lifeViewModel.goodsSingleActivityGiftsListVariable.skip(1).subscribe(onNext: { [weak self] giftsSingleListModel in
            guard let self = self else { return }
            if let selectedActivity = self.selectedSingleActivity {
                self.selectedSingleGiftModels = ActivityGiftsVC.giftModelsConversionCartAddModels(activityCode: selectedActivity.activityCode, models: giftsSingleListModel.gifts)
                self.resetSingleActivity(giftStatus: ((self.selectedSingleGiftModels?.count ?? 0) > 0).int)
            }
        }).disposed(by: rx.disposeBag)
        
        // 提交按钮文字变换
        confirmButton.changeTitleBlock = { [weak self] str in
            guard let `self` = self else { return }
            let btTitle = str as! String
            if self.isSelect && self.confirmButton.isEnabled && btTitle != "到货提醒" {
                // 当前为规格弹出 可购买
                self.selectbuyButton.snp.remakeConstraints { maker in
                    maker.left.equalToSuperview()
                    maker.right.equalTo(self.confirmButton.snp.left)
                    maker.top.equalToSuperview()
                    maker.height.equalTo(40.sfit)
                    maker.width.equalTo(self.confirmButton)
                }
                self.selectbuyButton.si.backgroundColor(.color_background_brand_tertiary_1, for: .normal)
                self.selectbuyButton.isHidden = false
                
                self.confirmButton.snp.remakeConstraints { maker in
                    maker.left.equalTo(self.selectbuyButton.snp.right)
                    maker.right.equalToSuperview()
                    maker.top.equalToSuperview()
                    maker.height.equalTo(40.sfit)
                    maker.width.equalTo(self.selectbuyButton)
                }
            } else {
                self.selectbuyButton.isHidden = true
                
                self.selectbuyButton.snp.removeConstraints()
                
                self.confirmButton.snp.remakeConstraints { maker in
                    maker.leading.equalToSuperview()
                    maker.trailing.equalToSuperview()
                    maker.top.equalToSuperview()
                    maker.height.equalTo(40.sfit)
                }
                
            }
        }
        /// 按钮点击事件初始化
        /// 当前为规格弹出时 的 加入购物车按钮
        selectbuyButton.addTarget(self, action: #selector(confirmAction(_:)), for: .touchUpInside)
        
        let tapGes = UITapGestureRecognizer(target: self, action: #selector(imageViewClick))
        coverImageView.addGestureRecognizer(tapGes)
        
        confirmButton.addTarget(self, action: #selector(confirmAction(_:)), for: .touchUpInside)
        
        ///规格计价
        viewModel.calcPrice.skip(1).subscribe(onNext: { [weak self] price in
            guard let self = self else { return }
            if price.isEmpty {
                self.confirmButton.sku_updatePrice("")
            } else {
                self.confirmButton.sku_updatePrice("¥\(price)")
            }
        }).disposed(by: rx.disposeBag)
        
    }
    
    func show(style: ActionStyle) {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        // 判断类型
        isSelect = style == .select
        // 无属性直接加购或提示
        if (style == .cart || style == .activityPageToCart) &&
            lifeModel.skuPrimaryProperty.count <= 0 && lifeModel.isComboGoods == false {
            guard let sku = lifeModel.skus.first else { return }
            // 图书商品加入购物车  spu状态：0.正常；1.下架；2.售罄；3.已删除
            switch lifeModel.spuStatus {
            case 0:
                // 正常
                guard sku.onSale == 1 else { return QToast(message: "商品暂不支持购买") }
                if sku.advanceSale != 0 {
                    QNetworking.request(BookDetailApi.getGoodsPresale(parameters: ["spuCode": lifeModel.spuCode]).mapi) { model in
                        if model.code == .success {
                            if let tempModel = model.transform(type: PreSalesDetailModel.self) {
                                if tempModel.advanceStatus == 3 || tempModel.advanceStatus == 4 {
                                    self.lifeModel.spuAdvanceSale = 0
                                    QToast(message: "商品状态异常")
                                } else {
                                    self.lifeModel.spuAdvanceSale = 1
                                    self.lifeModel.salesDetailModel = tempModel
                                    if self.lifeModel.salesDetailModel?.viewType == .unStart ||
                                        self.lifeModel.salesDetailModel?.viewType == .startCountdown {
                                        QToast(message: "预售未开始")
                                    } else if self.lifeModel.salesDetailModel?.viewType == .soldOut {
                                        QToast(message: "商品已售罄")
                                    } else if self.lifeModel.salesDetailModel?.viewType == .started {
                                        self.quickAddCart(sku: sku)
                                    } else if self.lifeModel.salesDetailModel?.viewType == .end ||
                                                self.lifeModel.salesDetailModel?.viewType == .cancel {
                                        QToast(message: "商品状态异常")
                                    }
                                }
                                tempModel.systemTime = model.cacheDate
                            }
                        } else {
                            QToast(message: "获取预售状态失败")
                        }
                    }
                    return
                }
                quickAddCart(sku: sku)
            case 1:
                // 下架
                QToast(message: "商品已失效")
            case 2:
                // 售罄
                guard sku.onSale == 1 else { return QToast(message: "商品暂不支持购买") }
                QToast(message: "商品已售罄")
            default:
                break
            }
            return
        }
        
        QLoadActivity.share.showView = self.backView
        actionStyle = isSelect ? .buy : style
        saveActionStyle = isSelect ? .buy : style
        giftServiceCell.giftBtnClick(giftServiceCell.giftBtn) // 赠品选择器重置选中状态
        
        // 请求spumaininfor && 数量限购
        commonRefresh()
        self.fromCurrentVC = parent
        super.show()
    }
    
    override func dismiss() {
        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + Double(Int64(2.0 * Double(NSEC_PER_SEC))) / Double(NSEC_PER_SEC)) { () -> Void in
            QLoadActivity.share.showView = nil
        }
        deSelectedGoodsGroupCell()
        isUserActivityChoose = false // 重置数据
        
        let model = SKUUpdateModel()
        model.selectedSku = updateSelectedSku
        if actionStyle == .articleModify {
            model.selectedSku?.number = amount
        }
        model.selectedProperties = updateSelectedProperties
        selectionUpdated?(model)
        updatedMainInfo?(model)
        
        lifeModel.displaySkuCommentSentiment = 0
        super.dismiss()
    }
    
    func updateAmount() {
        selectedSku?.number = amount
        amountUpdated?(amount)
        //兑换券不请求活动
        if self.actionStyle != .exchange && skuPageChannel != .newUser {
            fetchSelectedSkuActivities(nil)
        }
        
        if let compareValue = selectedSingleActivity?.compareValue, amount < compareValue {
            selectedSingleGiftModels?.removeAll()
        } else {
            querySingleRecommendGiftList()
        }
        
    }
    
    func updatePrimaryUpdateModel() {
        if let sku = selectedSku {
            for (section, property) in lifeModel.skuPrimaryProperty.enumerated() {
                for (_, value) in property.propertyValues.enumerated() {
                    if lifeModel.skuPrimaryProperty.count <= 1 { // 处理只有单属性
                        if sku.primaryProperty == value {
                            selectedProperties[section] = value
                            break
                        }
                        continue
                    }
                    
                    if value.contains("-") && sku.primaryProperty.contains(value) {
                        selectedProperties[section] = value
                        break
                    }
                    
                    if let matchedValue = sku.primaryProperty.components(separatedBy: "-").first(where: { $0 == value }) {
                        selectedProperties[section] = matchedValue
                        break
                    }
                }
            }
            let model = SKUUpdateModel()
            model.selectedSku = selectedSku
            model.selectedProperties = selectedProperties
            selectionUpdated?(model)
        }
    }
    
    private func refresh() {
        if let indexPaths = collectionView.indexPathsForSelectedItems {
            collectionView.reloadData()
            indexPaths.forEach { indexPath in
                if self.collectionView.numberOfSections > indexPath.section {
                    let rows = self.collectionView.numberOfItems(inSection: indexPath.section)
                    if rows > indexPath.row {
                        self.collectionView.selectItem(at: indexPath, animated: false, scrollPosition: .init(rawValue: 0))
                    }
                }
                
            }
        }
    }
    
    
    /// 设置活动选中
    func chooseCouponActivity() {
        if let activity = activityModel.activity.first(where: { $0.activityCode == self.activityModel.baseConditionCode }), activity.isCanJoin == true {
            if selectedActivity?.activityCode != activityModel.baseConditionCode {
                userCancelAll = 0
            }
            selectedActivity = activity
        }
    }
    
    /// 活动计价
    func getCalcActivePrice() {
        if !SiSYPHEAuth.isSignIn {
            return
        }
        let sku = isChoseComb ? selectedCombSku?.comboCode : selectedSku?.skuCode
        if let activityCode = selectedActivity?.activityCode, let skuCode = sku, let activityType = selectedActivity?.activityType {
            viewModel.fecthSkuCompontClacPrice(activityCode: activityCode, skuCode: skuCode, goodsTypeEnum: isChoseComb ? "COMBO" : "SKU", activityType: activityType.typeRaw, amount: self.selectedSku?.number ?? 1)
        } else if let skuCode = sku {
            viewModel.fecthSkuCompontClacPrice(activityCode: "", skuCode: skuCode, goodsTypeEnum: isChoseComb ? "COMBO" : "SKU", activityType: "", amount: self.amount)
        }
        
    }
    
    /// 取消选中商品组合
    func deSelectedGoodsGroupCell() {
        selectedCombSku = nil
        isChoseComb = false
        goodsCombCell.deSelectedCell()
    }
    
    // MARK: - Action
    
    @objc private func imageViewClick() {
        var imageUrls = [""]
        if isChoseComb { // 商品组合图片
            if let selectedSku = selectedCombSku {
                imageUrls = [selectedSku.imgUrl]
            }
        } else {
            if let selectedSku = selectedSku {
                imageUrls = [selectedSku.imgUrl ?? ""]
            }
        }
        
        let photoVC = PhotoBrowserController(index: 0, picURLs: imageUrls, type: .single)
        photoVC.modalPresentationStyle = .custom
        photoVC.transitioningDelegate = photoBrowserAnimator
        photoVC.isBookImage = (lifeModel.spuType == 1 || lifeModel.spuType == 4)
        si.getCurrentVC()?.present(photoVC, animated: true, completion: nil)
    }
    
    @objc private func buyActionActivityExpired() {
        if actionStyle == .buy || actionStyle == .select {
            fetchSelectedSkuActivities(nil)
        }
    }
    
    @objc func baseLoginSucessDataRefresh() {
        commonRefresh()
    }
    
    // MARK: - Class Method
    class func show(from viewController: UIViewController?,
                    spuCode: String = "",
                    lifeModel: LifeModel? = nil,
                    amount: Int = 1,
                    actionStyle: ActionStyle,
                    selectedSkuCode: String? = nil,
                    selectedSku: LifeSkuModel? = nil,
                    selectionUpdated: ((SKUUpdateModel) -> Void)? = nil,
                    amountUpdated: ((Int) -> Void)? = nil,
                    skuUpdated: ((LifeSkuModel, Int) -> Void)? = nil,
                    lifeModelLoaded: ((LifeModel) -> Void)? = nil,
                    activityPageCode: String? = nil,
                    skuPageChannel: SKUPageChannel = .other,
                    coupon: ProductActivityModel? = nil,
                    blockbusterID: String = "") {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        if let lifeModel = lifeModel {
            let component = SKUComponent(from: viewController,
                                         lifeModel: lifeModel,
                                         amount: amount,
                                         selectedSkuCode: selectedSkuCode,
                                         selectedSku: selectedSku,
                                         selectionUpdated: selectionUpdated,
                                         amountUpdated: amountUpdated,
                                         skuUpdated: skuUpdated,
                                         popActionStyle: actionStyle)
            component.activityPageCode = activityPageCode
            component.skuPageChannel = skuPageChannel
            component.selectedActivity = coupon
            component.show(style: actionStyle)
        } else {
            var parameters = ["spuCode": spuCode,"showsLoading": true] as [String : Any]
            // 新人购买逻辑
            if skuPageChannel == .newUser {
                QNetworking.request(BookDetailApi.newUserZoneSpuInfo(parameters: parameters).mapi) { response in
                    if response.code == .success, let model = response.transform(type: LifeModel.self) {
                        lifeModelLoaded?(model)
                        let component = SKUComponent(from: viewController,
                                                     lifeModel: model,
                                                     amount: amount,
                                                     selectedSkuCode: selectedSkuCode,
                                                     selectedSku: selectedSku,
                                                     selectionUpdated: selectionUpdated,
                                                     amountUpdated: amountUpdated,
                                                     skuUpdated: skuUpdated,
                                                     popActionStyle: actionStyle)
                        component.activityPageCode = activityPageCode
                        component.skuPageChannel = skuPageChannel
                        component.selectedActivity = coupon
                        component.show(style: actionStyle)
                        return
                    }
                    QToast(message: response.message ?? "获取商品信息失败")
                }
            } else {
                if actionStyle == .modify {
                    parameters.updateValue(skuPageChannel.rawValue, forKey: "displayChannel")
                }
                if !ShareData.instance.stationCode.isEmpty {
                    parameters.updateValue(ShareData.instance.stationCode, forKey: "stationCode")
                }
                QNetworking.request(BookDetailApi.newLifeSpumaininfo(params: parameters).mapi) { response in
                    if response.code == .success, let model = response.transform(type: LifeModel.self) {
                        if skuPageChannel == .h5goodsDetail || skuPageChannel == .h5blockbuster{
                            QNetworking.request(BookDetailApi.fetchGoodsDetailGroup(params: ["spuCode": spuCode, "skuCode": "", "showsLoading": true]).mapi) { groupmodel in
                                if groupmodel.code == .success {
                                    if let goodsGroupList = groupmodel.transform(type: GroupGoodsModel.self, data: groupmodel.data as? [Any]) {
                                        let tempGoodsGroupList =  GroupGoodsModel.calculateFrame(tempGoodsGroupList: goodsGroupList)
                                        model.groupGoodsList = goodsGroupList
                                        lifeModelLoaded?(model)
                                        let component = SKUComponent(from: viewController,
                                                                     lifeModel: model,
                                                                     amount: amount,
                                                                     selectedSkuCode: selectedSkuCode,
                                                                     selectedSku: selectedSku,
                                                                     selectionUpdated: selectionUpdated,
                                                                     amountUpdated: amountUpdated,
                                                                     skuUpdated: skuUpdated,
                                                                     popActionStyle: actionStyle)
                                        component.activityPageCode = activityPageCode
                                        component.skuPageChannel = skuPageChannel
                                        component.selectedActivity = coupon
                                        component.tempGoodsGroupList = tempGoodsGroupList
                                        component.blockbusterID = blockbusterID
                                        component.show(style: actionStyle)
                                        return
                                    }
                                }
                            }
                        }else{
                            lifeModelLoaded?(model)
                            let component = SKUComponent(from: viewController,
                                                         lifeModel: model,
                                                         amount: amount,
                                                         selectedSkuCode: selectedSkuCode,
                                                         selectedSku: selectedSku,
                                                         selectionUpdated: selectionUpdated,
                                                         amountUpdated: amountUpdated,
                                                         skuUpdated: skuUpdated,
                                                         popActionStyle: actionStyle)
                            component.activityPageCode = activityPageCode
                            component.skuPageChannel = skuPageChannel
                            component.selectedActivity = coupon
                            component.show(style: actionStyle)
                            return
                        }
                        
                    }
                    QToast(message: response.message ?? "获取商品信息失败")
                }
            }
        }
    }
    
    class func confirmSelectedSku(lifeModel: LifeModel,
                                  selectedSku: LifeSkuModel?,
                                  selectedSkuCode: String?) -> LifeSkuModel? {
        if selectedSku != nil {
            return selectedSku
        } else {
            if let skuCode = selectedSkuCode, !skuCode.isEmpty {
                return lifeModel.skus.first(where: { $0.skuCode == skuCode })
            }
            if let selectMainSKuModel = lifeModel.skus.first(where: { $0.skuCode == lifeModel.displaySkuCode }) {
                return selectMainSKuModel
            }
        }
        return nil
    }
    
    
    
    // MARK: - SectionDataSource
    
    
    /// 重置已经选择
    func resetSelected() {
        selectedGiftModels = nil
        resetActivity(giftStatus: 0)
        //重新获取查询换购/满赠商品列表
        queryRecommendGiftList()
        
        /// 判断是否领券购买
        if let activity = selectedActivity, activity.isNeedGetCoupon {
            if isChoseComb && selectedCombSku?.comboPreSaleControl == .PRESALE {
                
            } else if lifeModel.salesDetailModel?.viewType == .started && actionStyle == .buy && selectedSku?.stockAmount ?? 0 > 0 {
                
            } else {
                confirmButton.sku_setTitle("领券购买", for: .normal)
            }
            
        } else {
            self.updateActionStyle()
        }
        
    }
    
    /// 内容刷新
    func commonRefresh() {
        if isChoseComb {
            commonGoodsGroupRefresh()
            return
        }
        
        // 重置组合数据
        selectedCombSku = nil
        
        // 新人专区刷新
        if skuPageChannel == .newUser {
            commonNewUserRefresh()
            return
        }
        guard let selectedSku = selectedSku else { return }
        // 重置数据
        selectedSku.salesLimitModel = nil
        lifeModel.salesDetailModel = nil
        selectedSku.goodsActivityDTOS = nil
        
        // 切换还原
        actionStyle = saveActionStyle
        
        var isValid = true // 选中所有属性
        for propertiesStr in selectedProperties {
            if propertiesStr.count == 0 {
                isValid = false
                break
            }
        }
        if isValid {
            updateSelectedProperties = selectedProperties
        }
        updateSelectedSku = selectedSku
        
        let group = DispatchGroup()
        //获取商品信息
        supMainInfoNet(group: group)
        if selectedSku.advanceSale != 1 {
            //获取商品限购
            fetchSalesBuyLimit(group: group)
        }
        
        if skuPageChannel == .goodsDetail || skuPageChannel == .h5goodsDetail || skuPageChannel == .h5blockbuster{ // 商品详情才展示商品组合
            //获取商品组
            fetchGoodsGroupList(group: group)
        } else {
            tempGoodsGroupList = nil
        }
        
        group.notify(queue: .main) {
            if let currentSelectSKU = self.lifeModel.skus.first(where: { $0.skuCode == selectedSku.skuCode }) {
                currentSelectSKU.salesLimitModel = selectedSku.salesLimitModel
                currentSelectSKU.stockAmount = selectedSku.stockAmount
            }
            
            if let tempGoodsGroupList = self.tempGoodsGroupList {
                let mainInfo: LifeModel = self.lifeModel ?? LifeModel()
                if mainInfo.spuCode.count > 0 {
                    mainInfo.groupGoodsList = tempGoodsGroupList
                }
            }
            //兑换券不需要获取活动信息
            if self.actionStyle == .exchange {
                self.updateActionStyle()
                self.refresh()
            } else {
                //不是兑换券需要获取活动信息
                self.fetchSelectedSkuActivities { [weak self] _ in
                    self?.updateActionStyle()
                    self?.refresh()
                }
            }
        }
    }
    
    /// 商品组合更新数据
    func commonGoodsGroupRefresh() {
        guard let selectedSku = updateSelectedSku else { return }
        
        // 重置数据
        selectedSku.salesLimitModel = nil
        lifeModel.salesDetailModel = nil
        selectedSku.goodsActivityDTOS = nil
        
        // 切换还原
        actionStyle = saveActionStyle
        
        cutMoneyContentView.isHidden = true
        combCountLabel.isHidden = true
        
        if selectedSku.spuType == 1 || selectedSku.spuType == 4 { // 书
            authorLabel.isHidden = false
            pressLabel.isHidden = false
            
        } else {
            authorLabel.isHidden = true
            pressLabel.isHidden = true
        }
        
        if lifeModel.spuType == 1 || lifeModel.spuType == 4 {
            coverImageView.exp_loadImagePath(path: selectedSku.imgUrl, placeholder: R.image.store_goods_pld(), true)
        } else {
            coverImageView.exp_loadImagePath(path: selectedSku.imgUrl)
        }
        preSaleFlag.isHidden = selectedSku.advanceSale == 0
        let attributedPrice = NSMutableAttributedString(string: "¥ \(selectedSku.salePrice.priceString)")
        attributedPrice.addAttribute(.font, value: UIFont.sBold(14), range: NSRange(location: 0, length: 1))
        priceLabel.attributedText = attributedPrice
        priceLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.firstBaseline.equalTo(self.coverImageView.snp.bottom).offset(-0.5)
        }
        
        //        nameLabel.text = selectedSku.skuName
        nameLabel.text = self.lifeModel.appShowName
        
        authorLabel.text = lifeModel.authorDisplayText
        pressLabel.text = lifeModel.pressDisplayText
        
        updateActionStyle()
        refresh()
    }
    
    /// 新人专区sku刷新
    func commonNewUserRefresh() {
        guard let selectedSku = selectedSku else { return }
        // 重置数据
        selectedSku.salesLimitModel = nil
        lifeModel.salesDetailModel = nil
        selectedSku.goodsActivityDTOS = nil
        selectedCombSku?.goodsActivityDTOS = nil
        
        // 切换还原
        actionStyle = saveActionStyle
        
        var isValid = true // 选中所有属性
        for propertiesStr in selectedProperties {
            if propertiesStr.count == 0 {
                isValid = false
                break
            }
        }
        if isValid {
            updateSelectedProperties = selectedProperties
        }
        updateSelectedSku = selectedSku
        
        let group = DispatchGroup()
        //获取商品信息
        supMainNewUserInfoNet(group: group)
        group.notify(queue: .main) {[weak self] in
            self?.updateActionStyle()
            self?.refresh()
        }
    }
    
    func commonLayout(_ isNewUser: Bool = false) {
        if isChoseComb {
            commonLayoutGoodsGroup()
            return
        }
        
        guard let selectedSku = selectedSku else { return }
        cutMoneyContentView.isHidden = true
        combCountLabel.isHidden = true
        
        if selectedSku.spuType == 1 || selectedSku.spuType == 4 { // 书
            authorLabel.isHidden = false
            pressLabel.isHidden = false
            
        } else {
            authorLabel.isHidden = true
            pressLabel.isHidden = true
        }
        if lifeModel.spuType == 1 || lifeModel.spuType == 4 {
            coverImageView.snp.updateConstraints { maker in
                maker.size.equalTo(CGSize(width: 90, height: 135))
            }
            coverImageView.exp_loadImagePath(path: selectedSku.imgUrl, placeholder: R.image.store_goods_pld(), true)
        } else {
            coverImageView.snp.updateConstraints { maker in
                maker.size.equalTo(CGSize(width: 135, height: 135))
            }
            coverImageView.exp_loadImagePath(path: selectedSku.imgUrl)
        }
        
        let attributedPrice = NSMutableAttributedString(string: "¥ \(selectedSku.salePrice.priceString)")
        attributedPrice.addAttribute(.font, value: UIFont.sBold(14), range: NSRange(location: 0, length: 1))
        priceLabel.attributedText = attributedPrice
        
        if !isNewUser {
            preSaleFlag.isHidden = selectedSku.advanceSale == 0
        } else {
            preSaleFlag.isHidden = true
            let linePrice = "￥\(selectedSku.standardPrice.priceString)"
            let priceString = NSMutableAttributedString.init(string: linePrice)
            priceString.addAttribute(.strikethroughStyle, value: NSUnderlineStyle.single.rawValue, range: NSRange(location: 0, length: linePrice.count))
            standardPriceLabel.attributedText = priceString
            standardPriceLabel.isHidden = false
            standardPriceLabel.snp.makeConstraints { maker in
                maker.left.equalTo(self.priceLabel.snp.right).offset(8)
                maker.centerY.equalTo(priceLabel)
            }
        }
        
        //        nameLabel.text = selectedSku.skuName
        nameLabel.text = self.lifeModel.appShowName
        
        authorLabel.text = lifeModel.authorDisplayText
        pressLabel.text = lifeModel.pressDisplayText
        
        for (section, property) in lifeModel.skuPrimaryProperty.enumerated() {
            for (item, value) in property.propertyValues.enumerated() {
                if lifeModel.skuPrimaryProperty.count <= 1 { // 处理只有单属性
                    if selectedSku.primaryProperty == value {
                        if section <= selectedProperties.count - 1 {
                            selectedProperties[section] = value
                            DispatchQueue.main.asyncAfter(deadline: .now() + .nanoseconds(10)) {
                                self.collectionView.selectItem(at: IndexPath(item: item, section: section + 1), animated: false,
                                                               scrollPosition: .init(rawValue: 0))
                            }
                        }
                        break
                    } else {
                        collectionView.deselectItem(at: IndexPath(item: item, section: section + 1), animated: false)
                    }
                    continue
                }
                
                if value.contains("-") && selectedSku.primaryProperty.contains(value) {
                    if section <= selectedProperties.count - 1 {
                        selectedProperties[section] = value
                        DispatchQueue.main.asyncAfter(deadline: .now() + .nanoseconds(10)) {
                            self.collectionView.selectItem(at: IndexPath(item: item, section: section + 1), animated: false,
                                                           scrollPosition: .init(rawValue: 0))
                        }
                    }
                    break
                }
                
                if let matchedValue = selectedSku.primaryProperty.components(separatedBy: "-").first(where: { $0 == value }) {
                    if section <= selectedProperties.count - 1 {
                        selectedProperties[section] = matchedValue
                        DispatchQueue.main.asyncAfter(deadline: .now() + .nanoseconds(10)) {
                            self.collectionView.selectItem(at: IndexPath(item: item, section: section + 1), animated: false,
                                                           scrollPosition: .init(rawValue: 0))
                        }
                    }
                    break
                }
            }
        }
        
        // 处理已选逻辑
        if lifeModel.isAssociatedSPU { /// 聚合商品
            priceLabel.snp.remakeConstraints { maker in
                maker.left.equalTo(self.coverImageView.snp.right).offset(12)
                maker.bottom.equalTo(self.selDesLabel.snp.top).offset(-5)
            }
            self.selDesLabel.isHidden = true
            // 聚合商品选择展示聚合名称
            if let goodsAggList = lifeModel.goodsAggList {
                for item in goodsAggList {
                    if item.skuCode == selectedSku.skuCode {
                        self.selDesLabel.text = "已选：\(item.aggregateName)"
                        self.selDesLabel.isHidden = false
                        break
                    }
                }
            }
        } else {
            if lifeModel.skuPrimaryProperty.count <= 0 { // 无销售属性
                if lifeModel.isComboGoods {
                    priceLabel.snp.remakeConstraints { maker in
                        maker.left.equalTo(self.coverImageView.snp.right).offset(12)
                        maker.bottom.equalTo(self.selDesLabel.snp.top).offset(-5)
                    }
                    self.selDesLabel.isHidden = false
                    self.selDesLabel.text = "已选：\(lifeModel.appShowName ?? "")"
                } else {
                    priceLabel.snp.remakeConstraints { maker in
                        maker.left.equalTo(self.coverImageView.snp.right).offset(12)
                        maker.firstBaseline.equalTo(self.coverImageView.snp.bottom).offset(-0.5)
                    }
                    self.selDesLabel.isHidden = true
                }
            } else {
                priceLabel.snp.remakeConstraints { maker in
                    maker.left.equalTo(self.coverImageView.snp.right).offset(12)
                    maker.bottom.equalTo(self.selDesLabel.snp.top).offset(-5)
                }
                self.selDesLabel.isHidden = false
                if selectedProperties.count > 0 {
                    self.selDesLabel.text = "已选：\(selectedProperties.joined(separator: " "))"
                } else {
                    self.selDesLabel.text = "已选：请选择规格"
                }
            }
        }
    }
    
    func commonLayoutGoodsGroup() {
        guard let selectedSku = selectedCombSku else { return }
        
        if let item = self.selectedSku {
            // 重置数据
            item.salesLimitModel = nil
            lifeModel.salesDetailModel = nil
            ///2.4.0添加组合信息请求优惠
            item.goodsActivityDTOS = nil
            
            // 切换还原
            actionStyle = saveActionStyle
        }
        
        authorLabel.isHidden = true
        pressLabel.isHidden = true
        combCountLabel.isHidden = false
        
        combCountLabel.text = "共\(selectedSku.comboAmount)件"
        coverImageView.exp_loadImagePath(path: selectedSku.imgUrl, placeholder: R.image.store_goods_pld(), true)
        preSaleFlag.isHidden = selectedSku.presaleStatus == 0
        
        let hiddenDiscount = fabs(selectedSku.discountAmount.double() ?? 0) <= 0
        cutMoneyContentView.isHidden = hiddenDiscount
        discountLabel.isHidden = hiddenDiscount
        discountLabel.text = "立减 \(fabs(selectedSku.discountAmount.double() ?? 0).priceString)"
        
        let price = Double(selectedSku.comboPrice) ?? 0
        let attributedPrice = NSMutableAttributedString(string: "¥ \(price.priceString)")
        attributedPrice.addAttribute(.font, value: UIFont.sBold(14), range: NSRange(location: 0, length: 1))
        priceLabel.attributedText = attributedPrice
        priceLabel.snp.remakeConstraints { maker in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.bottom.equalTo(self.selDesLabel.snp.top).offset(-5)
        }
        self.selDesLabel.isHidden = false
        
        self.selDesLabel.text = "已选：\(selectedSku.comboName)"
        /// 此次提出bug，原因是不知道什么情况修改了。现在又修改回去，做个记录，等产品想起来又有可能修改
        nameLabel.text = selectedSku.comboName
        //        nameLabel.text = self.lifeModel.appShowName
    }
    
    /// 单品满赠
    /// - Parameter model: 活动
    override func selectedGiftAction(_ model: ProductActivityModel) {
        let selectGiftVC = ActivityGiftsVC()
        selectGiftVC.selectedGiftsModelsBlock = { [weak self] giftsModels in
            guard let self = self else { return }
            self.userCancelSingleAll = (giftsModels.count <= 0 ? 1 : 0)
            self.selectedSingleGiftModels = giftsModels
            self.resetSingleActivity(giftStatus: (giftsModels.count > 0).int)
            self.selectedSingleActivity?.giftStatus = (giftsModels.count > 0).int
        }
        model.buyAmount = max(1, amount)
        selectGiftVC.selectedGiftModels = selectedSingleGiftModels
        selectGiftVC.userCancelAll = userCancelSingleAll
        selectGiftVC.isChoseComb = isChoseComb
        selectGiftVC.activityModel = model
        QLink.link(selectGiftVC)
    }
    
    /// 单品赠送活动刷新
    /// - Parameter giftStatus: 状态
    func resetSingleActivity(giftStatus: Int = 0) {
        selectedSingleActivity?.giftStatus = giftStatus
        
        var goodsActivity = selectedSku?.goodsSingleActivitys
        if isChoseComb {
            goodsActivity = selectedCombSku?.goodsSingleActivitys
        }
        
        if let selectedActivityIndex = goodsActivity?.firstIndex(where: { $0.activityCode == selectedSingleActivity?.activityCode }) {
            if isChoseComb {
                if selectedCombSku?.goodsSingleActivitys?.count ?? 0 > selectedActivityIndex  {
                    selectedCombSku?.goodsSingleActivitys?[selectedActivityIndex] = selectedSingleActivity!
                }
            } else {
                if selectedSku?.goodsSingleActivitys?.count ?? 0 > selectedActivityIndex  {
                    selectedSku?.goodsSingleActivitys?[selectedActivityIndex] = selectedSingleActivity!
                }
            }
            refresh()
        }
        
    }
    
}

/// 请求交互相关
extension SKUComponent {
    /// 加入购物车
    /// - Parameter sku: 商品 sku
    func quickAddCart(sku: LifeSkuModel) {
        var authorCode = ""
        var authorName = ""
        if let authorArr = lifeModel.authorAdapter {
            for model in authorArr {
                authorCode += model.authorCode + "|"
                authorName += model.authorName + "|"
            }
            if authorCode.count > 0 {
                authorCode.removeLast()
            }
            if authorName.count > 0 {
                authorName.removeLast()
            }
        }
        
        /// 事件埋点 - 商品页确认商品弹窗加入购物车按钮点击
        let arr = ["GoodsSpuCode": lifeModel.spuCode,
                   "GoodsSpuName": lifeModel.appShowName ?? "",
                   "GoodsSkuCode": sku.skuCode,
                   "GoodsSkuName": sku.skuName ?? "",
                   "GoodsSkuQty": amount] as [String: Any]
        Tracker.track(event: "GoodsPageComfirmPopupAddToCartButtonClick", properties: arr)
        viewModel.addToCart(
            spuCode: lifeModel.spuCode,
            sku: sku,
            quantity: amount,
            activityCode: activityPageCode
        )
    }
    
    // MARK: -  fetch data
    func supMainInfoNet(group: DispatchGroup? = nil) {
        guard let selectedSku = selectedSku else { return }
        var parameters = ["spuCode": selectedSku.spuCode, "showsLoading": true] as [String: Any]
        if actionStyle == .modify {
            parameters.updateValue(skuPageChannel.rawValue, forKey: "displayChannel")
        }
        if !ShareData.instance.stationCode.isEmpty {
            parameters.updateValue(ShareData.instance.stationCode, forKey: "stationCode")
        }
        group?.enter()
        QNetworking.request(BookDetailApi.newLifeSpumaininfo(params: parameters).mapi) { response in
            if response.code == .success, let model = response.transform(type: LifeModel.self) {
                if self.actionStyle == .articleModify && model.isAssociatedSPU {
                    model.goodsAggList = model.goodsAggList?.filter({ $0.spuCode == selectedSku.spuCode })
                    model.checkSPUData()
                }
                model.displaySkuCommentSentiment = self.lifeModel.displaySkuCommentSentiment
                model.groupGoodsList = self.lifeModel.groupGoodsList
                self.lifeModel = model
                self.commonLayout()
                if selectedSku.advanceSale == 1 && selectedSku.onSale == 1 { // 预售
                    group?.enter()
                    QNetworking.request(BookDetailApi.getGoodsPresale(parameters: ["spuCode": self.lifeModel.spuCode]).mapi) { model in
                        if model.code == .success {
                            if let tempModel = model.transform(type: PreSalesDetailModel.self) {
                                if tempModel.advanceStatus == 3 || tempModel.advanceStatus == 4 {
                                    self.lifeModel.spuAdvanceSale = 0
                                } else {
                                    self.lifeModel.spuAdvanceSale = 1
                                    self.lifeModel.salesDetailModel = tempModel
                                }
                                self.fetchSalesBuyLimit(group: group)
                                tempModel.systemTime = model.cacheDate
                            }
                        }
                        group?.leave()
                    }
                }
            } else {
                QToast(message: response.message ?? "切换商品规格失败")
            }
            group?.leave()
        }
    }
    
    func supMainNewUserInfoNet(group: DispatchGroup? = nil) {
        guard let selectedSku = selectedSku else { return }
        var parameters = ["spuCode": selectedSku.spuCode, "showsLoading": true] as [String: Any]
        if actionStyle == .modify {
            parameters.updateValue(skuPageChannel.rawValue, forKey: "displayChannel")
        }
        if !ShareData.instance.stationCode.isEmpty {
            parameters.updateValue(ShareData.instance.stationCode, forKey: "stationCode")
        }
        group?.enter()
        QNetworking.request(BookDetailApi.newUserZoneSpuInfo(parameters: parameters).mapi) { response in
            if response.code == .success, let model = response.transform(type: LifeModel.self) {
                self.lifeModel = model
                self.commonLayout(true)
            } else {
                QToast(message: response.message ?? "切换商品规格失败")
            }
            group?.leave()
        }
    }
    
    /// 获取购买限制
    /// - Parameter group: gcd
    func fetchSalesBuyLimit(group: DispatchGroup? = nil) {
        if let sku = selectedSku {
            group?.enter()
            var parameters: [String: Any] = ["skuCode": sku.skuCode]
            if let presaleId = lifeModel.salesDetailModel?.id, sku.advanceSale == 1 {
                parameters.updateValue(presaleId, forKey: "presaleId")
            }
            QNetworking.request(BookDetailApi.getPresaleQuantity(parameters: parameters).mapi) { model in
                if model.code == .success, let salesLimitModel = model.transform(type: SalesBuyLimitModel.self) {
                    self.selectedSku?.salesLimitModel = salesLimitModel
                    self.selectedSku?.stockAmount = salesLimitModel.stock
                    
                } else if model.code == .preSalesSalesEnd {
                    QToast(message: model.message ?? "活动已结束")
                } else {
                    QToast(message: model.message ?? "获取购买条件失败")
                }
                
                group?.leave()
            }
        }
    }
    
    /// 根据spu获取商品组信息
    func fetchGoodsGroupList(group: DispatchGroup? = nil, isSelectedCombo: Bool = false) {
        var spuCode = ""
        if let selectedSku = selectedSku {
            spuCode = selectedSku.spuCode
        } else if let selectedSku = updateSelectedSku {
            spuCode = selectedSku.spuCode
        } else {
            return
        }
        group?.enter()
        QNetworking.request(BookDetailApi.fetchGoodsDetailGroup(params: ["spuCode": spuCode, "skuCode": "", "showsLoading": true]).mapi) { model in
            var tempGoodsGroupList = [GroupGoodsModel]()
            if model.code == .success {
                if let goodsGroupList = model.transform(type: GroupGoodsModel.self, data: model.data as? [Any]) {
                    tempGoodsGroupList = goodsGroupList
                }
            }
            tempGoodsGroupList = GroupGoodsModel.calculateFrame(tempGoodsGroupList: tempGoodsGroupList)
            self.tempGoodsGroupList = tempGoodsGroupList
            group?.leave()
            if isSelectedCombo == true {
                //不是兑换券需要获取活动信息
                
                self.commonLayout()
                ///先刷新取消重置规格,之后调用refresh()才不会规格和组合都会被选中
                self.collectionView.reloadData()
                self.fetchSelectedSkuActivities { [weak self] _ in
                    self?.updateActionStyle()
                }
            }
        }
    }
    
    /// 获取当前选择的Sku活动
    private func fetchSelectedSkuActivities(_ activityModelsBlock: ((GoodsActivityModel?) -> Void)?) {
        // 商品组合没有优惠信息
        if isChoseComb {
            self.fetchSelectedCombineActivities(activityModelsBlock)
            return
        }
        //除开条件：加入购物+营销活动详情加入购物车 不获取活动信息
        if actionStyle != .buy && actionStyle != .activityPageToCart {
            if let activityModelsBlock = activityModelsBlock {
                activityModelsBlock(nil)
            }
            return updateActionStyle()
        }
        //获取活动满足条件：选择规格sku+开售状态已开售+库存量>0
        if let sku = selectedSku, sku.onSale == 1, sku.stockAmount > 0 {
            SILoading.loading()
            viewModel.fetchSkuSpuActivityInfoV2(skuCode: sku.skuCode, quantity: amount, isCombine: false, activityModelsBlock: { [weak self] model in
                guard let self = self else { return }
                
                
                SILoading.dismiss()
                self.activityModel = model
                
                if let singleModel = model.singleReachGiftActivityList.first {
                    selectedSingleActivity = singleModel
                } else {
                    selectedSingleActivity = nil
                }
                
                if let activityModelsBlock = activityModelsBlock {
                    activityModelsBlock(self.activityModel)
                }
                
                /// 单品赠送
                self.selectedSku?.goodsSingleActivitys = model.singleReachGiftActivityList
                
                self.selectedSku?.goodsActivityDTOS = model.activity
                
                if self.actionStyle == .activityPageToCart && sku.appChannelOpen == 1 {
                    if sku.publishStatus == 2 && sku.stockAmount > 0 {
                        //isEnable是否可参加活动
                        let isEnable = model.activity.contains { activity in
                            activity.activityCode == (self.activityPageCode ?? "")
                        }
                        if !isEnable {
                            self.confirmButton.isEnabled =  false
                            self.confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .normal)
                            self.confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
                            self.confirmButton.sku_setTitle("当前商品不可参与该活动", for: .normal)
                        }
                    }
                    self.refresh()
                    return
                } else {
                    
                    if let activity = model.activity.first(where: { $0.activityCode == self.selectedActivity?.activityCode }), activity.isCanJoin == true {
                        self.selectedActivity = activity
                    } else {
                        self.selectedActivity = model.activity.first(where: { $0.activityCategory != .EXCHANGE_PURCHASE && $0.isCanJoin == true })
                        self.userCancelAll = 0
                    }
                    
                }
                /// self.lifeModel.salesDetailModel?.viewType == nil && 暂时删除该条件，产品要求，直接删除
                if  self.stock > 0 && sku.appChannelOpen == 1 { // 上面有过滤stockAmount
                    if self.lifeModel.salesDetailModel?.viewType == nil {
                        self.handlyNormalBtnStyle()
                    } else {
                        self.updateActionStyle()
                    }
                }
                self.resetSelected()
                self.refresh()
                
                ///计价
                getCalcActivePrice()
                
            }) { model in
                SILoading.dismiss()
            }
            
        } else {
            if let activityModelsBlock = activityModelsBlock {
                activityModelsBlock(nil)
            }
        }
    }
    
    /// 获取当前选择组合商品
    private func fetchSelectedCombineActivities(_ activityModelsBlock: ((GoodsActivityModel?) -> Void)?) {
        //除开条件：加入购物+营销活动详情加入购物车 不获取活动信息
        if actionStyle != .buy && actionStyle != .activityPageToCart {
            if let activityModelsBlock = activityModelsBlock {
                activityModelsBlock(nil)
            }
            return updateActionStyle()
        }
        //获取活动满足条件：选择规格sku+开售状态已开售+库存量>0
        
        if let selectedSku = selectedCombSku, selectedSku.stockAmount > 0 {
            SILoading.loading()
            viewModel.fetchSkuSpuActivityInfoV2(skuCode: selectedSku.comboCode, quantity: amount, isCombine: true, activityModelsBlock: { [weak self] model in
                guard let self = self else { return }
                
                SILoading.dismiss()
                self.activityModel = model
                
                if let singleModel = model.singleReachGiftActivityList.first {
                    selectedSingleActivity = singleModel
                } else {
                    selectedSingleActivity = nil
                }
                
                if let activityModelsBlock = activityModelsBlock {
                    activityModelsBlock(self.activityModel)
                }
                
                /// 组合商品的 单品赠送
                selectedCombSku?.goodsSingleActivitys = model.singleReachGiftActivityList
                
                selectedCombSku?.goodsActivityDTOS = model.activity
                
                if let activity = model.activity.first(where: { $0.activityCode == self.selectedActivity?.activityCode }), activity.isCanJoin == true {
                    self.selectedActivity = activity
                } else {
                    self.selectedActivity = model.activity.first(where: { $0.activityCategory != .EXCHANGE_PURCHASE && $0.isCanJoin == true })
                    self.userCancelAll = 0
                }
                
                
                if  self.stock > 0 { // 上面有过滤stockAmount
                    if self.lifeModel.salesDetailModel?.viewType == nil {
                        self.handlyNormalBtnStyle()
                    } else {
                        self.updateActionStyle()
                    }
                }
                
                self.resetSelected()
                
                self.refresh()
                ///计价
                getCalcActivePrice()
                
            }) { model in
                SILoading.dismiss()
            }
            
        } else {
            if let activityModelsBlock = activityModelsBlock {
                activityModelsBlock(nil)
            }
        }
    }
    
    
    ///  查询换购/满赠商品列表
    private func queryRecommendGiftList() {
        if let currentSku = selectedSku,
           let currentActivity = selectedActivity,
           currentActivity.isCanJoin == true,
           (self.selectedGiftModels?.count ?? 0) <= 0{
            ///2.4.0新增组合需求
            let isRequest = currentSku.onSale == 1 || isChoseComb == true
            if isRequest {
                guard currentActivity.activityCategory == .REACH_GIFT ||
                        currentActivity.activityCategory == .EACH_REACH_GIFT else { return }
                //                if SiSYPHEAuth.isSignIn {
                var code = currentSku.skuCode
                if isChoseComb {
                    code = selectedCombSku?.comboCode ?? ""
                }
                lifeViewModel.fetchActivityGifts(activityCode: currentActivity.activityCode,
                                                 source: .buy,
                                                 skuCode: code,
                                                 amount: amount,
                                                 cancelAll: userCancelAll,
                                                 selectGifts: selectedGiftModels,
                                                 showLoading: true,
                                                 isChoseComb: isChoseComb)
                //                }
            }
            
        }
    }
    
    /// 查询单品满赠 - 没满赠的赠品列表
    private func querySingleRecommendGiftList() {
        if let currentSku = selectedSku,
           let currentActivity = selectedSingleActivity {
            
            let isRequest = currentSku.onSale == 1 || isChoseComb == true
            if isRequest {
                guard currentActivity.activityCategory == .REACH_GIFT ||
                        currentActivity.activityCategory == .EACH_REACH_GIFT else { return }
                
                var code = currentSku.skuCode
                if isChoseComb {
                    code = selectedCombSku?.comboCode ?? ""
                }
                lifeViewModel.fetchActivityGifts(activityCode: currentActivity.activityCode,
                                                 source: .buy,
                                                 skuCode: code,
                                                 amount: amount,
                                                 cancelAll: userCancelAll,
                                                 selectGifts: selectedSingleGiftModels,
                                                 showLoading: false,
                                                 isChoseComb: isChoseComb,
                                                 isSingle: true)
                
            }
            
        }
    }
    
}

/// 底部按钮状态处理相关
extension SKUComponent {
    /// 更新底部按钮，包含isChoseComb商品组合处理，然后走handlyConfirmBtnStyle更新确认按钮
    private func updateActionStyle() {
        presalesTipsLabel.isHidden = true
        if isChoseComb { // 商品组合
            guard let selectedSku = selectedCombSku else { return }
            stock = selectedSku.stockAmount
            amount = min(max(1, amount), stock)
            // 底部按钮
            confirmButton.isEnabled = stock > 0
            
            switch selectedSku.comboPreSaleControl {
            case .ADD_COMBO:
                confirmButton.si.backgroundColor(UIColor.color_background_brand_tertiary_6, for: .normal)
                confirmButton.isEnabled = true
                var confirmTitle = kConfirmText
                if actionStyle == .select {
                    confirmTitle = "加入购物车"
                }
                confirmButton.sku_setTitle(confirmTitle, for: .normal)
            case .STOCK_NOT_ENOUGH:
                confirmButton.isEnabled = false
                confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .normal)
                confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
                confirmButton.sku_setTitle("库存不足", for: .normal)
            case .PRESALE:
                confirmButton.isEnabled = true
                confirmButton.si.backgroundColor(UIColor.color_background_brand_tertiary_6, for: .normal)
                confirmButton.sku_setTitle("预售购买", for: .normal)
            case .ADVANCE_NOT_STARTED:
                confirmButton.isEnabled = false
                confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .normal)
                confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
                confirmButton.sku_setTitle("预售未开始", for: .normal)
            }
        } else { // spu商品
            guard let selectedSku = selectedSku else { return }
            // 购买数量控件
            if selectedSku.onSale != 1 {
                stock = 0
            } else if let viewType = lifeModel.salesDetailModel?.viewType, viewType == .unStart || viewType == .startCountdown {
                stock = 0
            } else {
                if let salesLimitModel = selectedSku.salesLimitModel {
                    if salesLimitModel.limit > 0 {
                        if SiSYPHEAuth.isSignIn {
                            if salesLimitModel.purchased >= salesLimitModel.limit {
                                stock = 0
                            } else {
                                stock = min(selectedSku.stockAmount, salesLimitModel.limit - salesLimitModel.purchased)
                            }
                        } else {
                            stock = min(salesLimitModel.limit, selectedSku.stockAmount)
                        }
                    } else {
                        stock = selectedSku.stockAmount
                    }
                } else {
                    // 新人专区，需要现在购买数量
                    if skuPageChannel == .newUser {
                        stock = min(selectedSku.stockAmount, selectedSku.quantityLimit)
                    } else {
                        stock = max(0, selectedSku.stockAmount)
                    }
                }
            }
            if actionStyle == .activityPageToCart || actionStyle == .advanceGoodsDetail {
                amount = (stock > 0 ? 1 : 0)
            } else {
                amount = min(max(1, amount), stock)
            }
            handlyConfirmBtnStyle()
        }
    }
    
    /// 更新确认按钮 正常商品（不包含组合商品）
    func handlyConfirmBtnStyle() {
        guard let selectedSku = selectedSku else { return }
        
        if selectedSku.appChannelOpen == 0 { /// app渠道不售卖
            if selectedSku.miniChannelOpen == 0 { /// 小程序渠道不售卖
                saleChannelLabel.text = "商品暂不支持购买"
                saleChannelView.isHidden = false
            } else {
                saleChannelLabel.text = "APP暂不支持购买该商品，请前往西西弗书店官方商城小程序查看"
                saleChannelView.isHidden = false
            }
            confirmButton.isEnabled = false
            confirmButton.sku_setTitle("确定", for: .normal)
            confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .normal)
            confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
            return
        } else {
            confirmButton.si.backgroundColor(UIColor.color_background_brand_tertiary_6, for: .normal)
            saleChannelView.isHidden = true
        }
        
        // 底部按钮
        confirmButton.isEnabled = stock > 0
        
        if selectedSku.onSale != 1 {
            confirmButton.isEnabled = false
            if selectedSku.onSale == 0 {
                confirmButton.sku_setTitle("开售时间：\(selectedSku.onSaleTime)", for: .normal)
            } else {
                if !selectedSku.onSaleCopyrighting.isEmpty {
                    confirmButton.sku_setTitle(selectedSku.onSaleCopyrighting, for: .normal)
                } else {
                    confirmButton.sku_setTitle("商品暂不支持购买", for: .normal)
                    
                }
            }
            confirmButton.setTitleColor(.color_text_icon_black_5, for: .normal)
            confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
            return
        }
        
        confirmButton.setTitleColor(.color_text_icon_white_1, for: .normal)
        // 预售逻辑
        if let viewType = lifeModel.salesDetailModel?.viewType, actionStyle == .buy {
            if viewType == .unStart || viewType == .startCountdown {
                confirmButton.isEnabled = false
                confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .normal)
                confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
                confirmButton.sku_setTitle("预售未开始", for: .normal)
            } else if lifeModel.salesDetailModel?.viewType == .started {
                // 已选择规格+sku无库存
                
                if selectedSku.stockAmount <= 0 { // 无库存
                    confirmButton.isEnabled = false
                    confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .normal)
                    confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
                    confirmButton.sku_setTitle("预售已售罄", for: .normal)
                } else if stock == 0 { // 有库存,不能购买
                    confirmButton.isEnabled = false
                    confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .normal)
                    confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
                    confirmButton.sku_setTitle("预售购买", for: .normal)
                } else { // 有库存,能购买
                    confirmButton.isEnabled = true
                    confirmButton.si.backgroundColor(UIColor.color_background_brand_tertiary_6, for: .normal)
                    confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
                    confirmButton.sku_setTitle("预售购买", for: .normal)
                }
                
            } else if lifeModel.salesDetailModel?.viewType == .soldOut { // 所有都售罄
                confirmButton.isEnabled = false
                confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .normal)
                confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
                confirmButton.sku_setTitle("预售已售罄", for: .normal)
            } else {} // 预售结束或取消, spuAdvanceSale为非预售
            
        } else { // 非预售
            // 非预售处理
            if selectedSku.stockAmount <= 0 { // 无库存
                if selectedSku.advanceSale != 0 {
                    confirmButton.isEnabled = false
                    confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .normal)
                    confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
                    confirmButton.sku_setTitle("预售已售罄", for: .normal)
                } else {
                    confirmButton.isEnabled = true
                    confirmButton.si.backgroundColor(UIColor(hex: 0xD7A462), for: .normal)
                    confirmButton.si.backgroundColor(UIColor.adapterColor("D7A462").withAlphaComponent(0.6), for: .disabled)
                    confirmButton.sku_setTitle("到货提醒", for: .normal)
                }
            } else if stock == 0 { // 有库存,不能购买
                confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .normal)
                confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
                confirmButton.isEnabled = false
                var confirmTitle = kConfirmText
                if actionStyle == .select {
                    confirmTitle = "加入购物车"
                }
                if let viewType = lifeModel.salesDetailModel?.viewType {
                    if viewType == .unStart || viewType == .startCountdown {
                        confirmTitle = "预售未开始"
                    }
                }
                confirmButton.sku_setTitle(confirmTitle, for: .normal)
            } else { // 有库存,能购买
                handlyNormalBtnStyle()
            }
        }
    }
    
    /// 确认按钮设置为默认加入购物车样式
    func handlyNormalBtnStyle() {
        confirmButton.si.backgroundColor(.color_background_brand_tertiary_6, for: .normal)
        confirmButton.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
        var confirmTitle = kConfirmText
        if actionStyle == .select {
            confirmTitle = "加入购物车"
        }
        confirmButton.isEnabled = true
        confirmButton.sku_setTitle(confirmTitle, for: .normal)
    }
}

// MARK: - UICollectionViewDataSource, UICollectionViewDelegateFlowLayout
//显示顺序 1、好友赠送，选择是否写祝福语 2、sku规格属性选择 3、优惠组合 4、购买数量设置 5、优惠活动
extension SKUComponent: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout, UIScrollViewDelegate {
    
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return sectionModel.count
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if sectionModel.count <= section {
            return 0
        }
        return sectionModel[section].items.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if sectionModel.count <= indexPath.section {
            return UICollectionViewCell()
        }
        let cellType:SKUComponentSectionType = sectionModel[indexPath.section].model
        switch cellType {
        case .gift:
            //好友赠送，选择是否写祝福语
            let cell = collectionView.dequeueReusableCell(withClass: SKUGiftServiceCell.self, for: indexPath)
            giftServiceCell = cell
            return cell
        case .sku:
            //sku规格属性选择
            let cell = collectionView.dequeueReusableCell(withClass: SKUPropertyValueCell.self, for: indexPath)
            //            let primaryModel = lifeModel.skuPrimaryProperty[indexPath.section - 1]
            //            let value = primaryModel.propertyValues[indexPath.item]
            let value:String = sectionModel[safe: indexPath.section]?.items[safe: indexPath.item] as? String ?? ""
            // 多规格的时候，需要通过多规格去拼接获取，组装成单个sku
            var otherValues = selectedProperties
            if otherValues.count > indexPath.section - 1 {
                otherValues.remove(at: indexPath.section - 1)
            }
            let displayModel = SKUDisplayModel(value: value, otherSelectedValues: otherValues, lifeModel: lifeModel)
            cell.nameButton.setTitle(displayModel.displayName, for: .normal)
            cell.saleStatusLabel.isHidden = true
            if displayModel.offline {
                cell.nameButton.isEnabled = false
                cell.statusLabel.isHidden = true
                //               cell.statusLabel.text = "下架"
            } else if displayModel.onSale {
                cell.nameButton.isEnabled = true
                cell.nameButton.setTitleColor(.x7A7A7A, for: .normal)
                cell.nameButton.si.backgroundColor(.xF5F5F5, for: .normal)
                cell.statusLabel.isHidden = true
                cell.saleStatusLabel.isHidden = false
            } else if displayModel.soldOut {
                cell.nameButton.isEnabled = true
                cell.nameButton.setTitleColor(UIColor(hex: 0xC1C1C1), for: .normal)
                cell.nameButton.si.backgroundColor(.xF5F5F5.withAlphaComponent(0.7), for: .normal)
                cell.statusLabel.isHidden = false
                cell.statusLabel.text = "缺货"
            } else {
                cell.nameButton.isEnabled = true
                cell.nameButton.setTitleColor(.x7A7A7A, for: .normal)
                cell.nameButton.si.backgroundColor(.xF5F5F5, for: .normal)
                cell.statusLabel.isHidden = true
            }
            return cell
        case .skuGoodsGroup:
            //优惠组合
            let cell = collectionView.dequeueReusableCell(withClass: SKUGoodsGroupCell.self, for: indexPath)
            goodsCombCell = cell
            cell.groupGoodsList = lifeModel.groupGoodsList
            /// 点击选中商品组合
            cell.selectedGoodsGroupBlock = { [weak self] item in
                self?.comboPreSelectedProperties = self?.selectedProperties ?? Array(repeating: "", count: self?.lifeModel.skuPrimaryProperty.count ?? 0)
                
                self?.selectedProperties = Array(repeating: "", count: self?.lifeModel.skuPrimaryProperty.count ?? 0)
                self?.isChoseComb = true
                self?.selectedCombSku = item
                self?.fetchGoodsGroupList(group: nil, isSelectedCombo: true)
            }
            /// 取消选中
            cell.cancleSelectGoodsGroupBlock = { [weak self] in
                self?.selectedProperties = self?.comboPreSelectedProperties ?? Array(repeating: "", count: self?.lifeModel.skuPrimaryProperty.count ?? 0)
                self?.deSelectedGoodsGroupCell()
                /// 待定
                //                self?.selectedSku = nil
                //                self?.collectionView.reloadData()
                ///之前逻辑
                self?.commonRefresh()
            }
            return cell
        case .skuCounter:
            //购买数量设置
            let cell = collectionView.dequeueReusableCell(withClass: SKUCounterCell.self, for: indexPath)
            if let salesLimitModel = selectedSku?.salesLimitModel,
               salesLimitModel.limit > 0, !self.isChoseComb {
                cell.isPreSales = true
                if SiSYPHEAuth.isSignIn {
                    cell.buyLimitLable.setTitle("限购: 每个用户可购买的最大数量为\(salesLimitModel.limit)（已购买\(salesLimitModel.purchased)）", for: .normal)
                } else {
                    cell.buyLimitLable.setTitle("限购: 每个用户可购买的最大数量为\(salesLimitModel.limit)", for: .normal)
                }
            } else {
                cell.isPreSales = false
                cell.buyLimitLable.setTitle("", for: .normal)
            }
            cell.contentView.isHidden = actionStyle == .advanceGoodsDetail
            cell.counter.number = amount
            cell.counter.maxNumber = min(999, stock)
            cell.countUpdated = { [weak self] count in
                guard let self = self else { return }
                self.amount = count
            }
            return cell
        case .activity:
            //优惠活动
            let cell = collectionView.dequeueReusableCell(withClass: SKUPromotionCell.self, for: indexPath)
            cell.delegate = self
            
            var goodsActivity = selectedSku?.goodsActivityDTOS
            if isChoseComb {
                goodsActivity = selectedCombSku?.goodsActivityDTOS
            }
            
            cell.activities = goodsActivity
            cell.selectedActivity = selectedActivity
            cell.selectionClosure = { [weak self] activity in
                guard let self = self else { return }
                SILoading.loading()
                self.isUserActivityChoose = true
                self.selectedActivity = activity
                self.userCancelAll = 0
                self.resetSelected()
                self.getCalcActivePrice()
            }
            return cell
        }
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        if sectionModel.count <= indexPath.section {
            return .zero
        }
        let cellType:SKUComponentSectionType = sectionModel[indexPath.section].model
        switch cellType {
        case .gift:
            return CGSize(width: QWidthScreen, height: QHeightZero)
        case .sku:
            let primaryModel = lifeModel.skuPrimaryProperty[indexPath.section - 1]
            let value = primaryModel.propertyValues[safe: indexPath.item] ?? ""
            var otherValues = selectedProperties
            if otherValues.count > indexPath.section - 1 {
                otherValues.remove(at: indexPath.section - 1)
            }
            let displayModel = SKUDisplayModel(value: value,
                                               otherSelectedValues: otherValues,
                                               lifeModel: lifeModel)
            return SKUPropertyValueCell.cellSize(by: displayModel.displayName)
        case .skuGoodsGroup:
            var height: CGFloat = QHeightZero
            if lifeModel.isComboGoods {
                let item = lifeModel.groupGoodsList.last
                height = (item?.frame.maxY ?? 0) + 16 + 24 + 12
            }
            return CGSize(width: QWidthScreen, height: height)
        case .skuCounter:
            if let salesLimitModel = selectedSku?.salesLimitModel,
               salesLimitModel.limit > 0 {
                return SKUCounterCell.size(preSales: true)
            } else {
                return SKUCounterCell.size(preSales: false)
            }
        case .activity:
            
            var goodsActivity = selectedSku?.goodsActivityDTOS
            if isChoseComb {
                goodsActivity = selectedCombSku?.goodsActivityDTOS
            }
            
            return SKUPromotionCell.cellSize(goodsActivity)
        }
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        if sectionModel.count <= section {
            return .zero
        }
        if let cellType:SKUComponentSectionType = sectionModel[safe: section]?.model, cellType == .sku {
            return 16
        }
        return 0
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        if sectionModel.count <= section {
            return .zero
        }
        if let cellType:SKUComponentSectionType = sectionModel[safe: section]?.model, cellType == .sku {
            return 12
        }
        return 0
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        insetForSectionAt section: Int) -> UIEdgeInsets {
        if sectionModel.count <= section {
            return .zero
        }
        if let cellType:SKUComponentSectionType = sectionModel[safe: section]?.model {
            if cellType == .sku {
                return UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
            } else if cellType == .skuGoodsGroup {
                return UIEdgeInsets(top: 8, left: 0, bottom: 0, right: 0)
            }
        }
        
        return .zero
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        viewForSupplementaryElementOfKind kind: String,
                        at indexPath: IndexPath) -> UICollectionReusableView {
        if sectionModel.count <= indexPath.section {
            return UICollectionReusableView()
        }
        let cellType:SKUComponentSectionType = sectionModel[indexPath.section].model
        if cellType == .sku && kind == UICollectionView.elementKindSectionHeader {
            let nameView = collectionView.dequeueReusableSupplementaryView(ofKind: kind,
                                                                           withClass: SKUPropertyNameView.self,
                                                                           for: indexPath)
            let name = lifeModel.skuPrimaryProperty[safe: indexPath.section - 1]?.propertyName ?? ""
            nameView.titleLabel.text = name
            return nameView
        }
        return UICollectionReusableView()
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        referenceSizeForHeaderInSection section: Int) -> CGSize {
        if sectionModel.count <= section {
            return .zero
        }
        let cellType:SKUComponentSectionType = sectionModel[safe: section]?.model ?? .activity
        if cellType == .sku {
            return SKUPropertyNameView.size
        }
        return .zero
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if sectionModel.count <= indexPath.section {
            return
        }
        if let cellType:SKUComponentSectionType = sectionModel[safe: indexPath.section]?.model, cellType != .gift {
            deSelectedGoodsGroupCell() // 取消选中组合
            
            // 切换规格，情况数量。除了购物车列表页切换规格、文章详情一键购买切换规格
            if actionStyle != .modify && actionStyle != .articleModify {
                amount = (stock > 0 ? 1 : 0)
            }
            
            if let property = lifeModel.skuPrimaryProperty[safe: indexPath.section - 1], let value = property.propertyValues[safe: indexPath.item] {
                selectedProperties[indexPath.section - 1] = value
            }
            
            let propertiesCount = selectedProperties.count(where: { !$0.isEmpty })
            if propertiesCount == lifeModel.skuPrimaryProperty.count { // 当选中完整的SKU时,需要selectedSku
                for sku in lifeModel.skus {
                    if sku.primaryProperty.replacingOccurrences(of: "-", with: "") ==
                        selectedProperties.joined().replacingOccurrences(of: "-", with: "") {
                        selectedSku = sku
                        commonRefresh()
                        break
                    }
                }
            } else {
                refresh()
            }
        }
        
    }
    
    // UICollectionView 的取消选中操作时调用的函数
    func collectionView(_ collectionView: UICollectionView, didDeselectItemAt indexPath: IndexPath) {
        if sectionModel.count <= indexPath.section {
            return
        }
        
        if let cellType:SKUComponentSectionType = sectionModel[safe: indexPath.section]?.model {
            switch cellType {
            case .sku,.skuGoodsGroup:
                /// 如果没隐藏提示选中规格
                if self.selDesLabel.isHidden == false {
                    self.selDesLabel.text = "已选：请选择规格"
                }
            default:
                break
            }
            
            if cellType == .sku {
                selectedProperties[indexPath.section - 1] = ""
                selectedSku = nil
                refresh()
            }
        }
        
    }
    
    //  设置 UICollectionView 是否允许选中。返回结果：true 可以选择 、 false 不可以选择
    func collectionView(_ collectionView: UICollectionView, shouldSelectItemAt indexPath: IndexPath) -> Bool {
        if sectionModel.count <= indexPath.section {
            return false
        }
        if let cellType:SKUComponentSectionType = sectionModel[safe: indexPath.section]?.model {
            if cellType != .sku { return false }
            guard let selectedIndexPaths = collectionView.indexPathsForSelectedItems else { return true }
            if selectedIndexPaths.contains(indexPath) { return false }
            let primaryModel = lifeModel.skuPrimaryProperty[safe: indexPath.section - 1]
            if let value = primaryModel?.propertyValues[safe: indexPath.item] {
                var otherValues = selectedProperties
                if otherValues.count > indexPath.section - 1 {
                    otherValues.remove(at: indexPath.section - 1)
                }
                let displayModel = SKUDisplayModel(value: value, otherSelectedValues: otherValues, lifeModel: lifeModel)
                if displayModel.offline { // 当下架时,不可选中
                    return false
                }
                // 当选中A时,按钮切换B要取消A
                for selectedPath in selectedIndexPaths {
                    if selectedPath.section == indexPath.section {
                        collectionView.deselectItem(at: selectedPath, animated: false)
                    }
                }
                return true
            }
        }
        
        return false
    }
    
    //  设置 UICollectionView 是否允许取消选中
    // 只有一个规格的时候不允许取消选中
    func collectionView(_ collectionView: UICollectionView, shouldDeselectItemAt indexPath: IndexPath) -> Bool {
        if sectionModel.count <= indexPath.section {
            return false
        }
        if let cellType:SKUComponentSectionType = sectionModel[safe: indexPath.section]?.model, cellType == .gift  {
            return true
        }
        return lifeModel.skus.count > 1
    }
    
    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        endEditing(true)
    }
    
}

// MARK: - BaseCellDelegate
extension SKUComponent: BaseCellDelegate {
    func action(model: Any?) {
        if let activityModel = model as? ProductActivityModel {
            let selectGiftVC = ActivityGiftsVC()
            selectGiftVC.selectedGiftsModelsBlock = { [weak self] giftsModels in
                guard let self = self else { return }
                self.userCancelAll = (giftsModels.count <= 0 ? 1 : 0)
                self.selectedGiftModels = giftsModels
                self.resetActivity(giftStatus: (giftsModels.count > 0).int)
            }
            activityModel.buyAmount = max(1, amount)
            selectGiftVC.selectedGiftModels = selectedGiftModels
            selectGiftVC.userCancelAll = userCancelAll
            selectGiftVC.isChoseComb = isChoseComb
            selectGiftVC.activityModel = activityModel
            QLink.link(selectGiftVC)
        }
    }
    
    func resetActivity(giftStatus: Int = 0) {
        selectedActivity?.giftStatus = giftStatus
        
        var goodsActivity = selectedSku?.goodsActivityDTOS
        if isChoseComb {
            goodsActivity = selectedCombSku?.goodsActivityDTOS
        }
        
        if let selectedActivityIndex = goodsActivity?.firstIndex(where: { $0.activityCode == selectedActivity?.activityCode }) {
            selectedSku?.goodsActivityDTOS?[selectedActivityIndex] = selectedActivity!
            refresh()
        }
        
    }
}
