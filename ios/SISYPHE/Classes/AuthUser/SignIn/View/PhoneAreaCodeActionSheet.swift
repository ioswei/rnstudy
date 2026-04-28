//
//  PhoneAreaCodeActionSheet.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/10/15.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit

class PhoneAreaCodeActionSheet: QModalView {
    lazy var areaTableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.separatorStyle = .none
        tableView.isScrollEnabled = false
        tableView.dataSource = self
        tableView.delegate = self
        tableView.register(cellWithClass: PhoneAreaCodeCell.self)
    }

    private let areaList: [SiSYPHEAuth.PhoneAreaCode] = [.mainland, .hk, .macao, .taiwan]
    private var selectionClosure: ((SiSYPHEAuth.PhoneAreaCode) -> Void)?
    private var selectedCode = SiSYPHEAuth.PhoneAreaCode.mainland

    override func viewLayout() {
        super.viewLayout()
        titleLabel.font = .xRegular(16)
        titleLabel.text = "请选择地区"
        lineView.isHidden = true
        backViewHeight = 240 + QHeightBottom + 56
        backView.addSubview(areaTableView)
        closeButton.isHidden = false
        areaTableView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.lineView.snp.bottom).offset(4)
        }

        titleLabel.snp.remakeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.top.equalTo(16)
            maker.height.equalTo(20)
        }
    }

    func show(selectedCode: SiSYPHEAuth.PhoneAreaCode = .mainland, selectionClosure: ((SiSYPHEAuth.PhoneAreaCode) -> Void)? = nil) {
        self.selectedCode = selectedCode
        self.selectionClosure = selectionClosure
        areaTableView.reloadData()
        super.show()
    }
}

extension PhoneAreaCodeActionSheet: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return areaList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: PhoneAreaCodeCell.self)
        let code = areaList[indexPath.row]
        cell.titleLabel.text = code.areaText + " " + code.displayText
        cell.titleLabel.font = code == selectedCode ? .xSemibold(16) : .xRegular(16)
        cell.seperatorLine.isHidden = true // UI要求不要线
        return cell
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return 60
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        selectionClosure?(areaList[indexPath.row])
        dismiss()
    }
}

class PhoneAreaCodeCell: UITableViewCell {
    lazy var titleLabel = UILabel().then { label in
        label.textColor = .black
    }

    lazy var seperatorLine = UIView().then {
        $0.backgroundColor = .xDFDFDF
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        selectionStyle = .none
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints {
            $0.left.equalToSuperview().offset(16)
        }
        contentView.addSubview(seperatorLine)
        seperatorLine.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(25)
            maker.trailing.equalToSuperview().offset(-25)
            maker.bottom.equalToSuperview()
            maker.height.equalTo(0.5)
        }
    }
}
