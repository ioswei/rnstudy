//
//  PredetermineSuccVC.swift
//  SISYPHE
//
//  Created by blank on 2023/7/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit
import let SiSYPHEBase.kMargin
import SiSYPHEUrlRoutes

/// 初音预定成功页面
class PredetermineSuccVC: SBaseViewController {
    var orderCode: String? {
        didSet {
            viewModel.orderCode = orderCode
        }
    }

    private var viewModel: PredetermineSuccViewModel = PredetermineSuccViewModel()

    override func viewDidLoad() {
        super.viewDidLoad()

        // Do any additional setup after loading the view.
        setUpUI()
        bind()
    }

    // MARK: - setUpUI

    private func setUpUI() {
        customTitle = "预订成功"
        view.addSubview(scrollView)
        scrollView.addSubviews([stateImageView, shopNameLabel, otherLabel, goodsView, tipLabel, checkButton])

        scrollView.snp.makeConstraints { make in
            make.top.equalTo(self.customNavBarView.snp.bottom)
            make.left.right.bottom.equalToSuperview()
        }

        stateImageView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(52)
            make.centerX.equalToSuperview()
        }

        shopNameLabel.snp.makeConstraints { make in
            make.top.equalTo(stateImageView.snp.bottom).offset(24)
            make.left.equalToSuperview().offset(47)
            make.right.equalToSuperview().offset(-47)
            make.width.equalToSuperview().offset(-47 * 2)
        }

        otherLabel.snp.makeConstraints { make in
            make.top.equalTo(shopNameLabel.snp.bottom).offset(2)
            make.left.equalTo(shopNameLabel)
            make.right.equalTo(shopNameLabel)
        }

        goodsView.snp.makeConstraints { make in
            make.top.equalTo(otherLabel.snp.bottom).offset(20)
            make.left.equalToSuperview().offset(kMargin)
            make.right.equalToSuperview().offset(-kMargin)
            make.width.equalToSuperview().offset(-kMargin * 2)
        }

        tipLabel.snp.makeConstraints { make in
            make.top.equalTo(goodsView.snp.bottom).offset(54)
            make.centerX.equalToSuperview()
        }

        checkButton.snp.makeConstraints { make in
            make.top.equalTo(tipLabel.snp.bottom).offset(12)
            make.centerX.equalToSuperview()
            make.size.equalTo(CGSize(width: 188, height: 38))
            make.bottom.equalToSuperview().offset(-QHeightBottom - 16)
        }
    }

    private func jumpDetail() {
        guard let orderCode = orderCode else { return }
//        let detailVC = StoreOrderDetailVC()
//        detailVC.orderNo = orderCode
//        QLink.link(detailVC)
        routeToURL(SiSYPHEURLPathMap.routeOfflineOrderDetail.rawValue, ["orderNo": orderCode])
        guard var viewControllers = si.getCurrentVC()?.navigationController?.viewControllers, let index = viewControllers.firstIndex(of: self) else { return }
        viewControllers.remove(at: index)
        navigationController?.viewControllers = viewControllers
    }

    // MARK: - bind

    private func bind() {
        checkButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.jumpDetail()
        }).disposed(by: rx.disposeBag)

        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .toast(message):
                QToast(message: message)
            case .refresh:
                self.view.dismissHud()
            case let .next(response):
                if let orderDetail = response as? PredetermineSuccModel {
                    if let goodModel = orderDetail.goodsList.first {
                        self.goodsNameLabel.text = goodModel.name
                        self.goodsImageView.si.loadImagePath(path: goodModel.imgUrl)
                        //                    self.goodsNameLabel.text = goodModel.appShowName
                        let price = "￥\(String(format: "%.2f", goodModel.originalPrice))"
                        let attributedPrice = NSMutableAttributedString(string: price)
                        attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSMakeRange(0, 1))
                        self.goodsPriceLabel.attributedText = attributedPrice
                        self.goodsNumLabel.text = "x\(goodModel.num)"
                    }
                } else if let storeInfoModel = response as? StoreInfoModel {
                    let name = "您已在 \(storeInfoModel.showName)"
                    let attributedName = NSMutableAttributedString(string: name)
                    attributedName.addAttribute(.font, value: UIFont.xMedium(15), range: NSMakeRange(0, 4))
                    attributedName.addAttribute(.foregroundColor, value: UIColor.x333333, range: NSMakeRange(0, 4))
                    self.shopNameLabel.attributedText = attributedName
                }
            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        view.addHud()
        viewModel.storePresale()
    }

    // MARK: - Lazy

    private lazy var scrollView = UIScrollView().then { view in
        view.backgroundColor = .xFAFAFA
    }

    private lazy var stateImageView = UIImageView().then { view in
        view.image = R.image.predetermine_succ()
    }

    private lazy var shopNameLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(18), title: "", fontColor: UIColor.adapterColor("#053C26"))
        label.textAlignment = .center
        label.numberOfLines = 0
        let name = "您已在 "
        let attributedName = NSMutableAttributedString(string: name)
        attributedName.addAttribute(.font, value: UIFont.xMedium(15), range: NSMakeRange(0, 4))
        attributedName.addAttribute(.foregroundColor, value: UIColor.x333333, range: NSMakeRange(0, 4))
        label.attributedText = attributedName
    }

    private lazy var otherLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(15), title: "成功预订以下商品:", fontColor: UIColor.x333333)
        label.textAlignment = .center
        label.numberOfLines = 0
    }

    private lazy var goodsView = UIView().then { view in
        view.backgroundColor = .white
        view.layer.cornerRadius = 4
        view.layer.borderWidth = 1
        view.layer.borderColor = UIColor.adapterColor("#E9E9E9").cgColor

        view.addSubviews([goodsImageView, goodsNameLabel, goodsPriceLabel, goodsNumLabel])

        goodsImageView.snp.makeConstraints { make in
            make.top.left.equalTo(12)
            make.size.equalTo(CGSize(width: 96, height: 96))
            make.bottom.equalTo(-12)
        }

        goodsNameLabel.snp.makeConstraints { make in
            make.top.equalTo(goodsImageView)
            make.left.equalTo(goodsImageView.snp.right).offset(8)
            make.right.equalTo(-12)
        }

        goodsPriceLabel.snp.makeConstraints { make in
            make.bottom.equalTo(goodsImageView.snp.bottom)
            make.left.equalTo(goodsNameLabel.snp.left)
        }

        goodsNumLabel.snp.makeConstraints { make in
            make.bottom.equalTo(goodsImageView.snp.bottom)
            make.right.equalTo(goodsNameLabel.snp.right)
        }
    }

    private lazy var goodsImageView = UIImageView().then { view in
        view.layer.cornerRadius = 4.8
        view.layer.shadowRadius = 7
        view.layer.shadowOffset = CGSize(width: 0, height: 5)
        view.layer.shadowColor = UIColor.x7A7A7A.withAlphaComponent(0.1).cgColor
        view.contentMode = .scaleAspectFit
    }

    private lazy var goodsNameLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(16), title: "", fontColor: UIColor.black)
        label.numberOfLines = 0
    }

    private lazy var goodsPriceLabel = UILabel().then { label in
        label.qk.setProperty(font: .sBold(17), title: "￥0.00", fontColor: UIColor.xC50000)
        let price = "￥0.00"
        let attributedPrice = NSMutableAttributedString(string: price)
        attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSMakeRange(0, 1))
        label.attributedText = attributedPrice
    }

    private lazy var goodsNumLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "x1", fontColor: UIColor.x7A7A7A)
    }

    private lazy var tipLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "详情信息请查看门店订单", fontColor: UIColor.x7A7A7A)
        label.textAlignment = .center
    }

    private lazy var checkButton = QButton().then { button in
        button.borderColor = .x046626
        button.cornerRadius = 4
        button.borderWidth = 1
        button.titleLabel?.font = .xMedium(14)
        button.setTitle("查看门店订单", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
    }
}
