//
//  ChildrenPlanContentDetailController.swift
//  SISYPHE
//
//  Created by awl on 2023/2/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.PFFont
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import SiSYPHEUrlRoutes
import UIKit
import SnapKit
import Then


class ChildrenPlanContentDetailController: SBaseViewController {
    
    let viewModel = ChildrenViewModel()
    let priceCalculatorViewModel = SSChildrenListShoppingCartViewModel()
    
    var detailHeadModel = ReadingPlanSlaveModel()
    override func viewDidLoad() {
        super.viewDidLoad()
        fakeNavView.titleLabel.text = self.detailHeadModel.contentTitle
        self.view.backgroundColor = UIColor.adapterColor("#FFF0CF")
        self.viewLayout()
        self.adddConstraints()
        self.bind()
    }
    
    lazy var headerView: ChildrenPlanContentHeaderView = ChildrenPlanContentHeaderView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height:  ChildrenPlanContentHeaderView.height)).then({view in
        view.leftLabel.text = "共\(0)本"
        view.rightLabel.text = self.detailHeadModel.contentSummary
        view.titleLabel.text = self.detailHeadModel.contentTitle
    })
    
    var backIMG: UIImageView = UIImageView(image: R.image.theme_detail_header_bg()).then { imageView in
        imageView.isUserInteractionEnabled = true
        imageView.contentMode = .scaleAspectFill
    }
    
    lazy var customTableView: UITableView = {
        let tableView = UITableView()
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.si.tableViewDefault(true)
        tableView.backgroundColor = .clear
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: ChildrenGoodsCell.self)
        tableView.estimatedRowHeight = 135
        tableView.tableHeaderView = self.headerView
        tableView.tableFooterView = self.tableViewFooterView
        tableView.empty_verticalOffset = -12
        tableView.backgroundColor = .clear
        return tableView
    }()
    
    lazy var fakeNavView = ChildrenPlanContentDetailNavView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: ChildrenPlanContentDetailNavView.height)).then { view in
        
        view.rightButton.setImage(ImageFromViewManager.instance.cartLargeBlack, for: .normal)
        view.secondRightButton.setImage(EFIconFontSisypheTool.imageShareBlackIcon(), for: .normal)
        view.backBlock = { [weak self] in
            guard let self = self else { return }
            self.navigationController?.popViewController(animated: true)
        }
        
        view.rightActionBlock = { [weak self] in
            guard let self = self else { return }
            self.shopAction()
            //购物车
        }
        view.secondRightActionBlock = { [weak self] in
            guard let self = self else { return }
            self.shareAction()
            //分享
        }
    }
    
    lazy var tableViewFooterView: UIView = {
        let view = UIView(frame: CGRect(x: 0, y: 0, width: self.view.width, height: 51))
        view.backgroundColor = .clear
        let lable = UILabel().then { (label) in
            label.text = "- 到底了 -"
            label.textColor = .x7A7A7A
            label.font = PFFont.pingFangSCRegular.of(size: 12)
            view.addSubview(label)
            label.snp.makeConstraints { (make) in
                make.top.equalTo(18)
                make.centerX.equalToSuperview()
            }
        }
        view.isHidden = true
        return view
    }()
    
    private lazy var bottomView = UIView().then { view in
        view.addSubviews([self.addButton, self.buyButton])
        view.backgroundColor = .white
        self.addButton.snp.makeConstraints { make in
            make.right.equalTo(view.snp.centerX).offset(-4)
            make.left.equalTo(kMargin)
            make.top.equalTo(8)
            make.height.equalTo(44)
        }
        self.buyButton.snp.makeConstraints { make in
            make.left.equalTo(view.snp.centerX).offset(4)
            make.right.equalTo(-kMargin)
            make.top.height.equalTo(self.addButton)
        }
    }
    
    private lazy var addButton = NoHighlightButton().then { button in
        button.backgroundColor = UIColor.adapterColor("#D7A462")
        button.titleLabel?.font = .xMedium(14)
        button.cornerRadius = 4
        button.setTitle("加入购物车", for: .normal)
        button.addTarget(self, action: #selector(addAction), for: .touchUpInside)
    }
    
    private lazy var buyButton = NoHighlightButton().then { button in
        button.backgroundColor = UIColor.adapterColor("#046626")
        button.titleLabel?.font = .xMedium(14)
        button.cornerRadius = 4
        button.setTitle("立即购买", for: .normal)
        button.addTarget(self, action: #selector(buyAction), for: .touchUpInside)
    }
    
    /// 分享model
    lazy var shareModel: ShareModel = ShareModel()
    private lazy var shareKit = ImageViewShareKit().then { kit in
        kit.shareViewStyle = .readPlanLinkShareChannel
    }
    
    func viewLayout()  {
        self.title = ""
        self.customNavBarView.isHidden = true
        self.fakeNavView.setCartCount(CartCountRefreshManager.instance.cartCountVariable.value)
    }
    
    func adddConstraints()  {
        view.addSubview(backIMG)
        view.addSubview(customTableView)
        self.view.addSubview(self.customNavBarView)
        view.addSubview(fakeNavView)
        view.addSubview(bottomView)
        
        backIMG.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(243)
        }
        
        fakeNavView.snp.makeConstraints { (make) in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(IndexThemeListNavView.height)
        }
        
        bottomView.snp.makeConstraints { make in
            make.height.equalTo(SKUComponent.kBottomHeight)
            make.bottom.left.right.equalToSuperview()
            
        }
        
        self.customTableView.snp.makeConstraints { (make) in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(bottomView.snp.top)
            make.top.equalTo(fakeNavView.snp.bottom)
        }
        self.customTableView.emptyView.backgroundColor = .clear
        self.customTableView.emptyTapBlock = {[weak self] in
            guard let self = self else { return }
            self.fetchGoodsNet()
        }
    }
    
    func fetchGoodsNet() {
        self.viewModel.loadGoodsList(contentCode: detailHeadModel.contentCode)
    }
    
    
    func bind() {
        
        self.viewModel.childGoodsRelay.asDriver().skip(1).drive(onNext: { [weak self](modelArray) in
            guard let self = self else { return }
            self.headerView.leftLabel.text = "共\(modelArray.count)本"
            self.customTableView.si.reloadData(.empty)
            self.priceCalculatorViewModel.dataArray = self.viewModel.childGoodsRelay.value
            self.priceCalculatorViewModel.selectAllProducts()
        }).disposed(by: rx.disposeBag)
        
        
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .lost:
                self.customTableView.si.reloadData(.lost)
            case .failed:
                self.customTableView.si.reloadData(.faild)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)

        
        //计算价格
        self.priceCalculatorViewModel.priceCalculatorActivityObject.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            // 更改底部文案
            if self.priceCalculatorViewModel.priceCalculatorModel?.bastActivity?.couponHadGet == "2" {
                self.buyButton.setTitle("领劵购买", for: .normal)
            } else {
                self.buyButton.setTitle("立即购买", for: .normal)
            }
        }).disposed(by: self.rx.disposeBag)
        
        //        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
        //            guard let self = self else { return }
        //            switch action {
        //            case .refresh(let sender):
        //                if let count = sender as? Int {
        //                    self.fakeNavView.setCartCount(count)
        //                }
        //            default:
        //                break
        //            }
        //
        //        }).disposed(by: self.rx.disposeBag)
        
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.fakeNavView.setCartCount(count)
        }).disposed(by: self.rx.disposeBag)
        
        //        QNotification.addObserver(forName: QNotificationKey.cartFresh.name, object: nil,queue: OperationQueue.main) { [weak self] _ in
        //            self?.viewModel.fetchShoppingCartSum()
        //        }
        self.fetchGoodsNet()
    }
    
    @objc func addAction() {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
        } else {
            let view = SSChildrenListShoppingCartView.init(frame: .zero)
            view.source = .cart
            view.dataArray = self.viewModel.childGoodsRelay.value
            view.title = "\(self.shareModel.title ?? "")-\(self.detailHeadModel.contentTitle)"
            view.linkPage = .dailyTopic
            view.show()
        }
    }
    
    @objc func buyAction() {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
        } else {
            let view = SSChildrenListShoppingCartView.init(frame: .zero)
            view.source = .buy
            view.dataArray = self.viewModel.childGoodsRelay.value
            view.readingPlanCode = detailHeadModel.contentCode
            view.title = "\(self.shareModel.title ?? "")-\(self.detailHeadModel.contentTitle)"
            view.linkPage = .dailyTopic
            view.childrenPlanShoppingCartUpdateGoodsBlock = { [weak self] in
                guard let self = self else { return }
                self.customTableView.si.reloadData(.empty)
            }
            view.show()
        }
    }
    
    /// 右上角购物车
    func shopAction() {
        routeToURL(URLPathMap.routeOrderShoppingCart)
    }
    /// 右上角分享
    func shareAction() {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        ImageShareActionView.initWithStyle(
            viewStyle: .readPlanShareChannal,
            show: true,
            actionEventBlock: { [weak self] eventType, _ in
                guard let self = self, eventType == .makerPosterType else { return }
                self.shareKit.shareModel = self.shareModel
                self.shareKit.showCardType(cardType: .readPlanShare)
            }, shareModel: self.shareModel,
            shareSuccessBlock: { [weak self] eventType, _, flag in
                if flag && eventType != .savePhotos {
                    self?.view.makeToast("分享成功")
                }
            })
    }
    
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        
        let model = self.viewModel.childGoodsRelay.value[indexPath.item]
        if let lifeModel = model.goodsSearchResponseDTO.lifeModel {
            SKUComponent.show(from: nil, lifeModel: lifeModel, actionStyle: .cart)
        } else {
            SKUComponent.show(from: nil, spuCode: model.spuCode, actionStyle: .cart, lifeModelLoaded: { loadLifeModel in
                model.goodsSearchResponseDTO.lifeModel = loadLifeModel
            })
        }
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        if fakeNavView.isHidden == true {
            return .lightContent
        }
        return .default
    }
    
}

extension ChildrenPlanContentDetailController: UITableViewDelegate,UITableViewDataSource {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let count = self.viewModel.childGoodsRelay.value.count
        self.tableViewFooterView.isHidden = count == 0
        self.headerView.isHidden = count == 0
        self.bottomView.isHidden = count == 0
        return count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ChildrenGoodsCell.self)
        cell.cellType = .plan
        let model = self.viewModel.childGoodsRelay.value[indexPath.row]
        model.goodsSearchResponseDTO.contentBrief = model.recommendReason
        model.goodsSearchResponseDTO.judgment = model.judgment
        
        cell.model = model.goodsSearchResponseDTO
        cell.failureLable.isHidden = true
        cell.goodsContainerView.cartButton.isHidden = false
        
        cell.cartClosure = { [weak self] actionCell in
            if QLink.hasJumpLogin() {
                guard let `self` = self,
                      let actionIndexPath = self.customTableView.indexPath(
                        for: actionCell
                      )
                else { return }
                self.showSKUSelectionView(at: actionIndexPath)
            }
        }
        
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        
        let item = self.viewModel.childGoodsRelay.value[indexPath.row]
        
        let model = GoodsLinkModel(spuType: item.goodsSearchResponseDTO.spuType, spuCode: item.goodsSearchResponseDTO.spuCode)
        QLink.linkGoodsVC(from: model)
    }
    
}

extension ChildrenPlanContentDetailController: UIScrollViewDelegate {
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        
        let count = self.viewModel.childGoodsRelay.value.count
        if count > 0 {
            let offsetY = scrollView.contentOffset.y
            let sectionHeaderY = NavBarHeight - customNavBarView.leftButton.bottom + 14
            
            fakeNavView.backgroundColor = UIColor.adapterColor("#FFFFFF", offsetY/sectionHeaderY)
            fakeNavView.titleLabel.textColor = UIColor.adapterColor("#000000", offsetY/sectionHeaderY)
        }
    }
}
