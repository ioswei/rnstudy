//
//  UserReportVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/4/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import Then
import UIKit

class UserReportVC: SBaseViewController {
    var userReportModel = UserReportModel()
    let viewModel = UserReportViewModel()
    var userModel: FollowUserModel?
    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bindViewModel()
    }

    override func baseLoginSucessDataRefresh() {
        viewModel.getReportReasons()
    }

    override func rightAction() {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin(from: self)
            return
        }
        viewModel.userReportModel = userReportModel
        viewModel.submit(userCode: userModel?.userCode)
    }

    // MARK: - bindViewModel

    func bindViewModel() {
        viewModel.getReportReasons()
        userReportModel.available.bind { [weak self] available in
            self?.customNavBarView.rightButton.isEnabled = available
        }.disposed(by: rx.disposeBag)

        viewModel.showReportReasonList.bind { [weak self] lists in
            if lists.count > 0 {
                self?.tableView.reloadData()
            }
        }.disposed(by: rx.disposeBag)
    }

    func uploadImage() {
        photoSheet.show(maxPhotoCount: 1, useFrontCamera: false, allowsEdit: false)
    }

    // MARK: - viewLayout

    func viewLayout() {
        view.backgroundColor = .xFAFAFA
        customTitle = "用户举报"
        customNavBarView.rightTitle = "提交"
        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.top.equalTo(NavBarHeight)
            make.left.right.bottom.equalToSuperview()
        }
    }

    // MARK: - lazy properties

    lazy var tableView: UITableView = {
        let tableView = UITableView(frame: CGRect.zero, style: .grouped)
        tableView.register(cellWithClass: UserReportAskCell.self)
        tableView.register(cellWithClass: UserReportAskDesCell.self)
        tableView.register(cellWithClass: UserReportAskImageCell.self)
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.backgroundColor = .xFAFAFA
        tableView.si.addDelegate(self)
        tableView.contentInset = UIEdgeInsets(
            top: 8, left: 0, bottom: QHeightBottom + 16, right: 0)
        return tableView
    }()

    lazy var photoSheet = QAvatarView().then { view in
        view.resultClosure = { [weak self] images in
            guard let self = self else { return }
            if var existedImages = self.userReportModel.images {
                existedImages.append(contentsOf: images)
                self.userReportModel.images = existedImages
            } else {
                self.userReportModel.images = images
            }
            self.tableView.reloadData()
        }
    }
}

extension UserReportVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        if viewModel.showReportReasonList.value.count > 0 {
            return 3
        } else {
            return 0
        }
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return viewModel.showReportReasonList.value.count
        }
        return 1
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: UserReportAskCell.self)
            cell.model = userReportModel
            cell.lastRow = (indexPath.row == (viewModel.showReportReasonList.value.count - 1))
            cell.reasonModels = viewModel.showReportReasonList.value[indexPath.row]
            cell.actionClosure = { [weak self] reasonModel in
                self?.viewModel.selectAction(reasonModel: reasonModel)
            }
            return cell
        } else if indexPath.section == 1 {
            let cell = tableView.dequeueReusableCell(withClass: UserReportAskDesCell.self)
            cell.model = userReportModel
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: UserReportAskImageCell.self)
            cell.model = userReportModel
            cell.actionClosure = { [weak self] in
                self?.uploadImage()
            }
            return cell
        }
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let headerView = UserReportHeaderView()
        headerView.userModel = userModel
        headerView.section = section
        return headerView
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 || section == 1 {
            return 46
        }
        return 48 - 12
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 8.0
    }
}
