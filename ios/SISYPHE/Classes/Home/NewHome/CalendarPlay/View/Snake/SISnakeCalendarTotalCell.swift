//
//  SISnakeCalendarTotalCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/12/10.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import UIKit
import SiSYPHEUIKit

class SISnakeCalendarTotalCell: UITableViewCell {

    class func cellHeight() -> CGFloat {
        return 155
    }
    
    static var calendarPlayBottom: CGFloat = 12.0
    
    lazy var leftLabel = UILabel.label(.xSemibold(14), textColor: UIColor.adapterColor("#333333"), text: "")
    lazy var rightLabel = UILabel.label(.xRegular(10), textColor: UIColor.adapterColor("#7A7A7A"), text: "再签到 1 天，即可开启神秘宝箱")
    
    var handlyModelArray = [CalendarTotalNoteModel]()
    
    let itemMargin: CGFloat = 0
    
    lazy var containerView: UIView = {
        let view = UIView()
        return view
        
    }()
    
    lazy var customCollectView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal // 设置滚动方向为水平
        
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        if #available(iOS 11.0, *) {
            collectionView.contentInsetAdjustmentBehavior = .never
        }
        collectionView.register(cellWithClass: CalendarTotalItem.self)
        collectionView.dataSource = self
        collectionView.delegate =  self
        collectionView.showsHorizontalScrollIndicator = false
        return collectionView
    }()
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.clipsToBounds = true
        self.contentView.backgroundColor = UIColor.clear
        self.backgroundColor = UIColor.clear
        
        self.contentView.addSubviews([containerView])
        containerView.snp.remakeConstraints { make in
            make.top.equalTo(0)
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.bottom.equalTo(-CalendarContinuousCell.calendarPlayBottom)
        }
        
//        containerView.si.addShadowRoundCorner(ofColor: UIColor.adapterColor("#000000", 0.3), radius: 8, corner: 8, offset: CGSize(width: 0, height: 2), opacity: 1.0)
        containerView.cornerRadius = 8
        self.viewLayout()
        
    }
    
    func viewLayout() {
        containerView.backgroundColor = .white
        containerView.cornerRadius = 8.0
        containerView.addSubviews([leftLabel, rightLabel, customCollectView])
        
        leftLabel.snp.makeConstraints { make in
            make.top.left.equalTo(12)
        }
        
        rightLabel.snp.makeConstraints { make in
            make.top.equalTo(16)
            make.right.equalTo(-12)
        }
        
        customCollectView.snp.makeConstraints { make in
            make.top.equalTo(47)
            make.left.equalTo(16)
            make.right.equalTo(0)
            make.height.equalTo(CalendarTotalItem.cellSize().height)
        }


    }
    
    var model = CalendarTotalModel() {
        didSet {

            let leftStr = "累计签到 "
            let rightStr = " 天"
            let attributedStr = NSMutableAttributedString(string: "\(leftStr)\(model.number)\(rightStr)")
            attributedStr.addAttributes([.foregroundColor: UIColor.color_text_icon_black_2, .font: UIFont.font_title_04_500()], range: NSRange(location: 0, length: attributedStr.length))
            let attributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor.adapterColor("#FFAA3D"),
                                                             .font: UIFont.font_title_03_500()]
            attributedStr.addAttributes(attributes, range: NSRange(location: leftStr.count,
                                                                   length:"\(model.number)".count))
            leftLabel.attributedText = attributedStr

            if let firstModel = model.accumulatedIlluminationInfoList.first(where: { $0.isReceive == 0 }) {
                let diffCount = firstModel.accumulatedLightingTimes - model.number
                if diffCount > 0 {
                    rightLabel.text = "再签到 \(diffCount) 天，即可开启神秘宝箱"
                    rightLabel.isHidden = false
                } else {
                    rightLabel.isHidden = true
                }
                
            } else {
                rightLabel.isHidden = true
            }
            
            if let index = model.accumulatedIlluminationInfoList.firstIndex(where: { $0.isReceive == 0 }), index >= 1 {
                let subModel = model.accumulatedIlluminationInfoList[index - 1]
                subModel.prevNoReceive = true
            }
            
            self.handlyModelArray = model.accumulatedIlluminationInfoList

            self.customCollectView.reloadData()
            
            if let index = model.accumulatedIlluminationInfoList.firstIndex(where: { $0.isReceive == 0 }), index >= 1 {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                    self.customCollectView.safeScrollToItem(at: IndexPath(item: index, section: 0), at: .centeredHorizontally, animated: false)
                }
            }
            
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var refreshBlock: Function?

    var viewModel = CalendarPlayViewModel()

}

extension SISnakeCalendarTotalCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {

    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return handlyModelArray.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: CalendarTotalItem.self, for: indexPath)
        let model = handlyModelArray[indexPath.row]
        model.isLast = (handlyModelArray.count - 1) == indexPath.row
        model.isFirst = indexPath.row == 0
        cell.model = model
        cell.clickBlock = { [weak self] in
            
            guard let self = self else { return }

            self.viewModel.gamesFetchActivateBenefits(activityId: self.model.id, ruleId: model.id) {[weak self] couponModel in

                model.isReceive = 2
                couponModel.fromType = .drag
                CalendarCouponAlertView().show(model: couponModel)
                self?.refreshBlock?()
            }
        }
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let model = handlyModelArray[indexPath.row]
        if (handlyModelArray.count - 1) == indexPath.row {
            return CalendarTotalItem.lastCellSize()
        } else {
            if indexPath.row == 0 &&  model.isReceive == 1 {
                return CalendarTotalItem.firstCellSize()
            } else {
                return CalendarTotalItem.cellSize()
            }
           
            
        }
        
        
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return itemMargin
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        AppDelegate.instance.window?.hideAllToasts()
        if let cell = collectionView.cellForItem(at: indexPath) as? CalendarTotalItem {
            if cell.receivedLabel.isHidden && cell.goReceivedBtn.isHidden {
                AppDelegate.instance.window?.makeToast("请先签到再领取福利", duration: 1, position: .center)
            } else if cell.receivedLabel.isHidden == false {
                AppDelegate.instance.window?.makeToast("福利已领取，请在领取记录进行查看", duration: 1, position: .center)
            }
        }
        
        
    }

}
