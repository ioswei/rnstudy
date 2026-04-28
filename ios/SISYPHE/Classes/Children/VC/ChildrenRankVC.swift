//
//  ChildrenRankVC.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/3.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  热门排行榜-总页


import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
// import GrowingAutoTrackKit

class ChildrenRankVC: UIViewController {
    
    // VM
    let viewModel = ChildrenViewModel()
    
    // 分享模型
    lazy var shareModel = ShareModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        view.addSubview(topBgView)
        topBgView.addSubview(titleIcon)
        topBgView.addSubview(backBtn)
        topBgView.addSubview(sharedBtn)
        view.addSubview(tipsLabel)
        view.addSubview(tableView)
        
        setUI()
        bind()
    }
    
    private func bind() {
        
        // 下拉刷新
        self.tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.queryChildrenRankList(refresh: true)
        }
        
        self.viewModel.refreshStatus.asObservable().subscribe(onNext: { [weak self] (status) in
            self?.tableView.reloadData()
            switch status {
            case .endHeaderRefresh:
                self?.tableView.si.closeLoading()
                self?.tableView.si.closeLoading(false, false)
                DispatchQueue.main.async {
                   self?.tableView.setContentOffset(CGPoint.init(x: 0, y: 0), animated: false)
                }
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.toastObject.subscribe(onNext: { (msg) in
            QToast(message: msg)
        }).disposed(by: self.rx.disposeBag)
        
        // 获取数据
        self.viewModel.childrenRankListRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                self.tableView.reloadData()
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.queryChildrenRankList(refresh: true)
    }
    
    func setUI() {
        topBgView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(142 * QWidthScreen / 375)
        }
        
        backBtn.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.height.width.equalTo(20)
            make.top.equalToSuperview().offset(16 + QHeightStatus)
        }
        
        sharedBtn.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.height.width.equalTo(20)
            make.top.equalToSuperview().offset(16 + QHeightStatus)
        }
        
        titleIcon.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(15 + QHeightStatus)
        }
        
        tipsLabel.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(topBgView.snp.bottom)
            make.height.equalTo(28 * QWidthScreen / 375)
        }
        
        tableView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(tipsLabel.snp.bottom)
        }
    }
    
    private let topBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#FBE27A")
        return view
    }()
    
    private let titleIcon: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.children_rank_topTitle()
        return imgView
    }()
    
    private lazy var backBtn: UIButton = {
        let button = UIButton()
        button.setImage(R.image.children_rank_back(), for: .normal)
        button.addTarget(self, action: #selector(backEvents), for: .touchUpInside)
        return button
    }()
    
    private lazy var sharedBtn: UIButton = {
        let button = UIButton()
        button.setImage(R.image.children_rank_shared(), for: .normal)
        button.addTarget(self, action: #selector(sharedEvents), for: .touchUpInside)
        return button
    }()
    
    private let tipsLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .adapterColor("#7D4203")
        label.text = "*排行榜数据根据西西弗全渠道销售数据实时统计"
        label.backgroundColor = .adapterColor("#FDCE85")
        label.textAlignment = .center
        return label
    }()
    
    lazy var tableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.backgroundColor = .adapterColor("#FEF8D5")
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0,
                                              bottom: QHeightBottom, right: 0)
        tableView.register(cellWithClass: ChildrenRankCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    @objc func backEvents() {
        self.navigationController?.popViewController()
    }
    
    @objc func sharedEvents() {
        self.shareModel.title = "西西弗少儿馆热门排行榜"
        self.shareModel.desc = "每日更新，西西弗书友的心选好书"
        self.shareModel.thumbImage = R.image.children_rank_share_privateLetter_alert()
        
        self.shareModel.shareUrl = QWebUrl.childrenRankListUrl
        
        ImageShareActionView.initWithStyle(viewStyle: .childrenRankListShareChannel,
                                           show: true, actionEventBlock: nil,
                                           shareModel: self.shareModel,
                                           shareSuccessBlock: { [weak self] (eventType, _, flag) in
                                            if flag && eventType != .savePhotos {
                                                self?.view.makeToast("分享成功")
                                            }
                                           })
    }
}

extension ChildrenRankVC: UITableViewDelegate, UITableViewDataSource {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let model = self.viewModel.childrenRankListRelay.value
        return model.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ChildrenRankCell.self)
        let model = self.viewModel.childrenRankListRelay.value[indexPath.row]
        cell.configData(model: model, row: indexPath.row)
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.row == 0 {
            return 131
        }
        return 127
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {

        // GIO事件埋点 - 少儿馆排行榜列表页卡片点击
        let model = self.viewModel.childrenRankListRelay.value
        let subModel = model[indexPath.row]
        
        // 跳转
        let subVc = ChildrenSubRankVC()
        subVc.rankTypeEnum = subModel.rankTypeEnum
        
        var titleArr = [String]()
        var rankTypeArr = [String]()
        for item in model {
            titleArr.append(item.title)
            rankTypeArr.append(item.rankTypeEnum)
        }
        subVc.subTitles = titleArr
        subVc.rankTypeArr = rankTypeArr
        subVc.selectIndex = indexPath.row
        QLink.link(subVc)
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 0.01
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        return UIView()
    }
}
