//
//  Conversation.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

class Conversation: Codable, Identifiable {
    var id: UUID = UUID()
    var createdAt: Date = .init()
    var updatedAt: Date = .init()
    var messages: [Message] = []
    
    var summary: Summary = .init(title: "新建会话", summary: "")
    
    struct Summary: Codable {
        let title: String
        let summary: String
        init(title: String, summary: String) {
            self.title = title
            self.summary = summary
        }
    }
    
    var isEmpty: Bool {
        messages.isEmpty
    }
}


extension Date {
    /// 格式化日期
    /// - Returns: 如果是今天仅显示时间（HH:mm:ss），其他日期显示完整日期（yyyy-MM-dd HH:mm:ss）
    func formattedDisplay() -> String {
        let formatter = DateFormatter()
        let calendar = Calendar.current
        
        if calendar.isDateInToday(self) {
            formatter.dateFormat = "HH:mm:ss"
        } else {
            formatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
        }
        
        return formatter.string(from: self)
    }
}
