//
//  ElectronicTicketVC.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import Differentiator

import UIKit
import SiSYPHEUIKit


class ElectronicTicketVC: SBaseViewController {
    var dataList = [SectionModel<String, ElectronicTicketModel>]() {
        didSet {
            customTableView.si.reloadDataWithStyle()
            DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.25) {[weak self] in
                self?.customTableView.height = QHeightScreen-NavBarHeight-(self?.bottomView.height ?? 0)
            }
        }
    }

    var model: OfflineOrderModel? {
        didSet {
            if let orderModer = model {
                if orderModer.isCard {
                    dataList = coverToCardReceiptModel()
                } else {
                    dataList = coverToGoodsReceiptModel()
                }
            }
            self.headerView.model = model
        }
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        setUpUI()
    }

    private func setUpUI() {
        customTitle = "电子小票预览"
        let bottomHeight: CGFloat = 96
        customTableView.frame = CGRect(x: 0, y: NavBarHeight, width: QWidthScreen, height: 10000)
        bottomView.frame = CGRect(x: 0, y: QHeightScreen-bottomHeight, width: QWidthScreen, height: bottomHeight)
        view.addSubview(customTableView)
        view.addSubview(bottomView)
        
        bottomView.si.addTopShadow(color: UIColor.adapterColor("#808080", 0.2), shadowPathRect: CGRect(x: 0, y: -2, width: QWidthScreen, height: 8), shadowRadius: 8, shadowOpacity: 1)

    }

    // 获取商品小票模型
    private func coverToGoodsReceiptModel() -> [SectionModel<String, ElectronicTicketModel>] {
        var items = [SectionModel<String, ElectronicTicketModel>]()
        guard let orderModer = model else { return [] }
        let timeSection = setupSectionModel(title: "下单时间：", content: orderModer.createTime)
        let propertySection = SectionModel(model: "属性", items: [ElectronicTicketModel()])

        // 商品组合一起
        var goodsSection: SectionModel<String, ElectronicTicketModel> {
            var goods = [ElectronicTicketModel]()
            /// 商品
            for item in orderModer.goodsList {
                let elc = ElectronicTicketModel()
                elc.title = item.name
                elc.content = "¥" + item.tradeAmount.priceString
                elc.amount = "¥" + item.originalPrice.priceString
                elc.num = "\(item.num)"
                elc.discout = "-¥" + item.preferentialAmount.priceString
                goods.append(elc)
            }

            /// 附加商品
            for item in orderModer.additionalList {
                let elc = ElectronicTicketModel()
                elc.title = "【加】\(item.name)"
                elc.content = "¥" + item.tradeAmount.priceString
                elc.amount = "¥" + item.originalPrice.priceString
                elc.num = "\(item.num)"
                elc.discout = "-¥" + item.preferentialAmount.priceString
                goods.append(elc)
            }
            let model = SectionModel(model: "商品", items: goods)
            return model
        }

        var giftSection: SectionModel<String, ElectronicTicketModel> {
            var gifts = [ElectronicTicketModel]()
            if !orderModer.giftList.isEmpty {
                gifts.append(ElectronicTicketModel())
            }
            for (index, item) in orderModer.giftList.enumerated() {
                let elc = ElectronicTicketModel()
                elc.title = "\(index + 1)、\(item.name)"
                gifts.append(elc)
            }
            let model = SectionModel(model: "赠品", items: gifts)
            return model
        }

        let totalSection = setupSectionModel(title: "合计：", content: "¥" + orderModer.tradeAmountSum.priceString)
        let priceSection = setupSectionModel(title: "应付金额：", content: "¥" + orderModer.tradeAmount.priceString)
        let tradeSection = setupSectionModel(title: "实收金额：", content: "¥" + orderModer.realAmount.priceString)
        let smallSection = setupSectionModel(title: "抹零：", content: "¥" + orderModer.smallChangeAmount.priceString)
        let rebackSection = setupSectionModel(title: "找零：", content: "¥" + orderModer.changeAmount.priceString)
        
        var disSection: SectionModel<String, ElectronicTicketModel> {
            var preferentials = [ElectronicTicketModel]()
            if !orderModer.preferentialDetailList.isEmpty || orderModer.preferentialCouponAmount != 0{
                preferentials.append(ElectronicTicketModel())
            }
            for item in orderModer.preferentialDetailList {
                let elc = ElectronicTicketModel()
                elc.title = item.name
                elc.content = "-¥" + item.amount.priceString
                preferentials.append(elc)
            }
            
            if orderModer.preferentialCouponAmount != 0 {
                let elc = ElectronicTicketModel()
                elc.title = "优惠券"
                elc.content = "-¥" + orderModer.preferentialCouponAmount.priceString
                preferentials.append(elc)
            }
            
            let model = SectionModel(model: "优惠活动：", items: preferentials)
            return model
        }

        var paySection: SectionModel<String, ElectronicTicketModel> {
            var pays = [ElectronicTicketModel]()
            if !orderModer.payInfoList.isEmpty {
                pays.append(ElectronicTicketModel())
            }
            for item in orderModer.payInfoList {
                let elc = ElectronicTicketModel()
                if !item.cardCode.isEmpty {
                    elc.title = "\(item.name) \(item.cardCode)"
                } else {
                    elc.title = item.name
                }
                elc.content = "¥" + item.amount.priceString
                pays.append(elc)
            }

            let model = SectionModel(model: "支付方式：", items: pays)
            return model
        }

        var sorceSection: SectionModel<String, ElectronicTicketModel> {
            var sorces = [ElectronicTicketModel]()
            let sor = ElectronicTicketModel()
            sor.content = orderModer.predictIntegral.priceString
            sorces.append(sor)

            let notice = ElectronicTicketModel()
            notice.title = "（\(orderModer.integralShowMark)）"
            sorces.append(notice)
            let model = SectionModel(model: "本次积分：", items: sorces)
            return model
        }
        
        items.append(timeSection)
        items.append(propertySection)
        items.append(goodsSection)
        items.append(giftSection)
        items.append(totalSection)
        items.append(priceSection)
        items.append(tradeSection)
        if orderModer.changeAmount != 0 {
            items.append(rebackSection)
        }
        if orderModer.smallChangeAmount != 0 {
            items.append(smallSection)
        }
        items.append(disSection)
        items.append(paySection)
        items.append(sorceSection)
        
        return items
    }

    // 获取储值卡
    private func coverToCardReceiptModel() -> [SectionModel<String, ElectronicTicketModel>] {
        var items = [SectionModel<String, ElectronicTicketModel>]()
        guard let orderModer = model else { return [] }

        let timeSection = setupSectionModel(title: "下单时间：", content: orderModer.createTime)
        items.append(timeSection)

        // 单卡展示样式不同
        if orderModer.askCardList.count == 1 && orderModer.askCardList.first?.num == 1 {
            var cards = [ElectronicTicketModel]()
            let cardNo = ElectronicTicketModel()
            cardNo.title = "卡号："
            cardNo.content = orderModer.askCardList.first?.cardCode ?? ""
            cards.append(cardNo)

            let elcType = ElectronicTicketModel()
            elcType.title = "卡类型："
            elcType.content = orderModer.askCardList.first?.askCardTypeName ?? "储值卡"
            cards.append(elcType)

            let model = SectionModel(model: "储值卡", items: cards)
            items.append(model)
        } else {
            /// 储值卡
            for item in orderModer.askCardList {
                var cards = [ElectronicTicketModel]()
                let elcNo = ElectronicTicketModel()
                elcNo.title = "卡号："
                elcNo.content = item.cardCode
                cards.append(elcNo)

                let elcType = ElectronicTicketModel()
                elcType.title = "卡类型："
                elcType.content = item.askCardTypeName
                cards.append(elcType)

                let elc = ElectronicTicketModel()
                elc.title = "单卡充值金额："
                elc.content = fetchDisplayPrice(price: item.amount)
                cards.append(elc)

                let elcNum = ElectronicTicketModel()
                elcNum.title = "充值张数："
                elcNum.content = "\(item.num)"
                cards.append(elcNum)

                let model = SectionModel(model: "储值卡", items: cards)
                items.append(model)
            }
        }

        var giftSection: SectionModel<String, ElectronicTicketModel> {
            var gifts = [ElectronicTicketModel]()
            if !orderModer.giftList.isEmpty {
                gifts.append(ElectronicTicketModel())
            }
            for (index, item) in orderModer.giftList.enumerated() {
                let elc = ElectronicTicketModel()
                elc.title = "\(index + 1)、\(item.name)"
                gifts.append(elc)
            }
            let model = SectionModel(model: "赠品", items: gifts)
            return model
        }

        let totalSection = setupSectionModel(title: "合计：", content: fetchDisplayPrice(price: orderModer.tradeAmountSum))
        let tradePrice = setupSectionModel(title: "应付金额：", content: fetchDisplayPrice(price: orderModer.tradeAmount))
        let disCountPrice = setupSectionModel(title: "优惠金额：", content: fetchDisplayPrice(price: orderModer.preferentialAmount))
        let realPrice = setupSectionModel(title: "实收金额：", content: fetchDisplayPrice(price: orderModer.realAmount))
        let rebackSection = setupSectionModel(title: "找零：", content: "¥" + orderModer.changeAmount.priceString)

        var disSection: SectionModel<String, ElectronicTicketModel> {
            var preferentials = [ElectronicTicketModel]()
            if !orderModer.preferentialDetailList.isEmpty || orderModer.preferentialCouponAmount != 0 {
                preferentials.append(ElectronicTicketModel())
            }
            for item in orderModer.preferentialDetailList {
                let elc = ElectronicTicketModel()
                elc.title = item.name
                elc.content = fetchDisplayPrice(price: item.amount, isSub: true)
                preferentials.append(elc)
            }
            
            if orderModer.preferentialCouponAmount != 0 {
                let elc = ElectronicTicketModel()
                elc.title = "优惠券"
                elc.content = "-¥" + orderModer.preferentialCouponAmount.priceString
                preferentials.append(elc)
            }
            
            let model = SectionModel(model: "优惠活动：", items: preferentials)
            return model
        }

        var paySection: SectionModel<String, ElectronicTicketModel> {
            var pays = [ElectronicTicketModel]()
            if !orderModer.payInfoList.isEmpty {
                pays.append(ElectronicTicketModel())
            }
            for item in orderModer.payInfoList {
                let elc = ElectronicTicketModel()
                if !item.cardCode.isEmpty {
                    elc.title = "\(item.name) \(item.cardCode)"
                } else {
                    elc.title = item.name
                }
                elc.content = fetchDisplayPrice(price: item.amount)
                pays.append(elc)
            }

            let model = SectionModel(model: "支付方式：", items: pays)
            return model
        }

        items.append(contentsOf: [giftSection, totalSection, tradePrice, realPrice, rebackSection, disCountPrice , disSection, paySection])

        return items
    }

    private func setupSectionModel(title: String, content: String) -> SectionModel<String, ElectronicTicketModel> {
        let timeItem = ElectronicTicketModel()
        timeItem.content = content
        return SectionModel(model: title, items: [timeItem])
    }
    
    private func fetchDisplayPrice(price: Double, isSub: Bool = false) -> String {
        if isSub {
            return "-¥" + price.priceString
        } else {
            return "¥" + price.priceString
        }
    }
    
    // MARK: - lazy

    private lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self

        let bgImageView = UIImageView(image: UIImage(named: "electronic_ticke_bg"))
        bgImageView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
        view.backgroundView = bgImageView

        view.contentInset = UIEdgeInsets.zero

        view.si.registerHeaderFooterClass(ElectronicTicketGoodsLineView.self)
        view.accessibilityValue = kShopOrderListValue
        view.register(cellWithClass: ElectronicTicketCell.self)
        view.register(cellWithClass: ElectronicTicketGoodsCell.self)
        view.register(cellWithClass: ElectronicTicketGoodsHeaderCell.self)
        view.register(cellWithClass: ElectronicTicketSubCell.self)
        view.register(cellWithClass: ElectronicTicketIntegralCell.self)

        view.estimatedRowHeight = 266
        view.tableHeaderView = self.headerView
        return view
    }()

    private lazy var headerView: ElectronicTicketHeaderView = {
        let view = ElectronicTicketHeaderView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 335))
        return view
    }()

    private lazy var bottomView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        view.addSubview(self.saveButton)
        saveButton.snp.makeConstraints { make in
            make.top.equalTo(view).offset(26)
            make.centerX.equalTo(view)
            make.size.equalTo(CGSize(width: 167, height: 44))
        }

        return view
    }()

    private lazy var saveButton = UIButton().then { button in
        button.setTitle("保存至相册", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
        button.titleLabel?.font = .xMedium(16)
        button.layer.cornerRadius = 4
        button.layer.borderColor = UIColor(red: 0.02, green: 0.40, blue: 0.15, alpha: 1.00).cgColor
        button.layer.borderWidth = 1
        button.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.screenSnap()
        }).disposed(by: self.rx.disposeBag)
    }

    func screenSnap() {
        QLoadActivity.share.loading()
        customTableView.swContentScrollCapture({[weak self] capturedImage in
            guard let self = self else { return }
            if let image = capturedImage {
                let size = image.size
                let tempView = UIImageView.init(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QWidthScreen * (size.height/size.width)))
                tempView.borderWidth = 1
                tempView.borderColor = .adapterColor("#DCDCDC")
                tempView.image = image
                tempView.swCapture { capturedImage in
                    QLoadActivity.share.dismiss()
                    if let image = capturedImage {
                        self.imageSave(image: image)
                    }
                }
            }else{
                QLoadActivity.share.dismiss()
            }
        })
    }
    
    func imageSave(image: UIImage) {
        UIImageWriteToSavedPhotosAlbum(image, self, #selector(save(image:didFinishSavingWithError:contextInfo:)), nil)
    }

    @objc func save(image: UIImage, didFinishSavingWithError: NSError?, contextInfo: AnyObject) {
        if didFinishSavingWithError == nil {
            SIToast.makeToast("保存到相册成功")
        } else {
            SIToast.makeToast("保存到相册失败", .failure)
        }
    }
}

extension ElectronicTicketVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return dataList.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let sectionModel = dataList[section]
        return sectionModel.items.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let sectionModel = dataList[indexPath.section]
        if sectionModel.model == "属性" {
            let cell = tableView.dequeueReusableCell(withClass: ElectronicTicketGoodsHeaderCell.self)
            cell.selectionStyle = .none
            return cell
        } else if sectionModel.model == "商品" {
            let cell = tableView.dequeueReusableCell(withClass: ElectronicTicketGoodsCell.self)
            cell.model = sectionModel.items[indexPath.row]
            cell.isLastCell = sectionModel.items.count-1 == indexPath.row
            cell.selectionStyle = .none
            return cell
        } else if sectionModel.model == "赠品" {
            if indexPath.row == 0 {
                let cell = tableView.dequeueReusableCell(withClass: ElectronicTicketCell.self)
                cell.selectionStyle = .none
                cell.titleNameLabel.text = sectionModel.model
                cell.valueLabel.text = ""
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: ElectronicTicketSubCell.self)
                cell.selectionStyle = .none
                cell.disNameLabel.text = sectionModel.items[indexPath.row].title
                cell.valueLabel.text = ""
                return cell
            }
        } else if sectionModel.model == "优惠活动：" {
            if indexPath.row == 0 {
                let cell = tableView.dequeueReusableCell(withClass: ElectronicTicketCell.self)
                cell.selectionStyle = .none
                cell.titleNameLabel.text = sectionModel.model
                cell.valueLabel.text = ""
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: ElectronicTicketSubCell.self)
                let model = sectionModel.items[indexPath.row]
                cell.disNameLabel.text = model.title
                cell.valueLabel.text = model.content
                cell.selectionStyle = .none
                return cell
            }
        } else if sectionModel.model == "支付方式：" {
            if indexPath.row == 0 {
                let cell = tableView.dequeueReusableCell(withClass: ElectronicTicketCell.self)
                cell.selectionStyle = .none
                cell.titleNameLabel.text = sectionModel.model
                cell.valueLabel.text = ""
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: ElectronicTicketSubCell.self)
                cell.selectionStyle = .none
                let model = sectionModel.items[indexPath.row]
                cell.disNameLabel.text = model.title
                cell.valueLabel.text = model.content
                return cell
            }
        } else if sectionModel.model == "本次积分：" {
            if indexPath.row == 0 {
                let cell = tableView.dequeueReusableCell(withClass: ElectronicTicketCell.self)
                cell.selectionStyle = .none
                cell.titleNameLabel.text = sectionModel.model
                cell.valueLabel.text = sectionModel.items.first?.content
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: ElectronicTicketIntegralCell.self)
                cell.selectionStyle = .none
                let model = sectionModel.items[indexPath.row]
                cell.titleNameLabel.text = model.title
                return cell
            }
        } else if sectionModel.model == "储值卡" {
            let cell = tableView.dequeueReusableCell(withClass: ElectronicTicketCell.self)
            let model = sectionModel.items[indexPath.row]
            cell.selectionStyle = .none
            cell.titleNameLabel.text = model.title
            cell.valueLabel.text = model.content
            cell.valueLabel.isHidden = false
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: ElectronicTicketCell.self)
            cell.selectionStyle = .none
            cell.titleNameLabel.text = sectionModel.model
            cell.valueLabel.text = sectionModel.items.first?.content
            cell.valueLabel.isHidden = false
            return cell
        }
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let view = tableView.dequeueReusableHeaderFooterView(withClass: ElectronicTicketGoodsLineView.self)
        let sectionModel = dataList[section]
        if sectionModel.model == "下单时间：" || sectionModel.model == "实收金额：" || sectionModel.model == "找零："  || sectionModel.model == "抹零：" ||  sectionModel.model == "优惠金额：" {
            view.lineView.isHidden = true
        } else {
            view.lineView.isHidden = false
        }

        if (sectionModel.model == "属性" || sectionModel.model == "储值卡") && section == 1 {
            view.lineSecondView.isHidden = false
        } else {
            view.lineSecondView.isHidden = true
        }

        if sectionModel.items.count == 0 {
            view.lineView.isHidden = true
            view.lineSecondView.isHidden = true
        }

        return view
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        let sectionModel = dataList[section]
        if sectionModel.model == "下单时间：" || sectionModel.model == "实收金额：" || sectionModel.model == "找零：" || sectionModel.model == "抹零：" || sectionModel.model == "优惠金额："{
            return 0.01
        }
        if sectionModel.items.count == 0 {
            return 0.01
        }
        return 20
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return UIView()
    }
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        if section == dataList.count - 1 {
            return 40
        }
        return 0.01
    }
}
