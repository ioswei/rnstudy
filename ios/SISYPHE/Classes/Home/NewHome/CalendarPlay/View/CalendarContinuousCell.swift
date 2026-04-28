//
//  CalendarContinuousCell.swift
//  SISYPHE
//
//  Created by awl on 2023/12/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function
import UIKit

class CalendarContinuousCell: UITableViewCell {
    
    class func cellHeight(model: CalendarLightModel) -> CGFloat {
        var height = CalendarContinuousView.cellHeight(model: model)
        if model.checkCycleState == 3 {
            height = height + 10.0
        }
        height = height + CalendarContinuousCell.calendarPlayBottom
        return height
    }
    
    static var calendarPlayBottom: CGFloat = 12.0

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.clipsToBounds = true
        self.contentView.backgroundColor = UIColor.clear
        self.backgroundColor = UIColor.clear
        
        self.contentView.addSubviews([continuView,closeBtn])
        continuView.snp.remakeConstraints { make in
            make.top.equalTo(0)
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.bottom.equalTo(-CalendarContinuousCell.calendarPlayBottom)
        }
        
        closeBtn.snp.makeConstraints { make in
            make.width.height.equalTo(20)
            make.centerX.equalTo(continuView.snp.right)
            make.centerY.equalTo(continuView.snp.top)
        }
        
//        continuView.si.addShadowRoundCorner(ofColor: UIColor.adapterColor("#000000", 0.1), radius: 8, corner: 8, offset: CGSize(width: 0, height: 2), opacity: 1.0)
        
        continuView.cornerRadius = 8
        
    }
    
    var model = CalendarLightModel() {
        didSet {
            continuView.model = model
            closeBtn.isHidden = true
            if model.checkCycleState == 3 {
//                closeBtn.isHidden = false
                continuView.snp.updateConstraints { make in
                    make.top.equalTo(10)
                }
            } else if model.checkCycleJsonSignOff.count != 0{
                //后3秒后展示checkCycleJson的周期任务 array
                DispatchQueue.main.asyncAfter(deadline: .now() + 3.25) {
                    self.model.checkCycleJsonSignOff.removeAll()
                    self.model.checkCycleState = 1
                    self.closeBlock?()
//                    self.continuView.model = self.model
                }
            } else {
                continuView.snp.updateConstraints { make in
                    make.top.equalTo(0)
                }
//                closeBtn.isHidden = true
            }
        }
    }
    
    lazy var closeBtn = UIButton().then { btn in
        btn.setImage(R.image.darg_continu_close(), for: .normal)
        btn.addTarget(self, action: #selector(btnClose), for: .touchUpInside)
        btn.isHidden = true
    }
    
    lazy var continuView = CalendarContinuousView().then { view in
        view.refreshBlock = { [weak self] in
            guard let self = self else { return }
            self.closeBlock?()//刷新tableView
        }
    }
    
    
    @objc func btnClose() {
        self.model.unSucessClose = true
        self.closeBlock?()
    }
    
    var closeBlock:Function?

}
