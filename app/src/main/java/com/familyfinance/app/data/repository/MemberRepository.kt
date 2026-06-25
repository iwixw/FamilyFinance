package com.familyfinance.app.data.repository

import com.familyfinance.app.data.local.dao.MemberDao
import com.familyfinance.app.data.local.entity.MemberEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemberRepository @Inject constructor(
    private val memberDao: MemberDao
) {
    fun observeAll(): Flow<List<MemberEntity>> = memberDao.observeAll()

    suspend fun add(name: String, colorArgb: Long): Long =
        memberDao.insert(MemberEntity(name = name, colorArgb = colorArgb))

    suspend fun update(member: MemberEntity) = memberDao.update(member)

    suspend fun delete(member: MemberEntity) = memberDao.delete(member)
}
