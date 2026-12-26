package com.lifetshine.app

data class NavigationDestination(
    val label: String,
    val headline: String,
    val description: String
)

object NavigationDestinations {
    val all = listOf(
        NavigationDestination("Início", "O teu feed", "Publicações recentes da comunidade."),
        NavigationDestination("Amigos", "Os teus amigos", "Encontra e acompanha pessoas."),
        NavigationDestination("Vídeos", "Vídeos", "Descobre vídeos partilhados na comunidade."),
        NavigationDestination("Marketplace", "Marketplace", "Compra e vende dentro da comunidade."),
        NavigationDestination("Grupos", "Grupos", "Participa em comunidades por interesses."),
        NavigationDestination("Memórias", "Memórias", "Revê momentos que guardaste."),
        NavigationDestination("Eventos", "Eventos", "Descobre encontros e atividades."),
        NavigationDestination("Páginas", "Páginas", "Acompanha páginas de interesse."),
        NavigationDestination("Feeds", "Os teus feeds", "Organiza o conteúdo que acompanhas."),
        NavigationDestination("Menu", "Mais opções", "Acede às restantes áreas da LIFET SHINE.")
    )
}
