//
//  MyOrderInvoiceDetailVC.swift
//  SISYPHE
//
//  Created by AWL on 2022/1/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import PDFKit
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QiPhoneX
import SiSYPHEUIKit
import let SiSYPHEBase.kMargin
import SnapKit
import Then
import UIKit

class MyOrderInvoiceDetailVC: SBaseViewController {
    let kMaximumZoomScale: CGFloat = QiPhoneX ? 2.5 : 2.1
//    var model = InvoiceDetailModel()
    var orderCode = ""
    /// 发票地址
    var mediaUrl = ""
    private var invoiceViewModel = InvoiceOrderViewModel()
//    var section = 0
    private var url: URL?

    override func viewDidLoad() {
        super.viewDidLoad()

        customTitle = "西西弗发票服务"
        view.backgroundColor = .xFAFAFA
        viewLayout()
        bind()
    }

    private func viewLayout() {
        view.addSubview(topView)
        topView.snp.makeConstraints { make in
            make.top.equalTo(NavBarHeight)
            make.left.right.equalToSuperview()
            make.height.equalTo(RegionLimitedView.height)
        }

        view.addSubview(pdfView)
        pdfView.snp.makeConstraints { maker in
            maker.top.equalTo(topView.snp.bottom).offset(16)
            maker.left.right.equalToSuperview()
            maker.bottom.equalToSuperview()
        }

        view.addSubviews([leftButton, rightButton])
        leftButton.snp.makeConstraints { make in
            make.bottom.equalTo(-QHeightBottom - 20)
            make.left.equalTo(kMargin)
            make.height.equalTo(44)
            make.right.equalTo(self.view.snp.centerX).offset(-12)
        }
        rightButton.snp.makeConstraints { make in
            make.bottom.height.equalTo(leftButton)
            make.right.equalTo(-kMargin)
            make.left.equalTo(self.view.snp.centerX).offset(12)
        }
    }

    private func bind() {
        leftButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self, let url = self.url else { return }
            let picker = UIDocumentPickerViewController(url: url, in: .exportToService)
            picker.delegate = self
            picker.modalPresentationStyle = .formSheet
            self.present(picker, animated: true)
        }).disposed(by: rx.disposeBag)

        rightButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.invoiceViewModel.emailResend(orderCode: self.orderCode)
        }).disposed(by: rx.disposeBag)

        invoiceViewModel.resultObject.subscribe(onNext: { [weak self] result in
            guard let self = self else { return }
            self.view.dismissHud()
            switch result {
            case let .toast(message):
                QToast(message: message)
            case let .refresh(resp):
                if let resp = resp as? (Data, URL) {
                    self.url = resp.1
                    self.pdfView.document = PDFDocument(data: resp.0)
                }
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        if mediaUrl.isEmpty {
            SIToast.makeToast("文件下载地址异常", .failure)
            return
        }
        view.addHud()
        invoiceViewModel.downLoadPDFFile(url: mediaUrl, fileName: self.orderCode)
    }

    private lazy var pdfView = PDFView().then {
        $0.translatesAutoresizingMaskIntoConstraints = false
        $0.autoScales = true
    }

    private lazy var topView = RegionLimitedView().then { view in
        view.backgroundColor = UIColor.adapterColor("#FEF4F4")
        view.noticeLabel.text = "温馨提示：发票为图片预览，无法作为报销凭证；如需报销请至邮箱下载源文件"
        view.noticeLabel.textColor = .xC50000
        view.noticeLabel.font = .xRegular(12)
        view.icon.image = R.image.orderConfirmLimited()?.si.imageWithTintColor(color: .xC50000)
    }

    private lazy var leftButton = NoHighlightButton().then { button in
        button.cornerRadius = 4
        button.borderColor = UIColor.x046626
        button.borderWidth = 0.5
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.x046626, for: .normal)
        button.setTitle("保存至手机", for: .normal)
        button.backgroundColor = UIColor.white
    }

    private lazy var rightButton = NoHighlightButton().then { button in
        button.cornerRadius = 4
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(UIColor.white, for: .normal)
        button.setTitle("发送至邮箱", for: .normal)
        button.backgroundColor = .x046626
    }
}

extension MyOrderInvoiceDetailVC: UIDocumentPickerDelegate {
    func documentPicker(_ controller: UIDocumentPickerViewController, didPickDocumentsAt urls: [URL]) {
        // 保存成功
        QToast(message: "保存成功")
        debugPrint("保存成功")
    }

    func documentPickerWasCancelled(_ controller: UIDocumentPickerViewController) {
        // 用户取消选择
        debugPrint("用户取消")
    }
}
