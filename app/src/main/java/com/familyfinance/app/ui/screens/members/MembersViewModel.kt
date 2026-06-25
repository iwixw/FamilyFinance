package com.familyfinance.app.ui.screens.members

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyfinance.app.data.local.entity.MemberEntity
import com.familyfinance.app.data.repository.MemberRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MembersUiState(
    val members: List<MemberEntity> = emptyList()
)

@HiltViewModel
class MembersViewModel @Inject constructor(
    private val memberRepository: MemberRepository
) : ViewModel() {

    val uiState: StateFlow<MembersUiState> = memberRepository.observeAll()
        .map { MembersUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MembersUiState()
        )

    fun saveMember(id: Long, name: String, colorArgb: Long) {
        viewModelScope.launch {
            if (id > 0) {
                memberRepository.update(MemberEntity(id = id, name = name.trim(), colorArgb = colorArgb))
            } else {
                memberRepository.add(name.trim(), colorArgb)
            }
        }
    }

    fun deleteMember(member: MemberEntity) {
        viewModelScope.launch { memberRepository.delete(member) }
    }
}
