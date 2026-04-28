//
//  NCCClaimRecordSectionHeader.swift
//  SISYPHE
//
//  Created by sy.best on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import SiSYPHEUrlRoutes

class NCCClaimRecordSectionHeader: UITableViewHeaderFooterView {

    lazy var titleLabel = UILabel().then { label in
        label.text = "2023年11月"
        label.textColor = .x333333
        label.font = .xSemibold(16)
    }
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        self.backgroundView = UIView()
        self.backgroundView?.backgroundColor = .white

        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }
    }
    
}

class SnakelaimRecordSectionHeader: UITableViewHeaderFooterView {

    lazy var titleLabel = UILabel().then { label in
        label.text = "2023年11月"
        label.textColor = .color_text_icon_black_3
        label.font = .font_title_05_500()
    }
    
    lazy var mainView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        self.backgroundView = UIView()
        self.backgroundView?.backgroundColor = .clear

        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: .spacing_s, bottom: 0, right: .spacing_s))
        }
        
        mainView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.centerY.equalToSuperview()
        }
    }
    
}


class NCCClaimRecordHeader: UITableViewHeaderFooterView {
    
    var recordsArray = [CalendarHandlyRecordsModel]()
    
    lazy var mainView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.text = "领取记录"
        label.textColor = .color_text_icon_black_2
        label.font = .font_title_04_500()
    }
    
    lazy var dragonButton: NoHighlightButton = {
        let button = NoHighlightButton(type: .custom)
        button.setTitle("龙字点亮记录", for: .normal)
        button.setTitleColor(.color_text_icon_black_3, for: .normal)
        button.setImage(SIKitIcon(.chevron_right).scaled(toWidth: 12.sfit)?.si.imageWithTintColor(color: .color_text_icon_black_4), for: .normal)
        button.titleLabel?.font = .font_label_03_400()
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
//            routeToURL(SiSYPHEURLPathMap.routeCalendarDragonRecord.rawValue)
            let lightVC = CalendarPlayDragonLightVC()
            lightVC.recordsArray = self.recordsArray
            self.si.getCurrentVC()?.navigationController?.pushViewController(lightVC)
        }).disposed(by: self.rx.disposeBag)
        return button
    }()
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        self.backgroundView = UIView()
        self.backgroundView?.backgroundColor = .clear
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        dragonButton.si.imagePosition(at: .right, space: .spacing_xxs)
        mainView.si.roundCorners([.topLeft, .topRight], radius: SpacingMacro.spacing_xs)
    }
    
    func viewLayout() {
        addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: .spacing_s, bottom: 0, right: .spacing_s))
        }
        
        mainView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.height.equalTo(UIFont.font_title_04_500().slineHeight)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
        }
        
        mainView.addSubview(dragonButton)
        dragonButton.snp.makeConstraints { make in
            make.right.equalToSuperview().inset(SpacingMacro.spacing_s)
            make.centerY.equalTo(titleLabel)
        }
        
    }
}
