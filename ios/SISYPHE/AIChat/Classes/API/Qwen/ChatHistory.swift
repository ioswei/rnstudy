//
//  ChatHistory.swift
//  SISYPHE
//
//  Created by blank on 2025/2/28.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

public struct ChatHistoryPageInput: Codable {
    public var pageNum: Int
    public var pageSize: Int
    init(pageNum: Int, pageSize: Int) {
        self.pageNum = pageNum
        self.pageSize = pageSize
    }
}

public struct ChatHistoryDeleteInput: Codable {
    public var conversationId: String
    init(conversationId: String) {
        self.conversationId = conversationId
    }
}

public struct ChatHistoryInfoInput: Codable {
    public var conversationId: String
    init(conversationId: String) {
        self.conversationId = conversationId
    }
}
