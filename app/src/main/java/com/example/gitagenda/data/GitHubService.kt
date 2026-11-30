package com.example.gitagenda.data

import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
// tentei usar companion object e ele simplementes destruiu os tokens da api do github meu
object GitHubService {
    class RateLimitException : Exception("Limite de requisições da API do GitHub atingido")
    fun buscarRepositoriosDoUsuario(username: String, token: String? = null): List<Repositorio> {
        val lista = mutableListOf<Repositorio>()
        val url = URL("https://api.github.com/users/${username.trim()}/repos?sort=updated&per_page=30")
        val conexao = url.openConnection() as HttpURLConnection

        try {
            conexao.requestMethod = "GET"
            conexao.setRequestProperty("Accept", "application/vnd.github+json")
            conexao.setRequestProperty("User-Agent", "GitAgenda-Android")

            if (!token.isNullOrBlank()) {
                conexao.setRequestProperty("Authorization", "Bearer ${token.trim()}")
            }

            conexao.connectTimeout = 10000
            conexao.readTimeout = 10000

            val code = conexao.responseCode
            if (code == HttpURLConnection.HTTP_OK) {
                val resposta = conexao.inputStream.bufferedReader().use { it.readText() }
                val jsonArray = JSONArray(resposta)

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val ownerObj = obj.getJSONObject("owner")
                    val dono = ownerObj.getString("login")
                    val name = obj.getString("name")
                    val htmlUrl = obj.getString("html_url")

                    lista.add(
                        Repositorio(
                            nomeRepositorio = name,
                            urlGithub = htmlUrl,
                            readMe = null,
                            dono = dono
                        )
                    )
                }
            } else if (code == HttpURLConnection.HTTP_FORBIDDEN || code == 429) {
                throw RateLimitException()
            }
        } finally {
            conexao.disconnect()
        }

        return lista
    }
    fun buscarReadMe(dono: String, nomeRepositorio: String, token: String? = null): String? {
        val donoT = dono.trim()
        val nomeRepositorioT = nomeRepositorio.trim()
        val url = URL("https://api.github.com/repos/${donoT}/${nomeRepositorioT}/readme")
        val conexao = url.openConnection() as HttpURLConnection

        try {
            conexao.requestMethod = "GET"
            conexao.setRequestProperty("Accept", "application/vnd.github.raw+json")
            conexao.setRequestProperty("User-Agent", "GitAgenda-App")

            if (!token.isNullOrBlank()) {
                conexao.setRequestProperty("Authorization", "Bearer ${token.trim()}")
            }

            conexao.connectTimeout = 10000
            conexao.readTimeout = 10000

            val code = conexao.responseCode
            if (code == HttpURLConnection.HTTP_OK) {
                return conexao.inputStream.bufferedReader().use { it.readText() }
            } else if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return "" // Repositório não possui arquivo README
            } else if (code == HttpURLConnection.HTTP_FORBIDDEN || code == 429) {
                throw RateLimitException()
            }
        } finally {
            conexao.disconnect()
        }

        return null
    }
}