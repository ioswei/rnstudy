//
//  DragLigthCollectCell.swift
//  SISYPHE
//
//  Created by awl on 2023/12/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class DragLigthTableCell: UITableViewCell {
    
    class func cellHeight(recordsArray: [CalendarHandlyRecordsModel]) -> CGFloat {
        if recordsArray.count == 0 {
            return 0.0
        }
        // 12+20+6
        var collectHight: CGFloat = 32
        for (_, model) in recordsArray.enumerated() {
            // 14 + 14 + 12 头
            collectHight += 40
            
            let totalLine = DragLigthTableCell.calculateRowCount(totalDataCount: model.goods.count)
            collectHight = collectHight + (CGFloat(totalLine) * (CalendarDargItem.cellSize().height + CalendarDargItem.lineMargin))
        }
        collectHight += DragLigthTableCell.dragLigthBottom
        return collectHight
    }
    static let dragLigthBottom: CGFloat = 40
    
    class func calculateRowCount(totalDataCount: Int) -> Int {
        let rowCount = (totalDataCount + 3) / 4
        return rowCount
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    
    lazy var customCollectView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        collectionView.contentInsetAdjustmentBehavior = .never
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: 0, right: 0)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: DragMonthHeaderView.self)
        
        collectionView.register(cellWithClass: UICollectionViewCell.self)
        collectionView.register(cellWithClass: CalendarDargItem.self)
        
        collectionView.dataSource = self
        collectionView.delegate =  self
        collectionView.isScrollEnabled = false
        
        return collectionView
    }()
    
    func viewLayout() {
        
        self.contentView.backgroundColor = UIColor.clear
        self.backgroundColor = UIColor.clear
        
        self.contentView.addSubview(containerView)
        containerView.cornerRadius = 8.0
        containerView.backgroundColor = UIColor.white
        containerView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.bottom.equalTo(-DragLigthTableCell.dragLigthBottom)
        }
        
        containerView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(12)
            make.left.equalTo(12)
        }
        
        containerView.addSubview(customCollectView)
        customCollectView.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom)
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.bottom.equalTo(-6)
        }
        
        
        containerView.si.addShadowRoundCorner(ofColor: UIColor.adapterColor("#000000", 0.1), radius: 8, corner: 8, offset: CGSize(width: 0, height: 2), opacity: 1.0)
        
        self.viewModel.findDragonRealy.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            if self.isSelectCalendar.count > 0 {
                model.currentTime = self.isSelectCalendar
                model.fromPage = .drag
                model.orginRect = self.isSelectRect
                
                DargLightAlertView().show(model: model, type: .look, confirm: nil)
                self.isSelectCalendar = ""
                self.isSelectRect = .zero
            }
            
        }).disposed(by: rx.disposeBag)
        
    }
    
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xSemibold(14)
        label.textColor = .x333333
        label.text = "龙字点亮记录"
        label.isHidden = true
    }
    
    lazy var containerView: UIView = {
        let view = UIView()
        return view
        
    }()
    
    var recordsArray = [CalendarHandlyRecordsModel]() {
        didSet {
            if recordsArray.count > 0 {
                titleLabel.isHidden = false
            } else {
                titleLabel.isHidden = true
            }
            self.customCollectView.reloadData()
        }
    }
    
    var viewModel = CalendarPlayViewModel()
    
    var isSelectCalendar: String = ""
    var isSelectRect: CGRect = .zero
    
}


extension DragLigthTableCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return self.recordsArray.count
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        let model = recordsArray[section]
        return model.goods.count
        
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let model = recordsArray[indexPath.section].goods[indexPath.row]
        let cell = collectionView.dequeueReusableCell(withClass: CalendarDargItem.self, for: indexPath)
        cell.model = model
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CalendarDargItem.cellSize()
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        
        return CalendarDargItem.lineMargin
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        
        return (QWidthScreen - 50 - CalendarDargItem.cellSize().width * 4) / 3
        
    }
    
    func collectionView(_ collectionView: UICollectionView, viewForSupplementaryElementOfKind kind: String, at indexPath: IndexPath) -> UICollectionReusableView {
        
        if kind == UICollectionView.elementKindSectionHeader {
            let model = self.recordsArray[indexPath.section]
            
            let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: DragMonthHeaderView.self, for: indexPath)
            header.titleStr = model.litUpTimeFormat
            return header
        }
        return UICollectionReusableView()
        
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {
        // 14+14+12
        return DragMonthHeaderView.size
        
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let model = self.recordsArray[indexPath.section].goods[indexPath.row]
        if let cell = collectionView.cellForItem(at: indexPath) as? CalendarDargItem, let window = UIWindow.key {
            self.isSelectRect = cell.coverImageView.convert(cell.coverImageView.bounds, to: window)
        }
        self.viewModel.findCalendarDragon(calendarDate:model.calendarDate)
        self.isSelectCalendar = model.calendarDate
    }
    
}
