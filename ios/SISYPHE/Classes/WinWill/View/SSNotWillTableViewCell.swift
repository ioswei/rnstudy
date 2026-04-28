//
//  SSNotWillTableViewCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/30.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import UIKit


class SSNotWillTableViewCell: UITableViewCell {
    
    var storeInfo: StoreInfoModel?
    
    lazy var mainView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xF2F9F5)!
        view.si.viewRadius(3)
        view.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            ///门店找书
            let findVC = FindBookViewController()
            findVC.useExchange = false
            findVC.shopModel = self?.storeInfo
            QLink.link(findVC)
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var tipImgView = UIImageView().then { view in
        view.image = R.image.fb_loca_tip()
    }
    
    lazy var titleLbl = UILabel().then { label in
        label.text = "快速定位店内图书位置"
        label.textColor = .x181818
        label.font = .xMedium(14)
    }
    
    lazy var findBt = NoHighlightButton().then { sender in
        sender.isUserInteractionEnabled = false
        sender.setTitle("店内找书", for: .normal)
        sender.titleLabel?.font = .xSemibold(12)
        sender.setTitleColor(.x046626, for: .normal)
        sender.setImage(R.image.fb_icon_arrow()?.si.imageWithTintColor(color: UIColor(hex: 0x053C26)!), for: .normal)
        //        sender.rx.tap.subscribe(onNext: { [weak self] (_) in
        //            ///门店找书
        //            let findVC = SSFindBookViewController()
        //            findVC.shopModel = self?.storeInfo
        //            findVC.useExchange = false
        //            QLink.link(findVC)
        //        }).disposed(by: rx.disposeBag)
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.clipsToBounds = true
        self.contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.centerY.equalToSuperview()
            make.height.equalTo(40)
        }
        
        mainView.addSubviews([tipImgView,titleLbl,findBt])
        tipImgView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(8)
        }
        
        titleLbl.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(44)
        }
        
        findBt.snp.makeConstraints { make in
            make.right.equalToSuperview().inset(8)
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 64, height: 28))
        }
        findBt.si.imagePosition(at: .right, space: 2)
        findBt.si.setEnlargeEdge(top: 12, bottom: 12, left: 6, right: 24)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
        
        // Configure the view for the selected state
    }
    
}
