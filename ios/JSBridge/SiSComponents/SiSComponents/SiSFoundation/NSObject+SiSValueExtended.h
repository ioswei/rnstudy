//
//  NSObject+SiSValueExtended.h
//  SiSSecure
//
//  Created by SiSYPHE on 4/29/15.
//  Copyright (c) 2015 SiSYPHE. All rights reserved.
//

#import <Foundation/Foundation.h>

/**
 * NSObject的取值扩展，
 * 当(id)self可以取得指定类型值时，返回指定类型值，
 * 否则返回defaultValue。
 *
 * 在以下场景中，保证值类型安全和取值安全：
 * 1. 读取Database数据
 * 2. 反序列化Data数据
 *      (如Plist、NSKeyedArchiver等)
 * 3. 反序列化JSON数据
 *      (如Push解析、JSBridge数据解析等)
 * 4. 反序列化XML数据
 * 5. ...
 */

FOUNDATION_EXPORT
NSNumber *SiSNumberValue(id object, NSNumber *defaultValue);
FOUNDATION_EXPORT
NSString *SiSStringValue(id object, NSString *defaultValue);
FOUNDATION_EXPORT
NSDictionary *SiSDictionaryValue(id object, NSDictionary *defaultValue);
FOUNDATION_EXPORT
NSArray *SiSArrayValue(id object, NSArray *defaultValue);
FOUNDATION_EXPORT
NSData *SiSDataValue(id object, NSData *defaultValue);

FOUNDATION_EXPORT
double SiSDoubleValue(id object, double defaultValue);
FOUNDATION_EXPORT
float SiSFloatValue(id object, float defaultValue);
FOUNDATION_EXPORT
int SiSIntValue(id object, int defaultValue);
FOUNDATION_EXPORT
NSInteger SiSIntegerValue(id object, NSInteger defaultValue);
FOUNDATION_EXPORT
long long SiSLongLongValue(id object, long long defaultValue);
FOUNDATION_EXPORT
BOOL SiSBoolValue(id object, BOOL defaultValue);

