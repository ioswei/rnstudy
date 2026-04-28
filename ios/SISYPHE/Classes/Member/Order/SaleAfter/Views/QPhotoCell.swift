//
//  QPhotoCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/21.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.QWidthScreen
import UIKit
import Then


class QPhotoCell: UITableViewCell {
    var selectedIndex = 0
    var btnbackgoundViews: [UIView] = []
    var images = [Any]() {
        willSet {
            let width = (QWidthScreen-32) / 3
            if newValue.count >= 3 {
                photoView.snp.updateConstraints { (make) in
                    make.height.equalTo(width*2)
                }
            } else{
                photoView.snp.updateConstraints { (make) in
                    make.height.equalTo(width)
                }
            }
            for index in 0..<self.buttons.count {
                let button = self.buttons[index]
                let deleteBackgoundView = self.btnbackgoundViews[index]
                if index < newValue.count {
                    let image = newValue[index]
                    button.alpha = 1
                    button.isSelected = true
                    button.layer.borderColor = UIColor.xC1C1C1.cgColor
                    button.layer.borderWidth = 0.5
                    button.si.viewRadius(4)
                    button.imageView?.si.viewRadius(4)
                    if let url = image as? String {
                        button.si.loadUrl(path: url, placeholder: R.image.store_goods_pld())
                    } else if let imageData = image as? UIImage {
                        button.setImage(imageData, for: .selected)
                    }
                    button.contentEdgeInsets = UIEdgeInsets.init(top: 5, left: 5, bottom: 5, right: 5)
                    deleteBackgoundView.viewWithTag(200+index)?.isHidden = false
                } else if index == newValue.count {
                    button.layer.borderColor = UIColor.clear.cgColor
                    button.layer.borderWidth = 0
                    button.si.viewRadius(0)
                    button.alpha = 1
                    button.isSelected = false
                    button.contentEdgeInsets = UIEdgeInsets.zero
                    deleteBackgoundView.viewWithTag(200+index)?.isHidden = true
                } else {
                    button.layer.borderColor = UIColor.clear.cgColor
                    button.layer.borderWidth = 0
                    button.si.viewRadius(0)
                    button.alpha = 0
                    button.isSelected = false
                    button.contentEdgeInsets = UIEdgeInsets.zero
                    deleteBackgoundView.viewWithTag(200+index)?.isHidden = true
                }
            }
        }
    }
    var didSelected:((_ add: Bool, _ image: [UIImage], _ index: Int)->())?
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
    }
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    // MARK: - action
    @objc func photoClick(_ button: UIButton) {
        selectedIndex = button.tag
        self.si.getCurrentVC()?.view.endEditing(true)
        if !button.isSelected {
            self.photoSheet.show(maxPhotoCount: 6 - images.count, useFrontCamera: false, allowsEdit: false)
        } else {
            QImageBrowseView.show(images: self.images,
                                  leftAttr: (nil, EFIconFontSisypheTool.imageBackColor()),
                                  index: self.selectedIndex - 100,
                                  rightBtnHidden: true)
        }
    }
    @objc func deleteClick(_ button: UIButton) {
        let index = button.tag-200
        if didSelected != nil {
            self.didSelected!(false, [], index)
        }
    }
    // MARK: - viewLayout
    func viewLayout() {
        selectionStyle = .none
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { (make) in
            make.top.equalTo(20)
            make.left.equalTo(16)
        }
        let btnsCount = self.buttons.count
        if btnsCount > 0 {
            contentView.addSubview(photoView)
            photoView.snp.makeConstraints { (make) in
                make.top.equalTo(titleLabel.snp.bottom)
                make.left.equalTo(16)
                make.width.equalTo(330)
                make.height.equalTo(106)
                make.bottom.equalTo(-20)
            }
        }
    }
    // MARK: - lazy properties
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .black
        view.text = "上传图片 (最多6张)"
        return view
    }()
    
    var type = QAfterSalesType.refund {
        didSet {
            if type == .refund || type == .returned {
                titleLabel.text = "上传图片 (最多6张)"
            } else {
                let attr = NSMutableAttributedString(string: "*上传图片 (最多6张)")
                attr.addAttributes([.foregroundColor : UIColor.xE91331], range: NSRange(location: 0, length: 1))
                titleLabel.attributedText = attr
            }
        }
    }
    
    lazy var buttons: [UIButton] = {
        var views: [UIButton] = []
        let width = (QWidthScreen-32) / 3
        for index in 0..<6 {
            let col: Int = index % 3
            let row: Int = index / 3
            let bgView = UIView()
            bgView.frame = CGRect(x: width*CGFloat(col), y: CGFloat(row)*width, width: width, height: width)
            photoView.addSubview(bgView)
            btnbackgoundViews.append(bgView)
            let view = UIButton()
            view.tag = 100 + index
            view.imageView?.contentMode = .scaleAspectFill
            view.si.viewRadius(4)
            view.setBackgroundImage(R.image.ic_add(), for: .normal)
            view.titleLabel?.numberOfLines = 0
            view.titleLabel?.font = .xLight(12)
            view.addTarget(self, action: #selector(photoClick(_:)), for: .touchUpInside)
            if index > 0 {
                view.alpha = 0
            }
            view.contentVerticalAlignment = .center
            view.contentHorizontalAlignment = .center
            let delete = UIButton()
            delete.tag = 200 + index
            delete.isHidden = true
            delete.si.setEnlargeEdge(top: 12, bottom: 12, left: 12, right: 12)
            delete.setImage(R.image.ic_photo_close(), for: .normal)
            delete.addTarget(self, action: #selector(deleteClick(_:)), for: .touchUpInside)
            bgView.addSubview(view)
            bgView.addSubview(delete)
            delete.snp.makeConstraints { (make) in
                make.top.equalTo(4)
                make.right.equalTo(-12)
                make.width.height.equalTo(24)
            }
            view.snp.makeConstraints { (make) in
                make.left.equalTo(0)
                make.right.equalTo(-20)
                make.top.equalTo(16)
                make.height.width.equalTo(width-20)
            }
            views.append(view)
        }
        return views
    }()
    lazy var photoView: UIView = {
        let view = UIView()
        view.clipsToBounds = true
        return view
    }()
    
    lazy var photoSheet = QAvatarView().then { view in
        view.resultClosure = { [weak self] images in
            guard let self = self else { return }
            self.didSelected?(true, images, self.selectedIndex - 100)
        }
    }
}
