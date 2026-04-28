//
//  BookService.swift
//  AIChat
//
//  Created by LuoHuanyu on 2024/11/4.
//

import UIKit
import SwiftUI

var bookService: BookSerivceProvider {
    NewSearchViewModel.shareInteface
}

var userService: UserSerivceProvider {
    AIChatUserSerivceProvider()
}

var commonService: CommonSerivceProvider {
    AIChatCommonSerivceProvider.share

}
