package de.darkatra.bfme2.ini.declarations

import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.project.Project
import com.intellij.openapi.roots.ProjectRootModificationTracker
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.vfs.VirtualFileManager
import com.intellij.psi.search.FilenameIndex
import com.intellij.psi.util.CachedValueProvider
import com.intellij.psi.util.CachedValuesManager
import java.io.DataInputStream
import java.io.IOException

/**
 * The model and sound files of the project and the additional directories, loose or packed in `.big` archives, by their lowercase name
 * without directory and extension, e.g. `huelvnwar_skn` for `art/w3d/hu/huelvnwar_skn.w3d`.
 *
 * @param hasArchives whether any `.big` archive was found. Without the game's archives most assets are unknown.
 */
class SageEngineIniAssets(val models: Set<String>, val sounds: Set<String>, val hasArchives: Boolean) {

    companion object {

        private val log = logger<SageEngineIniAssets>()

        private val modelExtensions = setOf("w3d")
        private val soundExtensions = setOf("wav", "mp3")

        fun of(project: Project): SageEngineIniAssets {
            return CachedValuesManager.getManager(project).getCachedValue(project) {
                val scope = SageEngineIniSources.scope(project)
                val archives = FilenameIndex.getAllFilesByExt(project, "big", scope).toList()
                val looseFiles = (modelExtensions + soundExtensions).flatMap { FilenameIndex.getAllFilesByExt(project, it, scope) }
                val names = looseFiles.map { it.name } + archives.flatMap(::archivedNames)

                val assets = SageEngineIniAssets(
                    models = names.namesWithExtension(modelExtensions),
                    sounds = names.namesWithExtension(soundExtensions),
                    hasArchives = archives.isNotEmpty()
                )
                CachedValueProvider.Result.create(
                    assets,
                    VirtualFileManager.VFS_STRUCTURE_MODIFICATIONS,
                    ProjectRootModificationTracker.getInstance(project),
                    *archives.toTypedArray()
                )
            }
        }

        private fun List<String>.namesWithExtension(extensions: Set<String>): Set<String> {
            return asSequence()
                .map { it.substringAfterLast('\\').substringAfterLast('/').lowercase() }
                .filter { it.substringAfterLast('.', "") in extensions }
                .map { it.substringBeforeLast('.') }
                .toSet()
        }

        private fun archivedNames(archive: VirtualFile): List<String> {
            return try {
                archive.inputStream.use { archivedNames(DataInputStream(it.buffered())) }
            } catch (e: IOException) {
                log.warn("Could not read the archive ${archive.path}", e)
                emptyList()
            }
        }

        // "BIGF" or "BIG4", the archive size, then the file count and the header size in big-endian, then per file its offset, size and a
        // zero-terminated name. Only the header is read, the archives of the game are several hundred megabytes large.
        internal fun archivedNames(input: DataInputStream): List<String> {
            val magic = ByteArray(4).also { input.readFully(it) }.toString(Charsets.ISO_8859_1)
            if (magic != "BIGF" && magic != "BIG4") {
                return emptyList()
            }
            input.readInt()
            val fileCount = input.readInt()
            input.readInt()
            return List(fileCount) {
                input.readInt()
                input.readInt()
                generateSequence { input.readByte() }.takeWhile { it != 0.toByte() }.toList().toByteArray().toString(Charsets.ISO_8859_1)
            }
        }
    }
}
