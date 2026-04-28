package com.sisyphe.toolkit

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * 文件复制
 *
 * @param srcFile 源文件
 * @param destFile 目标文件
 */
@Throws(NoSuchFileException::class, FileTypeIllegalException::class)
fun copy(srcFile: File, destFile: File) {
    if (srcFile.exists()) {
        val fis = FileInputStream(srcFile)
        if (destFile.exists()) {
            if (destFile.isFile) {
                val fos = FileOutputStream(destFile)
                fis.copyTo(fos)
                fos.flush()
                fos.close()
                fis.close()
            } else {
                throw FileTypeIllegalException(file = destFile, reason = "The path ${destFile.absolutePath} is not file.")
            }
        } else {
            throw NoSuchFileException(file = destFile)
        }
    } else {
        throw NoSuchFileException(file = srcFile)
    }
}

fun createFile(destFile: File, fileType: FileType) {
    if (!destFile.exists()) {
        when (fileType) {
            FileType.FILE -> {
                if (false == destFile.parentFile?.exists()) {
                    destFile.parentFile?.mkdirs()
                }
                destFile.createNewFile()
            }

            FileType.DIRECTION -> {
                destFile.mkdirs()
            }
        }
    }
}

enum class FileType {
    FILE,
    DIRECTION
}