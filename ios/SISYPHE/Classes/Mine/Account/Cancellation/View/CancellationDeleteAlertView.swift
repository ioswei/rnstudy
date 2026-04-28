//
//  CancellationDeleteAlertView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/27.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import UIKit
import SnapKit
import SwifterSwift
import Then


class CancellationDeleteAlertView: UIView {
    
    private lazy var cancelButton = UIButton().then { button in
        button.backgroundColor = .xBlack(0.5)
        button.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
    }
    
    private lazy var contentView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 12
        view.addSubviews([self.titleLabel, self.confirmButton,
                          self.checkbox, self.agreementLabel,
                          self.tableView])
        self.titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(16)
        }
        self.confirmButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(24)
            make.trailing.bottom.equalToSuperview().offset(-24)
            make.height.equalTo(44)
        }
        self.checkbox.snp.makeConstraints { make in
            make.bottom.equalTo(self.confirmButton.snp.top).offset(-8)
            make.width.height.equalTo(20)
            make.right.equalTo(self.agreementLabel.snp.left).offset(-8)
        }
        self.agreementLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(14)
            make.centerY.equalTo(self.checkbox)
        }
        self.tableView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalToSuperview().offset(44)
            make.bottom.equalTo(self.checkbox.snp.top).offset(-8)
        }
    }
    let titleLabel = UILabel().then { label in
        label.font = .sBold(16)
        label.textColor = .black
        label.text = "注销后以下信息将被删除"
    }
    lazy var tableView = UITableView(frame: .zero, style: .grouped).then { tableView in
        tableView.backgroundColor = .white
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.sectionHeaderHeight = 32
        tableView.sectionFooterHeight = 0.5
        tableView.register(headerFooterViewClassWith: DeleteGroupHeader.self)
        tableView.register(cellWithClass: DeleteItemCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    lazy var confirmButton = UIButton().then { button in
        button.si.backgroundColor(.x046626, for: .normal)
        button.cornerRadius = 4
        button.titleLabel?.font = .xMedium(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("确 认", for: .normal)
        button.addTarget(self, action: #selector(confirmAction), for: .touchUpInside)
        button.isEnabled = false
    }
    lazy var checkbox = UIButton().then { button in
        button.setImage(R.image.cancellationCheckboxNormal(), for: .normal)
        button.setImage(R.image.cancellationCheckboxSelected(), for: .selected)
        button.addTarget(self, action: #selector(checkboxStateChanged), for: .touchUpInside)
    }
    lazy var agreementLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.text = "本人同意西西弗APP删除以上信息"
        label.isUserInteractionEnabled = true
        let tapGestureRecognizer = UITapGestureRecognizer(
            target: self, action: #selector(checkboxStateChanged)
        )
        label.addGestureRecognizer(tapGestureRecognizer)
    }
    
    var confirmClosure: Function?
    
    var confirmed = false {
        didSet {
            self.checkbox.isSelected = self.confirmed
            self.confirmButton.isEnabled = self.confirmed
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubviews([self.cancelButton, self.contentView])
        self.cancelButton.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.contentView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 300, height: 525))
            make.center.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func show() {
        self.contentView.alpha = 0
        self.contentView.transform = CGAffineTransform(scaleX: 0.618, y: 0.618)
        self.cancelButton.backgroundColor = .clear
        guard let window = QMainWindow else { return }
        window.addSubview(self)
        self.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        UIView.animate(withDuration: 0.15) {
            self.contentView.alpha = 1
            self.contentView.transform = .identity
            self.cancelButton.backgroundColor = .xBlack(0.5)
        }
    }
    
    @objc func dismiss() {
        UIView.animate(withDuration: 0.15) {
            self.contentView.alpha = 0
            self.contentView.transform = CGAffineTransform(scaleX: 0.618, y: 0.618)
            self.cancelButton.backgroundColor = .clear
        } completion: { _ in
            self.removeFromSuperview()
        }
    }
    
    @objc func checkboxStateChanged() {
        self.checkbox.isSelected = !self.checkbox.isSelected
        self.confirmButton.isEnabled = self.checkbox.isSelected
    }
    
    @objc func confirmAction() {
        self.confirmClosure?()
        self.dismiss()
    }
    
}

extension CancellationDeleteAlertView: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 3
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: DeleteItemCell.self)
        if indexPath.section == 0 {
            switch indexPath.row {
            case 0:
                cell.descriptionLabel.text = R.string.localizable.cancellationAlertAssets1()
            case 1:
                cell.descriptionLabel.text = R.string.localizable.cancellationAlertAssets2()
            case 2:
                cell.descriptionLabel.text = R.string.localizable.cancellationAlertAssets3()
            default:
                break
            }
        } else {
            switch indexPath.row {
            case 0:
                cell.descriptionLabel.text = R.string.localizable.cancellationAlertContent1()
            case 1:
                cell.descriptionLabel.text = R.string.localizable.cancellationAlertContent2()
            case 2:
                cell.descriptionLabel.text = R.string.localizable.cancellationAlertContent3()
            default:
                break
            }
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let header = tableView.dequeueReusableHeaderFooterView(withClass: DeleteGroupHeader.self)
        header.titleLabel.text = section == 0 ? "资产类" : "内容类"
        return header
    }
    
}

internal class DeleteGroupHeader: UITableViewHeaderFooterView {
    
    let indicator = UIView().then { view in
        view.backgroundColor = .x046626
    }
    let titleLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .black
        label.text = "资产类"
    }
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        self.contentView.addSubviews([self.indicator, self.titleLabel])
        self.indicator.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 3, height: 16))
            make.leading.equalToSuperview().offset(25)
            make.centerY.equalToSuperview()
        }
        self.titleLabel.snp.makeConstraints { make in
            make.left.equalTo(self.indicator.snp.right).offset(12)
            make.centerY.equalTo(self.indicator)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}

internal class DeleteItemCell: UITableViewCell {
    
    let dot = UIView().then { view in
        view.backgroundColor = .xDFA450
        view.cornerRadius = 2
    }
    let descriptionLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x333333
        label.numberOfLines = 0
        label.lineBreakMode = .byCharWrapping
        label.text = "该账号下在西西弗的虚拟财产（积分、优惠劵等）、交易记录"
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.addSubviews([self.dot, self.descriptionLabel])
        self.dot.snp.makeConstraints { make in
            make.width.height.equalTo(4)
            make.leading.equalToSuperview().offset(32)
            make.top.equalToSuperview().offset(12)
        }
        self.descriptionLabel.snp.makeConstraints { make in
            make.left.equalTo(self.dot.snp.right).offset(4)
            make.trailing.equalToSuperview().offset(-32)
            make.top.equalToSuperview().offset(4)
            make.bottom.equalToSuperview().offset(-4)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
