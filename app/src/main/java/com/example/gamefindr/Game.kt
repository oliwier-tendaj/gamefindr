package com.example.gamefindr

// jedna gra, to co widac na karcie
data class Game(
    val steamAppId: Int,      // id gry na steamie
    val name: String,         // nazwa
    val genre: String,        // gatunek
    val description: String,  // krotki opis
    val emoji: String,        // emoji zamiast obrazka
    val color: String         // kolor karty
)

// tu sa wszystkie gry i te polubione
// object znaczy ze jest tylko jeden, wiec kazdy ekran ma te same dane
object GameRepository {

    // lista gier do swipe'owania
    val games = listOf(
        Game(1091500, "cyberpunk 2077", "gatunek1, gatunek2", "przykładowy opis", "🎮", "#B8860B"),
        Game(1086940, "baldur's gate 3", "gatunek1", "przykładowy opis", "🎮", "#6A1B9A"),
        Game(730, "counter-strike 2", "gatunek2", "przykładowy opis", "🎮", "#E65100"),
        Game(413150, "stardew valley", "gatunek3", "przykładowy opis", "🎮", "#2E7D32"),
        Game(367520, "hollow knight", "gatunek1, gatunek3", "przykładowy opis", "🎮", "#283593"),
        Game(105600, "terraria", "gatunek2, gatunek3", "przykładowy opis", "🎮", "#00838F"),
        Game(1966720, "lethal company", "gatunek4", "przykładowy opis", "🎮", "#4E342E"),
        Game(252950, "rocket league", "gatunek3, gatunek4", "przykładowy opis", "🎮", "#1565C0")
    )

    // gry ktore dostaly serduszko
    val likedGames = mutableListOf<Game>()

    // daje link do gry w sklepie steam
    fun steamStoreUrl(game: Game): String {
        return "https://store.steampowered.com/app/${game.steamAppId}/"
    }

    // daje link do okladki gry ze steama (nieuzywane, na pozniej)
    fun steamHeaderImageUrl(game: Game): String {
        return "https://cdn.cloudflare.steamstatic.com/steam/apps/${game.steamAppId}/header.jpg"
    }

    // zwraca tylko gry z danego gatunku
    fun filterByGenre(genre: String): List<Game> {
        return games.filter { it.genre.contains(genre, ignoreCase = true) }
    }

    // zwraca liste wszystkich gatunkow bez powtorek
    // "gatunek1 , gatunek2" dzieli na "gatunek1" i "gatunek2"
    fun allGenres(): List<String> {
        return games
            .flatMap { it.genre.split(",") }
            .map { it.trim() }
            .distinct()
            .sorted()
    }
}
