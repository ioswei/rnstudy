//
//  CommonDao.swift
//  SISYPHE
//
//  Created by AWL on 2021/3/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//  通用数据存储


import protocol HandyJSON.HandyJSON
import class HandyJSON.JSONDeserializer
import class SiSYPHEBase.DebugLogTool
import UIKit

class CommonDao: NSObject {

    /** Example
     //字符串存储
     //        let saveSting = "saveSting"
     //        let saveValue = "saveValue2"
     //        CommonDao.sharedInstance.saveDB(key: saveSting, value: saveValue)
     //        ChatDao.sharedInstance.saveDB(key: saveSting, value: saveValue, time: "YYYY-MM-DD HH:MM:SS")
     //
     //
     //       let result = CommonDao.sharedInstance.queryDB(key: saveSting).first
     //        let result = ChatDao.sharedInstance.queryDBAll().first
     //        if let result = result {
     //            debugPrint(result)
     //        }

     //字典存储
     //        let saveDic = "saveDic"
     //        let saveValue = ["id":111,"age":20,"name":"你好"] as [String : Any]
     //       //CommonDao.sharedInstance.saveDB(key: saveDic, value: saveValue)
     //        ChatDao.sharedInstance.saveDB(key: saveDic, value: saveValue, time: "YYYY-MM-DD HH:MM:SS")
     //
     //      //let result = CommonDao.sharedInstance.queryDB(key: saveDic).first
     //        let result = ChatDao.sharedInstance.queryDBAll()
     //        debugPrint(result)

     //字典存储
     //        let saveValue = ["id":111,"age":20,"name":"你好"] as [String : Any]

     //字典数组存储
     //        let saveModel = "saveModel"
     //        let saveValue = ["id":111,"age":20,"name":"你好"] as [String : Any]
     //        let array = [saveValue,saveValue]
     //
     //        CommonDao.sharedInstance.saveDB(key: saveModel, value: array)
     //        let result = CommonDao.sharedInstance.queryDB(key: saveModel).first
     //        if let result = result as? [[String : Any]] {
     //            guard let objectArray = JSONDeserializer<Person>.deserializeModelArrayFrom(array: result) as? [Person] else {return true}
     //            debugPrint(objectArray)
     //        }

     //对象转字典,然后存储
     //        let saveModel = "saveModel"
     //        if let json = Person().toJSON() {
     //            CommonDao.sharedInstance.saveDB(key: saveModel, value: json)
     //        }
     //        let result = CommonDao.sharedInstance.queryDB(key: saveModel).first
     //        if let result = result as? [String : Any], let captchaModel = Person.deserialize(from: result) {
     //            debugPrint(captchaModel)
     //        }

     //删除
     //        let saveModel = "saveDic"
     ////        CommonDao.sharedInstance.deleteDB(key: saveModel)
     //        if ChatDao.sharedInstance.deleteDB(key: saveModel) {
     //            DebugLogTool.sDebugPrint("删除成功")
     //        }
     **/

    static let sharedInstance:CommonDao = {
        let dao = CommonDao()
        return dao
    }()

    /// 保存或更新某条记录
    /// - parameter key: 唯一标识
    /// - parameter value: 符合 coding的,例如字典||字符串都可以
    /// - parameter userId: 用户ID
    /// - parameter tableName: 表名
    @discardableResult
    func saveDB(key: String, value: Any, userId: String = "", tableName:String = sql_commonTName) -> Bool {

        if key.count == 0 {
            return false
        }

        let data = try? NSKeyedArchiver.archivedData(withRootObject: value, requiringSecureCoding: false)
        
        let sql = "INSERT OR REPLACE INTO \(tableName)" +
            "(id, content, userId)" +
            "VALUES" +
            "(?, ?, ?);"

        var success = true
        SQLiteManager.sharedInstance.queue.inDatabase { (sqlDB) in
            success = sqlDB.executeUpdate(sql, withArgumentsIn: [key, data as Any, userId])
            if !success {
                DebugLogTool.sDebugPrint("saveDBKey失败")
            }
        }

        return success

    }

    /// 保存或更新n条某条记录
    /// - parameter userId: 当前登录用户的 id
    /// - parameter array:  从网路获取的`字典的数组`
    /// - parameter tableName: 表名
    func saveDB(array:[[String:Any]], userId: String = "", tableName:String = sql_commonTName){

        if array.count == 0 {
            return
        }

        let sql = "INSERT OR REPLACE INTO \(tableName)" +
            "(id,content,userId)" +
            "VALUES" +
            "(?, ?, ?);"


        SQLiteManager.sharedInstance.queue.inTransaction { (sqlDB, rollBack) in

            for dict in array {

                guard let url = dict["url"] as? String else { continue }
                let data = try? NSKeyedArchiver.archivedData(withRootObject: dict, requiringSecureCoding: false)
                if sqlDB.executeUpdate(sql, withArgumentsIn: [url, data as Any , userId]) == false {

                    DebugLogTool.sDebugPrint("需要回滚")
                    // 需要回滚 *rollback = YES;
                    rollBack.pointee = true
                    break
                }

            }

        }

    }

    /// 查询某条记录
    /// - parameter key: 唯一标识
    /// - parameter userId: 当前登录用户的 id
    /// - parameter tableName: 表名
    @discardableResult
    func queryDB(key: String, userId: String = "", tableName:String = sql_commonTName) -> [Any]{
        var returnArray: [Any] = []

        SQLiteManager.sharedInstance.queue.inDatabase{ (sqlDB) in

            let sql = "SELECT * FROM \(tableName) WHERE id = ? And userId = ?"

            let tempResultSet = sqlDB.executeQuery(sql, withArgumentsIn: [key,userId])

            guard let resultSet = tempResultSet else { return }

            while resultSet.next() {
                guard let dicData = resultSet.data(forColumn: "content") else { continue }
                guard let value = try? NSKeyedUnarchiver.unarchivedObject(
                    ofClasses: [NSArray.self, NSDictionary.self, NSString.self], from: dicData
                ) else { continue }
                returnArray.append(value)
            }
        }

        return returnArray
    }

    /// 删除某条记录
    /// - parameter key: 唯一标识
    /// - parameter userId: 用户ID
    /// - parameter tableName: 表名
    @discardableResult
    func deleteDB(key: String, userId: String = "", tableName:String = sql_commonTName) -> Bool {

        var success = true
        SQLiteManager.sharedInstance.queue.inDatabase{ (sqlDB) in

            let sql = "DELETE FROM \(tableName) WHERE id = ? And userId = ?"
            success = sqlDB.executeUpdate(sql, withArgumentsIn: [key,userId])

            if !success {
                DebugLogTool.sDebugPrint("deleteDBKey失败")
            }

        }

        return success
    }

    /// 判断是否存在字段，如果不存在，则添加；
    /// - parameter column: 是否存在的列名
    /// - parameter tableName: 列名所在的表名
    static func columnExists(column:String, tableName:String){

        // 判断表中是否包含某个字段
        SQLiteManager.sharedInstance.queue.inDatabase { (sqlDB) in
            if !sqlDB.columnExists(column, inTableWithName: tableName) {

                let sql = "ALTER TABLE \(tableName) ADD \(column) TEXT"
                if !sqlDB.executeUpdate(sql, withArgumentsIn: []) {
                    DebugLogTool.sDebugPrint("ALTER TABLE失败")
                }

            }

        }

    }


}
