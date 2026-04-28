//
//  SiSBaseCoreDefine.h
//  Pods
//
//  Created by SiSYPHE on 2022/6/15.
//

#ifndef SiSBaseCoreDefine_h
#define SiSBaseCoreDefine_h



typedef NS_OPTIONS (uint32_t, SiSBaseCoreLogLevels) {
    SiSBaseCoreLogLevelNone    = 0,         /// <无日志
    SiSBaseCoreLogLevelDebug   = 1 << 0,    /// <调试日志
    SiSBaseCoreLogLevelInfo    = 1 << 1,    /// <普通日志
    SiSBaseCoreLogLevelWarn    = 1 << 2,    /// <警告日志
    SiSBaseCoreLogLevelError   = 1 << 3,    /// <错误日志
    
    SiSBaseCoreLogLevelAll     = 0xFFFFFFFF,/// <全部日志
};

#endif /* SiSBaseCoreDefine_h */
