//
//  BookOtherVersionVC.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  其他版本列表页


import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit

class BookOtherVersionVC: SBaseViewController {
    
    let viewModel = DiscoveryViewModel()
    var spuCode = ""
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        title = "本书其他版本"
        view.addSubview(tableView)
        
        setUI()
        bind()
    }
    
    private func bind() {
        // 本书其他版本
        self.viewModel.multiVersionRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                self.title = "本书其他版本（\(self.viewModel.multiVersionRelay.value.total)）"
                self.tableView.reloadData()
            }
        }).disposed(by: self.rx.disposeBag)
        
        // 刷新
        tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.queryMultiVersion(spuCode: self.spuCode, refresh: true)
        }
        
        tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.queryMultiVersion(spuCode: self.spuCode, refresh: false)
        }
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .next(sender):
                _ = (sender as? Bool) ?? true
                self.tableView.reloadData()
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.tableView.si.closeLoading()
                // 下面这句很重要（有时可能上拉加载失效，加上这句）
                self.tableView.si.closeLoading(false, false)
            case .endFooterRefresh:
                self.tableView.si.closeLoading()
            case .noMoreData:
                self.tableView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.queryMultiVersion(spuCode: spuCode, refresh: true)
    }
    
    private func setUI() {
        tableView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(customNavBarView.snp.bottom)
        }
    }
    
    lazy var tableView = UITableView(frame: .zero, style: .grouped).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.backgroundColor = .xF7F7F7
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0,
                                              bottom: QHeightBottom, right: 0)
        tableView.rowHeight = 145
        tableView.register(cellWithClass: BookOtherVersionCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        if let model = self.viewModel.multiVersionRelay.value.list?[indexPath.section] {
            //            if let lifeModel = model.lifeModel {
            //                SKUComponent.show(from: nil, lifeModel: lifeModel, actionStyle: .cart)
            //            } else {
            //                SKUComponent.show(from: nil, spuCode: model.spuCode, actionStyle: .cart, lifeModelLoaded: { loadLifeModel in
            //                    model.lifeModel = loadLifeModel
            //                })
            //            }
            let snapshotModel = SKUInfoModel()
            snapshotModel.spuName = model.appShowName
            snapshotModel.imgUrl = model.appImgUrl ?? ""
            snapshotModel.salePrice = "\(model.salePrice)"
            snapshotModel.authorName = model.authorDisplayText
            snapshotModel.pressName = model.pressDisplayText
            snapshotModel.spuType = model.spuType
            SKUSheet.show(spuCode: model.spuCode,
                          usageChannel: .CART,
                          snapshotModel: snapshotModel)
        }
    }
}

extension BookOtherVersionVC: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        if let model = viewModel.multiVersionRelay.value.list {
            return model.count
        }
        return 0
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: BookOtherVersionCell.self)
        if let model = viewModel.multiVersionRelay.value.list?[indexPath.section] {
            cell.config(model: model)
            // 购物车加购
            cell.cartClosure = { [weak self] actionCell in
                if QLink.hasJumpLogin() {
                    guard let `self` = self,
                          let actionIndexPath = self.tableView.indexPath(
                            for: actionCell
                          )
                    else { return }
                    self.showSKUSelectionView(at: actionIndexPath)
                }
            }
            return cell
        } else {
            return UITableViewCell()
        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if let item = self.viewModel.multiVersionRelay.value.list?[indexPath.section] {
            let model = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode)
            QLink.linkGoodsVC(from: model)
        }
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        return UIView()
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 12
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return UIView()
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 0.01
    }
}
