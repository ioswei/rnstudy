//
//  QPersonVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/7.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import SiSYPHEUrlRoutes

class QPersonVC: SBaseViewController {
    
    lazy var tableView = UITableView().then { tableView in
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: QAvatorTableCell.self)
        tableView.register(cellWithClass: PersonInfoItemCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    lazy var genderView = QGenderView().then { view in
        let gender = SiSYPHEAuth.userModel?.accountResponse?.gender ?? .unknown
        switch gender {
        case .female:
            view.selectedIndex = 1
        case .male:
            view.selectedIndex = 0
        case .unknown:
            view.selectedIndex = 2
        }

        view.resultBlock = { [weak self] (type) in
            guard let self = self else { return }
            self.viewModel.updateUserGender(gender: type == .man ? .male : .female)
        }
    }
    
    lazy var avatarView = QAvatarView().then { view in
        view.resultClosure = { [weak self] images in
            guard let self = self, let image = images.first else { return }
            self.viewModel.updateImage(image: image) { [weak self] urlString in
                guard let self = self else { return }
                self.viewModel.updateUserAvater(urlString: urlString)
            }
        }
    }
    
    lazy var birthdayView = BirthdayView().then { view in
        if let birthday = SiSYPHEAuth.userModel?.accountResponse?.birthDate,
           !birthday.isEmpty, let date = birthday.date(withFormat: "yyyy-MM-dd") {
            view.setDate(date)
        }
        view.resultClosure = { [weak self] date in
            guard let self = self else { return }
            self.viewModel.updateBirthday(date)
        }
    }
    
    lazy var regionView = RegionSelectionComponent(source: .city).then { component in
        component.citySelected = { [weak self] city in
            guard let self = self else { return }
            self.viewModel.updateCity(city)
        }
    }
    
    let viewModel = QPersonVModel()

    override func viewDidLoad() {
        super.viewDidLoad()
        self.customTitle = R.string.localizable.personNavigationTitle()
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }
        self.viewModel.refreshObject.subscribe(onNext: { [weak self] _ in
            self?.tableView.reloadData()
        }).disposed(by: self.rx.disposeBag)
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        self.navigationController?.setNavigationBarHidden(true, animated: animated)
        self.tableView.reloadData()
    }
    
    override func rightAction() {
        if SiSYPHEAuth.userCode.count == 0 || SiSYPHEAuth.userCode == SiSYPHEAuth.userModel?.userCode {
            self.navigationController?.dismiss(animated: true)
        } else {
            QLink.linkHome()
        }
        SiSYPHEAuth.userCode = SiSYPHEAuth.userModel?.userCode ?? ""
    }
}

extension QPersonVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 6
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.row == 0 {
            let cell = tableView.dequeueReusableCell(withClass: QAvatorTableCell.self)
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            cell.avatarImageView.si.loadImagePath(path: SiSYPHEAuth.userModel?.avatarUrl,
                                               placeholder: avatarPlaceholder)
            cell.avatarImageView.rx.tap().subscribe(onNext: { [weak self] (_) in
                if let urlString = SiSYPHEAuth.userModel?.avatarUrl, !urlString.isEmpty {
                    QImageBrowseView.show(
                        images: [urlString],
                        leftAttr: (title: R.string.localizable.personAvatorTitle(),
                                   icon: EFIconFontSisypheTool.imageBackColor())
                    ) {
                        self?.avatarView.show(maxPhotoCount: 1, useFrontCamera: true, allowsEdit: true)
                    }
                } else {
                    let gender = SiSYPHEAuth.userModel?.accountResponse?.gender
                    let avatarEnlarge = gender == .female ? R.image.avatarEnlargeFemale() : R.image.avatarEnlargeMale()
                    QImageBrowseView.show(
                        images: [avatarEnlarge as Any],
                        leftAttr: (title: R.string.localizable.personAvatorTitle(),
                                   icon: EFIconFontSisypheTool.imageBackColor())
                    ) {
                        self?.avatarView.show(maxPhotoCount: 1, useFrontCamera: true, allowsEdit: true)
                    }
                }
            }).disposed(by: cell.disposeBag)
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: PersonInfoItemCell.self)
            cell.seperator.isHidden = indexPath.row == 1
            let userModel = SiSYPHEAuth.userModel
            switch indexPath.row {
            case 1:
                cell.titleLabel.text = "昵称"
                cell.describeLabel.textColor = .black
                cell.describeLabel.text = userModel?.nickName
            case 2:
                cell.titleLabel.text = "性别"
                cell.describeLabel.textColor = .x333333
                cell.describeLabel.text = userModel?.accountResponse?.gender?.displayText
            case 3:
                cell.titleLabel.text = "生日"
                if let birthday = userModel?.accountResponse?.birthDate, !birthday.isEmpty,
                    let date = birthday.date(withFormat: "yyyy-MM-dd") {
                    cell.describeLabel.textColor = .x333333
                    cell.describeLabel.text = date.brief
                } else {
                    cell.describeLabel.textColor = .x7A7A7A
                    cell.describeLabel.text = "不会展示您的具体年龄"
                }
            case 4:
                cell.titleLabel.text = "城市"
                if let city = userModel?.accountResponse?.cityName, !city.isEmpty {
                    cell.describeLabel.textColor = .x333333
                    cell.describeLabel.text = city
                } else {
                    cell.describeLabel.textColor = .x7A7A7A
                    cell.describeLabel.text = "请选择"
                }
            case 5:
                cell.titleLabel.text = "个人简介"
                if PersonalInfo.instance.displayMessage.isEmpty {
                    cell.describeLabel.textColor = UIColor(hex: 0xc1c1c1)!
                } else {
                    cell.describeLabel.textColor = .x333333
                }
                cell.describeLabel.text = PersonalInfo.instance.brief
            default:
                break
            }
            return cell
        }
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.row == 0 {
            return 154
        } else {
            return 64
        }
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        switch indexPath.row {
        case 1:
            routeToURL(SiSYPHEURLPathMap.routeUpdateNickName.rawValue)
        case 2:
            self.genderView.show()
        case 3:
            self.birthdayView.show()
        case 4:
            self.regionView.show()
        case 5:
            routeToURL(SiSYPHEURLPathMap.routeModifyPersonalIntroduce.rawValue)
//            self.navigationController?.pushViewController(PersonBriefVC(), animated: true)
        default:
            break
        }
    }
}
