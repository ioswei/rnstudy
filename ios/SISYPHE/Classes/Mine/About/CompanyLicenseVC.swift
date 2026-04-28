//
//  CompanyLicenseVC.swift
//  SISYPHE
//
//  Created by 我心永恒 on 2020/9/2.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightZero
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import Kingfisher
import UIKit

class CompanyLicenseVC: SBaseViewController {

    private var urlArray: [String]?

    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.requestData()
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.view.addSubview(customTableView)
        self.customTitle = "公司证照"
        self.customTableView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
        self.customTableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.requestData()
        }
    }

    // MARK: - Private Methods
    private func requestData() {
        QNetworking.request(UserApi.companyLicense.mapi) { [weak self] (model) in
            guard let self = self else { return }
            if model.code == .success {
                let dataDict = model.data as? [[String: Any]]
                let tempUrlArray = dataDict?.map({ (dict) -> String in
                    return (dict["url"] as? String ?? "")
                })
                self.urlArray = tempUrlArray
                self.customTableView.reloadData()
                self.customTableView.removeEmptyDataSet()
            } else {
                self.customTableView.si.reloadData(model.code == .netLost ? .lost : .faild)
            }
        }
    }
    // MARK: - Properties
    lazy var customTableView = UITableView(frame: .zero, style: .grouped).then { tableView in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        tableView.si.bottomView()
        tableView.si.headerView()
        tableView.register(cellWithClass: CompanyLicCell.self)
        tableView.delegate = self
        tableView.dataSource = self
    }
}

extension CompanyLicenseVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }
    func numberOfSections(in tableView: UITableView) -> Int {
        return urlArray?.count ?? 0
    }
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let companyCell = tableView.dequeueReusableCell(withClass: CompanyLicCell.self, for: indexPath)
        companyCell.urlStr = urlArray?[indexPath.section]
        return companyCell
    }
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 23
    }
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return UIView()
    }
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return section == 0 ? 19.0 : QHeightZero
    }

}

class CompanyLicCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.addSubview(self.bottomView)
        self.bottomView.snp.makeConstraints { maker in
            maker.top.bottom.equalToSuperview()
            maker.leading.equalToSuperview().offset(15.fit)
            maker.trailing.equalToSuperview().offset(-15.fit)
            maker.height.equalTo(238.fit)
        }
        self.bottomView.addSubview(self.companyLicFristImg)
        self.companyLicFristImg.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - Properties
    var urlStr: String? {
        didSet {
            self.companyLicFristImg.si.loadImagePath(
                path: urlStr ?? "", placeholder: R.image.companyLic_pld(), true)
        }
    }
    lazy var bottomView = UIView().then {
        $0.layer.masksToBounds = true
        $0.borderWidth = 1.0
        $0.borderColor = UIColor(red: 224 / 255.0, green: 224 / 255.0, blue: 224 / 255.0, alpha: 1.0)
        $0.cornerRadius = 4.0
    }
    lazy var companyLicFristImg = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
    }
}
