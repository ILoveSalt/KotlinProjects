package topic_14.n36

data class GitHubUser(
    val login: String,
    val name: String?,
    val bio: String?,
    val public_repos: Int,
    val followers: Int,
    val avatar_url: String
)

fun main() {
    print("Введите имя пользователя GitHub: ")
    val username = readln()
    println("URL запроса: https://api.github.com/users/$username")
    println("Открой этот URL в браузере и посмотри, какие данные возвращает API")
}
