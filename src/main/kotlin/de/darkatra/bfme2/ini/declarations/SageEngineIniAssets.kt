package de.darkatra.bfme2.ini.declarations

import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.project.Project
import com.intellij.openapi.roots.ProjectRootModificationTracker
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.vfs.VirtualFileManager
import com.intellij.psi.search.FilenameIndex
import com.intellij.psi.util.CachedValueProvider
import com.intellij.psi.util.CachedValuesManager
import de.darkatra.bfme2.InvalidDataException
import de.darkatra.bfme2.big.BigArchive
import java.io.IOException

/**
 * The model and sound files of the project and the additional directories, loose or packed in `.big` archives, by their lowercase name
 * without directory and extension, e.g. `huelvnwar_skn` for `art/w3d/hu/huelvnwar_skn.w3d`.
 *
 * @param hasArchives whether any `.big` archive could be read. Without the game's archives most assets are unknown.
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
                val namesPerArchive = archives.map(::archivedNames).filter { it.isNotEmpty() }
                val names = looseFiles.map { it.name } + namesPerArchive.flatten()

                val assets = SageEngineIniAssets(
                    models = names.namesWithExtension(modelExtensions),
                    sounds = names.namesWithExtension(soundExtensions),
                    hasArchives = namesPerArchive.isNotEmpty()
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

        // only the file table of the archives is read, the archives of the game are several hundred megabytes large
        private fun archivedNames(archive: VirtualFile): List<String> {
            val path = archive.fileSystem.getNioPath(archive)
            if (path == null) {
                log.warn("Could not read the archive ${archive.path}, it isn't on the local file system")
                return emptyList()
            }
            return try {
                BigArchive.from(path).entries.map { it.name }
            } catch (e: IOException) {
                log.warn("Could not read the archive ${archive.path}", e)
                emptyList()
            } catch (e: IllegalStateException) {
                log.warn("${archive.path} isn't a valid archive", e)
                emptyList()
            } catch (e: InvalidDataException) {
                log.warn("${archive.path} isn't a valid archive", e)
                emptyList()
            }
        }
    }
}
