//
//  CulturalRealNameCell.swift
//  SISYPHE
//
//  Created by awl on 2023/8/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QWidthScreen
import enum SiSYPHEBase.VerticalAlignment

class CulturalRealNameCell: UITableViewCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    /// 选中报名人列表
    var selectedArray: [ApplierModel] {
        get {
            return applyComfirmModal.applicantInfoList.filter { $0.selected }
        }
        set {
            applyComfirmModal.applicantInfoList.forEach { $0.selected = false }
            newValue.forEach { $0.selected = true }
            applierTableView.snp.updateConstraints { make in
                make.height.greaterThanOrEqualTo(self.tableViewHeight)
            }
            applierTableView.reloadData()
            layoutIfNeeded()
        }
    }

    var addApplierBlock: FunctionParam?

    var applierButtonArray: [UIButton] = []

    lazy var emptyPlaceHolderImageView = UIImageView().then { imageView in
        imageView.image = R.image.new_theme_empty_icon()
    }

    lazy var groupView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 8
    }

    func viewLayout() {
        backgroundColor = .color_background_gray_1

        contentView.addSubview(applierTitleLabel)
        contentView.addSubview(applierDescribeLabel)

        applierTitleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.height.equalTo(26)
            make.top.equalTo(SpacingMacro.spacing_xl)
        }

        applierDescribeLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.height.equalTo(18)
            make.top.equalTo(applierTitleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
        }

        contentView.addSubview(groupView)

        groupView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.top.equalTo(applierDescribeLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.bottom.equalToSuperview()
            make.height.greaterThanOrEqualTo(240)
        }

        groupView.addSubview(applierTableView)

        groupView.addSubview(emptyPlaceHolderImageView)

        groupView.addSubview(contentHintLabel)

        groupView.addSubview(addNewButton)

        emptyPlaceHolderImageView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s + 10)
            make.centerX.equalToSuperview()
            make.width.equalTo(130)
            make.height.equalTo(120)
        }

        applierTableView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview()
            make.right.equalToSuperview()
            make.height.greaterThanOrEqualTo(self.tableViewHeight)
        }

        contentHintLabel.snp.makeConstraints { make in
            make.top.equalTo(emptyPlaceHolderImageView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.centerX.equalToSuperview()
        }

        addNewButton.snp.makeConstraints { make in
            make.top.equalTo(applierTableView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.height.equalTo(40)
        }
    }

    var tableViewHeight: CGFloat {
        CGFloat(applyComfirmModal.applicantInfoList.count) * (44 + SpacingMacro.spacing_xl) - SpacingMacro.spacing_xl
    }

    /// 确认信息模型数据
    var applyComfirmModal: ApplyComfirmModel = ApplyComfirmModel() {
        didSet {
            // 初始化报名人UI
            emptyPlaceHolderImageView.isHidden = applyComfirmModal.applicantInfoList.count > 0
            contentHintLabel.isHidden = applyComfirmModal.applicantInfoList.count > 0
            if applyComfirmModal.applicantInfoList.count > 0 {
                groupView.snp.updateConstraints { make in
                    make.height.greaterThanOrEqualTo(0)
                }
            } else {
                groupView.snp.updateConstraints { make in
                    make.height.greaterThanOrEqualTo(240)
                }
            }
            let applyCount = (applyComfirmModal.singleMaxApplyPeopleNum)
            let attString = NSMutableAttributedString(string: "本次活动最多可选择 \(applyCount)位报名人")
            attString.addAttributes([NSAttributedString.Key.foregroundColor: UIColor.color_text_icon_black_1], range: NSRange(location: "本次活动最多可选择 ".count, length: "\(applyCount)".count))
            applierDescribeLabel.attributedText = attString
            applierTableView.snp.updateConstraints { make in
                make.height.greaterThanOrEqualTo(self.tableViewHeight)
            }
            applierTableView.reloadData()
            layoutIfNeeded()
            parentTableView?.beginUpdates()
            parentTableView?.endUpdates()
        }
    }

    /// 根据返回报名人信息设置UI
    func setupApplierView() {
        applierContentView.removeSubviews()
        selectedArray.removeAll()
        if applyComfirmModal.applicantInfoList.count == 0 { // 没有报名人的情况
            applierContentView.addSubview(addApplierButton)
            addApplierButton.snp.makeConstraints { make in
                make.center.height.equalTo(applierContentView)
                make.width.equalTo(54)
                //                make.height.equalTo(applierContentView)
            }
            addApplierButton.contentEdgeInsets = UIEdgeInsets(top: 3, left: 0, bottom: 0, right: 0)
            addApplierButton.si.imagePosition(at: .top, space: 3)
            Tracker.track(event: SysAnalyticsExposureName.xxfactivity_signup_explod_add.rawValue)
        } else {
            var count = (applyComfirmModal.applicantInfoList.count)

            if count >= 3 {
                let applierModel = applyComfirmModal.applicantInfoList[0]
                if applierModel.selected == false { // 如果当前第一个是非选中状态，那么当前View就为全部非选中状态
                    count = 3
                }
            }

            for i in 0 ... count {
                //                if i == count {
                //                    moreApplierButton.frame = CGRect(x: 17 + i * 86, y: 0, width: 80, height: 28)
                //                    applierContentView.addSubview(moreApplierButton)
                //                    applierContentView.contentSize = CGSize(width: moreApplierButton.right + 17, height: 28)
                //                    Tracker.track(event: SysAnalyticsExposureName.xxfactivity_signup_explod_more)
                //                    return
                //                }

                let applierModel = applyComfirmModal.applicantInfoList[i]

                let cellButton = ApplierButton(frame: CGRect(x: 17 + i * 86, y: 0, width: 80, height: 28))
                applierContentView.addSubview(cellButton)
                cellButton.textLabel.text = applierModel.name

                if applierModel.selected == true {
                    cellButton.isSelected = true
                    selectedArray.append(applierModel)
                }
                cellButton.tag = i
                applierButtonArray.append(cellButton)

                cellButton.addTarget(self, action: #selector(choseApplierClick), for: .touchUpInside)
                Tracker.track(event: SysAnalyticsExposureName.xxfactivity_signup_explod_participants.rawValue)
            }
        }
    }

    /// 选中某一个联系人
    @objc func choseApplierClick(button: UIButton) {
        if selectedArray.count >= applyComfirmModal.singleMaxApplyPeopleNum && !button.isSelected {
            QToast(message: "最多支持报名\(applyComfirmModal.singleMaxApplyPeopleNum)人")
            return
        }

        button.isSelected = !button.isSelected
        let applierModel = applyComfirmModal.applicantInfoList[button.tag]
        applierModel.selected = button.isSelected
        if button.isSelected == true { // 选中
            selectedArray.append(applierModel)
        } else { // 取消选中，移除选中数组中内容
            selectedArray.removeFirst(where: { applierItem in
                applierItem.applicantId == applierModel.applicantId
            })
        }
    }

    /// 没有报名人的情况点击添加按钮
    @objc func moreApplierClick(button: UIButton) {
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_signup_more.rawValue)
        if addApplierBlock != nil {
            addApplierBlock!(false) // 不弹出新增
        }
    }

    /// 没有报名人的情况点击添加按钮
    @objc func addApplierClick(button: UIButton) {
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_signup_add.rawValue)
        if addApplierBlock != nil {
            addApplierBlock!(true) // 弹出新增
        }
    }

    lazy var applierTitleLabel = UILabel().then { label in
        label.font = .xMedium(14.fit)
        label.textColor = .x333333
        label.text = "选择报名人"
    }

    lazy var applierDescribeLabel = UILabel().then { label in
        label.font = .xLight(12)
        label.textColor = .x7A7A7A
    }

    /// 没有报名人的情况
    lazy var addApplierButton = UIButton().then { addButton in
        addButton.titleForNormal = "新增"
        addButton.titleLabel?.font = .xRegular(12)
        addButton.contentVerticalAlignment = .center
        addButton.contentHorizontalAlignment = .center
        addButton.setTitleColor(.x333333, for: .normal)
        addButton.setImageForAllStates(R.image.applyComfirm_add_applier()!)
        addButton.addTarget(self, action: #selector(addApplierClick), for: .touchUpInside)
    }

    /// 没有报名人的情况
    lazy var moreApplierButton = UIButton().then { addButton in
        addButton.titleForNormal = "  更多"
        addButton.borderColor = .black
        addButton.borderWidth = 0.5
        addButton.cornerRadius = 14
        addButton.titleLabel?.font = .xRegular(12)
        addButton.setTitleColor(.black, for: .normal)
        addButton.setImageForAllStates(R.image.applier_more_button()!)
        addButton.addTarget(self, action: #selector(moreApplierClick), for: .touchUpInside)
    }

    let contentHintLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .color_text_icon_black_3
        label.text = "你还没有添加报名人"
    }

    lazy var addNewButton = SIBoxButton(type: .soft, size: .L, block: true).then { addButton in
        addButton.setImage(.kitIcon(.plus), .normal)
        addButton.setTitle("新增", .normal, .center)
        addButton.addTarget(self, action: #selector(moreApplierClick), for: .touchUpInside)
    }

    /// 报名人ContentView
    lazy var applierContentView = UIScrollView().then { view in
        view.frame = CGRect(x: 0, y: 333, width: QWidthScreen, height: 52)
        view.showsHorizontalScrollIndicator = false
    }

    lazy var applierTableView = UITableView().then { tableView in
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        tableView.register(cellWithClass: NewApplierManagerListCell.self)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.isScrollEnabled = false
    }
}

extension CulturalRealNameCell: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return applyComfirmModal.applicantInfoList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: NewApplierManagerListCell.self)
        cell.applierModel = applyComfirmModal.applicantInfoList[indexPath.row]
        return cell
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return 44 + SpacingMacro.spacing_xl
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let applierModel = applyComfirmModal.applicantInfoList[indexPath.row]

        if selectedArray.count >= applyComfirmModal.singleMaxApplyPeopleNum && !applierModel.selected {
            QToast(message: "最多支持\(applyComfirmModal.singleMaxApplyPeopleNum)人报名")
            return
        }

        let cell = tableView.cellForRow(at: indexPath) as? NewApplierManagerListCell

        applierModel.selected = !applierModel.selected
        cell?.selectedCell(flag: applierModel.selected)

        updateSelectedArray(applierModel: applierModel)
    }

    func updateSelectedArray(applierModel: ApplierModel) {
        // 修改选中模型
        if applierModel.selected == true { // 选中
            selectedArray.append(applierModel)
        } else { // 取消选中，移除选中数组中内容
            selectedArray.removeFirst(where: { applierItem in
                applierItem.applicantId == applierModel.applicantId
            })
        }
    }
}
