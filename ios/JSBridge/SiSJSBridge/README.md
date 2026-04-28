# SiSJSAPIs 开发文档

> SiS H5容器中JSAPI

## 目录

 ```file
 SiSJSBeidge														
 	|--LICENSE							
 	|--README.md
 	|--SiSJSAPIs
 			|--SiSJSAPIs_Common、SiSJSAPIs_Location、SiSJSAPIs_QMUI...
 			|--LICENSE
 			|--SiSJSAPIs_Common.podspec、SiSJSAPIs_Location.podspec、SiSJSAPIs_QMUI.podspec ...
 	|--SiSJSAPIs.podspec
 	|--SiSJSBridge.podspec
 
 ```

| 内容项                                                     | 介绍                                     |
| ---------------------------------------------------------- | ---------------------------------------- |
| SiSJSBeidge                                                | SDK根目录                                |
| SiSJSBeidge/LICENSE                                        | 打包后的SiSJSBeidge license              |
| SiSJSBeidge/README.md                                      | SDK说明文档                              |
| SiSJSBeidge/SiSJSAPIs                                      | JSApi代码                                |
| SiSJSBeidge/SiSJSAPIs.podspec                              | cocoapods 文件                           |
| SiSJSBeidge/SiSJSBeidge.podspec                            | cocoapods 文件                           |
| SiSJSBeidge/SiSJSAPIs/SiSJSAPIs_Common、SiSJSAPIs_Location | JSAPI子库，根据依赖进行划分              |
| SiSJSBeidge/SiSJSAPIs/LICENSE                              | 为避免打包扩展库时警告创建的文件，非必需 |
| SiSJSBeidge/SiSJSAPIs/SiSJSAPIs_Common.podspec...          | 扩展库的打包文件                         |



## 注意事项

- `SiSJSAPIs_Common.podspec`...等文件是必需的。缺少它无法打包对效应的`libSiSJSAPIs_Common.a`等扩展库；应该在其中指明它所依赖的第三方库文件
- `SiSJSBeidge/SiSJSAPIs.podspec`是一个SDK开发使用的.podspec文件，目的是在使用`AutoPackager`自动打包脚本是，自动对其他`SiSJSAPIs_Common`、`SiSJSAPIs_Location`依赖库也进行打包
- SiSJSAPIs使用了**替代SiSJSAPIs.podspec**和**依赖包归档脚本**。版本升级时需要修改**替代SiSJSAPIs.podspec**
- 新添加模块，需要在**依赖包归档脚本**中同时**添加**新模块

## 关于自动打包脚本

- `AutoPackager/setup_custom/SiSJSAPIs.py`是`SiSJSAPIs`的归档脚本，负责合并子库
- `AutoPackager/replaced_podspecs/SiSJSAPIs.podspec`是对外输出的`SiSJSAPIs.podspec`



