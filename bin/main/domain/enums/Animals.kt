package domain.enums

enum class Animals(val displayName: String) {
    FOX("Fox"),
    HEDGEHOG("Hedgehog"),
    SQUIRREL("Squirrel"),
    RABBIT("Rabbit"),
    OWL("Owl"),
    DEER("Deer"),
    BADGER("Badger");

    override fun toString(): String = displayName
}