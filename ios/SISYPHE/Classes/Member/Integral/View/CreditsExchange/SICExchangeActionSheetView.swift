//
//  SICExchangeActionSheetView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/7/26.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import SiSYPHEBase

class SICExchangeActionSheetView: SIActionSheetView {
    
    var viewModel = SICEViewModel()
    
    ///兑换袋总数
    public var totalCount: Int = 0 {
        didSet{
            navigationBar.title = totalCount < 1 ? "积分兑换袋" : "积分兑换袋(\(totalCount))"
        }
    }
    
    lazy var navigationBar = SITopNavigationView().then { bar in
        bar.title = "积分兑换袋"
        bar.backgroundColor = .clear
    }
    
    lazy var tableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.delegate = self
        tableView.dataSource = self
        tableView.tableFooterView = UIView()
        tableView.separatorStyle = .none
        tableView.backgroundColor = .clear
        tableView.showsVerticalScrollIndicator = false
        tableView.contentInsetAdjustmentBehavior = .never
        tableView.cornerRadius = SpacingMacro.radius_s
        tableView.register(cellWithClass: SICreditsExchangeCell.self)
    }
    
    ///全选
    lazy var allSelectButton = NoHighlightButton(type: .custom).then { button in
        button.setTitle("全选", for: .normal)
        button.setImage(UIImage.creatOptionImage(.checkBox), for: .normal)
        button.setImage(UIImage.creatOptionImage(.checkBox, true), for: .selected)
        button.titleLabel?.font = .font_body_02_400()
        button.setTitleColor(.color_text_icon_black_4, for: .normal)
    }
    
    lazy var allCountLabel = SILabel().then { label in
        label.text = "合计: 0积分"
        label.textColor = .color_text_icon_black_1
    }
    
    lazy var goToButton = SIBoxButton(type: .solid, size: .L).then { button in
        button.setTitle("去兑换", .normal)
        button.isEnabled = false
        button.addTarget(self, action: #selector(gotoPayCount), for: .touchUpInside)
    }
    
    ///列表空提示
    lazy var emptyLabel = UILabel(text: "可多个商品一起兑换\n赶紧添加商品试试吧").then { label in
        label.textColor = .color_text_icon_black_4
        label.font = .font_body_03_400()
        label.textAlignment = .center
        label.numberOfLines = 2
        label.isHidden = false
    }
    
    ///当前可用积分
    lazy var canUseLabel = UILabel().then { label in
        label.text = "当前可用积分:0"
        label.textColor = .color_text_icon_black_1
        label.font = .font_body_02_500()
    }
    
    ///底部操作系统
    lazy var bottomView = UIView().then { view in
        view.backgroundColor = .white
        view.layer.masksToBounds = false
        view.layer.shadowColor = UIColor.xBlack(0.05).cgColor
        view.layer.shadowOffset = CGSize(width: 0, height: -4)
        view.layer.shadowRadius = 8
        view.layer.shadowOpacity = 1.0
        view.addSubviews([allSelectButton, allCountLabel, goToButton, canUseLabel])
        goToButton.snp.makeConstraints { make in
            make.top.equalTo(canUseLabel.snp.bottom)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_m)
            make.bottom.equalToSuperview().inset(SpacingMacro.spacing_m + QHeightBottom)
        }
        
        allSelectButton.snp.makeConstraints { make in
            make.centerY.equalTo(goToButton)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
        }
        
        allCountLabel.snp.makeConstraints { make in
            make.centerY.equalTo(goToButton)
            make.left.equalTo(allSelectButton.snp.right).offset(SpacingMacro.spacing_s)
        }
        
        canUseLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.height.equalTo(UIFont.font_body_02_400().slineHeight)
        }
        
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        allSelectButton.si.imagePosition(at: .left, space: 2.sfit)
    }
    
    override func viewLayout() {
        contentView.backgroundColor = .color_background_gray_1
        
        contentHeight = QHeightScreen * 0.6
        
        let left0 = UIButton(type: .custom)
        left0.setImage(UIImage.kitIcon(.close_regular), for: .normal)
        
        let right0 = UIButton(type: .custom)
        right0.setTitle("全部清空", for: .normal)
        right0.setTitleColor(.color_text_icon_black_1, for: .normal)
        right0.titleLabel?.font = .font_label_02_400()
        
        // 添加左侧按钮
        navigationBar.addLeftButton(barButton: left0) { [weak self] in
            guard let `self` = self else { return }
            self.dismiss()
        }
        
        // 添加右侧按钮
        navigationBar.addRightButton(barButton: right0) { [weak self] in
            guard let `self` = self else { return }
            ///全部清空
            
            let altert = SIDialog(title: "是否清空兑换袋？", content: "", true)
            let cancleAction = SiDialogAction(title: "取消", style: .cancle) {
            }
            let comfirmAction = SiDialogAction(title: "确认", style: .confirm) {
                self.viewModel.fetchDelAllIntegralProduct()
            }
            altert.alertActions = [cancleAction,comfirmAction]
            altert.showAlert()
            
            
        }
        
        contentView.addSubview(navigationBar)
        navigationBar.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
        
        contentView.addSubview(tableView)
        contentView.addSubview(bottomView)
        
        tableView.snp.makeConstraints { make in
            make.top.equalTo(navigationBar.snp.bottom)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_xs)
            make.bottom.equalTo(bottomView.snp.top)
        }
        
        bottomView.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
        }
        
        contentView.addSubview(emptyLabel)
        emptyLabel.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
        
        fetchGoodsList()
    }
    
    override func bind() {
        
        ///兑换袋数量
        SICEViewModel.share.goodsCount.asDriver().skip(1).drive(onNext: { [weak self] num in
            guard let self = self else { return }
            self.totalCount = num
        }).disposed(by: rx.disposeBag)
        
        ///数据列表
        viewModel.goodsList.asDriver().skip(1).drive(onNext: { [weak self] list in
            guard let `self` = self else { return }
            //TODO: - 更新数据 - 要本地保存
            //获取默认选中的商品
            self.getGoodsSelected()
            self.tableView.reloadData()
            self.emptyLabel.isHidden = !list.isEmpty
            
            let recordAllSelected = QData.creditsiCache.string(forKey: QKeys.creditsSelectedRecord.rawValue)
            if (recordAllSelected.isEmpty || recordAllSelected == "true") && !list.isEmpty {
                ///第一次进入默认全选
                self.allSelectButton.isSelected = true
            }
            
        }).disposed(by: rx.disposeBag)
        
        ///可用积分
        viewModel.canUseInteger.asDriver().skip(1).drive(onNext: { [weak self] data in
            guard let `self` = self else { return }
            self.canUseLabel.text = "当前可用积分:\(data.validAmount)"
        }).disposed(by: rx.disposeBag)
        
        ///刷新状态
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            switch status {
            case .endFooterRefresh:
                self?.tableView.si.closeLoading()
            case .noMoreData:
                self?.tableView.si.closeLoading(true)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        viewModel.fetchScreditsExchange(true)
        
        ///当前选中商品列表切换
        viewModel.selectedGoodsList.asDriver().skip(1).drive(onNext: { [weak self] list in
            guard let `self` = self else { return }
            // - 更新底部选中数据 计算合计积分
            self.goToButton.isEnabled = list.count > 0
            self.fetchGoodsList()
        }).disposed(by: rx.disposeBag)
        
        //全部选中
        allSelectButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.toggleAllSelectedState()
        }).disposed(by: self.rx.disposeBag)
        
        ///删除单个商品
        viewModel.delGoodCode.asDriver().skip(1).drive(onNext: { [weak self] dic in
            guard let `self` = self, let productCode = dic["productCode"] as? String, let productType = dic["productType"] as? String, let ruleId = dic["ruleId"] as? Int else { return }
            /// - 更新数据
            
            ///全部
            let newGoodsList = self.viewModel.goodsList.value.filter({
                if let id = $0.stateInfoDTO?.ruleId {
                    return !($0.productCode == productCode && $0.productType == productType && id == ruleId)
                }
                return !($0.productCode == productCode && $0.productType == productType)
            })
            
            ///获取可兑数量
            let canPays = newGoodsList.filter({
                !$0.isTied
            })
            self.viewModel.canPayGoodsNum.accept(canPays.count)
            
            self.viewModel.goodsList.accept(newGoodsList)
            
            ///选中
            let newSelecteds = self.viewModel.selectedGoodsList.value.filter({
                if let id = $0.stateInfoDTO?.ruleId {
                    return !($0.productCode == productCode && $0.productType == productType && id == ruleId)
                }
                return !($0.productCode == productCode && $0.productType == productType)
            })
            self.viewModel.selectedGoodsList.accept(newSelecteds)
            
            SICEViewModel.share.fetchScreditsExchangeAllCount()
            
            ///删除本地选中记录
            QData.creditsiCache.removeValue(forKey: productCode)
            
            self.tableView.reloadData {
                
            }
            
        }).disposed(by: rx.disposeBag)
        
        ///去兑换时，检测当前商品是否符合
        viewModel.noCheckGoodsList.asDriver().skip(1).drive(onNext: { [weak self] list in
            guard let `self` = self else { return }
            ///判断一下数据
            if list.isEmpty {
                ///创建
                self.openCreateOrderList()
            } else {
                ///修改弹窗
                self.showViewDialog()
            }
            
        }).disposed(by: rx.disposeBag)
        
    }
    
    //MARK: - 获取当前本地的选中商品
    func getGoodsSelected() {
        
        ///选中
        let newSelecteds = viewModel.goodsList.value.filter({
            $0.selected
        })
        viewModel.selectedGoodsList.accept(newSelecteds)
        
    }
    
    //MARK: - 全部选中切换
    func toggleAllSelectedState() {
        allSelectButton.isSelected = !allSelectButton.isSelected
        ///全部选中
        viewModel.goodsList.value.forEach({
            
            ///剔除下架 抢光的
            if !($0.stateInfoDTO?.isSellOut ?? false) && !($0.stateInfoDTO?.shelfStatus != .UP) {
                $0.selected = self.allSelectButton.isSelected
                QData.creditsiCache.set(value: self.allSelectButton.isSelected, forKey: $0.productCode)
            } else {
                QData.creditsiCache.set(value: false, forKey: $0.productCode)
            }
            
        })
        if allSelectButton.isSelected {
            
            let selecteds = viewModel.goodsList.value.filter({
                return !($0.stateInfoDTO?.isSellOut ?? false) && !($0.stateInfoDTO?.shelfStatus != .UP)
            })
            
            viewModel.selectedGoodsList.accept(selecteds)
        } else {
            viewModel.selectedGoodsList.accept([])
        }
        
        ///记录全选按钮状态
        QData.creditsiCache.set(string: allSelectButton.isSelected ? "true" : "false", forKey: QKeys.creditsSelectedRecord.rawValue)
        
        tableView.reloadData()
    }
    
    ///去兑换
    @objc func gotoPayCount() {
        //TODO: - 需要转换模型
        
        ///检测是否有不符合的商品
        viewModel.fetchCheckIntegralBagProduct(list: viewModel.selectedGoodsList.value)
        
    }
    
    /// 跳转创建订单
    func openCreateOrderList() {
        //TODO: - 应该替换为路由
        var sureModels = [SIIntegralConfirmOrderInfoModel]()
        viewModel.selectedGoodsList.value.forEach({
            
            let infoModel = SIIntegralConfirmOrderInfoModel()
            infoModel.needValue = $0.stateInfoDTO?.needValue.double() ?? 0.0
            infoModel.productImg = $0.productImgList?.first ?? ""
            infoModel.productCode = $0.productCode
            infoModel.productName = $0.productName
            infoModel.productType = $0.productType
            infoModel.ruleId = $0.stateInfoDTO?.ruleId
            infoModel.number = $0.number
            sureModels.append(infoModel)
        })
        
        let vc = SIIntegralConfirmOrderVC()
        vc.viewModel.inputList = sureModels
        si.getCurrentVC()?.navigationController?.pushViewController(vc, animated: true)
        
        ///移除兑换袋
        dismiss()
    }
    
    /// 计算总积分 - 全选状态
    func fetchGoodsList() {
        var allCredits = NSDecimalNumber(integerLiteral: 0)
        viewModel.selectedGoodsList.value.forEach({
            let credits = NSDecimalNumber(string: $0.stateInfoDTO?.needValue)
            let count = NSDecimalNumber(integerLiteral: $0.number)
            allCredits = allCredits.adding(credits.multiplying(by: count))
        })
        setAllCount(allCredits.floatValue)
        
        ///判断是否已经全选
        if viewModel.selectedGoodsList.value.count == viewModel.canPayGoodsNum.value && 
            viewModel.selectedGoodsList.value.count != 0 {
            allSelectButton.isSelected = true
            ///记录全选按钮状态
            QData.creditsiCache.set(string: "true", forKey: QKeys.creditsSelectedRecord.rawValue)
        } else {
            ///如果当前为全选 需要取消
            allSelectButton.isSelected = false
            ///记录全选按钮状态
            QData.creditsiCache.set(string: "false", forKey: QKeys.creditsSelectedRecord.rawValue)
        }
        
    }
    
    //设置合计积分
    func setAllCount(_ count: Float) {
        let needValueStr = hasDecimal(count) ? String(format: "%.2f积分", count) : "\(count.int)积分"
        let countAtt = NSMutableAttributedString(string: "合计: \(needValueStr)")
        countAtt.setAttributes([.font: UIFont.font_body_02_400()], range: NSRange(location: 0, length: 3))
        countAtt.setAttributes([.font: UIFont.font_body_02_500(), .foregroundColor: UIColor.color_text_icon_brand_secondary], range: NSRange(location: 3, length: countAtt.length - 3))
        allCountLabel.attributedText = countAtt
    }
    
    ///判断是否有小数
    func hasDecimal(_ number: Float) -> Bool {
        if number == 0 {
            return false
        }
        return number != floor(number)
    }
    
    //MARK: - 选择兑换数量检测
    func showViewDialog() {
        
        if !viewModel.noCheckGoodsList.value.isEmpty {
            let mainView = SICESelectedCheckView()
            mainView.setupModels(viewModel.noCheckGoodsList.value)
            
            let altert = SIDialog(title: "以下选中商品超出可兑换数量，请修改数量后再兑换", main: mainView)
            let comfirmAction = SiDialogAction(title: "确认修改", style: .other) {
                ///修改列表的数据
                self.fetchBatchModifySelectedGoodsList(mainView.models)
            }
            let cancleAction = SiDialogAction(title: "暂不修改", style: .cancle) {
                
            }
            altert.alertActions = [cancleAction,comfirmAction]
            altert.showAlert()
        }
        
    }
    
    func fetchBatchModifySelectedGoodsList(_ models: [IntegralGoodsModel]) {
        viewModel.fetchBatchSetProductNum(list: models) {
            ///修改成功
            self.sureModifySelectedGoodsList(models)
        }
    }
    
    ///确认修改后，修改本地选中列表中的商品数量
    func sureModifySelectedGoodsList(_ models: [IntegralGoodsModel]) {
        
        for elementA in viewModel.selectedGoodsList.value {
            if let elementB = models.first(where: { $0.productCode == elementA.productCode && $0.productType == elementA.productType && $0.stateInfoDTO?.ruleId == elementA.stateInfoDTO?.ruleId }) {
                elementA.number = elementB.number
            }
        }
        
        tableView.reloadData()
        
    }
    
    //super func
    override func dismissCompletion() {
        removeFromSuperview()
    }
}

extension SICExchangeActionSheetView: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.goodsList.value.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SICreditsExchangeCell.self)
        if let model = viewModel.goodsList.value[safe: indexPath.row] {
            cell.setupModel(model)
        }
        cell.delegate = self
        cell.bottomLine.isHidden = indexPath.row == viewModel.goodsList.value.count - 1
        cell.isFirstOne = indexPath.row == 0
        return cell
    }
    
    func tableView(_ tableView: UITableView, canEditRowAt indexPath: IndexPath) -> Bool {
        return true
    }
    
    func tableView(_ tableView: UITableView, willBeginEditingRowAt indexPath: IndexPath) {
        tableView.setEditing(false, animated: true)
    }

    func tableView(_ tableView: UITableView, trailingSwipeActionsConfigurationForRowAt indexPath: IndexPath) -> UISwipeActionsConfiguration? {
        let deleteAction = UIContextualAction(style: .normal, title: "删除") { action, view, completionHandler in
            tableView.dataSource?.tableView?(tableView, commit: .delete, forRowAt: indexPath)
        }
        deleteAction.backgroundColor = .xE91331
        return UISwipeActionsConfiguration(actions: [deleteAction])
    }

    func tableView(_ tableView: UITableView,
                   commit editingStyle: UITableViewCell.EditingStyle,
                   forRowAt indexPath: IndexPath) {
        
        if editingStyle == .delete, let model = viewModel.goodsList.value[safe: indexPath.row] {
            // 删除商品
            viewModel.fetchDelIntegralProduct(productType: model.productType, productCode: model.productCode, ruleId: model.stateInfoDTO?.ruleId ?? 0)
        }
        
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        ///跳转商详
        if let model = viewModel.goodsList.value[safe: indexPath.row], model.stateInfoDTO?.shelfStatus == .UP {
            let detailVC = IntegralGoodsDetailVC()
            detailVC.goodsModel = model
            si.getCurrentVC()?.navigationController?.pushViewController(detailVC, animated: true)
            dismiss()
        }
        
    }
    
}

//Cell点击事件
extension SICExchangeActionSheetView: BaseCellDelegate {
    
    func action(model: Any?, additionalModel: Any?) {
        ///切换选中
        if let goodsModel = model as? IntegralGoodsModel, let selected = additionalModel as? Bool {
            var selectedGoods = viewModel.selectedGoodsList.value
            selectedGoods.removeAll(where: { $0.productCode == goodsModel.productCode })
            if selected {
                selectedGoods.append(goodsModel)
            }
            
            ///本地记录选中状态
            QData.creditsiCache.set(value: selected, forKey: goodsModel.productCode)
            
            viewModel.selectedGoodsList.accept(selectedGoods)
        }
    }
    
}

extension SICExchangeActionSheetView: UIScrollViewDelegate {
    
    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        ///滚动 收掉键盘
        endEditing(true)
    }
    
}
