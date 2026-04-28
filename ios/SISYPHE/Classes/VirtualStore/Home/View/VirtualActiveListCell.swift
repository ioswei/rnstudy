//
//  VirtualActiveListCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/7/7.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import class SiSYPHEBase.BaseCell

import UIKit


class VirtualActiveListCell: BaseCell {
    
    //展开收起 回调
    var showMoreBlock: ((Bool)->Void)?
    
    /// 活动列表cells
    var cells: [VirtualActiveSectionRow] = [VirtualActiveSectionRow]()
    
    /// 本地活动 门店列表
    var storeActivityInfoList: [StoreActivityInfo] = [StoreActivityInfo]() {
        didSet{
            updateViewLayout()
        }
    }
    
    lazy var mainView = {
        let mainView = UIView()
        mainView.backgroundColor = .white
        mainView.cornerRadius = 4
        mainView.alpha = 0
        return mainView
    }()
    
    lazy var bottomMoreBt: NoHighlightButton = {
        let sender = NoHighlightButton()
        sender.setTitle("还有1个活动", for: .normal)
        sender.setTitleColor(.x046626, for: .normal)
        sender.setImage(R.image.fb_alert_close()?.scaled(toWidth: 16)?.si.imageWithTintColor(color: .x046626), for: .normal)
        sender.setTitle("收起", for: .selected)
        sender.setImage(R.image.pub_up_arrow(), for: .selected)
        sender.titleLabel?.font = .xMedium(12)
        return sender
    }()
    
    
    override func mounted() {
        backgroundColor = .white
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        bottomMoreBt.si.imagePosition(at: .right, space: 2)
    }
    
    //有数据 更新
    func updateViewLayout() {
        bottomMoreBt.isHidden = storeActivityInfoList.count <= 3
        if storeActivityInfoList.count > 3 {
            bottomMoreBt.setTitle("还有\(storeActivityInfoList.count - 3)个活动", for: .normal)
            setupBottomMore()
        }
        
        setupCell()
        mainView.bringSubviewToFront(bottomMoreBt)
    }
    
    override func viewLayout() {
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 16, bottom: 12, right: 16))
        }
        
        mainView.addShadow(ofColor: .black, radius: 4, offset: CGSize(width: 0, height: 0.8), opacity: 0.15)
        
    }
    
    //创建活动cell
    private func setupCell() {
        cells.forEach({ $0.removeFromSuperview() })
        cells.removeAll()
        for (index, item) in storeActivityInfoList.enumerated() {
            let cell = VirtualActiveSectionRow()
            cell.cellIndex = index
            cell.model = item
            if !self.bottomMoreBt.isSelected {
                cell.isHidden = index > 2
            }
            mainView.addSubview(cell)
            cells.append(cell)
            cell.snp.makeConstraints { make in
                make.top.equalToSuperview().offset(46*index)
                make.left.right.equalToSuperview()
                make.height.equalTo(46)
            }
        }
    }
    
    override func bind() {
        bottomMoreBt.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            //展开 收起
            self.bottomMoreBt.isSelected = !self.bottomMoreBt.isSelected
            
            self.showMoreBlock?(self.bottomMoreBt.isSelected)
        }).disposed(by: self.rx.disposeBag)
    }
    
    //添加底部更多活动 提示
    private func setupBottomMore() {
        mainView.addSubview(bottomMoreBt)
        bottomMoreBt.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.height.equalTo(42)
        }
    }
    
    /// 显示效果
    public func updateAlphaShow() {
        UIView.animate(withDuration: 0.4, delay: 0.3) {
            self.mainView.alpha = 1
        }
    }
    
}

class VirtualActiveSectionRow: UIView {
    
    /// 当前位置- 显示隐藏使用
    var cellIndex: Int = 0
    
    /// 数据模型
    var model: StoreActivityInfo? {
        didSet{
            activeName.text = model?.activityTitle
            shopCount.text = model?.stationInfos.count ?? 0 > 1 ? "\(model?.stationInfos.count ?? 0)家门店" : model?.stationInfos.first?.showName
            if model?.stationInfos.count ?? 0 > 1 {
                shopCount.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.right.equalToSuperview().inset(26)
                }
            } else {
                shopCount.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.right.equalToSuperview().inset(26)
                    make.width.equalTo(105)
                }
            }
        }
    }
    
    lazy var rightArrow = {
        let imageView = UIImageView()
        imageView.contentMode = .scaleAspectFill
        imageView.image = R.image.theme_last_arrow()?.scaled(toWidth: 6)?.si.imageWithTintColor(color: .black)
        return imageView
    }()
    
    lazy var activeName = {
        let label = UILabel()
        label.text = "活动"
        label.textColor = UIColor(hex:0x2B382F)
        label.font = .xMedium(14)
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    lazy var shopCount = {
        let label = UILabel()
        label.text = "0家门店"
        label.textColor = .x333333
        label.font = .xRegular(12)
        label.textAlignment = .right
        label.setContentCompressionResistancePriority(.required, for: .horizontal)
        return label
    }()
    
    lazy var bottomLine = {
        let line = UIView()
        line.backgroundColor = .xE6E6E6
        return line
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubviews([activeName,shopCount,rightArrow,bottomLine])
        activeName.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(16)
            make.right.equalTo(shopCount.snp.left).offset(-8)
        }
        
        rightArrow.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(16)
        }
        
        shopCount.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(26)
            make.width.equalTo(105)
        }
        
        bottomLine.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.bottom.equalToSuperview()
            make.height.equalTo(0.5)
        }
        
    }
    
    func bind() {
        self.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            if self.model?.stationInfos.count ?? 0 > 1 {
                let detailView = VirtualActiveModalDetailView()
                detailView.storeActivityInfo = self.model
                detailView.linkPage = .takeSweep
                detailView.show()
            } else {
                self.pushShopDeital()
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    //跳转门店详情
    func pushShopDeital() {
        // 进店看看
        if let storeModel = model?.stationInfos.first {
            let storeDetailVC = VSStoreVC()
            storeDetailVC.stationType = storeModel.stationType
            storeDetailVC.toolBarStyle = storeModel.mirrorType == .travelCustom ? .travelCustom : .conventional
            if storeModel.mirrorType == .winWill {
                storeDetailVC.stationType = .custom
                storeDetailVC.toolBarStyle = .concept
            }
            storeDetailVC.stationCode = storeModel.stationCode
            storeDetailVC.scrollerToActivityBanner = true
            QLink.link(storeDetailVC)
        }
    }
    
}
