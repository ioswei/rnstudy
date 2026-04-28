//
//  ActivityApplyComfrimVC.swift
//  SISYPHE
//
//  Created by Somer.King on 2021/9/5.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import struct SiSYPHEUIKit.SpacingMacro
import IQKeyboardManagerSwift
import UIKit
import class SiSYPHEUIKit.SIBoxButton
import typealias SiSYPHEBase.Function


class ActivityApplyComfrimVC: SBaseViewController {
    
    init(isPrefillInformation: Bool = false, commitImediate: Bool = false, shareModel: ShareModel?) {
        self.shareModel = shareModel
        self.isPrefillInformation = isPrefillInformation
        super.init(nibName: nil, bundle: nil)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 预报名填写信息成功回调
    var addApplierBlock: Function?

    /// 活动分享所需数据
    private var shareModel: ShareModel?
    
    /// 是否预填信息
    var isPrefillInformation: Bool
    
    /// 当场活动id
    var activityId: String = ""
    
    /// 活动详情页，报名成功后会返回
    weak var culturalActivityVc: CulturalActivityDetailVC?
    
    var distance: String?
    
    var infoModal: CulturalActivityModal? {
        didSet {
            
        }
    }
    
    var viewModal: ApplyComfirmViewModel = ApplyComfirmViewModel()
    
    /// 确认信息模型数据
    var applyComfirmModal: ApplyComfirmModel?
    
    var detailViewModel: CulturalActivityDetailViewModel?
    
    /// tableView头部View
    ///
    lazy var errorApplyView = UIView().then { view in
        view.isHidden = true
        view.frame = CGRect(
            x: 0.0, y: NavBarHeight, width: QWidthScreen, height: QHeightScreen - NavBarHeight)
        view.backgroundColor = .xFAFAFA
        self.view.addSubview(view)
        
        let imageView = UIImageView()
        imageView.image = R.image.cultural_activity_delete()
        view.addSubview(imageView)
        imageView.snp.makeConstraints { make in
            make.centerX.equalTo(view)
            make.width.height.equalTo(130)
            make.centerY.equalTo(view).offset(-85)
        }
        
        view.addSubview(errorLabel)
        errorLabel.snp.makeConstraints { make in
            make.centerX.equalTo(view)
            make.top.equalTo(imageView.snp.bottom).offset(18)
        }
    }
    
    lazy var errorLabel = UILabel().then { titleLabel in
        titleLabel.qk.setProperty(font: .xLight(14), title: "", fontColor: .xBlack(0.25))
    }
    
    lazy var realNameCell = CulturalRealNameCell()
    lazy var noRealNameCel = CulturalNoRealNameCell()
    
//    /// 新增报名人弹窗
//    lazy var addPopContentView = AddApplierPopView().then { view in
//        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen-104.fit, height: 308)
//        view.addApplierBlock = { [weak self] params in
//            self?.viewModal.addApplier(params: params as! Dictionary<String, Any>, returnBlock: { isSuccess in
//                if isSuccess {
//                    view.clearContenInfo()
//                    view.hide()
//                    self?.refreshApplierList()
//                }
//            })
//        }
//    }
    
    /// 新增报名人弹窗
    lazy var addPopContentView = SIAddApplierSheetView().then { view in
        view.linkPage = .dailyTopic
        view.addApplierBlock = { [weak self] params in
            self?.refreshApplierList()
        }
    }
    
    private func refreshApplierList() {
        guard let detailViewModel = detailViewModel else {
            return
        }
        detailViewModel.fetchPreApplyComfirmDetail(activityId: activityId, actionBlock: { success in
            let selectedArray = self.realNameCell.selectedArray
            self.applyComfirmModal?.applicantInfoList = detailViewModel.applyComfirmModal.applicantInfoList
            self.applyComfirmModal?.applicantInfoList.forEach({ model in
                if selectedArray.contains(where: { $0.applicantId == model.applicantId }) {
                    model.selected = true
                }
            })
            self.tableView.reloadData()
        })
    }
    
    lazy var tableView = UITableView().then { tableView in
        tableView.frame = CGRect(
            x: 0, y: 0, width: QWidthScreen, height: self.view.height)
        tableView.separatorStyle = .none
        tableView.delegate = self
        tableView.dataSource = self
        tableView.rowHeight = UITableView.automaticDimension
        tableView.backgroundColor = .color_background_gray_1
        
        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        tableView.register(cellWithClass: ApplyComfirmHeaderCell.self)
        tableView.register(cellWithClass: QuestionSingleCell.self)
        tableView.register(cellWithClass: QuestionMultiCell.self)
        tableView.register(cellWithClass: QuestionShortAnswerCell.self)
        tableView.register(cellWithClass: CulturalRealNameCell.self)
        tableView.register(cellWithClass: QuestionTipCell.self)
        tableView.register(cellWithClass: CulturalNoRealNameCell.self)
        tableView.contentInsetAdjustmentBehavior = .never
        tableView.contentInset = .init(top: 0, left: 0, bottom: 90, right: 0)
    }
    
    private var naviBarColor: UIColor?
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        IQKeyboardManager.shared.keyboardDistanceFromTextField = 36
    }
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        IQKeyboardManager.shared.keyboardDistanceFromTextField = 10
    }
    
    /// tableViewFooter视图
    lazy var tableFooterView = UIView().then { view in
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 87)
        // 添加底部圆角背景
        view.addSubview(cellTopBackView)
        // 添加立即报名
        view.addSubview(comfirmApplyButton)
        view.isHidden = true
        view.backgroundColor = .white
        view.shadowColor = .black.withAlphaComponent(0.1)
        view.shadowRadius = 4
        view.shadowOffset = CGSize(width: 2, height: 2)
        view.shadowOpacity = 1
    }
    
    /// tableFooterView顶部背景View
    lazy var cellTopBackView = UIView().then { view in
        view.isHidden = true
        view.frame = CGRect(x: 16, y: 0, width: QWidthScreen - 32, height: 11)
        view.backgroundColor = .adapterColor("#F8FDFB")
        view.si.roundCorners([.bottomLeft, .bottomRight], radius: 5)
    }
    
    /// cell顶部背景View
    lazy var comfirmApplyButton = SIBoxButton(type: .solid, size: .XL).then { button in
        button.setTitle(isPrefillInformation ? "提交" : "立即报名", .normal)
    }
    
    
    func showErrorMessage(message: String) {
        errorApplyView.isHidden = false
        errorLabel.text = message
    }
    
    func bind() {
        // 处理上个页面传过来的数据
        let tempModel = applyComfirmModal ?? ApplyComfirmModel()
        
        viewModal.applicationListArray = tempModel.applicantInfoList
        if tempModel.applicantInfoList.count == 0 {  // 上次报名人数据为空的请
            viewModal.fetchApplierList()
        }
        
        tableView.reloadData()
        tableFooterView.isHidden = false
        
        // 上传没有报名人的情况拉取列表
        viewModal.applierListRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if self.applyComfirmModal?.applicantInfoList.count == 0 {
                self.applyComfirmModal?.applicantInfoList = self.viewModal.applierListArray
                self.realNameCell.applyComfirmModal = self.applyComfirmModal ?? ApplyComfirmModel()
            }
        }).disposed(by: rx.disposeBag)
        
        // 点击立即报名
        comfirmApplyButton.addTarget(self, action: #selector(applyButtonDidClick), for: .touchUpInside)
        
    }
    
    
    @objc func applyButtonDidClick() {
        guard let tempModel = applyComfirmModal else {
            return
        }
        
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_signup_confirm.rawValue)
        // 包装报名请求数据
        var params = [String: Any]()
        params.updateValue(self.activityId, forKey: "activityId")
        
        
        if tempModel.isRealNameApply { //实名
            // 判断报名人列表
            if self.realNameCell.selectedArray.count == 0 {
                QToast(message: "请先选择报名人")
                return
            }
            // 添加报名人
            var applicantIdList: [String] = []
            for applierModel in self.realNameCell.selectedArray {
                applicantIdList.append(applierModel.applicantId)
            }
            params.updateValue(applicantIdList, forKey: "applicantIdList")
            params.updateValue(applicantIdList.count, forKey: "applicantNumber")
            params.updateValue(realNameCell.selectedArray.map({
                $0.infoDic
            }), forKey: "applicantInfoList")
        } else { //非实名
            let nameStr = self.noRealNameCel.nameField.text ?? ""
            let count = self.noRealNameCel.countView.current
            if nameStr.count == 0 {
                QToast(message: "请填写报名人姓名")
                return
            }
            params.updateValue(nameStr, forKey: "applicantName")//报名人姓名（非实名必填）
            params.updateValue(count, forKey: "applicantNumber")
            params.updateValue([
                [
                    "name": nameStr,
                    "applicantId": ""
                ]
            ], forKey: "applicantInfoList")
        }
        
        
        // 判断题型选择列表以及包装选择题
        if self.applyComfirmModal?.questionList.count != 0 {
            var questionList: [[String: Any]] = []
            for questionModal in self.applyComfirmModal?.questionList ?? [] {
                var answerParams = [String: Any]()  // 单个问题的参数
                answerParams.updateValue(questionModal.questionId, forKey: "questionId")
                
                var questionAnswer: [String] = []  // 选中或者填写的答案
                switch questionModal.questionType {
                case .single:  // 单选
                    for answerModal in questionModal.questionContentList {
                        if answerModal.isSelected == true {
                            questionAnswer = [answerModal.contentItemId]
                            break
                        }
                    }
                    break
                case .multiple:  // 多选选
                    for answerModal in questionModal.questionContentList {
                        if answerModal.isSelected == true {
                            questionAnswer.append(answerModal.contentItemId)
                        }
                    }
                    break
                case .subjective:  // 简答
                    if questionModal.questionAnswer.count != 0 {
                        questionAnswer.append(questionModal.questionAnswer)
                    }
                    break
                }
                
                if questionAnswer.count == 0 && questionModal.required == true {  // 选中并且是必选
                    QToast(message: "请先完成必填问卷")
                    return
                }
                
                if questionAnswer.count > 0 {
                    answerParams.updateValue(questionAnswer, forKey: "questionAnswer")
                    questionList.append(answerParams)
                }
                
            }
            
            // 添加答案数组
            params.updateValue(questionList, forKey: "questionList")
        }
        
        params.updateValue(true, forKey: "showsLoading")
        
        if isPrefillInformation {
            // 提交预填信息
            self.viewModal.submitPreApplyInfo(params: params) {[weak self] in  // 预填报名信息
                self?.addApplierBlock?()
                self?.navigationController?.popViewController()
            }
        } else {
            // 确认报名
            self.viewModal.commitApplyInfo(params: params) {[weak self] in  // 报名成功回调
                guard let self = self else { return }
                let infoDetailVC = AppliedInfoDetailVC()
                //                infoDetailVC.infoType = .success
                infoDetailVC.culturalActivityVc = self.culturalActivityVc
                infoDetailVC.activityId = self.activityId
                infoDetailVC.shareModel = self.shareModel
                self.navigationController?.pushViewController(infoDetailVC)
                guard var viewControllers = self.si.getCurrentVC()?.navigationController?.viewControllers ,let index = viewControllers.firstIndex(of: self) else { return }
                viewControllers.remove(at: index)
                self.navigationController?.viewControllers = viewControllers
                // 报名成功发送取消报名true，刷新我的活动报名列表
                QNotification.post(
                    name: QNotificationKey.activityApplyChange.name,
                    object: ["activityId": self.activityId,
                             "isApplied": true])
            }
        }
        
    }
    
    func layoutView() {
        self.customNavBarView.backgroundColor = .clear
        self.customNavBarView.tintColor = .white
        view.addSubview(tableView)
        
        tableView.snp.makeConstraints { make in
            make.left.right.top.bottom.equalToSuperview()
        }
        
        view.addSubview(tableFooterView)
        
        tableFooterView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(85)
        }
        
        comfirmApplyButton.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.height.equalTo(48)
        }
        self.view.bringSubviewToFront(customNavBarView)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "文化活动报名页"
        view.backgroundColor = .white
        title = isPrefillInformation ? "预填信息" : "报名信息"
        bind()
        layoutView()
    }
}

enum ApplyComfirmType: Int {
    case apply    = 1 // section 0  row 1 报名
    case questionTip  = 2 // section 0  row 2 填写问卷Tip
    
}
extension ActivityApplyComfrimVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let numberCount = applyComfirmModal?.questionList.count ?? 0
        return numberCount + ApplyComfirmType.questionTip.rawValue + 1
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        
        let applyModel = applyComfirmModal ?? ApplyComfirmModel()
        if indexPath.row == ApplyComfirmType.apply.rawValue && !applyModel.isRealNameApply {
            if applyModel.singleMaxApplyPeopleNum <= 1 {
                return CulturalNoRealNameCell.cellHight(more: false)
            } else {
                return CulturalNoRealNameCell.cellHight(more: true)
            }
        } else if indexPath.row == ApplyComfirmType.questionTip.rawValue {
            // 没有答题的时候隐藏问题相关View
            if applyComfirmModal?.questionList.count == 0 {
                return 0.0
            } else {
                return UITableView.automaticDimension
            }
        } else {
            return UITableView.automaticDimension
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        
        if indexPath.row == 0 {
            let cell = tableView.dequeueReusableCell(withClass: ApplyComfirmHeaderCell.self)
            cell.distance = distance
            cell.infoModal = infoModal
            return cell
        } else if indexPath.row == ApplyComfirmType.apply.rawValue {
            
            let applyModel = applyComfirmModal ?? ApplyComfirmModel()
            
            if !applyModel.isRealNameApply { //非实名
                
                let nameCell = tableView.dequeueReusableCell(withClass: CulturalNoRealNameCell.self)
                nameCell.maxCount = applyModel.singleMaxApplyPeopleNum
                self.noRealNameCel = nameCell
                self.noRealNameCel.nameField.text = applyModel.applicantInfoList.first?.name
                self.noRealNameCel.countView.current = -1
                self.noRealNameCel.countView.current = applyModel.applicantNumber
                return nameCell
            }
            
            let cell = tableView.dequeueReusableCell(withClass: CulturalRealNameCell.self)
            self.realNameCell = cell
            cell.applyComfirmModal = applyModel
            // 点击选择报名“添加按钮”/"更多报名人"(没有报名人时显示)
            cell.addApplierBlock = { [weak self] flag in
                guard let self = self else { return }
                if applyModel.applicantInfoList.count >= 10 {
                    QToast(message: "最多支持10位报名人")
                } else {
                    self.addPopContentView.show()
                }
            }
            return cell
        } else if indexPath.row == ApplyComfirmType.questionTip.rawValue {
            let cell = tableView.dequeueReusableCell(withClass: QuestionTipCell.self)
            return cell
        }
        
        let realIndex = indexPath.row - 3
        let questionModal = applyComfirmModal?.questionList[realIndex]
        questionModal?.questionIndex = realIndex
        questionModal?.isLastQuestion = realIndex == (applyComfirmModal?.questionList.count ?? 0) - 1
        
        switch questionModal?.questionType {
        case .single:  // 单选
            let cell = tableView.dequeueReusableCell(withClass: QuestionSingleCell.self)
            cell.questionModal = questionModal
            return cell
        case .multiple:  // 多选
            let cell = tableView.dequeueReusableCell(withClass: QuestionMultiCell.self)
            cell.questionModal = questionModal
            return cell
        case .subjective:  // 简答
            let cell = tableView.dequeueReusableCell(withClass: QuestionShortAnswerCell.self)
            cell.questionModal = questionModal
            return cell
        default:
            break
        }
        let defatultCell = UITableViewCell()
        defatultCell.selectionStyle = .none
        return defatultCell
    }
    
    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        let numberCount = applyComfirmModal?.questionList.count ?? 0
        for cell in self.tableView.visibleCells {
            let maxCount = (self.tableView.indexPath(for: cell)?.row ?? 0)
            if maxCount == numberCount + 1 {
                Tracker.track(event: SysAnalyticsExposureName.xxfactivity_signup_explod_questionnaire.rawValue)
            }
        }
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let offsetY = scrollView.contentOffset.y
        if offsetY > 16 {
            let alpha = (offsetY - 16) / 50
            customNavBarView.backgroundColor = UIColor.white.withAlphaComponent(alpha)
            customNavBarView.tintColor = .black
        } else {
            customNavBarView.backgroundColor = .clear
            customNavBarView.tintColor = .white
        }
    }
}
