//
//  QGenderView.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/7.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import SnapKit
import SwifterSwift
import Then
import UIKit

class QAvatarView: QModalView {
    lazy var tableView = UITableView().then { tableView in
        tableView.separatorStyle = .none
        tableView.isScrollEnabled = false
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
        tableView.register(cellWithClass: ActionSheetItemCell.self)
        tableView.register(headerFooterViewClassWith: UITableViewHeaderFooterView.self)
        tableView.rowHeight = 55.fit
        tableView.dataSource = self
        tableView.delegate = self
    }

    /// 是否使用前置
    private var useFrontCamera = false

    /// 是否可编辑
    private var allowsEdit = false

    /// 选择图片张数
    private var maxPhotoCount = 1

    /// 图片选择完成回调
    public var resultClosure: (([UIImage]) -> Void)?

    /// 取消回调
    public var cancelClosure: (() -> Void)?

    /// 权限禁止回调
    public var deniedClosure: (() -> Void)?

    override func viewLayout() {
        super.viewLayout()
        backViewHeight = 55.fit * 3 + 10.fit + QHeightBottom
        backView.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    /// 图片选择器弹出
    /// - Parameters:
    ///   - maxPhotoCount: 相册最多选择照片数量
    ///   - useFrontCamera: 是否使用前置摄像头
    ///   - allowsEdit: 是否允许编辑照片
    public func show(maxPhotoCount: Int = 1, useFrontCamera: Bool = false, allowsEdit: Bool = false) {
        self.maxPhotoCount = maxPhotoCount
        self.useFrontCamera = useFrontCamera
        self.allowsEdit = allowsEdit
        super.show()
    }
    
    /// 手势关闭
    override func gestureRecognizerDimiss() {
        super.gestureRecognizerDimiss()
        cancelClosure?()
    }
}

extension QAvatarView: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return section == 0 ? 2 : 1
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ActionSheetItemCell.self)
        if indexPath.section == 0 {
            cell.separator.isHidden = indexPath.row != 0
            cell.titleLabel.text = indexPath.row == 0 ? "拍照" : "相册"
        } else {
            cell.separator.isHidden = true
            cell.titleLabel.text = "取消"
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 0 {
            if indexPath.row == 0 {
                QImagePicker.share.openCamera(isFront: useFrontCamera, allowsEdit, result: { [weak self] images in
                    self?.resultClosure?(images)
                }, { [weak self]  in
                    self?.cancelClosure?()
                }, { [weak self]  in
                    self?.deniedClosure?()
                })
            } else {
                QImagePicker.share.openAlbum(maxPhotoCount, allowsEdit, result: { [weak self] images in
                    self?.resultClosure?(images)
                }, { [weak self]  in
                    self?.cancelClosure?()
                }, { [weak self]  in
                    self?.deniedClosure?()
                })
            }
            dismiss()
            return
        }
        cancelClosure?()
        dismiss()
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if section == 1 {
            let header = tableView.dequeueReusableHeaderFooterView(withClass: UITableViewHeaderFooterView.self)
            header.contentView.backgroundColor = .xF0F0F0
            return header
        }
        return nil
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return section == 0 ? 0 : 10.fit
    }
}

class ActionSheetItemCell: UITableViewCell {
    let titleLabel = UILabel().then { label in
        label.textColor = .xBlack(0.65)
        label.font = .xRegular(15)
        label.textAlignment = .center
    }

    let separator = UIView().then { view in
        view.backgroundColor = .xBlack(0.08)
        view.isHidden = true
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        contentView.addSubviews([titleLabel, separator])
        titleLabel.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        separator.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(15.fit)
            make.trailing.equalToSuperview().offset(-15.fit)
            make.bottom.equalToSuperview()
            make.height.equalTo(0.5)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
