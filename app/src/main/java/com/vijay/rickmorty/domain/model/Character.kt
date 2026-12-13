package com.vijay.rickmorty.domain.model

/**
 * DOMAIN MODEL. This is the app's own idea of a "character".
 *
 * Notice what is NOT here:
 *  - no @Serializable / @SerialName  -> the domain doesn't care how JSON looks
 *  - no Room @Entity                  -> the domain doesn't care how it's stored (see CharacterEntity)
 *  - no Compose types                 -> the domain doesn't care how it's drawn
 *
 * If the backend renames a JSON field tomorrow, only the DTO + mapper in the
 * data layer change. Every ViewModel and screen that uses [Character] is untouched.
 *
 * (Name note: Kotlin auto-imports java.lang.* on the JVM, which has its own `Character`.
 * An explicit `import com.vijay.rickmorty.domain.model.Character` always wins over that.)
 */
data class Character(
    val id: Int,
    val name: String,
    val status: CharacterStatus,
    val species: String,
    val gender: String,
    val originName: String,
    val locationName: String,
    val imageUrl: String,
    val episodeCount: Int,
)

/** Raw strings ("Alive", "Dead", "unknown") are converted to a type-safe enum in the mapper. */
enum class CharacterStatus { ALIVE, DEAD, UNKNOWN }

/**
 * One page of results plus the info the UI needs to decide whether to keep paginating.
 *
 * [isFromCache] is true when the network failed and the data came from Room instead.
 * The UI uses it to tell the user they're looking at saved (possibly stale) data.
 */
data class CharacterPage(val characters: List<Character>, val hasNextPage: Boolean, val isFromCache: Boolean = false)
