package com.example.studypilot.ui.fitur.materi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypilot.data.modeldata.CourseDto
import com.example.studypilot.data.modeldata.MaterialDto
import com.example.studypilot.data.modeldata.TopicDto
import com.example.studypilot.data.repositori.Hasil
import com.example.studypilot.domain.repositori.MataKuliahRepository
import com.example.studypilot.domain.repositori.MateriRepository
import com.example.studypilot.domain.repositori.TopikRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BarisMateri(
    val materi: MaterialDto
)

data class BarisTopikMateri(
    val topik: TopicDto,
    val daftarMateri: List<BarisMateri>,
    val terbuka: Boolean = false
)

data class BarisMataKuliahMateri(
    val mataKuliah: CourseDto,
    val daftarTopik: List<BarisTopikMateri>,
    val terbuka: Boolean = false
)

data class MateriUiState(
    val daftarMataKuliah: List<BarisMataKuliahMateri> = emptyList(),
    val sedangMemuat: Boolean = false,
    val sedangRefresh: Boolean = false,
    val sedangMenghapusMateri: Int? = null,
    val sedangMenghapusTopik: Int? = null,
    val sedangMenghapusMataKuliah: Int? = null,
    val kataKunci: String = "",
    val pesanError: String? = null,
    val pesanSukses: String? = null
)

class MateriViewModel(
    private val repositoryMataKuliah: MataKuliahRepository,
    private val repositoryTopik: TopikRepository,
    private val repositoryMateri: MateriRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MateriUiState())
    val uiState: StateFlow<MateriUiState> = _uiState.asStateFlow()

    private var semuaMataKuliah: List<BarisMataKuliahMateri> = emptyList()

    private var jobMuatData: Job? = null
    private var jobPencarian: Job? = null
    private var jobHapusMateri: Job? = null
    private var jobHapusTopik: Job? = null
    private var jobHapusMataKuliah: Job? = null

    private var nomorPencarian = 0

    init {
        muatData()
    }

    fun muatData() {
        if (jobMuatData?.isActive == true) return

        jobMuatData = viewModelScope.launch {
            val dataSebelumnya = _uiState.value.daftarMataKuliah
            val loadingAwal = dataSebelumnya.isEmpty()

            _uiState.update {
                it.copy(
                    sedangMemuat = loadingAwal,
                    sedangRefresh = !loadingAwal,
                    pesanError = null
                )
            }

            try {
                when (val hasil = repositoryMataKuliah.getCourses()) {
                    is Hasil.Sukses -> {
                        val hasilMuat = coroutineScope {
                            hasil.data.map { mataKuliah ->
                                async {
                                    val hasilTopik =
                                        repositoryTopik.getTopics(mataKuliah.id)

                                    when (hasilTopik) {
                                        is Hasil.Sukses -> {
                                            val hasilMateriTopik =
                                                coroutineScope {
                                                    hasilTopik.data.map { topik ->
                                                        async {
                                                            when (
                                                                val hasilMateri =
                                                                    repositoryMateri.getMaterials(
                                                                        topik.id
                                                                    )
                                                            ) {
                                                                is Hasil.Sukses -> {
                                                                    BarisTopikMateri(
                                                                        topik = topik,
                                                                        daftarMateri = hasilMateri.data.map {
                                                                            BarisMateri(it)
                                                                        }
                                                                    ) to null
                                                                }

                                                                is Hasil.Gagal -> {
                                                                    BarisTopikMateri(
                                                                        topik = topik,
                                                                        daftarMateri = emptyList()
                                                                    ) to hasilMateri.message
                                                                }

                                                                Hasil.Loading -> {
                                                                    BarisTopikMateri(
                                                                        topik = topik,
                                                                        daftarMateri = emptyList()
                                                                    ) to "Data materi sedang diproses."
                                                                }
                                                            }
                                                        }
                                                    }.awaitAll()
                                                }

                                            val daftarTopik =
                                                hasilMateriTopik.map { it.first }

                                            val pesanMateriGagal =
                                                hasilMateriTopik.mapNotNull {
                                                    it.second
                                                }.firstOrNull()

                                            BarisMataKuliahMateri(
                                                mataKuliah = mataKuliah,
                                                daftarTopik = daftarTopik
                                            ) to pesanMateriGagal
                                        }

                                        is Hasil.Gagal -> {
                                            BarisMataKuliahMateri(
                                                mataKuliah = mataKuliah,
                                                daftarTopik = emptyList()
                                            ) to hasilTopik.message
                                        }

                                        Hasil.Loading -> {
                                            BarisMataKuliahMateri(
                                                mataKuliah = mataKuliah,
                                                daftarTopik = emptyList()
                                            ) to "Data topik sedang diproses."
                                        }
                                    }
                                }
                            }.awaitAll()
                        }

                        val daftarBaru = hasilMuat.map { it.first }
                        val pesanGagal = hasilMuat
                            .mapNotNull { it.second }
                            .firstOrNull()

                        semuaMataKuliah = daftarBaru

                        _uiState.update {
                            it.copy(
                                daftarMataKuliah = daftarBaru,
                                sedangMemuat = false,
                                sedangRefresh = false,
                                pesanError = pesanGagal
                            )
                        }

                        // Terapkan kembali pencarian setelah data diperbarui.
                        val keyword = _uiState.value.kataKunci
                        if (keyword.isNotBlank()) {
                            cariMateri(keyword)
                        }
                    }

                    is Hasil.Gagal -> {
                        _uiState.update {
                            it.copy(
                                daftarMataKuliah = dataSebelumnya,
                                sedangMemuat = false,
                                sedangRefresh = false,
                                pesanError = hasil.message
                            )
                        }
                    }

                    Hasil.Loading -> {
                        _uiState.update {
                            it.copy(
                                sedangMemuat = false,
                                sedangRefresh = false,
                                pesanError = "Data sedang diproses. Silakan coba kembali."
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        daftarMataKuliah = dataSebelumnya,
                        sedangMemuat = false,
                        sedangRefresh = false,
                        pesanError = e.message
                            ?: "Gagal memuat data materi."
                    )
                }
            }
        }
    }

    fun ubahPencarian(keyword: String) {
        _uiState.update {
            it.copy(
                kataKunci = keyword,
                pesanError = null
            )
        }

        jobPencarian?.cancel()

        val query = keyword.trim()

        if (query.isBlank()) {
            nomorPencarian++

            if (semuaMataKuliah.isEmpty()) {
                muatData()
            } else {
                _uiState.update {
                    it.copy(
                        daftarMataKuliah = semuaMataKuliah,
                        pesanError = null
                    )
                }
            }

            return
        }

        jobPencarian = viewModelScope.launch {
            if (semuaMataKuliah.isEmpty()) {
                muatData()
                jobMuatData?.join()
            }

            if (semuaMataKuliah.isEmpty()) return@launch

            cariMateri(query)
        }
    }

    private suspend fun cariMateri(query: String) {
        val nomorSaatIni = ++nomorPencarian

        try {
            val hasilPencarian = coroutineScope {
                semuaMataKuliah.flatMap { barisMk ->
                    barisMk.daftarTopik.map { barisTopik ->
                        async {
                            when (
                                val hasil = repositoryMateri.searchMaterials(
                                    barisTopik.topik.id,
                                    query
                                )
                            ) {
                                is Hasil.Sukses -> {
                                    hasil.data.map { it.id } to null
                                }

                                is Hasil.Gagal -> {
                                    emptyList<Int>() to hasil.message
                                }

                                Hasil.Loading -> {
                                    emptyList<Int>() to
                                            "Pencarian materi sedang diproses."
                                }
                            }
                        }
                    }
                }.awaitAll()
            }

            if (nomorSaatIni != nomorPencarian) return

            val idCocok = hasilPencarian
                .flatMap { it.first }
                .toSet()

            val pesanGagal = hasilPencarian
                .mapNotNull { it.second }
                .firstOrNull()

            val daftarBaru = semuaMataKuliah.mapNotNull { barisMk ->
                val topikCocok = barisMk.daftarTopik.mapNotNull { barisTopik ->
                    val materiCocok = barisTopik.daftarMateri.filter {
                        it.materi.id in idCocok
                    }

                    if (materiCocok.isNotEmpty()) {
                        barisTopik.copy(
                            terbuka = true,
                            daftarMateri = materiCocok
                        )
                    } else {
                        null
                    }
                }

                if (topikCocok.isNotEmpty()) {
                    barisMk.copy(
                        terbuka = true,
                        daftarTopik = topikCocok
                    )
                } else {
                    null
                }
            }

            _uiState.update {
                if (it.kataKunci.trim() != query) {
                    it
                } else {
                    it.copy(
                        daftarMataKuliah = daftarBaru,
                        pesanError = pesanGagal
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (nomorSaatIni == nomorPencarian) {
                _uiState.update {
                    it.copy(
                        pesanError = e.message
                            ?: "Gagal mencari materi."
                    )
                }
            }
        }
    }

    fun toggleMataKuliah(id: Int) {
        _uiState.update { state ->
            state.copy(
                daftarMataKuliah = state.daftarMataKuliah.map {
                    if (it.mataKuliah.id == id) {
                        it.copy(terbuka = !it.terbuka)
                    } else {
                        it
                    }
                }
            )
        }

        perbaruiDataAsliDariTampilan()
    }

    fun toggleTopik(id: Int) {
        _uiState.update { state ->
            state.copy(
                daftarMataKuliah = state.daftarMataKuliah.map { mk ->
                    mk.copy(
                        daftarTopik = mk.daftarTopik.map {
                            if (it.topik.id == id) {
                                it.copy(terbuka = !it.terbuka)
                            } else {
                                it
                            }
                        }
                    )
                }
            )
        }

        perbaruiDataAsliDariTampilan()
    }

    private fun perbaruiDataAsliDariTampilan() {
        if (_uiState.value.kataKunci.isNotBlank()) return

        semuaMataKuliah = _uiState.value.daftarMataKuliah
    }

    fun hapusMataKuliah(id: Int) {
        if (jobHapusMataKuliah?.isActive == true) return
        if (
            _uiState.value.sedangMenghapusMataKuliah != null ||
            _uiState.value.sedangMenghapusTopik != null ||
            _uiState.value.sedangMenghapusMateri != null
        ) return

        jobHapusMataKuliah = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangMenghapusMataKuliah = id,
                    pesanError = null,
                    pesanSukses = null
                )
            }

            try {
                when (val hasil = repositoryMataKuliah.deleteCourse(id)) {
                    is Hasil.Sukses -> {
                        semuaMataKuliah = semuaMataKuliah.filterNot {
                            it.mataKuliah.id == id
                        }

                        _uiState.update {
                            it.copy(
                                sedangMenghapusMataKuliah = null,
                                daftarMataKuliah = it.daftarMataKuliah.filterNot { mk ->
                                    mk.mataKuliah.id == id
                                },
                                pesanSukses = "Mata kuliah berhasil dihapus",
                                pesanError = null
                            )
                        }

                        muatData()
                    }

                    is Hasil.Gagal -> {
                        _uiState.update {
                            it.copy(
                                sedangMenghapusMataKuliah = null,
                                pesanError = hasil.message
                            )
                        }
                    }

                    Hasil.Loading -> {
                        _uiState.update {
                            it.copy(
                                sedangMenghapusMataKuliah = null,
                                pesanError = "Penghapusan mata kuliah belum selesai. Silakan coba kembali."
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMenghapusMataKuliah = null,
                        pesanError = e.message
                            ?: "Gagal menghapus mata kuliah."
                    )
                }
            } finally {
                if (_uiState.value.sedangMenghapusMataKuliah == id) {
                    _uiState.update {
                        it.copy(sedangMenghapusMataKuliah = null)
                    }
                }
            }
        }
    }

    fun hapusTopik(id: Int) {
        if (jobHapusTopik?.isActive == true) return
        if (
            _uiState.value.sedangMenghapusTopik != null ||
            _uiState.value.sedangMenghapusMataKuliah != null ||
            _uiState.value.sedangMenghapusMateri != null
        ) return

        jobHapusTopik = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangMenghapusTopik = id,
                    pesanError = null,
                    pesanSukses = null
                )
            }

            try {
                when (val hasil = repositoryTopik.deleteTopic(id)) {
                    is Hasil.Sukses -> {
                        semuaMataKuliah = semuaMataKuliah.map { mk ->
                            mk.copy(
                                daftarTopik = mk.daftarTopik.filterNot { topik ->
                                    topik.topik.id == id
                                }
                            )
                        }

                        _uiState.update {
                            it.copy(
                                sedangMenghapusTopik = null,
                                daftarMataKuliah = it.daftarMataKuliah.map { mk ->
                                    mk.copy(
                                        daftarTopik = mk.daftarTopik.filterNot { topik ->
                                            topik.topik.id == id
                                        }
                                    )
                                },
                                pesanSukses = "Topik berhasil dihapus",
                                pesanError = null
                            )
                        }

                        muatData()
                    }

                    is Hasil.Gagal -> {
                        _uiState.update {
                            it.copy(
                                sedangMenghapusTopik = null,
                                pesanError = hasil.message
                            )
                        }
                    }

                    Hasil.Loading -> {
                        _uiState.update {
                            it.copy(
                                sedangMenghapusTopik = null,
                                pesanError = "Penghapusan topik belum selesai. Silakan coba kembali."
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMenghapusTopik = null,
                        pesanError = e.message
                            ?: "Gagal menghapus topik."
                    )
                }
            } finally {
                if (_uiState.value.sedangMenghapusTopik == id) {
                    _uiState.update {
                        it.copy(sedangMenghapusTopik = null)
                    }
                }
            }
        }
    }

    fun hapusMateri(id: Int) {
        if (jobHapusMateri?.isActive == true) return
        if (
            _uiState.value.sedangMenghapusMateri != null ||
            _uiState.value.sedangMenghapusTopik != null ||
            _uiState.value.sedangMenghapusMataKuliah != null
        ) return

        jobHapusMateri = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangMenghapusMateri = id,
                    pesanError = null,
                    pesanSukses = null
                )
            }

            try {
                when (val hasil = repositoryMateri.deleteMaterial(id)) {
                    is Hasil.Sukses -> {
                        _uiState.update {
                            it.copy(
                                sedangMenghapusMateri = null,
                                pesanSukses = "Materi berhasil dihapus",
                                pesanError = null
                            )
                        }

                        semuaMataKuliah = semuaMataKuliah.map { mk ->
                            mk.copy(
                                daftarTopik = mk.daftarTopik.map { topik ->
                                    topik.copy(
                                        daftarMateri = topik.daftarMateri.filter {
                                            it.materi.id != id
                                        }
                                    )
                                }
                            )
                        }

                        _uiState.update {
                            it.copy(
                                daftarMataKuliah = semuaMataKuliah
                            )
                        }

                        muatData()
                    }

                    is Hasil.Gagal -> {
                        _uiState.update {
                            it.copy(
                                sedangMenghapusMateri = null,
                                pesanError = hasil.message
                            )
                        }
                    }

                    Hasil.Loading -> {
                        _uiState.update {
                            it.copy(
                                sedangMenghapusMateri = null,
                                pesanError = "Penghapusan materi belum selesai. Silakan coba kembali."
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMenghapusMateri = null,
                        pesanError = e.message
                            ?: "Gagal menghapus materi."
                    )
                }
            } finally {
                if (_uiState.value.sedangMenghapusMateri == id) {
                    _uiState.update {
                        it.copy(sedangMenghapusMateri = null)
                    }
                }
            }
        }
    }

    fun hapusPesan() {
        _uiState.update {
            it.copy(
                pesanError = null,
                pesanSukses = null
            )
        }
    }
}