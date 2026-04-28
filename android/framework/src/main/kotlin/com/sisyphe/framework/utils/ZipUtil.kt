package com.sisyphe.framework.utils

import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

object ZipUtils {


    fun unzip(zipFile: File, outputFolder: File, callback: (Boolean, String) -> Unit) {
        if (!zipFile.exists()) {
            callback(false, "Zip file does not exist: ${zipFile.absolutePath}")
            return
        }

        if (!outputFolder.exists()) {
            if (!outputFolder.mkdirs()) {
                callback(false, "Could not create output directory: ${outputFolder.absolutePath}")
                return
            }
        }

        try {
            ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
                var zipEntry: ZipEntry?
                while (zis.nextEntry.also { zipEntry = it } != null) {
                    val newFile = File(outputFolder, zipEntry!!.name)

                    // 创建所有非存在的父文件夹
                    val parent = newFile.parentFile
                    if (!parent.exists()) {
                        parent.mkdirs()
                    }

                    if (zipEntry!!.isDirectory) {
                        newFile.mkdir()
                    } else {
                        FileOutputStream(newFile).use { fos ->
                            zis.copyTo(fos)
                        }
                    }
                    zis.closeEntry()
                }
            }
            callback(true, "Unzip completed successfully.")
        } catch (e: IOException) {
            callback(false, "IOException occurred: ${e.message}")
        } catch (e: FileNotFoundException) {
            callback(false, "File not found: ${e.message}")
        }
    }
}
