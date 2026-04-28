//
//  MyExpressUnsendVC.swift
//  SISYPHE
//
//  Created by AWL on 2021/12/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//  无物流信息

import let SiSYPHEBase.QHeightZero
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit


class MyExpressUnsendVC: SBaseViewController {

    let kLastExpressCellID = "kLastExpressCellID"

    var modelList = [DeliveryDetailsRunningWaterDTO]()

    var deliveryModel: AppOrderDeliveryDetailsDTO = AppOrderDeliveryDetailsDTO() {
        didSet {
            modelList = deliveryModel.handleTrackingDetails.last!.trackArray
            if deliveryModel.type == .afterOrder {
                topContentView.leftOrderNumberLabel.text = "售后单编号:   "
            }
        }
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bindViewModel()
    }

    func bindViewModel() {

        customTableView.register(MyExpressUnsendCell.self, forCellReuseIdentifier: kLastExpressCellID)
        customTableView.register(cellWithClass: MyExpressUnsendCell.self)

        self.customTableView.tableHeaderView = topContentView
        self.customTableView.si.reloadDataWithStyle()

    }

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

    lazy var topContentView: MyExpressUnsendTopView = {
        let view = MyExpressUnsendTopView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: MyExpressUnsendTopView.viewHeight))
        view.heightBlock = { [weak self] (height) in
            guard let self = self else { return }

            if let height = height as? CGFloat {
                view.height = height
            }

        }
        view.deliveryModel = self.deliveryModel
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

extension MyExpressUnsendVC: UITableViewDataSource, UITableViewDelegate {

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return modelList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {

        let model = modelList[indexPath.row]
        let rowCount = modelList.count - 1
        if (indexPath.row == rowCount) {
            guard let cell = tableView.dequeueReusableCell(withIdentifier: kLastExpressCellID,
                                                           for: indexPath) as? MyExpressUnsendCell else { return MyExpressUnsendCell() }
            cell.setModelData(model, indexPath, true, modelList.count)
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: MyExpressUnsendCell.self)
            cell.setModelData(model, indexPath, false, modelList.count)
            return cell
        }
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {

        let sectionTopView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 16))
        sectionTopView.backgroundColor = UIColor.clear

        let topView = UIView(frame: CGRect(x: kMargin, y: 0, width: QWidthScreen - kMargin*2, height: 16))
        topView.backgroundColor = UIColor.white
        topView.si.roundCorners([.topLeft, .topRight], radius: 8.0)
        sectionTopView.addSubview(topView)

        return sectionTopView
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if modelList.count > 0 {
            return 16
        } else {
            return QHeightZero
        }
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return QHeightZero
    }

}
