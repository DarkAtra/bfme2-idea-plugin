package de.darkatra.bfme2.ini.model.common

/**
 * Properties named by a slot number, e.g. `1 = Command_ConstructElvenWarrior` in a `CommandSet`.
 *
 * @param range the slot numbers the engine knows, `null` if any number is accepted
 */
class SageIniNumberedSlots<in T, V>(
    val type: SageIniValueType<V>,
    val range: IntRange? = null,
    val get: (T) -> Map<Int, V>,
) {

    fun slot(index: Int): SageIniProperty<T, V?>? {
        if (range != null && index !in range) {
            return null
        }
        return SageIniProperty(index.toString(), type) { get(it)[index] }
    }
}
