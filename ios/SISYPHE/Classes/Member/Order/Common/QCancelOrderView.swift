//
//  QCancelOrderView.swift
//  SISYPHE
//
//  Created by Link on 2023/4/11.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.kMargin

import UIKit


class QCancelOrderView: QModalView {
    /// 温馨提示文案
    var noticeString = "" {
        didSet {
            contentLabel.text = noticeString
            contentLabel.si.lineHeight(19)
        }
    }

    var models: [MyAfterRefundtypeModel] = [MyAfterRefundtypeModel]() {
        didSet {
            customTableView.reloadData()
        }
    }

    // true：展示 | false：不展示
    var showRestoreCart: Bool = false {
        didSet {
            if showRestoreCart {
                switchButton.isSelected = true
                switchButton.isHidden = false
                cartNoticeLabel.isHidden = false
                
                sepetorView.snp.remakeConstraints { make in
                    make.left.right.equalToSuperview()
                    make.height.equalTo(0.5)
                    make.bottom.equalTo(cartNoticeLabel.snp.top).offset(-12)
                }
            } else {
                cartNoticeLabel.isHidden = true
                switchButton.isHidden = true
                switchButton.isSelected = false
                
                sepetorView.snp.remakeConstraints { make in
                    make.left.right.equalToSuperview()
                    make.height.equalTo(0.5)
                    make.bottom.equalTo(confirmButton.snp.top).offset(-16)
                }
            }
        }
    }

    var preSelCell: QStyleCell = QStyleCell()

    var resultBlock: (((reason: String, isAddCart: Bool)) -> Void)?
    var textEdit = -1
    let textContent = BehaviorRelay<Int>(value: 0)

    let kCellMargin: CGFloat = 6

    var textViewCell = QAfterTextViewCell()
    
    lazy var sepetorView: UIView = UIView().then { lineView in
        lineView.backgroundColor = .adapterColor("#F4F4F4")
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        confirmButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self, let resultClosure = self.resultBlock else { return }
            let type = self.textEdit
            if type == -1 {
                QToast(message: "请填写原因")
            } else if type == self.models.count - 1 {
                let reason = self.textViewCell.textView.text.withoutSpacesAndNewLines
                if reason.isEmpty {
                    QToast(message: "请填写原因")
                    return
                }
                resultClosure((reason, self.switchButton.isSelected))
                self.dismiss()
            } else {
                resultClosure((self.models[type].content, self.switchButton.isSelected))
                self.dismiss()
            }
        }).disposed(by: rx.disposeBag)

        QNotification.rx.notification(UIResponder.keyboardWillChangeFrameNotification)
            .take(until: rx.deallocated)
            .subscribe(onNext: { [weak self] notification in
                guard let self = self,
                      let value = notification.userInfo?[UIResponder.keyboardFrameEndUserInfoKey],
                      let rect = (value as? NSValue)?.cgRectValue
                else { return }
                let offsetY = rect.origin.y == QHeightScreen ? 0 : rect.height - 110
                self.backView.transform = CGAffineTransform(translationX: 0, y: -offsetY)
            }).disposed(by: rx.disposeBag)
    }

    @objc func changeSwitch(sender: UIButton) {
        sender.isSelected = !sender.isSelected
    }

    override func viewLayout() {
        super.viewLayout()
        backViewHeight = 628
        titleLabel.isHidden = false
        lineView.isHidden = true
        titleLabel.text = "取消订单"
        backView.addSubviews([noticeView, tipsLabel, customTableView,
                              revokeButton, confirmButton, cartNoticeLabel, switchButton,sepetorView])

        noticeView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(54)
        }

        noticeView.addSubviews([noticeTitleLabel, contentLabel])

        noticeTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(16)
            make.height.equalTo(20)
        }

        contentLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(noticeTitleLabel.snp.bottom).offset(4)
            make.bottom.equalTo(-16)
        }

        tipsLabel.snp.makeConstraints { maker in
            maker.top.equalTo(noticeView.snp.bottom).offset(8)
            maker.leading.equalToSuperview().offset(kMargin)
            maker.trailing.equalToSuperview().offset(-kMargin)
            maker.height.equalTo(44)
        }

        confirmButton.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(kMargin)
            maker.bottom.equalToSuperview().offset(QiPhoneX ? -36 : -16)
            maker.height.equalTo(44)
        }
        revokeButton.snp.makeConstraints { maker in
            maker.bottom.height.width.equalTo(self.confirmButton)
            maker.trailing.equalToSuperview().offset(-kMargin)
            maker.left.equalTo(self.confirmButton.snp.right).offset(12)
        }
        
        sepetorView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(0.5)
            make.bottom.equalTo(confirmButton.snp.top).offset(-16)
        }
        
        customTableView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.tipsLabel.snp.bottom)
            maker.bottom.equalTo(self.sepetorView.snp.top)
        }

        cartNoticeLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.bottom.equalTo(confirmButton.snp.top).offset(-36)
        }

        switchButton.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.centerY.equalTo(cartNoticeLabel)
            make.size.equalTo(CGSize(width: 28, height: 28))
        }
        switchButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
    }

    let tipsLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
        label.text = "确定不要了吗？"
    }

    lazy var noticeView = UIView().then { noticeView in
        noticeView.backgroundColor = .xF7F7F7
        noticeView.cornerRadius = 2
    }

    lazy var noticeTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(14), title: "温馨提示：", fontColor: .black)
    }

    lazy var contentLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(13), title: "", fontColor: .x333333)
        label.numberOfLines = 0
    }

    lazy var cartNoticeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "* 提交后，本单的商品可以放回购物车中", fontColor: .x999999)
    }

    lazy var switchButton = NoHighlightButton().then { button in
        button.setImage(R.image.cancel_order_off(), for: .normal)
        button.setImage(R.image.cancel_order_on(), for: .selected)
        button.isSelected = true
        button.addTarget(self, action: #selector(changeSwitch), for: .touchUpInside)
    }

    lazy var customTableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
//        tableView.isScrollEnabled = false
        tableView.register(cellWithClass: QStyleCell.self)
        tableView.register(cellWithClass: UITableViewCell.self)
        tableView.register(cellWithClass: QAfterTextViewCell.self)
        tableView.estimatedRowHeight = 200
        tableView.dataSource = self
        tableView.delegate = self
    }

    let confirmButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(14)
        button.cornerRadius = 4
        button.backgroundColor = UIColor.white
        button.setTitleColor(.x046626, for: .normal)
        button.layer.borderWidth = 0.5
        button.layer.borderColor = UIColor.x046626.cgColor
        button.setTitle("确认提交", for: .normal)
    }

    lazy var revokeButton = UIButton().then { button in
        button.cornerRadius = 4
        button.titleLabel?.font = .xSemibold(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("暂不取消", for: .normal)
        button.backgroundColor = UIColor.x046626
        button.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
    }
}

extension QCancelOrderView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if models.count == 0 {
            return 0
        }
        return models.count + 1
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let row = indexPath.row
        if models.count == row { // 需要编辑
            let cell = tableView.dequeueReusableCell(withClass: QAfterTextViewCell.self)
            textViewCell = cell

            cell.bgView.snp.updateConstraints { make in
                make.top.equalTo(10)
            }

            cell.textView.placeHolder = "请输入其他原因"

            cell.textView.rx.didBeginEditing.subscribe(onNext: { [weak self] _ in
                let indexrow = (self?.models.count ?? 0) - 1
                self?.textEdit = indexrow

                let indexPath = IndexPath(row: indexrow, section: 0)
                let cell = tableView.cellForRow(at: indexPath) as? QStyleCell
                cell?.checkButton.isSelected = true
                self?.preSelCell.checkButton.isSelected = false
                self?.preSelCell = cell ?? QStyleCell()

                tableView.reloadRows(at: [indexPath], with: .none)
            }).disposed(by: cell.rx.disposeBag)

            cell.textView.rx.didChange.asObservable().subscribe(onNext: { _ in
                guard cell.textView.markedTextRange?.isEmpty ?? true else {
                    return
                }
                var temp = cell.textView.text ?? ""
                if temp.count == 0 {
                    cell.bgView.layer.borderColor = UIColor.adapterColor("#CCCCCC").cgColor
                } else {
                    cell.bgView.layer.borderColor = UIColor.adapterColor("#666666").cgColor
                }
                if temp.count > 100 {
                    temp = temp[safe: 0 ..< 100] ?? temp
                    cell.textView.text = temp
                }
                cell.countLabel.text = "\(temp.count)/100"
            }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: cell.rx.disposeBag)
            return cell
        } else {
            let model = models[row]
            let cell = tableView.dequeueReusableCell(withClass: QStyleCell.self)
            cell.backgroundColor = UIColor.white
            cell.titleLabel.text = model.content
            cell.titleLabel.textColor = .x7A7A7A
            cell.lineView.isHidden = true
            cell.topSpace = kCellMargin
            cell.bottomSpace = kCellMargin
            cell.style = .access
            cell.titleLabel.snp.updateConstraints { maker in
                maker.leading.equalToSuperview().offset(16)
            }
            cell.checkButton.snp.updateConstraints { maker in
                maker.trailing.equalToSuperview().offset(-16)
            }
            if textEdit == row {
                cell.checkButton.isSelected = true
                preSelCell = cell
            } else {
                cell.checkButton.isSelected = false
            }
            return cell
        }
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let row = indexPath.row
        if models.count == row {
            return
        }
        let cell = tableView.cellForRow(at: indexPath) as! QStyleCell
        cell.checkButton.isSelected = true
        preSelCell.checkButton.isSelected = false
        preSelCell = cell

        if indexPath.row != models.count - 1 {
            textViewCell.textView.text = ""
            textViewCell.bgView.layer.borderColor = UIColor.adapterColor("#CCCCCC").cgColor
        }
        textEdit = indexPath.row
    }
}
