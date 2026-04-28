//
//  SIChildrenPorcelainCell.swift
//  SISYPHE
//
//  Created by blank on 2025/1/6.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEBase
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit
import let SiSYPHEBase.QWidthScreen

class SIChildrenPorcelainCell: SIChildrenBaseCell {
    
    override var model: Any? {
        didSet {
            if let model = model, let data = model as? [SICartoonAdvModel] {
                dataList = data
            }
        }
    }
    
    private var dataList: [SICartoonAdvModel] = [SICartoonAdvModel]() {
        didSet {
            if oldValue == dataList {
                return
            }
            addData(dataList)
        }
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
        
        // Configure the view for the selected state
    }
    
    override func viewLayout() {
        contentView.backgroundColor = .adapterColor("#D7EF93")
    }
    
    private func addData(_ array: [SICartoonAdvModel]) {
        contentView.removeSubviews()
        if array.count == 0 {
            return
        }
        var lastView: UIView?
        for i in 0..<array.count {
            let view = UIImageView()
            view.backgroundColor = .white
            view.cornerRadius = .radius_l
            view.contentMode = .scaleAspectFill
            view.rx.tap().subscribe(onNext: { [weak self] in
                guard let self = self else { return }
                self.delegate?.actionCell?(cell: self, model: self.dataList[i])
                Tracker.track(properties: ["EventType": "Click", "Page": "童书馆", "Component": "童书馆_瓷片区", "SortNo": "\(i + 1)", "EntityType": self.dataList[i].linkType.rawValue, "EntityName": self.dataList[i].skipName, "EntityCode":self.dataList[i].skipValue, "JumpType":self.dataList[i].linkType.rawValue, "JumpName":self.dataList[i].skipName, "JumpCode": self.dataList[i].skipValue])
                
            }).disposed(by: rx.disposeBag)
            contentView.addSubview(view)
            if i < 4 {
                view.snp.makeConstraints { make in
                    if let lastView = lastView {
                        if i % 2 == 0 {
                            make.left.equalTo(SpacingMacro.spacing_s)
                            make.top.equalTo(lastView.snp.bottom).offset(SpacingMacro.spacing_xs)
                        } else {
                            make.top.equalTo(lastView.snp.top)
                            make.right.equalTo(-SpacingMacro.spacing_s)
                        }
                        make.left.equalTo(lastView.snp.right).offset(SpacingMacro.spacing_xs)
                        make.width.equalTo(lastView.snp.width)
                    } else {
                        make.left.equalTo(SpacingMacro.spacing_s)
                        make.top.equalToSuperview()
                    }
                    make.height.equalTo(80.sfit)
                    if i == array.count - 1 {
                        make.bottom.equalTo(-SpacingMacro.spacing_m)
                    }
                }
                view.si.loadImagePath(path: array[i].imageUrl, type: .ad_2_1)
            } else {
                view.si.loadImagePath(path: array[i].imageUrl, type: .ad_1_1)
                guard let lastView = lastView else { return }
                view.snp.makeConstraints { make in
                    if i == 4 {
                        make.left.equalTo(SpacingMacro.spacing_s)
                        make.top.equalTo(lastView.snp.bottom).offset(SpacingMacro.spacing_xs)
                    } else {
                        make.top.equalTo(lastView.snp.top)
                        make.left.equalTo(lastView.snp.right).offset(SpacingMacro.spacing_xs)
                    }
                    make.width.equalTo((QWidthScreen - SpacingMacro.spacing_s*2 - SpacingMacro.spacing_xs*3)/4.0)
                    make.height.equalTo(80.sfit)
                    if i == array.count - 1 {
                        make.bottom.equalTo(-SpacingMacro.spacing_m)
                    }
                }
            }
            lastView = view
        }
    }
    
    override class func getHeight() -> CGFloat {
        return UITableView.automaticDimension
    }
}
