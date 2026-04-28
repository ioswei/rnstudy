//
//  SiSBaseCore.h
//  SiSBaseCore
//
//  Created by SiSYPHE on 2022/6/15.
//

#import <Foundation/Foundation.h>
#import "SiSBaseCoreDefine.h"

NS_ASSUME_NONNULL_BEGIN

@protocol SiSBaseCore <NSObject>
// Store
/**
 @brief 当前的工作路径，统一当前文件结构
 */
- (NSString *)workSpace;
/**
 @brief 使用的UserDefalut，统一当前使用的UserDefault
 */
- (NSUserDefaults *)userDefault;

// Network
/**
 @brief 网络请求接口
 */
- (id)networkHelper;

@end


typedef void (*SiSBaseCoreLoggerRep)(SiSBaseCoreLogLevels level,
                                     const char *module,
                                     const char *fileName,
                                     int lineNumber,
                                     const char *funcName,
                                     NSString *message);

@interface SiSBaseCore : NSObject<SiSBaseCore>

@property (nonatomic, copy) NSString *workSpace;
@property (nonatomic, strong) NSUserDefaults *userDefault;
@property (nonatomic, strong) id networkHelper;

/**
 @brief 设置日志追踪回调函数指针。通过指定回调函数来对实现日志文件存储功能。
 */
@property (class, nonatomic, nullable)SiSBaseCoreLoggerRep SiSBaseCoreLoggerRep;

/**
 @brief 是否允许BaseCore对控制台日志进行拦截。默认YES。
 */
@property (class, nonatomic, assign) BOOL allowBaseCoreLogFilter;

/**
 @brief 日志输出方式。通过指定日志输出方式来全局设置日志输出，方便进行日志筛选。仅在allowBaseCoreLogFilter=YES时有效，仅对控制台日志有效。默认为SiSBaseCoreLogLevelNone。
 */
@property (class, nonatomic, assign) SiSBaseCoreLogLevels SiSLogOptions;

+ (SiSBaseCore *)shareBaseCore;

#pragma mark - Logger
/**
 @brief 日志追踪，统一日志追踪规范，方便对接日志组件
 */
+ (void)traceWithLevel:(SiSBaseCoreLogLevels)logLevel
            moduleName:(const char*)moduleName
              fileName:(const char*)fileName
            lineNumber:(int)lineNumber
              funcName:(const char*)funcName
               message:(NSString *)message;

/**
 @brief 控制台日志打印
 */
+ (void)printWithLevel:(SiSBaseCoreLogLevels)logLevel
            moduleName:(NSString *)moduleName
             className:(NSString *)className
               message:(NSString *)message;

@end


NS_ASSUME_NONNULL_END
