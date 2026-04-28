//
//  VSMapCommonVC.swift
//  SISYPHE
//
//  Created by awl on 2023/5/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit


class VSMapCommonVC: SBaseViewController {
    
    var findBook: Bool = false
    var posionModel = MapPositionDTO()
    var viewModel = VSMapViewModel()
    var modelArray = [VSMapModel]()
    var toolBarStyle: StoreToolBarStyle = .conventional {
        didSet {
            self.firstScrollView.toolBarStyle = self.toolBarStyle
            self.secondScrollView.toolBarStyle = self.toolBarStyle
            self.configBtnViewUI()
            self.floorClick(firstBtn)
        }
    }
    lazy var firstGroup: DispatchGroup =  DispatchGroup()
    lazy var secondGroup: DispatchGroup =  DispatchGroup()
    lazy var findBookType: FindBookContentShowType = .mainType
    
    
    /// 是否来自扫一扫
    var isTakeSweep: Bool = false
    
    var recoveryBlcok: Function?
    
    var disMinBlcok: Function?
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        bind()
        setupUI()
        viewModel.stationCode = posionModel.stationCode
        self.viewModel.loadMapNet()
        
    }
    
    func configBtnViewUI() {
        if self.toolBarStyle == .concept {
            self.view.backgroundColor = UIColor.adapterColor("#25262D")
            self.btnView.si.addBackgoundColor(bgColor: UIColor.adapterColor("#D6A65E"), cornerRadius: 8.0, shadowColor: UIColor.adapterColor("#000000", 0.74),shadowOffset: CGSize(width: 0, height: 4))
            self.btnView.borderColor = UIColor.clear
            self.btnView.borderWidth = 0.0
        } else {
            self.view.backgroundColor = UIColor.adapterColor("#B3B2B3")
            self.btnView.si.addBackgoundColor(bgColor: UIColor.white, cornerRadius: 8.0,shadowColor: UIColor.adapterColor("#000000", 0.1),shadowOffset: CGSize(width: 0, height: 4))
            self.btnView.borderColor = .x046626
            self.btnView.borderWidth = 0.5
        }
    }
    
    func bind() {
        self.viewModel.mapModelListVariable.asDriver().skip(1).drive(onNext: {
            [weak self] (modelArray) in
            guard let self = self else { return }
            self.modelArray = modelArray
            self.configModelArray()
            
        }).disposed(by: rx.disposeBag)
    }
    
    func handlyLocationCode() {
        // 没有道具号
        self.clearPinUI()
        if posionModel.propCode.count > 0 || posionModel.frontCategoryCode.count > 0{  //有道具号 //判断是否不二生活,童心宇宙
            let selectFloor = posionModel.floor
            if selectFloor == -1 {  //未找到道具号,显示整个地图
                return
            }
            //选择楼层
            (selectFloor == 1) ? self.floorClick(firstBtn) : self.floorClick(secondBtn)
            
            let scaleMapView = (selectFloor == 1) ? self.firstScrollView : self.secondScrollView
            //放大道具
            let transformTuple = VSMapTool.transform(coordinatesX: posionModel.pointF.x, coordinatesY: posionModel.pointF.y, canvasProportion: posionModel.canvasProportion, canvasWidth: QWidthScreen.double - 16 * 2)
            
            scaleMapView.group.notify(queue: DispatchQueue.main, execute: {
                scaleMapView.setLocationPosition(centreX: transformTuple.0, centreY: transformTuple.1, codeStr: self.posionModel.propCode.count > 0 ? self.posionModel.propCode : self.posionModel.zonesName)
            })
            return
        }
        
        self.floorClick(firstBtn)
    }
    
    func configModelArray() {
        if self.modelArray.count >= 2 {
            if let firstModel = self.modelArray.first(where: {$0.floor == 1}),
               let secondModel = self.modelArray.first(where: {$0.floor == 2}) {
                self.modelArray = [firstModel, secondModel]
            }
        }
        self.btnView.isHidden = self.modelArray.count < 2 //一层地图无需展示切换楼层按钮
        guard let firstModel = self.modelArray.first else { return }
        guard let secondModel = self.modelArray.last else { return }
        firstScrollView.findBookType = self.findBookType
        secondScrollView.findBookType = self.findBookType
        firstScrollView.model = firstModel
        secondScrollView.model = secondModel
        
        self.handlyLocationCode()
        
    }
    
    // MARK: - === 开放外部方法 ===
    /// 地图主动放大
    func handlyEnlarge() {
        if firstBtn.isSelected {
            self.firstScrollView.handlyEnlarge()
        } else {
            self.secondScrollView.handlyEnlarge()
        }
        
    }
    /// 切换地图
    func switchMap(stationCode: String) {
        posionModel.stationCode = stationCode
        // 清空数据
        let clear = viewModel.stationCode == WillWinStationCode || stationCode == WillWinStationCode
        if firstBtn.isSelected {
            
            if clear {
                self.firstScrollView.imageView.image = nil
            }
            self.firstScrollView.handlyRecovery()
        } else {
            if clear {
                self.secondScrollView.imageView.image = nil
            }
            self.secondScrollView.handlyRecovery()
        }
        
        self.modelArray.removeAll()
        // 请求数据
        viewModel.stationCode = stationCode
        self.viewModel.loadMapNet()
    }
    
    /// 地图添加图钉定位
    func locationMap(model: MapPositionDTO) {
        // 数据赋值
        self.posionModel = model
        self.recoveryBtn.isHidden = true
        // 添加图钉
        
        var scrollView: RotationImageView?
        if firstBtn.isSelected {
            scrollView = firstScrollView
        } else {
            scrollView = secondScrollView
        }
        if let scrollView = scrollView {
            scrollView.posionModel = model
            scrollView.handlyReduce()
        }
        self.handlyLocationCode()
        if posionModel.propCode.count == 0 && posionModel.frontCategoryCode.count == 0 { //图片加载和图钉是异步
            if let scrollView = scrollView {
                scrollView.group.notify(queue: DispatchQueue.main, execute: {
                    scrollView.pinNoneIMG.isHidden = false
                    scrollView.handlyPinUITransform()
                })
                
                
            }
        }
    }
    
    func clearPinUI() {
        firstScrollView.locationView.transform = .identity
        firstScrollView.locationView.isHidden = true
        secondScrollView.locationView.transform = .identity
        secondScrollView.locationView.isHidden = true
        firstScrollView.pinNoneIMG.transform = .identity
        firstScrollView.pinNoneIMG.isHidden = true
        secondScrollView.pinNoneIMG.transform = .identity
        secondScrollView.pinNoneIMG.isHidden = true
    }
    
    /// 适配popView状态
    func adaptUIType(type: FindPopShowType, contentType: FindBookContentShowType) {
        self.findBookType = contentType
        
        var scrollView: RotationImageView?
        if firstBtn.isSelected {
            scrollView = firstScrollView
        } else {
            scrollView = secondScrollView
        }
        
        guard let scrollView = scrollView else { return }
        
        scrollView.findBookType = contentType
        scrollView.showType = type
        
        if contentType == .mainType {//隐藏,放大,还原
            
            if scrollView.recoveryIsHideenStatus == false {
                UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
                    scrollView.handlyRecovery()
                })
            }
            
            self.recoveryBtn.isHidden = true
            self.clearPinUI()
            
        } else {
            self.recoveryBtn.isHidden =  scrollView.recoveryIsHideenStatus// 按钮状态重置
            if type == .popMax { //最顶部隐藏还原
                self.recoveryBtn.isHidden = true
            }
            
            if contentType == .searchType {
                self.clearPinUI()
            }
            
            if scrollView.recoveryIsHideenStatus == true {
                if type == .popMid {
                    // 恢复初始状态
                    scrollView.handlyReduce()
                } else if type == .popMin || (type == .popMax && contentType == .searchType) {
                    // 扩大状态
                    if scrollView.lastScale == 1.2 && abs(scrollView.lastRotation) == 0.0 {//如果已经放大了,就不处理
                        return
                    }
                    if type == .popMin {
                        scrollView.handlyEnlarge()
                    } else { //产品想动画同步
                        UIView.animateKeyframes(withDuration: 0.2, delay: 0, options: [.calculationModeLinear], animations: {
                            scrollView.commonEnlargeScale(scale: scrollView.kbeginEnlargeScale)
                        })
                        
                    }
                    
                }
            }
        }
    }
    
    func adaptRecoveryBtnUI(height: CGFloat) {
        self.recoveryBtn.frame = CGRectMake(QWidthScreen - 96, QHeightScreen - height - 52 , 80, 36)
    }
    
    @objc func recoveryClick() {
        
        var scrollView: RotationImageView?
        if firstBtn.isSelected {
            scrollView = firstScrollView
        } else {
            scrollView = secondScrollView
        }
        scrollView?.handlyValueRestore()
        self.recoveryBtn.isHidden = true
        
        self.recoveryBlcok?()
        
    }
    
    // ============== 结束 ===
    
    private func setupUI() {
        
        // 1.添加子控件
        self.view.addSubview(firstScrollView)
        self.view.addSubview(secondScrollView)
        self.view.addSubview(btnView)
        self.view.addSubview(self.customNavBarView)
        self.view.addSubview(recoveryBtn)
        
        self.customNavBarView.isHidden = true
        
        firstScrollView.addViewGesture()
        secondScrollView.addViewGesture()
        
        firstScrollView.snp.makeConstraints { maker in
            maker.top.equalTo(0)
            maker.left.right.bottom.equalToSuperview()
        }
        secondScrollView.snp.makeConstraints { maker in
            maker.edges.equalTo(firstScrollView)
        }
        btnView.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(QHeightStatus+4)
            maker.right.equalTo(-12)
            maker.width.equalTo(36)
            maker.height.equalTo(84)
        }
        recoveryBtn.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.bottom.equalTo(-kMargin)
            make.height.equalTo(36)
            make.width.equalTo(80)
        }
    }
    
    @objc func floorClick(_ btn: UIButton) {
        
        if btn.tag == 0 {  // 楼层一
            firstBtn.isSelected = true
            secondBtn.isSelected = false
            firstScrollView.isHidden = false
            secondScrollView.isHidden = true
            
            if self.toolBarStyle == .concept {
                firstBtn.setTitleColor(UIColor.black, for: .normal)
                secondBtn.setTitleColor(UIColor.adapterColor("#7A7A7A"), for: .normal)
            } else {
                self.firstBtn.setTitleColor(UIColor.x046626, for: .normal)
                self.secondBtn.setTitleColor(UIColor.x999999, for: .normal)
            }
            
            firstScrollView.checkRecoveryBtnState()
            
            
        } else if btn.tag == 1 {  //楼层二
            firstBtn.isSelected = false
            secondBtn.isSelected = true
            firstScrollView.isHidden = true
            secondScrollView.isHidden = false
            
            if self.toolBarStyle == .concept {
                firstBtn.setTitleColor(UIColor.adapterColor("#7A7A7A"), for: .normal)
                secondBtn.setTitleColor(UIColor.black, for: .normal)
            } else {
                self.firstBtn.setTitleColor(UIColor.x999999, for: .normal)
                self.secondBtn.setTitleColor(UIColor.x046626, for: .normal)
            }
            
            secondScrollView.checkRecoveryBtnState()
        }
    }
    
    lazy var btnView = UIView().then { view in
        view.isHidden = true
        view.si.addBackgoundColor(bgColor: UIColor.adapterColor("#D6A65E"), cornerRadius: 8.0, shadowColor: UIColor.adapterColor("#000000", 0.74), shadowOffset: CGSize(width: 0, height: 4))
        view.addSubview(firstBtn)
        view.addSubview(secondBtn)
        secondBtn.snp.makeConstraints { maker in
            maker.top.left.right.equalToSuperview()
            maker.height.equalToSuperview().multipliedBy(0.5)
        }
        firstBtn.snp.makeConstraints { maker in
            maker.top.equalTo(secondBtn.snp.bottom)
            maker.left.right.bottom.equalToSuperview()
        }
    }
    
    lazy var firstBtn = UIButton().then { (button) in
        button.isSelected = true
        button.tag = 0
        button.setTitleColor(UIColor.black, for: .normal)
        button.titleLabel?.font = .sBold14
        button.setTitle("L1", for: .normal)
        button.addTarget(self, action: #selector(floorClick(_:)), for: .touchUpInside)
    }
    
    lazy var secondBtn = UIButton().then { (button) in
        button.tag = 1
        button.setTitleColor(UIColor.adapterColor("#7A7A7A"), for: .normal)
        button.titleLabel?.font = .sBold14
        button.setTitle("L2", for: .normal)
        button.addTarget(self, action: #selector(floorClick(_:)), for: .touchUpInside)
    }
    
    // MARK: - 懒加载属性
    lazy var firstScrollView = RotationImageView().then {
        $0.group = self.firstGroup
        $0.isHidden = false
        $0.posionModel = self.posionModel
        $0.recoveryBlcok = { [weak self] btnIsHidden in
            guard let self = self, let btnIsHidden = btnIsHidden as? Bool else { return }
            if self.findBookType != .mainType {
                self.recoveryBtn.isHidden = btnIsHidden
                // 浮窗下拉最下
                DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(400)) {// 当重新坐标打点,因为有动画会影响btnIsHidden,故延迟400ms等动画执行完
                    if !self.recoveryBtn.isHidden {
                        self.disMinBlcok?()
                    }
                }
            }
        }
    }
    lazy var secondScrollView = RotationImageView().then {
        $0.group = self.secondGroup
        $0.isHidden = true
        $0.posionModel = self.posionModel
        $0.recoveryBlcok = { [weak self] btnIsHidden in
            guard let self = self, let btnIsHidden = btnIsHidden as? Bool else { return }
            if self.findBookType != .mainType {
                self.recoveryBtn.isHidden = btnIsHidden
                // 浮窗下拉最下
                DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(400)) {
                    if !self.recoveryBtn.isHidden {
                        self.disMinBlcok?()
                    }
                }
            }
        }
    }
    
    lazy var recoveryBtn :NoHighlightButton = {
        let button = NoHighlightButton()
        button.backgroundColor = UIColor.white
        button.isHidden = true
        button.setTitle("还原", for: .normal)
        button.setTitleColor(.x333333, for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.setImage(R.image.map_recovery(), for: .normal)
        button.addTarget(self, action: #selector(recoveryClick), for: .touchUpInside)
        button.cornerRadius = 18.0
        return button
    }()
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        if self.toolBarStyle == .concept {
            return .lightContent
        } else {
            return .default
        }
        
    }
    
    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        recoveryBtn.si.imagePosition(at: .left, space: 8)
    }
    
    //TODO: 第一次从扫一扫跳转过来 返回时 需要弹出提示
    override func leftAction() {
        //TODO: 测试-第一次扫一扫跳转门店地图弹窗
        let indexNumber = QData.cache.string(forKey: QKeys.takeOpenMapAlert.rawValue).int ?? 0
        if isTakeSweep && indexNumber != 1 {
            let tipView = SSQRBookMapTipSheetView()
            tipView.show()
            tipView.dismissBlock = { [weak self] in
                self?.takePop()
            }
        } else {
            super.leftAction()
        }
    }
    
    func takePop() {
        super.leftAction()
    }
    
}
