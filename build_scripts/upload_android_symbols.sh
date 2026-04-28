#!/bin/bash

# 初始化变量
VERSION=""
BUILD_NUMBER=""
INPUT_MAPPING=""

# 解析传入的参数
while getopts "v:b:m:" opt; do
    case $opt in
    v)
        VERSION="$OPTARG"
        ;;
    b)
        BUILD_NUMBER="$OPTARG"
        ;;
    m)
        INPUT_MAPPING="$OPTARG"
        ;;
    \?)
        echo "无效的参数: -$OPTARG" >&2
        exit 1
        ;;
    esac
done

# 检查是否提供了必要的参数
if [ -z "$VERSION" ] || [ -z "$BUILD_NUMBER" ] || [ -z "$INPUT_MAPPING" ]; then
    echo "错误: 必须提供版本号、构建号和输入映射文件路径。" >&2
    echo "用法: $0 -v <version> -b <buildNumber> -m <inputMapping>" >&2
    exit 1
fi

# 打印传入的参数（用于调试）
echo "版本号: $VERSION"
echo "构建号: $BUILD_NUMBER"
echo "输入映射: $INPUT_MAPPING"

# 在这里添加你的脚本逻辑，使用 $VERSION 和 $INPUT_MAPPING 变量
java -jar buglyqq-upload-symbol.jar -appid 34c2b0e236 -appkey 3325bc01-d5ea-4c27-a16f-a7f73a950ce8 -version "$VERSION" -buildNo "$BUILD_NUMBER" -platform Android -inputMapping "$INPUT_MAPPING"

# 示例逻辑
echo "上传符号文件: $INPUT_MAPPING 使用版本: $VERSION"
