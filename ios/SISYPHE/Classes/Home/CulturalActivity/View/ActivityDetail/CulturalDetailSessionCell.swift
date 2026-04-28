//
//  CulturalDetailSessionCell.swift
//  SISYPHE
//
//  Created by Link on 2021/9/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import struct SiSYPHEUIKit.SpacingMacro
import UIKit

class CulturalDetailSessionCell: UITableViewCell {
    var tourActivityModal: TourActivityModel = TourActivityModel() {
        didSet {
            sameLeftView.isHidden = true
            sessionCollectionView.contentInset = UIEdgeInsets(top: 8, left: 0, bottom: 0, right: 0)
            sessionCollectionView.snp.remakeConstraints { make in
                make.top.equalTo(SpacingMacro.spacing_xs)
                make.bottom.equalTo(-SpacingMacro.spacing_m)
                make.left.equalTo(SpacingMacro.spacing_s)
                make.right.equalTo(-SpacingMacro.spacing_s)
                make.height.equalTo(58)
            }

            self.sessionCollectionView.reloadData()
            self.scrollToSelectItem()
            DispatchQueue.main.async {
                self.exposureEvent()
            }
        }
    }

    lazy var sessionCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.contentInset = UIEdgeInsets(top: 8, left: SpacingMacro.spacing_s, bottom: 0, right: 0)
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.backgroundColor = .clear
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: SessionDateCell.self)
        collectionView.register(cellWithClass: SessionSameDateCell.self)
        collectionView.register(cellWithClass: CulturalSessionCheckListCell.self)
        return collectionView
    }()

    lazy var sameLeftView = SessionSameView().then { view in
        view.isHidden = true
    }

    /// 点击cell回调
    var collectionCellClick: FunctionParam?
    /// 点击更多场次
    var jumpToSessionListClick: FunctionParam?

    var maxDisCountIndex = 6
    /// 否展示巡回活动查看更多 true:展示 false:不展示
    var isShowSeeMore = false
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }

    func viewLayout() {
        backgroundColor = .color_background_gray_1
        let backgroundView = UIView()
        backgroundView.backgroundColor = .white

        backgroundView.clipsToBounds = true
        backgroundView.layer.cornerRadius = 4
        backgroundView.layer.maskedCorners = [.layerMaxXMaxYCorner, .layerMinXMaxYCorner]

        contentView.addSubview(backgroundView)
        backgroundView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }

        backgroundView.addSubview(sessionCollectionView)
        backgroundView.addSubview(sameLeftView)

        sessionCollectionView.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.bottom.equalTo(-16)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.height.equalTo(58)
        }

        // 场次标题
        sameLeftView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.width.equalTo(72)
            make.height.equalTo(50)
            make.bottom.equalTo(sessionCollectionView)
        }

        sameLeftView.addShadow(ofColor: UIColor.adapterColor("#000000").withAlphaComponent(0.2),
                               radius: 6, offset: CGSize(width: 0, height: 1.0))
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}

extension CulturalDetailSessionCell: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        let count = tourActivityModal.activityInfoList.count
        if !isShowSeeMore {
            return count
        } else {
            return maxDisCountIndex + 1
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CGSize(width: 112, height: 50)
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return 12
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if indexPath.row == maxDisCountIndex { // 全部场次
            let cell = collectionView.dequeueReusableCell(withClass: CulturalSessionCheckListCell.self, for: indexPath)
            return cell
        } else {
            if tourActivityModal.renderingStyleEnum == .diffCity {
                let cell = collectionView.dequeueReusableCell(withClass: SessionDateCell.self, for: indexPath)
                cell.sessionModal = tourActivityModal.activityInfoList[indexPath.row]
                return cell
            } else {
                let cell = collectionView.dequeueReusableCell(withClass: SessionSameDateCell.self, for: indexPath)
                cell.sessionModal = tourActivityModal.activityInfoList[indexPath.row]
                return cell
            }
        }
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if indexPath.row == maxDisCountIndex {
            self.jumpToSessionListClick?(tourActivityModal.tourActivityId as Any)
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_detail_alltour.rawValue)
        } else {
            let activityId = tourActivityModal.activityInfoList[indexPath.row].activityId
            self.collectionCellClick?(activityId as Any)
            let params = ["index": "\(indexPath.row)", "sessionid": activityId]
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_detail_tourcard.rawValue, properties: params as Dictionary<String, Any>)
        }
    }

    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        self.exposureEvent()
    }

    func scrollToSelectItem() {
        if let index = tourActivityModal.activityInfoList.enumerated().first(where: { $0.element.isSelect == true })?.offset {
            // 使用index，即可访问符合条件的元素的索引
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.01) {
                self.sessionCollectionView.safeScrollToItem(at: IndexPath(row: index, section: 0), at: .centeredHorizontally, animated: false)
            }
        }
    }

    func exposureEvent() {
        for cell in self.sessionCollectionView.visibleCells {
            if let indexPath = self.sessionCollectionView.indexPath(for: cell) {
                if indexPath.item == maxDisCountIndex {
                    Tracker.track(event: SysAnalyticsExposureName.xxfactivity_detail_explod_alltour.rawValue)
                } else {
                    let activityId = tourActivityModal.activityInfoList[indexPath.item].activityId
                    let params = ["index": "\(indexPath.item)", "activityId": activityId]
                    Tracker.track(event: SysAnalyticsExposureName.xxfactivity_detail_explod_tour.rawValue, properties: params)
                }
            }
        }
    }
}
