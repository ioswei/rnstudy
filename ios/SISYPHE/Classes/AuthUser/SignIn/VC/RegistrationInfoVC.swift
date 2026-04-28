//
//  RegistrationInfoVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/4/2.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QWidthScreen

import Kingfisher
import OneLoginSDK
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import UIKit

class RegistrationInfoVC: SBaseViewController {
    lazy var tableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        tableView.tableHeaderView = self.avatarView
        tableView.tableFooterView = UIView()
        tableView.rowHeight = 64.fit
        tableView.separatorStyle = .none
        tableView.register(cellWithClass: RegistrationNicknameCell.self)
        tableView.register(cellWithClass: RegistrationOptionCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }

    lazy var confirmButton = UIButton().then { button in
        button.cornerRadius = 4
        button.si.backgroundColor(.x046626, for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("确 认", for: .normal)
        button.addTarget(self, action: #selector(submitAction), for: .touchUpInside)
    }

    lazy var avatarView = UIView(
        frame: CGRect(
            x: 0, y: 0, width: QWidthScreen,
            height: QiPhoneX ? 332.fit : 312.fit)
    ).then { view in
        view.clipsToBounds = false
        view.addSubviews([self.background, self.colorView, self.avatarButton])
        self.background.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalToSuperview().offset(QiPhoneX ? 0 : -20)
            make.height.equalTo(background.snp.width).multipliedBy(716.0 / 377.0)
        }
        self.colorView.snp.makeConstraints { make in
            make.left.right.equalTo(self.background)
            make.bottom.equalTo(self.background.snp.top)
            make.height.equalTo(0.5)
        }
        self.avatarButton.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.background).offset(142.fit)
            make.width.height.equalTo(96.fit)
        }
        let icon = UIImageView(image: R.image.registrationAvatarEdit())
        icon.backgroundColor = .x046626
        icon.contentMode = .center
        icon.cornerRadius = 10.fit
        icon.borderColor = .white
        icon.borderWidth = 0.5
        view.addSubview(icon)
        icon.snp.makeConstraints { make in
            make.right.equalTo(self.avatarButton).offset(-4.fit)
            make.bottom.equalTo(self.avatarButton).offset(-2.fit)
            make.width.height.equalTo(20.fit)
        }
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.text = "完善基础信息，让大家更好地认识你"
        view.addSubview(label)
        label.snp.makeConstraints { make in
            make.centerX.equalTo(self.avatarButton)
            make.top.equalTo(self.avatarButton.snp.bottom).offset(28.fit)
            make.height.equalTo(28.fit)
        }
    }

    private let background = UIImageView(image: R.image.registrationInfoBackground()).then { imageView in
        let width = QWidthScreen
        let height = width * (587.0 / 374.0)
        let gradientLayer = CAGradientLayer()
        gradientLayer.colors = [UIColor.xWhite(0).cgColor, UIColor.white.cgColor]
        gradientLayer.locations = [0, 1]
        gradientLayer.startPoint = CGPoint(x: 0.5, y: 0.02)
        gradientLayer.endPoint = CGPoint(x: 0.5, y: 0.21)
        gradientLayer.frame = CGRect(x: 0, y: 225.fit, width: width, height: height)
        imageView.layer.addSublayer(gradientLayer)
    }

    private let colorView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xF8FCFA)
    }

    private lazy var avatarButton = NoHighlightButton().then { button in
        let urlString = SiSYPHEAuth.userModel?.avatarUrl
        button.kf.setImage(
            with: URL(string: urlString),
            for: .normal,
            placeholder: R.image.pld_avatar_male()?.scaled(toWidth: 96.fit)
        )
        button.cornerRadius = 48.fit
        button.addTarget(self, action: #selector(showImagePicker), for: .touchUpInside)
    }

    lazy var genderView = QGenderView().then { view in
        if let gender = SiSYPHEAuth.userModel?.accountResponse?.gender,
           gender != .unknown {
            view.selectedIndex = gender == .male ? 0 : 1
        }
        view.resultBlock = { [weak self] type in
            self?.viewModel.gender.accept(type == .woman ? .female : .male)
            self?.tableView.reloadData()
        }
    }

    lazy var birthdayView = BirthdayView().then { view in
        if let birthdayString = SiSYPHEAuth.userModel?.accountResponse?.birthDate,
           !birthdayString.isEmpty, let date = birthdayString.date(withFormat: "yyyy-MM-dd") {
            view.datePicker.date = date
        }
        view.resultClosure = { [weak self] date in
            self?.viewModel.birthday.accept(date)
            self?.tableView.reloadData()
        }
    }

    lazy var regionComponent = RegionSelectionComponent(source: .city).then { component in
        component.citySelected = { [weak self] city in
            self?.viewModel.city.accept(city)
            self?.tableView.reloadData()
        }
    }

    lazy var avatarSheet = QAvatarView().then { view in
        view.resultClosure = { [weak self] images in
            guard let `self` = self, let image = images.first else { return }
            self.viewModel.upload(avatar: image)
        }
    }

    let viewModel = RegistrationInfoViewModel()

    override func viewDidLoad() {
        super.viewDidLoad()
        SILuanchGetConfiguration.instance.allAddress(false)
        self.customNavBarView.backgroundColor = .clear
        self.customNavBarView.leftButtonHidden = true
        self.customTitle = "完善信息"
        self.customRightTitle = "跳过"
        self.view.insertSubview(self.tableView, belowSubview: self.customNavBarView)
        self.tableView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.view.addSubview(self.confirmButton)
        self.confirmButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview().offset(QiPhoneX ? -40 : -16)
            make.height.equalTo(44)
        }
        self.bind()
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        self.navigationController?.setNavigationBarHidden(true, animated: false)
    }

    func bind() {
        QData.cache.set(string: "\(1)", forKey: QKeys.visitRegistPersonal.rawValue)
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            switch action {
            case .next:
                self?.dismiss()
//                self?.navigationController?.dismiss(animated: true, completion: {
//                    ShareData.instance.afterLoginHandly()
//                    QData.cache.set(string: "\(0)", forKey: QKeys.visitRegistPersonal.rawValue)
//                })

            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.avatarURLString.skip(1).subscribe(onNext: { [weak self] urlString in
            self?.avatarButton.kf.setImage(
                with: URL(string: urlString), for: .normal,
                placeholder: R.image.pld_avatar_male()?.scaled(toWidth: 96.fit)
            )
        }).disposed(by: self.rx.disposeBag)
        let account = SiSYPHEAuth.userModel?.accountResponse
        self.viewModel.gender.accept(account?.gender ?? .unknown)
        self.viewModel.birthday.accept(account?.birthDate?.date(withFormat: "yyyy-MM-dd"))
        if let cityName = account?.cityName, let cityCode = account?.cityCode,
           !cityName.isEmpty, !cityCode.isEmpty {
            let model = QAreaModel()
            model.name = cityName
            model.code = cityCode
            self.viewModel.city.accept(model)
        }
    }

    @objc func submitAction() {
        self.viewModel.submit()
    }

    @objc func showImagePicker() {
        self.view.endEditing(true)
        self.avatarSheet.show(maxPhotoCount: 1, useFrontCamera: true, allowsEdit: true)
    }

    private func dismiss() {
        if OneLoginPro.currentAuthViewController() != nil {
            OneLoginPro.dismissAuthViewController(true, completion: {
                ShareData.instance.afterLoginHandly()
                QData.cache.set(string: "\(0)", forKey: QKeys.visitRegistPersonal.rawValue)
            })
        } else {
            self.navigationController?.dismiss(animated: true, completion: {
                ShareData.instance.afterLoginHandly()
                QData.cache.set(string: "\(0)", forKey: QKeys.visitRegistPersonal.rawValue)
            })
        }
    }

    override func rightAction() {
        dismiss()
//        self.navigationController?.dismiss(animated: true, completion: {
//            ShareData.instance.afterLoginHandly()
//            QData.cache.set(string: "\(0)", forKey: QKeys.visitRegistPersonal.rawValue)
//        })
    }
}

extension RegistrationInfoVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 4
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.row == 0 {
            let cell = tableView.dequeueReusableCell(withClass: RegistrationNicknameCell.self)
            cell.textField.rx.text.orEmpty.subscribe(onNext: { [weak self] text in
                self?.viewModel.nickname.accept(text)
            }).disposed(by: cell.disposeBag)
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: RegistrationOptionCell.self)
            switch indexPath.row {
            case 1:
                cell.titleLabel.text = "性别"
                let gender = viewModel.gender.value
                switch gender {
                case .unknown:
                    cell.contentLabel.textColor = .x7A7A7A
                    cell.contentLabel.text = "请选择"
                case .male:
                    cell.contentLabel.textColor = .black
                    cell.contentLabel.text = "男"
                case .female:
                    cell.contentLabel.textColor = .black
                    cell.contentLabel.text = "女"
                }
            case 2:
                cell.titleLabel.text = "生日"
                if let date = viewModel.birthday.value {
                    cell.contentLabel.textColor = .black
                    cell.contentLabel.text = date.brief
                } else {
                    cell.contentLabel.textColor = .x7A7A7A
                    cell.contentLabel.text = "不会展示您的具体年龄"
                }
            case 3:
                cell.titleLabel.text = "城市"
                if let city = viewModel.city.value {
                    cell.contentLabel.textColor = .black
                    cell.contentLabel.text = city.name
                } else {
                    cell.contentLabel.textColor = .x7A7A7A
                    cell.contentLabel.text = "请选择"
                }
            default:
                break
            }
            return cell
        }
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        switch indexPath.row {
        case 0:
            if let cell = tableView.cellForRow(at: indexPath) as? RegistrationNicknameCell {
                cell.textField.becomeFirstResponder()
            }
        case 1:
            genderView.show()
        case 2:
            birthdayView.show()
        case 3:
            regionComponent.show()
        default:
            break
        }
    }

    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        tableView.sendSubviewToBack(avatarView)
    }

    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let offsetY = scrollView.contentOffset.y
        colorView.snp.updateConstraints { make in
            make.height.equalTo(max(0.5, -offsetY))
        }
        customNavBarView.backgroundColor = .xWhite(min(1, max(0, offsetY / 64.fit)))
    }
}
