//
//  ActivitySessionListVC.swift
//  SISYPHE
//
//  Created by Somer.King on 2021/9/5.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.PFFont
import typealias SiSYPHEBase.FunctionParam
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import Kingfisher
import UIKit
import SiSYPHEUIKit

class ActivitySessionListVC: SBaseViewController {
    /// 选中某场活动回调
    var selectedActivityBlock: FunctionParam?
    
    // 巡回活动id
    var tourActivityId: String = ""
    
    var viewModal = SessionListViewModel()
    
    // tableView头部View
    lazy var headerView = SessionListHeaderView().then { headerView in
        headerView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 208)
    }
    
    lazy var tableView = UITableView().then { tableView in
        tableView.frame = CGRect(
            x: 0, y: NavBarHeight + 7, width: QWidthScreen, height: self.view.height - 7.0 - NavBarHeight)
        tableView.tableFooterView = self.tableViewFooterView
        tableView.separatorStyle = .none
        tableView.delegate = self
        tableView.dataSource = self
        tableView.rowHeight = UITableView.automaticDimension
        
        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        tableView.register(cellWithClass: SessionListCell.self)
        tableView.si.tableViewDefault()
    }
    
    lazy var tableViewFooterView: UIView = {
        let view = UIView(frame: CGRect(x: 0, y: 0, width: self.view.width, height: 50))
        view.isHidden = true
        let lable = UILabel().then { label in
            label.text = "- 到底了 -"
            label.textColor = UIColor.adapterColor("#999999")
            label.textAlignment = .center
            label.font = PFFont.pingFangSCRegular.of(size: 12)
            view.addSubview(label)
            label.snp.makeConstraints { make in
                make.top.equalTo(10)
                make.width.equalTo(83)
                make.height.equalTo(20)
                make.centerX.equalToSuperview()
            }
        }
        
        return view
    }()
    
    lazy var deleteActivityView = UIView().then { view in
        view.frame = CGRect(
            x: 0.0, y: NavBarHeight, width: QWidthScreen, height: QHeightScreen - NavBarHeight)
        view.backgroundColor = .xFAFAFA
        self.view.addSubview(view)
        
        let imageView = UIImageView()
        imageView.image = R.image.cultural_activity_delete()
        view.addSubview(imageView)
        imageView.snp.makeConstraints { make in
            make.centerX.equalTo(view)
            make.width.height.equalTo(130)
            make.centerY.equalTo(view).offset(-85)
        }
        
        let titleLabel = UILabel()
        titleLabel.qk.setProperty(font: .xLight(14), title: "该活动已被删除，先看看别的吧", fontColor: .xBlack(0.25))
        view.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalTo(view)
            make.top.equalTo(imageView.snp.bottom).offset(18)
        }
    }
    
    func bind() {
        viewModal.sessionListRelay.subscribe(onNext: { [weak self] model in
            guard let self = self, !model.tourActivityId.isEmpty else { return }
            
            if model.renderingStyleEnum == .sameCity {
                self.headerView.snp.remakeConstraints { make in
                    make.top.equalTo(NavBarHeight + 7)
                    make.left.right.equalTo(0)
                    make.height.equalTo(238)
                }
            } else {
                self.headerView.snp.remakeConstraints { make in
                    make.top.equalTo(NavBarHeight + 7)
                    make.left.right.equalTo(0)
                    make.height.equalTo(208)
                }
            }
            
            
            self.customNavBarView.rightButton.isEnabled = true
            self.headerView.tourActivityModal = model
            self.tableViewFooterView.isHidden = false
            DispatchQueue.main.async {
                self.tableView.si.reloadData()
                if self.viewModal.sessionListRelay.value.activityInfoList.count == 0 {
                    return
                }
                // 滚动到未开场的位置
                var indexPath = IndexPath(row: 0, section: 0)
                
                for (index, value) in model.activityInfoList.enumerated() {
                    if value.activityStatus != .end {
                        indexPath.row = index
                        break
                    }
                }
                
                self.tableView.scrollToRow(at: indexPath, at: .top, animated: true)
                
                DispatchQueue.main.async {
                    self.exposureEvent()
                }
            }
        }).disposed(by: rx.disposeBag)
        
        viewModal.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            if self.viewModal.sessionListRelay.value.code == .culturalLost {
                self.view.addSubview(self.deleteActivityView)
                self.customNavBarView.rightButton.isHidden = true
            }
            switch action {
            case .failed:
                self.tableView.si.reloadData(.faild)
            case .lost:
                self.tableView.si.reloadData(.lost)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

    }
    
    /// 分享
    override func rightAction() {
        let tourActivityModel = viewModal.sessionListRelay.value
        let imageUrlString = tourActivityModel.imgUrl
        guard let imageUrl = URL(string: imageUrlString) else { return }
        KingfisherManager.shared.retrieveImage(with: imageUrl) { result in
            switch result {
            case .success(let imageResult):
                let shareModel = tourActivityModel.getShareModel()
                shareModel.shareUrl =
                (shareModel.shareUrl ?? "")
                + "&colorType=\(self.headerView.topHeaderViewBackgoundColorType)"
                shareModel.thumbImage = imageResult.image
                ImageShareActionView.initWithStyle(
                    viewStyle: .tourActivityLinkShareChannel,
                    show: true, actionEventBlock: nil, shareModel: shareModel,
                    shareSuccessBlock: { eventType, _, flag in
                        if flag && eventType != .savePhotos {
                            SIToast.makeToast("分享成功")
                        }
                    }
                )
            case .failure:
                SIToast.makeToast("获取分享图片失败", .failure)
            }
        }
    }
    
    func refresh() {
        viewModal.fetchSessionListDetail(tourActivityId: tourActivityId)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "巡回活动页"
        view.backgroundColor = .white
        title = "所有场次信息"
        customRightIcon = EFIconFontSisypheTool.imageShareBlackIcon()
        customNavBarView.rightButton.isEnabled = false
        bind()
        refresh()
        view.addSubviews([headerView, tableView])
        headerView.snp.makeConstraints { make in
            make.top.equalTo(NavBarHeight + 7)
            make.left.right.equalTo(0)
            make.height.equalTo(208)
        }
        tableView.snp.makeConstraints { make in
            make.left.right.bottom.equalTo(0)
            make.top.equalTo(headerView.snp.bottom)
        }
        tableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.refresh()
        }
    }
}

extension ActivitySessionListVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModal.sessionListRelay.value.activityInfoList.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SessionListCell.self)
        cell.renderingStyleEnum = viewModal.sessionListRelay.value.renderingStyleEnum
        cell.sessionModal = viewModal.sessionListRelay.value.activityInfoList[indexPath.row]
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let activityId = viewModal.sessionListRelay.value.activityInfoList[indexPath.row].activityId
        if selectedActivityBlock != nil {
            selectedActivityBlock!(activityId)
            navigationController?.popViewController()
        } else {  // banner跳转需要开辟新页面
            let culturalActivityVC = CulturalActivityDetailVC()
            culturalActivityVC.activityId = activityId
            navigationController?.pushViewController(culturalActivityVC)
        }
        
        let params = ["index": "\(indexPath.row)", "activityId": activityId]
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_tour_card.rawValue, properties: params)
    }
    
    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        self.exposureEvent()
    }
    
    func exposureEvent() {
        for cell in self.tableView.visibleCells {
            if let indexPath = self.tableView.indexPath(for: cell) {
                let activityModel = viewModal.sessionListRelay.value.activityInfoList[indexPath.row]
                let params = ["index": "\(indexPath.row)", "activityId": activityModel.activityId]
                Tracker.track(event: SysAnalyticsExposureName.xxfactivity_tour_explod_card.rawValue, properties: params)
            }
        }
    }
}
