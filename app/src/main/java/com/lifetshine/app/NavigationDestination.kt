package com.lifetshine.app

data class NavigationDestination(
    val label: String,
    val headline: String,
    val description: String
)

object NavigationDestinations {
    val all = listOf(
        NavigationDestination("Início", "O teu espaço começa aqui.", "Vê publicações de pessoas e páginas que segues."),
        NavigationDestination("Descobrir", "Encontra pessoas e ideias.", "Explora conteúdos e encontra novas comunidades."),
        NavigationDestination("Criar", "Partilha algo com a comunidade.", "Prepara uma publicação para partilhares."),
        NavigationDestination("Alertas", "As tuas notificações aparecerão aqui.", "Acompanha novidades e interações."),
        NavigationDestination("Perfil", "O teu perfil pessoal.", "Apresenta-te e gere as tuas publicações.")
    )
}
