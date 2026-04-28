//
//  InvoiceEnterpriseView.swift
//  SISYPHE
//
//  Created by AWL on 2022/1/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  开票详情-企业

import UIKit
import SnapKit
import SwifterSwift

import Then
import RxCocoa

class InvoiceEnterpriseView: InvoiceBaseView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.contentView.addSubviews([codeField,moreChooseView,bankField,bankAccountField,adressField,phoneField])
        codeField.snp.makeConstraints { make in
            make.left.right.height.equalTo(invoiceTopView)
            make.top.equalTo(nameField.snp.bottom)
        }

        moreChooseView.snp.makeConstraints { make in
            make.left.right.equalTo(invoiceTopView)
            make.height.equalTo(44)
            make.top.equalTo(codeField.snp.bottom)
        }

        /// 重新绘制
        emailField.snp.remakeConstraints { make in
            make.left.right.height.equalTo(invoiceTopView)
            make.top.equalTo(moreChooseView.snp.bottom)
        }
    }
}
