#!/bin/bash

# 初始化变量
VERSION=""
INPUT_SYMBOL=""

# 解析传入的参数
while getopts "v:i:" opt; do
    case $opt in
    v)
        VERSION="$OPTARG"
        ;;
    i)
        INPUT_SYMBOL="$OPTARG"
        ;;
    \?)
        echo "无效的参数: -$OPTARG" >&2
        exit 1
        ;;
    esac
done

# 检查是否提供了必要的参数
if [ -z "$VERSION" ] || [ -z "$INPUT_SYMBOL" ]; then
    echo "错误: 必须提供版本号和输入符号文件路径。" >&2
    echo "用法: $0 -v <version> -i <inputSymbol>" >&2
    exit 1
fi

# 打印传入的参数（用于调试）
echo "版本号: $VERSION"
echo "输入符号: $INPUT_SYMBOL"

# 在这里添加你的脚本逻辑，使用 $VERSION 和 $INPUT_SYMBOL 变量
java -jar buglyqq-upload-symbol.jar -appid 3eea97b5cf -appkey 1cb05217-bcad-422a-8275-4c745566a4df -version "$VERSION" -platform IOS -inputSymbol "$INPUT_SYMBOL"

# 示例逻辑
echo "上传符号文件: $INPUT_SYMBOL 使用版本: $VERSION"
