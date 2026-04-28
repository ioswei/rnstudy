//
//  QExpressVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/20.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//  有物流信息

import let SiSYPHEBase.QHeightZero
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import JXSegmentedView


class MyExpressVC: SBaseViewController {

    let kLastExpressCellID = "kLastExpressCellID"

    fileprivate var model = OrderLocalLogisticsModel()
    
    var deliveryModel: AppOrderDeliveryDetailsDTO = AppOrderDeliveryDetailsDTO() {
        didSet {
            handleTrackingDetails = deliveryModel.handleTrackingDetails
            model = deliveryModel.localLogisticsModel ?? OrderLocalLogisticsModel()
        }
    }

    var handleTrackingDetails:[HandleNewTrackingModel] = []

    override func viewDidLoad() {
        super.viewDidLoad()

        viewLayout()
        bindViewModel()
    }

    // MARK: - bindViewModel
    func bindViewModel() {

        customTableView.register(MyExpressCell.self, forCellReuseIdentifier: kLastExpressCellID)
        customTableView.register(cellWithClass: MyExpressCell.self)
        
        self.topContentView.model = model

        let headerHeight: CGFloat = self.model.expectArriveTime == nil ? (MyExpressTopView.viewHeight(model: self.model)+32) : (MyExpressTopView.viewHeight(model: self.model)+32+48)

        let headerView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: headerHeight ))
        headerView.addSubview(topContentView)
        topContentView.snp.makeConstraints { (make) in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.top.equalTo(kMargin)
            make.height.equalTo(MyExpressTopView.viewHeight(model: self.model))
        }

        // 预计送达
        headerView.addSubview(expectedLable)
        expectedLable.snp.makeConstraints { (make) in
            make.top.equalTo(topContentView.snp.bottom).offset(kMargin)
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.height.equalTo(48)
        }
        headerView.layoutIfNeeded()
        expectedLable.si.roundCorners([.topLeft, .topRight], radius: 8.0)
        headerView.clipsToBounds = true

        self.customTableView.tableHeaderView = headerView
        self.customTableView.si.reloadDataWithStyle()
    }

    // MARK: - viewLayout
    func viewLayout() {
        view.backgroundColor = .xFAFAFA

        self.customTitle = "配送详情"
        self.customNavBarView.rightButton.isHidden = true

        view.addSubview(customTableView)
        customTableView.snp.makeConstraints { (make) in
            make.top.equalTo(NavBarHeight)
            make.bottom.left.right.equalToSuperview()
        }

        customTableView.emptyDataSetView { (empty) in
            empty.verticalSpace(10.fit)
            let attr = NSMutableAttributedString(string: "暂未配送详情")
            attr.addAttribute(.font, value: UIFont.xLight(14), range: NSRange(location: 0, length: attr.length))
            attr.addAttribute(.foregroundColor, value: UIColor.x7A7A7A, range: NSRange(location: 0, length: attr.length))
            empty.detailLabelString(attr)
        }
    }

    lazy var expectedLable: PaddingLabel = {
        let view = PaddingLabel()
        view.font = UIFont.xRegular(14)
        view.backgroundColor = UIColor.x046626.withAlphaComponent(0.1)
        view.textColor = UIColor.black
        view.textInsets = UIEdgeInsets.init(top: 0, left: 12, bottom: 0, right: 12)
        if let expectArriveTime = model.expectArriveTime {

            let dateStr = model.expectArriveTime?.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "MM月dd日")
            view.text = "预计送达    \(dateStr ?? "")"
        }
        return view
    }()

    lazy var topContentView: MyExpressTopView = {
        let view = MyExpressTopView()
        view.backgroundColor = UIColor.white
        return view
    }()

    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.si.bottomView()
        view.si.headerView()
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .xFAFAFA
        view.accessibilityValue = kContentListValue
        return view
    }()
}

extension MyExpressVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return handleTrackingDetails.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let modelTuple = handleTrackingDetails[section]
        return modelTuple.trackArray.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let modelTuple = handleTrackingDetails[indexPath.section]
        let model = modelTuple.trackArray[indexPath.row]
        let sectionCount = handleTrackingDetails.count - 1
        let rowCount =  modelTuple.trackArray.count - 1
        if (indexPath.section == sectionCount) && (indexPath.row == rowCount) {
            guard let cell = tableView.dequeueReusableCell(withIdentifier: kLastExpressCellID,
                                                           for: indexPath) as? MyExpressCell else { return MyExpressCell() }
            cell.setModelData(model, indexPath, true, modelTuple.status)
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: MyExpressCell.self)
            cell.setModelData(model, indexPath, false, modelTuple.status)
            return cell
        }
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let status = handleTrackingDetails[section].status

        if handleTrackingDetails[section].trackArray.count > 0 && status != .UNSEND {

            let headerView = MyExpressHeaderView()

            headerView.remakeViewLayout(section: section, numberOfSection: handleTrackingDetails.count)

            headerView.dotView.backgroundColor = .xC1C1C1
            headerView.statusLabel.text = handleTrackingDetails[section].deliveryTypeDesc
            if section == 0 {
                headerView.dotView.backgroundColor = .x046626
                headerView.statusLabel.textColor = UIColor.black
                headerView.statusLabel.font = .xMedium(14)

                let sectionTopView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen - kMargin*2, height: 42))
                sectionTopView.addSubview(headerView)
                let lineView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen - kMargin*2, height: 12))
                lineView.backgroundColor = UIColor.white
                sectionTopView.addSubview(lineView)
                if self.model.expectArriveTime == nil {
                    lineView.si.roundCorners([.topLeft, .topRight], radius: 8.0)
                }

                lineView.snp.remakeConstraints { (make) in
                    make.top.equalToSuperview()
                    make.height.equalTo(12)
                    make.left.equalTo(kMargin)
                    make.right.equalTo(-kMargin)
                }
                headerView.snp.remakeConstraints { (make) in
                    make.top.equalTo(lineView.snp.bottom)
                    make.height.equalTo(30)
                    make.left.right.equalTo(lineView)

                }

                return sectionTopView

            } else {
                headerView.statusLabel.textColor = .x7A7A7A
                headerView.statusLabel.font = .xSemibold(14)
                let view = UIView()
                view.addSubview(headerView)
                headerView.snp.remakeConstraints { (make) in
                    make.top.equalToSuperview()
                    make.height.equalTo(30)
                    make.left.equalTo(kMargin)
                    make.right.equalTo(-kMargin)
                }
                return view
            }
        } else {
            return nil
        }
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        let modelArray = handleTrackingDetails[section].trackArray
        let status = handleTrackingDetails[section].status
        if modelArray.count > 0 && status != .UNSEND {
            if section == 0 {
                return 42
            }
            return 30
        } else {
            return QHeightZero
        }
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return QHeightZero
    }

}

