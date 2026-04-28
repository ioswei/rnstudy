//
//  BookListReleaseAddView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import protocol RxSwift.ReactiveCompatible
import UIKit


class BookListReleaseAddView: UIView {

    var saveBlcok:((_ image: UIImage, _ text: String) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
    
        setUpUI()

    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func setUpUI() {
        self.addSubviews([titleLabel, backBtn, saveButton, bookBgView, nameTitleLabel, textField, lineSecondView, colorTitleLabel, lineView, colorView])
        
        self.backBtn.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
        
        self.titleLabel.snp.makeConstraints { make in
            make.centerX.equalTo(self)
            make.top.equalTo(kMargin)
        }
        
        self.saveButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 54, height: 32))
            make.right.equalTo(-kMargin)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
        
        self.lineView.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(kMargin)
            make.left.right.equalTo(self)
            make.height.equalTo(0.5)
        }
        
        self.bookBgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 80, height: 120).fit)
            make.top.equalTo(lineView.snp.bottom).offset(kMargin)
            make.centerX.equalTo(self)
        }
        
        self.nameTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.top.equalTo(bookBgView.snp.bottom).offset(30)
            make.centerY.equalTo(textField.snp.centerY)
        }
        
        self.textField.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.top.equalTo(bookBgView.snp.bottom).offset(kMargin)
            make.height.equalTo(52)
            make.left.equalTo(nameTitleLabel.snp.right).offset(8)
        }
        
        self.lineSecondView.snp.makeConstraints { make in
            make.top.equalTo(textField.snp.bottom).offset(0)
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.height.equalTo(0.5)
        }
        
        self.colorTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.top.equalTo(lineSecondView.snp.bottom).offset(kMargin)
        }
        
        self.colorView.snp.makeConstraints { make in
            make.left.right.equalTo(self)
            make.top.equalTo(colorTitleLabel.snp.bottom).offset(28)
        }
        
        textField.rx.text.subscribe(onNext: { [weak self] (text) in
            guard let self = self else { return }
            self.bookView.text = text ?? ""
//            for index in 0 ..< self.labelArray.count {
//                if let text = text {
//                    if text.count >= index+1 {
//                        let range = text.index(text.startIndex, offsetBy: index)
//                        self.labelArray[index].text = String(text[range])
//                    } else {
//                        self.labelArray[index].text = ""
//                    }
//                } else {
//                    self.labelArray[index].text = ""
//                }
//            }
            self.saveButton.isEnabled = text?.count == 0 ? false : true
        }).disposed(by: self.rx.disposeBag)
        textField.becomeFirstResponder()
        
    }
    
    func imageWithView(view: UIView) -> UIImage? {
        UIGraphicsBeginImageContextWithOptions(view.bounds.size, view.isOpaque, 0.0)
           view.drawHierarchy(in: view.bounds, afterScreenUpdates: true)
           let snapshotImage = UIGraphicsGetImageFromCurrentImageContext()
           UIGraphicsEndImageContext()
           return snapshotImage
    }
    
    private var selectButton: UIButton?
    func configButton(color: UIColor) -> UIButton{
        let button = UIButton()
        button.backgroundColor = color
        button.layer.cornerRadius = 40.fit/2
        button.setImage(nil, for: .normal)
        button.setImage(R.image.book_list_release_add_select_color(), for: .selected)
        button.rx.tap.subscribe(onNext: { [weak self] sender in
            guard let self = self else {return}
            if  !button.isSelected {
                self.bookView.backgroundColor = button.backgroundColor
                button.isSelected = true
                self.selectButton?.isSelected = false
                self.selectButton = button
            }
        }).disposed(by: self.rx.disposeBag)
        return button
    }
    
    func resetting(){
        self.textField.text = ""
        self.bookView.resetting()
//        for index in 0 ..< self.labelArray.count {
//            self.labelArray[index].text = ""
//        }
        self.bookView.backgroundColor = colorArray[0]
        if let button = self.viewWithTag(100) as? UIButton {
            self.selectButton?.isSelected = false
            button.isSelected = true
            self.selectButton = button
        }
        self.saveButton.isEnabled = false
    }
    
    private lazy var colorArray: [UIColor] = {
        return [UIColor.adapterColor("#017E59"),
                UIColor.adapterColor("#D7A462"),
                UIColor.adapterColor("#454B81"),
                UIColor.adapterColor("#7FB0C2"),
                UIColor.adapterColor("#E86666"),]
    }()
    
    private lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.text = "新建图书"
        label.textColor = .black
        label.font = .xRegular(16)
        return label
    }()
    
    private lazy var bookBgView: UIView = {
        let view = UIView()
        view.layer.cornerRadius = 2
        view.layer.masksToBounds = true
        view.backgroundColor = .white
        view.addSubview(self.bookView)
        self.bookView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        return view
    }()

    private lazy var bookView: BookListReleaseBookView = {
        let view = BookListReleaseBookView(frame: .zero)
        view.backgroundColor = colorArray[0]
        return view
    }()
    
    private lazy var nameTitleLabel: UILabel = {
        let label = UILabel()
        label.text = "书籍名称"
        label.textColor = .black
        label.font = .xMedium(14)
        return label
    }()
    
    private lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        return view
    }()

    private lazy var textField: UITextField = {
        let view = UITextField()
        view.font = .xRegular(14)
        view.textColor = .black
        view.textAlignment = .right
        view.placeholder = "请输入图书名称"
        view.delegate = self
        return view
    }()
    
    private lazy var lineSecondView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        return view
    }()
    
    private lazy var colorTitleLabel: UILabel = {
        let label = UILabel()
        label.text = "选择封面颜色"
        label.textColor = .black
        label.font = .xMedium(14)
        return label
    }()
    
    private lazy var backBtn: UIButton = {
        let btn = UIButton()
        btn.setImage(R.image.ic_nav_back_gray(), for: .normal)
        btn.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else {return}
            self.isHidden = true
        }).disposed(by: self.rx.disposeBag)
        return btn
    }()

    private lazy var saveButton: UIButton = {
        let btn = UIButton()
        btn.si.backgroundColor(.x046626, for: .normal)
        btn.si.backgroundColor(.adapterColor("#81B292"), for: .disabled)
        btn.setTitle("保存", for: .normal)
        btn.titleLabel?.font = .xRegular(14)
        btn.layer.cornerRadius = 2
        btn.layer.masksToBounds = true
        btn.isEnabled = false
        btn.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if let string = self.textField.text {
                if !string.isEmpty {
                    let view = BookListReleaseBookView(frame: CGRect(x: 0, y: 0, width: self.bookView.width*3, height: self.bookView.height*3))
                    view.backgroundColor = self.bookView.backgroundColor
                    view.text = self.bookView.text
                    view.textFont = .sBold(44)
                    view.space = 24
                    self.saveBlcok?(self.imageWithView(view: view) ?? UIImage(), self.textField.text ?? "")
                } else {
                    QToast(message: "请输入图书名称")
                }
            }
        }).disposed(by: self.rx.disposeBag)
        return btn
    }()

    private lazy var colorView: UIView = {
        let view = UIView()
        var lastButton: UIButton?
        
        for (index, color) in colorArray.enumerated(){
            let button = configButton(color: color)
            button.tag = 100 + index
            view.addSubview(button)
            button.snp.makeConstraints { make in
                if let lastButton = lastButton {
                    make.left.equalTo(lastButton.snp.right).offset(kMargin)
                } else {
                    make.left.equalTo(kMargin)
                    button.isSelected = true
                    selectButton = button
                }
                make.size.equalTo(CGSize(width: 40, height: 40).fit)
                make.top.bottom.equalTo(view)
            }
            lastButton = button
        }
        return view
    }()

}



extension BookListReleaseAddView: UITextFieldDelegate {
    
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        var canEnable = false
        let currentLength = textField.text?.count ?? 0 // 当前长度
        if (range.length + range.location > currentLength) {
            canEnable = false
        } else {
            let newLength = currentLength + string.count - range.length
            // 加上输入的字符之后的长度
            canEnable = newLength <= 15 ? true : false
        }
            
//        var isEmoji = false
        if string.containEmoji {
            
            // 九宫
            let filterCharacter = CharacterSet(charactersIn: "➋➌➍➎➏➐➑➒")
            let filtered = string.components(separatedBy: filterCharacter).joined()
            return filtered == ""
            
//            if textField.textInputMode?.primaryLanguage == "zh-Hans" {
//                isEmoji = false
//            } else {
//                isEmoji = true
//            }
        }
        
        return canEnable
    }
}


class BookListReleaseBookView: UIView {
    
    var textFont:UIFont = UIFont.sBold14 {
        didSet {
            self.labelArray.forEach { label in
                label.font = textFont
            }
        }
    }
    
    var text:String = "" {
        didSet {
            for index in 0 ..< self.labelArray.count {
                if text.count >= index+1 {
                    let range = text.index(text.startIndex, offsetBy: index)
                    self.labelArray[index].text = String(text[range])
                } else {
                    self.labelArray[index].text = ""
                }
            }
        }
    }
    
    var space:CGFloat = 10 {
        didSet {
            self.bgView.snp.updateConstraints { make in
                make.edges.equalTo(UIEdgeInsets(top: space, left:space , bottom: space, right: space))
            }
            self.layoutIfNeeded()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addNameLableView()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var labelArray: [UILabel] = {
        return [UILabel]()
    }()
    
    lazy var bgView: UIView = {
        let bgView = UIView()
        bgView.backgroundColor = .clear
        self.addSubview(bgView)
        return bgView
    }()
   
    func addNameLableView() {
        
        let rows = 6
        let columns = 3
        
        bgView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: space, left: space , bottom: space, right: space))
        }
                
        var lastView:UIView?
        var leftView:UIView?
        
        for index in 0 ..< 15 {
            let label = UILabel(frame: .zero)
            label.backgroundColor = .clear
            label.font = .sBold14
            label.textColor = .white
            label.text = ""
            label.textAlignment = .center
            bgView.addSubview(label)
            label.snp.makeConstraints { make in
                if let lastView = lastView {
                    make.top.equalTo(lastView.snp.bottom)
                } else {
                    make.top.equalTo(0)
                }
                if let leftView = leftView {
                    make.left.equalTo(leftView.snp.right).offset(9)
                } else {
                    make.left.equalTo(0)
                }
                make.height.equalTo(bgView.snp.height).multipliedBy(1.0/CGFloat(rows))
                make.width.equalTo(bgView.snp.width).multipliedBy(1.0/CGFloat(columns)).offset(-18/columns)

            }
            
            if (index+1)%rows == 0 && index+1 >= rows {
                leftView = label
                lastView = nil
            } else {
                lastView = label
            }
            labelArray.append(label)
        }
        
    }
    
    func resetting(){
        for index in 0 ..< self.labelArray.count {
            self.labelArray[index].text = ""
        }
    }
    
}

