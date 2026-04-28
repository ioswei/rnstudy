//
//  InvoiceServiceVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/26.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit
import JXSegmentedView
import SnapKit



class InvoiceServiceVC: SBaseViewController {

    lazy var segmentedView = JXSegmentedView().then { (view) in
        view.backgroundColor = .white
        view.dataSource = self.dataSource
        view.delegate = self
        view.contentEdgeInsetLeft = 16
        view.contentEdgeInsetRight = 16
        view.listContainer = self.listContainerView

        let indicator = JXSegmentedIndicatorLineView()
        indicator.indicatorWidth = (QWidthScreen - 32) / 3
        indicator.indicatorHeight = 2
        indicator.cornerRadius = 1
        indicator.indicatorColor = .x048726
        view.indicators = [indicator]
    }

    lazy var dataSource: JXSegmentedTitleDataSource = {
        let dataSource = JXSegmentedTitleDataSource()
        dataSource.titles = ["未开票", "待开票", "已开票"]
        dataSource.titleNormalFont = .xRegular(16)
        dataSource.titleSelectedFont = .xMedium(16)
        dataSource.titleNormalColor = .x7A7A7A
        dataSource.titleSelectedColor = .black
        dataSource.itemWidth = (QWidthScreen - 32) / 3
        dataSource.itemWidthIncrement = 0
        dataSource.itemSpacing = 0
        return dataSource
    }()

//    lazy var topView = UIView().then { view in
//        view.backgroundColor = UIColor.adapterColor("#FEF4F4")
//        var label = UILabel.label(.xRegular(12), textColor: UIColor.adapterColor("#C50000"), text: "当前仅展示90天内的订单，如需开具其他订单发票请到“我的订单”")
//        view.addSubview(label)
//        label.snp.makeConstraints { make in
//            make.left.equalTo(11)
//            make.right.equalTo(-11)
//            make.top.equalTo(4)
//            make.bottom.equalTo(-4)
//        }
//    }

    lazy var topView = RegionLimitedView().then { view in
        view.backgroundColor = UIColor.adapterColor("#FEF4F4")
        view.noticeLabel.text = "当前仅展示90天内的订单，如需开具其他订单发票请到“我的订单”"
        view.noticeLabel.textColor = .xC50000
        view.noticeLabel.font = .xRegular(12)
        view.icon.image = R.image.orderConfirmLimited()?.si.imageWithTintColor(color: .xC50000)
    }

    lazy var listContainerView = JXSegmentedListContainerView(dataSource: self)

    let viewModel = InvoiceOrderViewModel()

    lazy var notInvoicedVC = InvoiceOrderListVC().then { (controller) in
        controller.status = .not
    }

    lazy var appliedInvoicedVC = InvoiceOrderListVC().then { (controller) in
        controller.status = .apply
    }

    lazy var invoicedVC = InvoiceOrderListVC().then { (controller) in
        controller.status = .already
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
        self.refresh()
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
       
    }

    @objc func refresh() {
        self.viewModel.loadSobotInvoiceList()
    }

    func bind() {

        QNotification.addObserver(self, selector: #selector(refresh), name: QNotificationKey.orderFresh.name, object: nil)
        
        self.viewModel.orderListRelay.skip(1).subscribe(onNext: { [weak self] modelList in
            guard let self = self else { return }
            var notList = [InvoiceOrderModel]()
            var appliedList = [InvoiceOrderModel]()
            var invoicedList = [InvoiceOrderModel]()

            for model in modelList {
                let statue = model.orderInvoiceDetailV2DTO.appInvoiceStatusEnum
                if statue == .not {
                    notList.append(model)
                } else if statue == .apply || statue == .processing {
                    appliedList.append(model)
                } else if statue == .processed {
                    invoicedList.append(model)
                }
            }
            self.notInvoicedVC.orderList = notList
            self.appliedInvoicedVC.orderList = appliedList
            self.invoicedVC.orderList = invoicedList

            self.notInvoicedVC.viewModel = self.viewModel
            self.appliedInvoicedVC.viewModel = self.viewModel
            self.invoicedVC.viewModel = self.viewModel

            self.notInvoicedVC.orderCollectionView.reloadData()
            self.appliedInvoicedVC.orderCollectionView.reloadData()
            self.invoicedVC.orderCollectionView.reloadData()


        }).disposed(by: self.rx.disposeBag)
    }

    func viewLayout() {
        self.customTitle = "发票服务"
        self.view.backgroundColor = .white
        self.view.addSubviews([self.topView, self.listContainerView, self.segmentedView])
        self.topView.snp.makeConstraints { maker in
            maker.left.right.equalToSuperview()
            maker.top.equalTo(self.customNavBarView.snp.bottom)
            maker.height.equalTo(RegionLimitedView.height)
        }
        self.segmentedView.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.topView.snp.bottom)
            maker.leading.trailing.equalToSuperview()
            maker.height.equalTo(44)
        }
        self.listContainerView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.segmentedView.snp.bottom)
        }
    }
}

extension InvoiceServiceVC: JXSegmentedListContainerViewDataSource, JXSegmentedViewDelegate {

    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return 3
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        if index == 0 {
            return self.notInvoicedVC
        } else if index == 1 {
            return self.appliedInvoicedVC
        } else {
            return self.invoicedVC
        }
    }

}
