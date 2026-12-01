package com.martins.openblocker.data.repository

import com.martins.openblocker.data.local.BlockedSiteDao
import com.martins.openblocker.data.local.BlockedSiteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BlockListRepository(private val dao: BlockedSiteDao) {

    val sites: Flow<List<BlockedSiteEntity>> = dao.observeAll()

    // Usado pelo serviço de acessibilidade
    val domains: Flow<Set<String>> = sites.map { list -> list.map { it.domain }.toHashSet() }

    /** Retorna false se o domínio for inválido. */
    suspend fun add(input: String): Boolean {
        val domain = normalize(input)
        if (domain.isEmpty() || !domain.contains('.') || domain.contains(' ')) return false
        dao.insert(BlockedSiteEntity(domain))
        return true
    }

    suspend fun remove(domain: String) = dao.delete(BlockedSiteEntity(domain))

    companion object {
        private val invisibleChars = Regex("[\\u200B-\\u200F\\u202A-\\u202E\\u2060\\uFEFF]")

        fun normalize(raw: String): String = raw
            .replace(invisibleChars, "")
            .trim().lowercase()
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
            .substringBefore("?")
    }
}