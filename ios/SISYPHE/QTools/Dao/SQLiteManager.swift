//
//  SQLiteManager.swift
//  SISYPHE
//
//  Created by AWL on 2021/3/11.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//  数据库管理类

import class SiSYPHEBase.DebugLogTool
import UIKit
import FMDB


///数据存储标识
let sql_dbName = "model.db"
let sql_commonTName = "t_common"
let sql_chatTName = "t_chat"

class SQLiteManager: NSObject {

    static let sharedInstance = SQLiteManager()

    var queue: FMDatabaseQueue!

    override init() {
        super.init()
        self.initialize()
    }

    // 初始化
    func initialize() {

        // 1.根据传入的数据库名称拼接数据库路径
        let path = sql_dbName.si.docDir()
        debugPrint(path)
        // 2.创建数据库对象
        // 注意: 如果是使用FMDatabaseQueue创建数据库对象, 那么就不用打开数据库
        queue = FMDatabaseQueue(path: path)

        // 4.创建表
        creatTable()
    }

    private func creatTable() {
        ///创建t_common表
        var sql = "create table IF NOT EXISTS \(sql_commonTName) (id TEXT PRIMARY KEY ,content blob, userId TEXT,type TEXT);"
        ///创建t_chat表
        sql += """
        CREATE TABLE IF NOT EXISTS \(sql_chatTName) (
            msgID TEXT,
            myUserCode TEXT,
            otherUserCode TEXT,
            imageURLString TEXT,
            timestamp REAL,
            PRIMARY KEY (msgID, myUserCode, otherUserCode)
        );
        """

        queue.inDatabase { (sqlDB) in
            let result = sqlDB.executeStatements(sql)
            if !result {
                DebugLogTool.sDebugPrint("[sqlite] 创建表失败")
            }
        }

    }

}


