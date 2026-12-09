package de.darkatra.bfme2.ini.declarations

import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.project.Project
import com.intellij.openapi.roots.ProjectRootModificationTracker
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.vfs.VirtualFileManager
import com.intellij.psi.search.FilenameIndex
import com.intellij.psi.util.CachedValueProvider
import com.intellij.psi.util.CachedValuesManager
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * The labels of the game's string tables in the project and the additional directories: text `.str` files (a label line, the quoted
 * text and `END`) and binary `.csf` files.
 */
object SageEngineIniStringTable {

    private val log = logger<SageEngineIniStringTable>()

    /**
     * The labels by their uppercase form, the engine looks them up case-insensitively. Empty if the project has no string table.
     */
    fun labels(project: Project): Map<String, String> {
        return CachedValuesManager.getManager(project).getCachedValue(project) {
            val scope = SageEngineIniSources.scope(project)
            val files = (FilenameIndex.getAllFilesByExt(project, "str", scope) + FilenameIndex.getAllFilesByExt(project, "csf", scope)).toList()
            val labels = files.flatMap(::readLabels).associateBy { it.uppercase() }
            CachedValueProvider.Result.create(
                labels,
                VirtualFileManager.VFS_STRUCTURE_MODIFICATIONS,
                ProjectRootModificationTracker.getInstance(project),
                *files.toTypedArray()
            )
        }
    }

    private fun readLabels(file: VirtualFile): List<String> {
        return try {
            val bytes = file.contentsToByteArray()
            if (file.extension.equals("csf", ignoreCase = true)) csfLabels(bytes) else strLabels(String(bytes, Charsets.ISO_8859_1))
        } catch (e: IOException) {
            log.warn("Could not read the string table ${file.path}", e)
            emptyList()
        }
    }

    internal fun strLabels(text: String): List<String> {
        val labels = mutableListOf<String>()
        var inEntry = false
        text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("//") }.forEach { line ->
            when {
                !inEntry -> {
                    labels += line.substringBefore(' ').substringBefore('\t')
                    inEntry = true
                }

                line.equals("END", ignoreCase = true) -> inEntry = false
            }
        }
        return labels
    }

    // a " FSC" header, then " LBL" entries, each followed by its " RTS" strings or "WRTS" strings with an extra value
    internal fun csfLabels(bytes: ByteArray): List<String> {
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        if (bytes.size < CSF_HEADER_SIZE || String(bytes, 0, 4, Charsets.ISO_8859_1) != " FSC") {
            return emptyList()
        }

        buffer.position(8)
        val labelCount = buffer.getInt()
        buffer.position(CSF_HEADER_SIZE)
        val labels = mutableListOf<String>()
        try {
            repeat(labelCount) {
                if (buffer.tag() != " LBL") {
                    return labels
                }
                val stringCount = buffer.getInt()
                labels += buffer.ascii(buffer.getInt())
                repeat(stringCount) {
                    val tag = buffer.tag()
                    buffer.skip(buffer.getInt() * 2)
                    if (tag == "WRTS") {
                        buffer.skip(buffer.getInt())
                    }
                }
            }
        } catch (e: RuntimeException) {
            log.warn("Truncated string table after ${labels.size} labels", e)
        }
        return labels
    }

    private fun ByteBuffer.tag(): String = ascii(4)

    private fun ByteBuffer.ascii(length: Int): String {
        val bytes = ByteArray(length)
        get(bytes)
        return String(bytes, Charsets.ISO_8859_1)
    }

    private fun ByteBuffer.skip(length: Int) {
        position(position() + length)
    }

    private const val CSF_HEADER_SIZE = 24
}
