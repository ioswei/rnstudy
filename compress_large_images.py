import os
import tinify

# 设置tinify API密钥
tinify.key = "7G8k9lsHyLjttSprSKQS0XcDHNx6dbR5"


def compress_large_image(file_path):
    """压缩大于100kb的图片文件并在原地覆盖"""
    try:
        original_size = os.path.getsize(file_path)
        if original_size > 100 * 1024:  # 文件大于100kb
            # 压缩图片
            source = tinify.from_file(file_path)
            source.to_file(file_path)

            compressed_size = os.path.getsize(file_path)

            if compressed_size < original_size:
                print(f"压缩完成: {file_path}")
                print(
                    f"原始大小: {original_size / 1024:.2f} KB, 压缩后大小: {compressed_size / 1024:.2f} KB"
                )
            else:
                print(f"压缩后文件大小没有变小: {file_path}")
    except Exception as e:
        print(f"压缩失败: {file_path}, 错误: {e}")


def scan_and_compress(directory):
    """递归扫描目录并压缩大于100kb的图片文件"""
    for root, _, files in os.walk(directory):
        for file in files:
            if "build/intermediates" in root:
                continue
            if file.lower().endswith(('.png', '.jpg', '.jpeg', '.webp')):
                file_path = os.path.join(root, file)
                compress_large_image(file_path)


scan_and_compress("android")
