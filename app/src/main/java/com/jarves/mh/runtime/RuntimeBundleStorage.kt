package com.jarves.mh.runtime

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Reuses a verified bundle instead of issuing a resume request that can fail
 * with HTTP 416 when a previous download already reached the end of the file.
 */
internal fun reuseVerifiedDownload(
    archive: File,
    partial: File,
    expectedBytes: Long?,
    matchesChecksum: (File) -> Boolean,
): Boolean {
    if (archive.isFile && matchesChecksum(archive)) {
        partial.delete()
        return true
    }
    if (expectedBytes == null || !partial.isFile) return false
    val length = partial.length()
    if (length < expectedBytes) return false

    if (length == expectedBytes && matchesChecksum(partial)) {
        Files.move(partial.toPath(), archive.toPath(), StandardCopyOption.REPLACE_EXISTING)
        return true
    }
    Files.delete(partial.toPath())
    return false
}
