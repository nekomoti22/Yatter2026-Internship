package com.dmm.bootcamp.yatter.ui.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dmm.bootcamp.yatter.domain.repository.YweetRepository
import com.dmm.bootcamp.yatter.ui.timeline.bindingmodel.converter.YweetConverter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PublicTimelineViewModel(
  private val yweetRepository: YweetRepository,
): ViewModel() {
  fun onRefresh() {
    viewModelScope.launch {
      _uistate.update { it.copy(isRefreshing = true) }
      fetchPublicTimeline()
      _uistate.update { it.copy(isRefreshing = false) }
    }
  }
  fun onResume(){
    viewModelScope.launch {
      _uistate.update { it.copy(isLoading = true) }
      fetchPublicTimeline()
      _uistate.update { it.copy(isLoading = false) }
    }
  }

  private val _uistate: MutableStateFlow<PublicTimelineUiState> =
    MutableStateFlow(PublicTimelineUiState.empty())
  val uiState: StateFlow<PublicTimelineUiState> = _uistate.asStateFlow()

  private suspend fun fetchPublicTimeline(){
    val yweetList = yweetRepository.findAllPublic()
    _uistate.update {
      it.copy(
        yweetList = YweetConverter.convertToBindingModel(yweetList),
      )
    }
  }
}
