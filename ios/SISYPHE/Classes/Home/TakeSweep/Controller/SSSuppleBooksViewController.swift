//
//  SSSuppleBooksViewController.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/16.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUrlRoutes
import URLNavigator


class SSSuppleBooksViewController: SBaseViewController {
    
    //Model
    private let viewModel:SSTakeSweepViewModel = SSTakeSweepViewModel()
    
    /// 头部背景图片
    lazy var headerBackImgView = UIImageView().then { imageView in
        imageView.image = R.image.sw_upload_header()
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
    }
    
    /// 中间内容
    lazy var contentView = UIScrollView().then { view in
        view.backgroundColor = .white
        view.clipsToBounds = true
    }
    
    /// 提交按钮
    lazy var submitBt = NoHighlightButton().then { sender in
        sender.setTitle("提交信息", for: .normal)
        sender.setTitleColor(.white, for: .normal)
        sender.backgroundColor = .x046626
        sender.si.viewRadius(4)
        sender.titleLabel?.font = .xRegular(16)
        sender.rx.tap.subscribe(onNext: { [weak self] (_) in
            ///提交信息
            self?.submitBookSucess()
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// ISBN的cell
    var isbnCell = SSSBLineInputCell(type: .isbn)
    /// 图书名称的cell
    var nameCell = SSSBLineInputCell(type: .name)
    /// 图书作者的cell
    var authorCell = SSSBLineInputCell(type: .author)
    /// 固定提示-主
    lazy var mainMarkLbl = UILabel().then { label in
        label.text = "提交图书资料"
        label.textColor = .white
        label.font = .xSemibold(20)
    }
    
    /// 固定提示-副
    lazy var secondMarkLbl = UILabel().then { label in
        label.text = "我们会尽快收录哦"
        label.textColor = .white
        label.font = .xRegular(14)
    }
    
    /// 封面图title
    lazy var picMarkLbl = UILabel().then { label in
        label.text = "封面图"
        label.textColor = .x666666
        label.font = .xMedium(14)
    }
    
    /// 封面图-默认上传的图片
    lazy var uploadPicImageView = UIImageView().then { imageView in
        imageView.si.viewRadius(2)
        imageView.image = R.image.sw_upload_pic()
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
        imageView.backgroundColor = .xF5F5F5
        imageView.rx.tapGesture().when(.recognized).subscribe(onNext:{ [weak self] (_) in
            //选择图片
            //第一次直接选择
            //清除错误样式
            self?.tipLbl.isHidden = true
            imageView.si.boderColor(.black, boderWidth: 0)
            self?.avatarView.show(maxPhotoCount: 1, useFrontCamera: false, allowsEdit: false)
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// url-默认上传的图片
    lazy var urlPicImageView = UIImageView().then { imageView in
        imageView.si.viewRadius(2)
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
        imageView.backgroundColor = .xF5F5F5
        imageView.rx.tapGesture().when(.recognized).subscribe(onNext:{ [weak self] (_) in
            //选择图片
            let urlString: String = self?.viewModel.avatarURLString.value ?? ""
            if !urlString.isEmpty {
                //预览-看大图
                self?.scanSelectPicPress(urlString: urlString)
            }
        }).disposed(by: self.rx.disposeBag)
        imageView.isHidden = true
    }
    
    lazy var avatarView = QAvatarView().then { view in
        view.resultClosure = { [weak self] images in
            guard let `self` = self, let image = images.first else { return }
            DispatchQueue.main.asyncAfter(deadline: .now()+0.15) {
                // 上传相册选中的图片
                self.viewModel.upload(avatar: image)
                self.urlPicImageView.isHidden = false
                self.addUploadLoading()
            }
        }
    }
    
    lazy var deletePicBt = NoHighlightButton().then { sender in
        sender.setImage(R.image.pub_rt_delete(), for: .normal)
        sender.isHidden = true
        sender.si.setEnlargeEdge(top: 8, bottom: 4, left: 4, right: 8)
        sender.rx.tap.subscribe(onNext: { [weak self] (_) in
            ///删除上传的图片
            self?.viewModel.avatarURLString.accept("")
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// 错误提示
    lazy var tipLbl = UILabel().then { label in
        label.text = "你还未添加封面图"
        label.font = .xRegular(10)
        label.textColor = .xE51818
        label.isHidden = true
    }
    
    /// 上传图片的loading
    lazy var uploadImgLoading = UIImageView().then { view in
        view.image = R.image.pub_active_loading()
        view.isHidden = true
    }
    
    //MARK: - funcs
    init(inputText: String) {
        super.init(nibName: nil, bundle: nil)
        self.isbnCell.inuputField.text = inputText
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = UIColor(hex: 0xF3F8F5)!
        customNavBarView.tintColor = .white
        customNavBarView.backgroundColor = .clear
        initViews()
        createLineCell()
//        createSubmitSucess()
        bind()
    }
    
    func initViews() {
        view.addSubviews([headerBackImgView,contentView,submitBt])
        view.sendSubviewToBack(headerBackImgView)
        headerBackImgView.addSubviews([mainMarkLbl,secondMarkLbl])
        headerBackImgView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(158.fit)
        }
        
        contentView.contentSize = CGSize(width: QWidthScreen-32, height: 478.fit)
        contentView.snp.makeConstraints { make in
            make.top.equalTo(headerBackImgView.snp.bottom)
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.height.equalTo(478.fit)
        }
        
        submitBt.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 98.fit, height: 44))
            make.centerX.equalToSuperview()
            make.top.equalTo(contentView.snp.bottom).offset(48.fit)
        }
        
        mainMarkLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(QHeightStatus+35)
        }
        
        secondMarkLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(mainMarkLbl.snp.bottom).offset(4)
        }
        
    }
    
    //MARK: - 创建Cell
    func createLineCell() {
        contentView.addSubviews([isbnCell,nameCell,authorCell])
        isbnCell.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.width.equalTo(QWidthScreen-56)
            make.height.equalTo(88)
            make.top.equalToSuperview().offset(36)
        }
        
        nameCell.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.width.equalTo(QWidthScreen-56)
            make.height.equalTo(88)
            make.top.equalTo(isbnCell.snp.bottom)
        }
        
        authorCell.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.width.equalTo(QWidthScreen-56)
            make.height.equalTo(88)
            make.top.equalTo(nameCell.snp.bottom)
        }
        
        ///创建封面图选择
        createUploadPicCell()
    }
    
    //MARK: - 创建选择封面图
    func createUploadPicCell() {
        contentView.addSubviews([picMarkLbl,uploadPicImageView,tipLbl,urlPicImageView,deletePicBt])
        contentView.insertSubview(urlPicImageView, aboveSubview: uploadPicImageView)
        picMarkLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.top.equalTo(authorCell.snp.bottom).offset(4)
        }
        
        uploadPicImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 104.fit, height: 104.fit))
            make.left.equalToSuperview().offset(12)
            make.top.equalTo(picMarkLbl.snp.bottom).offset(8)
        }
        
        deletePicBt.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 16, height: 16))
            make.right.equalTo(uploadPicImageView.snp.right).offset(8)
            make.top.equalTo(uploadPicImageView.snp.top).offset(-8)
        }
        
        tipLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.top.equalTo(uploadPicImageView.snp.bottom).offset(2)
            make.height.equalTo(14)
        }
        
        urlPicImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 104.fit, height: 104.fit))
            make.left.equalToSuperview().offset(12)
            make.top.equalTo(picMarkLbl.snp.bottom).offset(8)
        }
        
        
        urlPicImageView.addSubview(uploadImgLoading)
        uploadImgLoading.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
        
    }
    
    
    //MARK: - 创建提交成功UI
//    func createSubmitSucess() {
//        view.addSubview(suppleBookSucessView)
//        suppleBookSucessView.snp.makeConstraints { make in
//            make.top.equalTo(headerBackImgView.snp.bottom)
//            make.left.equalToSuperview().offset(16)
//            make.right.equalToSuperview().inset(16)
//            make.height.equalTo(478.fit)
//        }
//    }
    
    
    //MARK: - 绑定事件
    func bind() {
        viewModel.avatarURLString.skip(1).subscribe(onNext: { [weak self] urlString in
            ///图片上传成功
            self?.removeUploadLoading()
            if urlString.count < 1 {
                self?.deletePicBt.isHidden = true
                self?.urlPicImageView.isHidden = true
                self?.urlPicImageView.image = nil
            } else {
                self?.urlPicImageView.kf.setImage(with: URL(string: urlString),placeholder: R.image.pld_empty())
                self?.deletePicBt.isHidden = false
                self?.urlPicImageView.isHidden = false
            }
        }).disposed(by: self.rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            switch action {
            case .next:
                //提交成功
                self?.showSubmitSucessUI()
                break
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

    }
    
    //状态栏
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    //MARK: - 清空所有数据
    func clearAllInputAndPic() {
        isbnCell.clearText()
        nameCell.clearText()
        authorCell.clearText()
        viewModel.avatarURLString.accept("")
        deletePicBt.isHidden = true
    }
    
    //MARK: - 提交
    func submitBookSucess() {
        //校验ISBN
        let isbn = isbnCell.checkInputContent()
        //校验图书名称
        let name = nameCell.checkInputContent()
        //校验图书作者
        let author = authorCell.checkInputContent()
        //校验封面图
        let pic: Bool = viewModel.avatarURLString.value.count > 1
        if !pic {
            uploadPicImageView.si.boderColor(.xE51818, boderWidth: 1)
            tipLbl.isHidden = false
        } else {
            uploadPicImageView.si.boderColor(.black, boderWidth: 0)
            tipLbl.isHidden = true
        }

        if isbn && name && author && pic {
            //全部通过
            viewModel.UpdateAddIsbn(author: authorCell.inuputField.text ?? "", goodsName: nameCell.inuputField.text ?? "", isbn: isbnCell.inuputField.text ?? "")
        }
    }
    
    //MARK: - 提交成功->显示成功UI
    func showSubmitSucessUI() {
        routeToURL(SiSYPHEURLPathMap.routeScanScanAddBookInfoSuccess.rawValue)
        clearAllInputAndPic()
    }
    
    //MARK: - 继续提交
//    func goOnSubmitBookSucess() {
//        suppleBookSucessView.isHidden = true
//        submitBt.isHidden = false
//    }
    
    //MARK: - 预览选择的图片
    func scanSelectPicPress(urlString: String) {
        QImageBrowseView.show(
            images: [urlString],
            leftAttr: (title: "提交",
                       icon: EFIconFontSisypheTool.imageBackColor())
        ) {
            self.avatarView.show(maxPhotoCount: 1, useFrontCamera: false, allowsEdit: false)
        }
    }
    
    //MARK: - 上传图片的loading
    func addUploadLoading() {
        uploadImgLoading.isHidden = false
        let ani: CABasicAnimation = CABasicAnimation(keyPath: "transform.rotation.z")
        ani.toValue = Double.pi*2
        ani.duration = 1
        ani.repeatCount = MAXFLOAT
        uploadImgLoading.layer.add(ani, forKey: "rotateAnimation")
    }
    
    func removeUploadLoading() {
        uploadImgLoading.isHidden = true
        uploadImgLoading.layer.removeAnimation(forKey: "rotateAnimation")
    }
    
}


/// cell类型
enum LineCellType {
    case isbn,name,author
}

class SSSBLineInputCell: UIView {
    
    /// 标题
    lazy var markLbl = UILabel().then { label in
        label.textColor = .x666666
        label.font = .xMedium(14)
    }
    
    /// 输入框父
    lazy var inputSuperView = UIView().then { view in
        view.backgroundColor = .xBlack(0.04)
        view.si.viewRadius(2)
        view.si.boderColor(.xBlack(0.1), boderWidth: 1)
    }
    
    /// 输入框
    lazy var inuputField = UITextField().then { field in
        field.font = .xRegular(16)
        field.clearButtonMode = .always
        field.delegate = self
        field.rx.text.orEmpty.subscribe(onNext: { [weak self] (text) in
            guard let self = self else { return }
            //清除错误状态
            self.clearCellError()
            var temp = field.text?.disableEmojis
            if field.markedTextRange?.isEmpty ?? true {
                field.text = temp
            }
        }).disposed(by: self.rx.disposeBag)
        
    }
    
    /// 错误提示
    lazy var tipLbl = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .xE51818
        label.isHidden = true
    }
    
    /// 类型
    var cellType: LineCellType?
    
    init(type: LineCellType) {
        super.init(frame: .zero)
        cellType = type
        updateShow()
        initViews()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xF5F5F5
        initViews()
    }
    
    /// 显示内容
    func updateShow() {
        switch cellType {
        case .isbn:
            //isbn
            markLbl.text = "ISBN条码"
            inuputField.placeholder = "请输入ISBN条码"
            inuputField.keyboardType = .numberPad
            tipLbl.text = ""
            return
        case .name:
            //图书名称
            markLbl.text = "图书名称"
            inuputField.placeholder = "请输入图书名称"
            tipLbl.text = ""
            return
        default:
            //图书作者
            markLbl.text = "图书作者"
            inuputField.placeholder = "请输入作者名称"
            tipLbl.text = ""
            return
        }
    }
    
    /// 布局修改
    func initViews() {
        addSubviews([markLbl,inputSuperView,tipLbl])
        inputSuperView.addSubview(inuputField)
        markLbl.snp.makeConstraints { make in
            make.left.top.equalToSuperview()
        }
        
        inputSuperView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(40)
            make.top.equalToSuperview().offset(28)
        }
        
        tipLbl.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalTo(inputSuperView.snp.bottom).offset(2)
            make.height.equalTo(14)
        }
        
        inuputField.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.top.bottom.right.equalToSuperview()
        }
    }
    
    /// 检查校验
    public func checkInputContent() -> Bool {
        let text: String = inuputField.text?.trimmed ?? ""
        switch cellType {
        case .isbn:
            //isbn
            if inuputField.isEmpty || text.count > 13 {
                tipLbl.isHidden = false
                tipLbl.text = inuputField.isEmpty ? "你还未输入ISBN条码" : "ISBN条码格式不正确，请重新输入"
                inputSuperView.si.boderColor(.xE51818, boderWidth: 1)
                return false
            }else{
                tipLbl.isHidden = true
                inputSuperView.si.boderColor(.xBlack(0.1), boderWidth: 1)
                return true
            }
        case .name:
            //图书名称
            if inuputField.isEmpty || text.count > 50 {
                tipLbl.isHidden = false
                tipLbl.text = inuputField.isEmpty ? "你还未输入图书名称" : "字数最多不超过50个字"
                inputSuperView.si.boderColor(.xE51818, boderWidth: 1)
                return false
            }else{
                tipLbl.isHidden = true
                inputSuperView.si.boderColor(.xBlack(0.1), boderWidth: 1)
                return true
            }
        default:
            //图书作者
            if inuputField.isEmpty || text.count > 50 {
                tipLbl.isHidden = false
                tipLbl.text = inuputField.isEmpty ? "你还未输入图书作者" : "字数最多不超过50个字"
                inputSuperView.si.boderColor(.xE51818, boderWidth: 1)
                return false
            }else{
                tipLbl.isHidden = true
                inputSuperView.si.boderColor(.xBlack(0.1), boderWidth: 1)
                return true
            }
        }
    }
    
    //MARK: - 清除cell的错误状态
    func clearCellError() {
        tipLbl.isHidden = true
        inputSuperView.si.boderColor(.xBlack(0.1), boderWidth: 1)
    }
    
    //MARK: - 清除text
    public func clearText() {
        inuputField.text = ""
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}

extension SSSBLineInputCell: UITextFieldDelegate {
    
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        guard let textFieldText = textField.text,
              let rangeOfTextToReplace = Range(range, in: textFieldText) else {
            return false
        }
        let substringToReplace = textFieldText[rangeOfTextToReplace]
        let count = textFieldText.count - substringToReplace.count + string.count
        if string.count > 1 {
            
            if cellType == .isbn && !string.hasIntergater {
                //非全数字
                QToast(message: "请输入正确格式条码！")
                return false
            }
            
            guard let inputStr = textField.text else { return false}
            let newStr = inputStr.replacingCharacters(in: rangeOfTextToReplace, with: string)
            textField.text = newStr.count > (cellType == .isbn ? 13 : 50) ? String(newStr.prefix(cellType == .isbn ? 13 : 50)) : newStr
            if newStr.count > (cellType == .isbn ? 13 : 50) {
                //当字数过多，移动光标到最后
                DispatchQueue.main.async {
                    if let newPosition = textField.position(from: textField.beginningOfDocument, offset: textField.text?.count ?? 0) {
                        textField.selectedTextRange = textField.textRange(from: newPosition, to: newPosition)
                    }
                }
            }
            return false
        }
        return count <= (cellType == .isbn ? 13 : 50)
    }

    
}
