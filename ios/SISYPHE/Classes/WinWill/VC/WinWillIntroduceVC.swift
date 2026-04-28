//
//  WinWillIntroduceVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/5/21.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then
import Kingfisher


class WinWillIntroduceVC: SBaseViewController {
    
    lazy var tableView = UITableView().then { tableView in
        UIColor.getWinwillPatternImage("winwill-introduce-background") { color in
            tableView.backgroundColor = color
        }
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: WinWillIntroduceCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    let imageNames: [String] = {
        var names = [String]()
        for index in 0 ..< 6 {
            names.append("winwill-introduce-\(index)")
        }
        return names
    }()
    
    var shareModel: ShareModel!
    private lazy var shareKit = ImageViewShareKit().then { kit in
        kit.shareViewStyle = .winwillCardShareChannel
    }
    var storeInfo: StoreInfoModel!
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    /// 锚点
    var anchorPoint = 0
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.title = "问闻书店"
        self.customNavBarView.titleLabel.textColor = UIColor(hex: 0xFFF8DD)
        self.customNavBarView.backgroundColor = UIColor(hex: 0x050B1B)
        self.customNavBarView.leftButton.setImage(
            R.image.global_back()?.si.imageWithTintColor(color: UIColor(hex: 0xFFEDDC)!),
            for: .normal
        )
        self.customRightIcon = ImageFromViewManager.instance.shareIconColor(color: UIColor(hex: 0xFFEDDC)!)
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }
        

        
        KingfisherManager.shared.prefetchWinWillImages(with: self.imageNames) { [weak self] _ in
            guard let self = self else { return }
            self.tableView.reloadData()
            if self.anchorPoint > 0 {
                DispatchQueue.main.async {
                    let row = self.anchorPoint == 4 ? 5 : self.anchorPoint
                    let indexPath = IndexPath(row: row, section: 0)
                    self.tableView.scrollToRow(at: indexPath, at: .top, animated: false)
                }
            }
        }
    }
    
    override func rightAction() {
        let shareURLString = self.storeInfo.shareUrl
        let questionCode = WinWillQuestionViewModel.instance.currentQuestionRelay.value.code
        self.shareModel.questionCode = questionCode
        self.shareModel.shareUrl = shareURLString + "&questionCode=\(questionCode)"
        self.shareModel.thumbImage = R.image.winwillShareIm()
        ImageShareActionView.initWithStyle(
            viewStyle: .winwillLinkShareChannel,
            show: true,
            actionEventBlock: { [weak self] (eventType, _) in
                if eventType != .makerPosterType { return }
                self?.shareKit.shareModel = self?.shareModel
                self?.shareKit.showCardType(cardType: .winwill)
            }, shareModel: self.shareModel,
            shareSuccessBlock: { [weak self] (eventType, _, flag) in
                if flag && eventType != .savePhotos {
                    self?.view.makeToast("分享成功")
                }
            })
        
        Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_details_share.rawValue)
    }
}

extension WinWillIntroduceVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.imageNames.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: WinWillIntroduceCell.self)
        cell.introduceImageView.setWinWillImage(self.imageNames[indexPath.row])
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        guard let image = UIImage.cachedWinWillImage(self.imageNames[indexPath.row]) else { return 0 }
        let size = image.size
        let ratio = size.height / size.width
        return QWidthScreen * ratio
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.row == 5 {
            let designerVC = WinWillDesignerVC()
            self.navigationController?.pushViewController(designerVC, animated: true)
        }
    }
}


extension WinWillIntroduceVC: UIScrollViewDelegate {
    func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        if decelerate == false {
            self.scrollViewDidEndDecelerating(scrollView)
        }
    }
    
    func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        let translate = scrollView.contentOffset.y
        if translate >= scrollView.contentSize.height - scrollView.frame.size.height && translate > 0 {
            Tracker.track(event: SysAnalyticsWinWillEventName.xxfmirrorstore_introduce_explod_fulltext.rawValue)
        }
    }
}

