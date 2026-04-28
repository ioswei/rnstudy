//
//  SSTakeSweepView.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/14.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit
import AVFoundation
import SiSYPHEUrlRoutes
import URLNavigator


enum SSTakePageSource {
    case home, search
}
/// 查找类型
enum  SSTakeType {
    case sweep, input
}

/// 输入添加ISBN的错误类型
enum inputErrType {
    case empty,ruleErr,noIncluded
}

class SSSweepView: UIView {
    
    /// 逛店所需站点信息
    public var stationCode: String? {
        didSet {
            goodsListView.stationCode = stationCode
        }
    }

    ///  镜像店 商品信息
    var mapViewModel: VSMapViewModel = VSMapViewModel()
    
    /// 播放mp3
    var audioPlayer: AVAudioPlayer = AVAudioPlayer()
    /// 相机宽度
    private let contentWidth = QWidthScreen - 64.0
    /// 相机高度
    private let contentHeight = !QiPhoneX ? 378.fit : 418.fit
    /// 当前扫码出来的字符串
    var sweepNum: String?
    
    /// 查找方式-默认扫码
    var pageType: SSTakeType = .sweep
    /// 扫码错误 提示view
    var qrErrorView = SSTakeSweepWarnView().then { view in
        view.isHidden = true
    }
    
    ///输入错误
    lazy var errorView = InputISBNErrorTipView().then { view in
        view.frame = CGRect(x: 32, y: 175, width: self.contentWidth, height: 96)
        view.intoSuppleBookBlock = { [weak self] in
            self?.linkToSuppleBook()
        }
        view.dissBlock = { [weak self] in
            self?.contentView.si.boderColor(.black, boderWidth: 1.2)
        }
        view.isHidden = true
        self.addSubview(view)
    }
    
    /// 扫码/输入 内容
    lazy var contentView = UIView().then { contentView in
        contentView.si.viewRadius(8.fit)
        contentView.si.boderColor(.black, boderWidth: 1.2)
    }
    
    /// 扫码-主tip
    lazy var mainTipBt = UIButton().then { sender in
        sender.isUserInteractionEnabled = false
        sender.setTitle("相机请对准ISBN条码", for:.normal)
        sender.titleLabel?.font = .xMedium(14)
        sender.setTitleColor(.adapterColor(hexLight: "#181818", hexDark: "#181818", alpha: 1), for: .normal)
    }
    
    /// tips
    lazy var secondTipLbl = UILabel().then { label in
        label.text = "支持识别ISBN条码 / 西西弗门店查询台二维码"
        label.font = .xRegular(12.fit)
        label.textColor = .x666666
        label.textAlignment = .center
    }
    
    /// 查找方式-切换按钮
    lazy var exchangeButton = NoHighlightButton().then { button in
        button.si.viewRadius(20.fit)
        button.si.boderColor(.x046626, boderWidth: 1)
        button.setImage(R.image.sw_change_hand(), for: .normal)
        button.setImage(R.image.sw_ex_cerma(), for: .selected)
        button.setTitle("切换手动录入", for:.normal)
        button.setTitle("切换用相机扫描", for:.selected)
        button.titleLabel?.font = .xRegular(14.fit)
        button.setTitleColor(.x046626, for: .normal)
        button.si.imagePosition(at: .left, space: 4)
        button.rx.tap.subscribe(onNext: { [weak self] (_) in
            ///切换查找方式
            self?.toggleTypeEntry()
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// ISBN输入框
    lazy var inputField = UITextField().then { text in
        text.placeholder = "ISBN:"
        text.keyboardType = .numberPad
        text.tintColor = .x046626
        text.alpha = 0
        text.delegate = self
        text.addTarget(self, action: #selector(searchAction), for: .editingChanged)
    }
    
    /// 确定提交
    lazy var submitBt = NoHighlightButton().then { button in
        button.backgroundColor = .x046626
        button.si.viewRadius(4.fit)
        button.setTitle("确定", for:.normal)
        button.titleLabel?.font = .xRegular(16.fit)
        button.setTitleColor(.white, for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] (_) in
            ///提交 输入码
            self?.submitInputIsbn()
        }).disposed(by: self.rx.disposeBag)
        button.alpha = 0
    }
    
    /// 获取的书本列表
    lazy var goodsListView = SSTSweepGoodsListView().then { list in
        list.isHidden = true
        self.addSubview(list)
        list.snp.makeConstraints { make in
            make.left.top.height.width.equalToSuperview()
        }
        list.transform = CGAffineTransform(translationX: QWidthScreen, y: 0)
        list.closeBlock = { [weak self] () in
            guard let self = self else { return }
            self.hiddenResultGoodsListView()
        }
        
    }
    
    //MARK: - 扫码相关
    public lazy var cameraViewController: SSTakeCameraViewController = SSTakeCameraViewController()
    
    /// `AVCaptureMetadataOutput` metadata object types.
    public var avmetadata = AVMetadataObject.ObjectType.metadata {
        didSet{
            cameraViewController.avmetadata = avmetadata
        }
    }
    
    //Model
    private let takeSweepModel: SSTakeSweepViewModel = SSTakeSweepViewModel()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        initViews()
        observeKeyboard()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 布局修改
    private func initViews() {
        
        self.addSubviews([titleLabel, contentView,mainTipBt,secondTipLbl,exchangeButton])
        contentView.addSubviews([inputField,submitBt,qrErrorView])
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(30)
        }
        
        contentView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview().offset(32)
            make.width.equalTo(contentWidth)
            make.height.equalTo(contentHeight)
        }
        
        mainTipBt.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(contentView.snp.bottom).offset(16)
        }
        
        secondTipLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(mainTipBt.snp.bottom).offset(4)
        }
        
        exchangeButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 126.fit, height: 40.fit))
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().inset(QHeightBottom+10)
        }
        
        /// 框内布局
        submitBt.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 56, height: 38))
            make.right.equalToSuperview().inset(5)
            make.bottom.equalToSuperview().inset(5)
        }
        
        inputField.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(11.5)
            make.bottom.equalToSuperview()
            make.height.equalTo(48)
            make.right.equalTo(submitBt.snp.left).inset(5)
        }
        
        qrErrorView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
    }
    
    //MARK: - 接口返回->绑定事件
    func bind() {
        takeSweepModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let `self` = self else { return }
            self.cameraViewController.stopAll()
            switch action {
            case .toast(_):
                //收录图书
                if self.pageType == .sweep {
                    self.contentView.bringSubviewToFront(self.qrErrorView)
                    self.qrErrorView.hiddenBuChong = false
                    self.qrErrorView.errType = .other
                    self.qrErrorView.isHidden = false
                } else {
                    self.errorAlert(type: .noIncluded)
                }
                break
            case let .refresh(list):
                //多列表
                self.inputField.resignFirstResponder()
                self.goodsListView.goodsList = list as? [GoodsResultModel]
                self.showResultGoodsListView()
                break
            case .failed:
                //未识别
                if self.pageType == .sweep {
                    self.contentView.bringSubviewToFront(self.qrErrorView)
                    self.qrErrorView.hiddenBuChong = true
                    self.qrErrorView.errType = .fail
                    self.qrErrorView.isHidden = false
                } else {
                    self.errorAlert(type: .ruleErr)
                }
                break
            case .back:
                
                
                break
            default:
                break
            }
            
        }).disposed(by: rx.disposeBag)
        
        //扫码错误-去补充事件
        qrErrorView.intoSuppleBookBlock = { [weak self] in
            guard let self = self else { return }
            self.linkToSuppleBook()
        }
        
        qrErrorView.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            //重新开始扫码
            self?.cameraViewController.startAll()
            self?.qrErrorView.isHidden = true
        }).disposed(by: rx.disposeBag)
        
        ///扫码后 获取到镜像店 商品信息
        mapViewModel.findGoodsInfo.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            //跳转镜像店 地图
            self.pushToMapView()
        }).disposed(by: self.rx.disposeBag)
        
    }
    
    /// 从书本详情返回扫一扫时
    @objc public func showFirstView() {
        if pageType == .sweep && goodsListView.isHidden == true && qrErrorView.isHidden == true {
            cameraViewController.startAll()
        }
    }
    
    //MARK: - 提交输入的ISBN码
    func submitInputIsbn() {
        let codeStr = (inputField.text ?? "") as String
        if codeStr.count == 0 {
            //未输入任何文字
            errorAlert(type: .empty)
        }else{
            QLoadActivity.share.loading(self)
            takeSweepModel.QueryFindByIsbn(code: codeStr, scanType: .input, stationCode: stationCode)
        }
        
    }
    
    lazy var titleLabel = UILabel().then { (label) in
        label.textColor = .black
        label.font = .xMedium(20)
        label.textAlignment = .center
        label.text = "请输入ISBN条码"
        label.isHidden = true
    }
    
    /// 查书方式切换
    func toggleTypeEntry(){
        if pageType == .sweep {
            ///扫码->输入
            ///停止扫描
            cameraViewController.stopAll()
            removeCameraUI()
            qrErrorView.isHidden = true
            self.inputField.becomeFirstResponder()
            UIView.animate(withDuration: 0.4, delay: 0, options: .curveEaseInOut) {
                self.contentView.si.viewRadius(4.fit)
                self.contentView.snp.updateConstraints { make in
                    make.top.equalTo(90)
                    make.height.equalTo(48)
                }
                self.secondTipLbl.snp.remakeConstraints { make in
                    make.left.equalToSuperview().offset(33)
                    make.top.equalTo(self.contentView.snp.bottom).offset(12)
                }
                self.exchangeButton.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 158.fit, height: 40.fit))
                }
                
                self.mainTipBt.isHidden = true
                self.secondTipLbl.text = "输入ISBN条码附近的数字编号"
                self.inputField.alpha = 1
                self.submitBt.alpha = 1
                self.layoutIfNeeded()
                self.exchangeButton.isSelected = true
                self.cameraViewController.view.alpha = 0
            } completion: { _ in
                self.titleLabel.isHidden = false
            }
            
            pageType = .input
        } else {
            ///输入->扫码
            self.inputField.resignFirstResponder()
            ///切换扫码，移除错误弹窗
            self.errorAlertDissmiss()
            setupUI()
            let authStatus = AVCaptureDevice.authorizationStatus(for: AVMediaType.video)
            if authStatus == .authorized {
                cameraViewController.startAll()
            }
            UIView.animate(withDuration: 0.4, delay: 0, options: .curveEaseInOut) {
                self.contentView.si.viewRadius(8.fit)
                self.contentView.snp.updateConstraints { make in
                    make.top.equalToSuperview()
                    make.height.equalTo(self.contentHeight)
                }
                self.secondTipLbl.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview()
                    make.top.equalTo(self.mainTipBt.snp.bottom).offset(4)
                }
                self.exchangeButton.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 126.fit, height: 40.fit))
                }
                self.titleLabel.isHidden = true
                //                self.titleLabel.snp.updateConstraints { make in
                //                    make.top.equalTo(0)
                //                }
                
                self.mainTipBt.isHidden = false
                self.secondTipLbl.text = "支持识别ISBN条码 / 西西弗门店查询台二维码"
                self.inputField.alpha = 0
                self.submitBt.alpha = 0
                self.exchangeButton.isSelected = false
                self.cameraViewController.view.alpha = 1
                self.layoutIfNeeded()
            } completion: { _ in
                //开始扫描
                self.cameraViewController.startAll()
            }
            pageType = .sweep
        }
    }
    
    // MARK: - Keyboard
    private func observeKeyboard() {
        
        //补充图书提交资料成功返回
        QNotification.addObserver(self, selector: #selector(dissmissErrStatue), name: QNotificationKey.dissTakeSweepErrAlert.name, object: nil)
        
        QNotification.addObserver(self, selector: #selector(handleKeyboardNotification(_:)), name: UIResponder.keyboardWillShowNotification, object: nil)
        
        QNotification.addObserver(self, selector: #selector(handleKeyboardNotification(_:)), name: UIResponder.keyboardWillHideNotification, object: nil)
    }
    
    @objc private func handleKeyboardNotification(_ note: Notification) {
        guard let userInfo = note.userInfo else {
            return;
        }
        
        if let keyboardFrame = userInfo[UIResponder.keyboardFrameEndUserInfoKey] as? NSValue,
           let duration = userInfo[UIResponder.keyboardAnimationDurationUserInfoKey] as? Double,
           let curve = userInfo[UIResponder.keyboardAnimationCurveUserInfoKey] as? UInt {
            
            let keyboardHeight = keyboardFrame.cgRectValue.height
//            let options = UIView.AnimationOptions(rawValue: curve << 16)
            
            UIView.animate(withDuration: duration, delay: 0, options: UIView.AnimationOptions(rawValue: UInt(curve))) {
                let height = keyboardFrame.cgRectValue.minY < QHeightScreen-10 ? keyboardHeight : 0
                self.exchangeButton.snp.updateConstraints { make in
                    make.bottom.equalToSuperview().inset(QHeightBottom + 10 + height)
                }
                
                self.layoutIfNeeded()
            }
            
        }
    }
    
    //MARK: - 扫码结果->展示多数据列表
    @objc func showResultGoodsListView() {
        goodsListView.isHidden = false
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.goodsListView.transform = CGAffineTransform.identity
        })
    }
    
    func hiddenResultGoodsListView() {
        
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.goodsListView.transform = CGAffineTransform(translationX: QWidthScreen, y: 0)
        }) { (_) in
            self.goodsListView.isHidden = true
        }
        if self.pageType == .sweep {
            cameraViewController.startAll()
        }
    }
    
    //MARK: - 补充书本
    func linkToSuppleBook() {
        let input = pageType == .sweep ? sweepNum ?? "" : inputField.text
        routeToURL(SiSYPHEURLPathMap.routeScanScanAddBookInfo.rawValue, ["scanISBN":"\(input ?? "")"])
    }
    
    //MARK: -  跳转门店地图
    func pushToMapView() {
        
        VSMapViewModel.getMapPointNet(spuCode: self.mapViewModel.findGoodsInfo.value.spuCode, stationCode: self.mapViewModel.findGoodsInfo.value.stationsDTO?.stationCode ?? ShareData.instance.stationCode) { model in
            // TODO: 扫码解书，处理门店扫码结束
            // 跳转到店内找书界面，并且展示书籍信息
            FindBookViewController.gotoFindBookViewControllerWithBookInfo(posionModel: model, isTakeSweep: true)
            
        }
        
    }
    
    //MARK: - 显示该页
    func show(){
        cameraViewController.stopAll()
        //TODO: - 开启扫码
        setupUI()
        openCamera()
    }
    
    /// 打开相机
    func openCamera() {
        if !hasCameraPermission() {
            UIAlertController.show("您的相机权限未开启", "请在系统设置-隐私-相机中开启应用权限", "取消", "开启") { (result) in
                if !result {
                    UIApplication.shared.open(URL(string: UIApplication.openSettingsURLString)!)
                }
            }
        } else {
            cameraViewController.startAll()
        }
    }
    
    //MARK: - 补充资料提交成功 返回移除输入/输入错误弹出
    @objc func dissmissErrStatue() {
        if pageType == .input {
            inputField.text = ""
            errorAlertDissmiss()
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.8) {
                self.inputField.becomeFirstResponder()
            }
        } else {
            //扫码
            cameraViewController.startAll()
            qrErrorView.isHidden = true
        }
    }
    
    //MARK: - 隐藏弹窗
    func dismissRemove(){
        //移除当前ISBN的输入
        inputField.text = ""
        cameraViewController.stopAll()
        self.removeCameraUI()
        self.removeFromSuperview()
    }
    
    //MARK: - 输入错误弹出窗
    /// 输入错误弹出窗
    /// - Parameter type: 错误类型
    func errorAlert(type:inputErrType){
        errorView.isHidden = false
        errorView.errType = type
        errorView.show()
        contentView.si.boderColor(type == .noIncluded ? .black : .xE51818, boderWidth: 1.2)
    }
    
    func errorAlertDissmiss() {
        contentView.si.boderColor(.black, boderWidth: 1.2)
        errorView.diss()
    }
    
    /// 输入框变化 联想
    @objc func searchAction() {
        if self.inputField.markedTextRange != nil {
            return
        }
        if let keywords = self.inputField.text?.trimmed, !keywords.isEmpty {
            ///输入ISBN变化时，移除错误弹窗
            self.errorAlertDissmiss()
        }
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
}

// MARK: - CustomMethod
extension SSSweepView: UITextFieldDelegate{
    
    //MARK: - 创建相机
    func setupUI() {
        cameraViewController.avmetadata = avmetadata
        cameraViewController.delegate = self
        cameraViewController.view.frame = CGRect(x: 0, y: 0, width: QWidthScreen-64, height: contentHeight)
        if let currentVC = si.getCurrentVC() {
            currentVC.add(cameraViewController, childView: self.contentView)
        } else {
            TabBarViewController.instance.add(cameraViewController, childView: self.contentView)
        }
    }
    
    //MARK: - 移除相机
    func removeCameraUI() {
        //移除
        cameraViewController.beginAppearanceTransition(false, animated: false)
        cameraViewController.view.removeFromSuperview()
        cameraViewController.endAppearanceTransition()
        
        cameraViewController.willMove(toParent: nil)
        cameraViewController.removeFromParent()
    }
    
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        guard let textFieldText = textField.text,
              let rangeOfTextToReplace = Range(range, in: textFieldText) else {
            return false
        }
        let substringToReplace = textFieldText[rangeOfTextToReplace]
        let count = textFieldText.count - substringToReplace.count + string.count
        return count <= 13
    }
    
}

//MARK: - 相机输出相关
extension SSSweepView:CameraViewControllerDelegate, AVAudioPlayerDelegate{
    
    func didOutput(_ code: String, _ type: AVMetadataObject.ObjectType) {
        QLoadActivity.share.loading(self)
        //判断是否为西西弗 内部二维码
        if type == AVMetadataObject.ObjectType.qr {
            resloveCodeString(code: code)
        } else {
            takeSweepModel.QueryFindByIsbn(code: code, scanType: .camera, stationCode: stationCode)
        }
        self.sweepNum = code
        playAudio(forResource: "zxl_beep.mp3")
        cameraViewController.stopAll()
    }
    
    func didReceiveError(_ error: Error) {
        cameraViewController.stopAll()
    }
    
    func playAudio(forResource: String){
        var soundID: SystemSoundID = 0
        guard let fileUrl = Bundle.main.url(forResource: forResource, withExtension: nil) else { return }
        AudioServicesCreateSystemSoundID(fileUrl as CFURL, &soundID)
        AudioServicesPlayAlertSound(soundID)
    }
    
    //判断是否为西西弗 内部二维码 拆解数据
    func resloveCodeString(code: String) {
        if code.hasPrefix("\(QHostConfig.mainDomain.replacingOccurrences(of: ".api", with: ""))h5/article/share.html") {
            QLoadActivity.share.dismiss()
            //书单详情
            let detailVC = ArticleDetailVC()
            detailVC.articleId = String.paramValueOfUrl(url: code, with: "articleId") ?? ""
            QLink.link(detailVC)
            return
        } else if code.hasPrefix("\(QHostConfig.mainDomain.replacingOccurrences(of: ".api", with: ""))h5/cultural_activity/share.html") {
            QLoadActivity.share.dismiss()
            /// 文化活动
            let culturalActivityVC = CulturalActivityDetailVC()
            culturalActivityVC.isTakeSweep = true
            culturalActivityVC.activityId = String.paramValueOfUrl(url: code, with: "activityId") ?? ""
            QLink.link(culturalActivityVC)
            return
        }
        
        if code.hasPrefix("\(QHostConfig.mainDomain.replacingOccurrences(of: ".api", with: ""))"), let spuCode = String.paramValueOfUrl(url: code, with: "spuCode"), let spuType = String.paramValueOfUrl(url: code, with: "spuType") {
            ///商品详情
            routeToURL(SiSYPHEURLPathMap.routeNewGoodsDetail.rawValue, ["spuType": spuType, "spuCode": spuCode])
            return
        }
        
        if code.hasPrefix(QHostConfig.mainDomain.replacingOccurrences(of: ".api", with: "")) || code.hasPrefix("https://t.sisyphe.top") {
            //自定义h5
            if code.contains(QWebUrl.activitySeckillUrl) {
                //秒杀活动
                let toolsVC = ActivitiesToolsVC()
                toolsVC.pageType = .seckill
                toolsVC.activityToolsId = code
                QLink.link(toolsVC)
            } else {
                //活动
                let toolsVC = ActivitiesToolsVC()
                toolsVC.pageFrom = "首页扫码识别"
                toolsVC.pageType = .activity
                toolsVC.activityToolsId = code
                QLink.link(toolsVC)
            }
            QLoadActivity.share.dismiss()
            return
        }
        
        let codeStr = code
        let paramString = codeStr.components(separatedBy: "?").last
        let pramArray: [String] = paramString?.components(separatedBy: "&") ?? [String]()
        var skuCode = ""
        var stationCode = ""
        var stationName = ""
        var mirrorType: MirrorType = .none
        pramArray.forEach({
            var par = $0
            if $0.hasPrefix("skuCode=") {
                skuCode = par.slice(at: 8)
            } else if $0.hasPrefix("stationCode=") {
                stationCode = par.slice(at: 12)
                ShareData.instance.stationCode = stationCode
            } else if $0.hasPrefix("mirrorType=") {
                mirrorType = MirrorType(rawValue: par.slice(at: 11)) ?? .none
                ShareData.instance.toolBarStyle = mirrorType == .winWill ? .concept : .conventional
            } else if $0.hasPrefix("stationName=") {
                stationName = par.slice(at: 12)
                ShareData.instance.stationName = (stationName as NSString).urlDecode()
            }
        })
        if stationCode.count < 1 {
            
            if code.hasPrefix("https://datayi.cn") {
                //v1.12.0 4月4 万人瑞 因其他部门会对423活动链接使用三方套壳 二维码识别地址会变，故该版本先兼容
                //423阅读月活动
                let toolsVC = ActivitiesToolsVC()
                toolsVC.pageFrom = "首页扫码识别"
                toolsVC.pageType = .activity
                toolsVC.activityToolsId = code
                QLink.link(toolsVC)
                QLoadActivity.share.dismiss()
                return
            }
            
            QLoadActivity.share.dismiss()
            routeToURL(SiSYPHEURLPathMap.routeScanScanNonSpecifiedType.rawValue, ["url":code])
            return
        }
        if mirrorType == .none {
            //如果type为空，则判断站点code是否为闻问
            ShareData.instance.toolBarStyle = stationCode == WillWinStationCode ? .concept : .conventional
        }
        mapViewModel.queryMapGoodsInfo(skuCode: skuCode, code: stationCode)
        
    }
    
}

extension UIViewController{
    
    public func add(_ childController:UIViewController, childView:UIView) {
        
        childController.beginAppearanceTransition(true, animated: false)
        childView.addSubview(childController.view)
        childController.endAppearanceTransition()
        
        childController.willMove(toParent: self)
        addChild(childController)
        childController.didMove(toParent: self)
        
    }
    
}
