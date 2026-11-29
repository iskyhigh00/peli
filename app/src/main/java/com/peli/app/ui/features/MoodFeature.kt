package com.peli.app.ui.features

import com.peli.app.data.Entry
import com.peli.app.data.Repository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** «Ver una peli»: trae las fichas de las películas que ya tengo (servidor / disponibles) para ofrecerlas aunque nadie las haya marcado. */
class MoodFeature(private val env: VmEnv, private val repo: Repository, private val available: StateFlow<Set<Int>>) {
    val library = MutableStateFlow<List<Entry>>(emptyList())
    val loading = MutableStateFlow(false)
    private var job: Job? = null

    fun load() {
        job?.cancel()
        job = env.launch(Dispatchers.IO) {
            loading.value = true
            try {
                library.value = repo.libraryEntries(available.value)
            } finally {
                loading.value = false
            }
        }
    }
}
