//
//  SiSJSBridgeDebug.h
//  SiSSecure
//
//  Created by SiSYPHE on 4/1/2018.
//  Copyright © 2018 SiSYPHE. All rights reserved.
//

#ifndef SiSJSBridgeDebug_h
#define SiSJSBridgeDebug_h

#import "SiSJSBridgeConfiguration.h"
#import "SiSBaseCore.h"

#define JSB_DEBUG(_format_, ...)     JSB_LOG(SiSBaseCoreLogLevelDebug, _format_, ##__VA_ARGS__)
#define JSB_INFO(_format_, ...)      JSB_LOG(SiSBaseCoreLogLevelInfo, _format_, ##__VA_ARGS__)
#define JSB_WARN(_format_, ...)      JSB_LOG(SiSBaseCoreLogLevelWarn, _format_, ##__VA_ARGS__)
#define JSB_ERROR(_format_, ...)     JSB_LOG(SiSBaseCoreLogLevelError, _format_, ##__VA_ARGS__)

#define JSB_TRACE_DEBUG(_format_, ...)     JSB_TRACE_LOG(SiSBaseCoreLogLevelDebug, _format_, ##__VA_ARGS__)
#define JSB_TRACE_INFO(_format_, ...)      JSB_TRACE_LOG(SiSBaseCoreLogLevelInfo, _format_, ##__VA_ARGS__)
#define JSB_TRACE_WARN(_format_, ...)      JSB_TRACE_LOG(SiSBaseCoreLogLevelWarn, _format_, ##__VA_ARGS__)
#define JSB_TRACE_ERROR(_format_, ...)     JSB_TRACE_LOG(SiSBaseCoreLogLevelError, _format_, ##__VA_ARGS__)


/**
 @brief 是否控制台输出&写入xLog日志，应该使用`GCC_PREPROCESSOR_DEFINITIONS` `SiS_LOG_ENABLED=1`来打开日志
 */
#ifndef SiS_LOG_ENABLED
#define SiS_LOG_ENABLED 0
#endif

#if SiS_LOG_ENABLED
#define JSB_LOG(_level_, _format_, ...)                                                 \
do{\
    if (([SiSJSBridgeConfiguration logLevels] & _level_) > 0) {                              \
        NSString *aMessage = [NSString stringWithFormat:_format_, ##__VA_ARGS__, nil];       \
        [SiSBaseCore printWithLevel:_level_ moduleName:@"SiSJSBridge" className:[NSString stringWithUTF8String:__FILE_NAME__] message:aMessage];\
    }                                                                                        \
    JSB_TRACE_LOG(_level_, _format_, ##__VA_ARGS__)\
} while(0);
#else
#define JSB_LOG(_level_, _format_, ...)
#endif

/**
 @brief 是否写入xLog日志，应该使用`GCC_PREPROCESSOR_DEFINITIONS` `SiS_LOG_ENABLED=1`来打开日志
 */
#ifndef SiS_LOG_XLOG_ENABLED
#define SiS_LOG_XLOG_ENABLED 1
#endif

#if SiS_LOG_XLOG_ENABLED
#define JSB_TRACE_LOG(_level_, _format_, ...)\
do{\
    NSString *aMessage = [NSString stringWithFormat:_format_, ##__VA_ARGS__, nil];          \
    [SiSBaseCore traceWithLevel:_level_ moduleName:"SiSJSBridge" fileName:__FILE_NAME__ lineNumber:__LINE__ funcName:__FUNCTION__ message:aMessage];\
} while(0);
#else
#define JSB_TRACE_LOG(_level_, _format_, ...)
#endif


/**
 版本输出，通过流水线打包时，值会被改写
 */
#ifndef SiSJSBRIDGE_SDK_PVERSION
#define SiSJSBRIDGE_SDK_PVERSION 1
#endif

#ifndef SiSJSBRIDGE_SDK_CVERSION
#define SiSJSBRIDGE_SDK_CVERSION 0
#endif

#ifndef SiSJSBRIDGE_SDK_HVERSION
#define SiSJSBRIDGE_SDK_HVERSION 0
#endif

#ifndef SiSJSBRIDGE_SDK_TVERSION
#define SiSJSBRIDGE_SDK_TVERSION 0
#endif

#endif /* SiSJSBridgeDebug_h */
