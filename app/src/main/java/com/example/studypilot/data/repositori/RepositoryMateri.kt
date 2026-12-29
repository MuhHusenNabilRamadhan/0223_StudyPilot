package com.example.studypilot.data.repositori

import com.example.studypilot.data.modeldata.*
import com.example.studypilot.data.remote.service.ServiceApiMateri
import com.example.studypilot.domain.repositori.MateriRepository
import okhttp3.MultipartBody
import okhttp3.RequestBody

class RepositoryMateri(
    private val service: ServiceApiMateri
) : BaseRepository(), MateriRepository {

    override suspend fun getMaterials(topicId: Int) =
        safeApiCall { service.getMaterials(topicId.toLong()) }

    override suspend fun searchMaterials(topicId: Int, keyword: String) =
        safeApiCall { service.searchMaterials(topicId.toLong(), keyword) }

    override suspend fun getMaterialDetail(id: Int) =
        safeApiCall { service.getMaterialDetail(id.toLong()) }

    override suspend fun createTextMaterial(request: MaterialTextCreateRequest) =
        when (val hasil = safeApiCall {
            service.createTextMaterial(request.topikId.toLong(), request)
        }) {
            is Hasil.Sukses -> {
                val pertama = hasil.data.firstOrNull()
                if (pertama != null) {
                    Hasil.Sukses(pertama)
                } else {
                    Hasil.Gagal("Server tidak mengembalikan data materi yang dibuat.")
                }
            }
            is Hasil.Gagal -> hasil
            Hasil.Loading -> Hasil.Loading
        }

    override suspend fun createMultipartMaterial(
        topicId: Int,
        title: RequestBody,
        sourceType: RequestBody,
        files: List<MultipartBody.Part>
    ) = when (val hasil = safeApiCall {
        service.createMultipartMaterial(topicId.toLong(), title, sourceType, files)
    }) {
        is Hasil.Sukses -> {
            val pertama = hasil.data.firstOrNull()
            if (pertama != null) {
                Hasil.Sukses(pertama)
            } else {
                Hasil.Gagal("Server tidak mengembalikan data materi yang dibuat.")
            }
        }
        is Hasil.Gagal -> hasil
        Hasil.Loading -> Hasil.Loading
    }

    override suspend fun updateMaterial(id: Int, request: MaterialUpdateRequest) =
        safeApiCall { service.updateMaterial(id.toLong(), request) }

    override suspend fun deleteMaterial(id: Int) =
        safeUnitApiCall { service.deleteMaterial(id.toLong()) }

    override suspend fun getMaterialFile(id: Int) =
        safeApiCall { service.getMaterialFile(id.toLong()) }

    override suspend fun uploadMaterialFile(
        id: Int,
        sourceType: RequestBody,
        files: List<MultipartBody.Part>
    ) = safeApiCall {
        service.uploadMaterialFile(id.toLong(), sourceType, files)
    }

    override suspend fun getProcessingStatus(id: Int) =
        safeApiCall { service.getProcessingStatus(id.toLong()) }

    override suspend fun processMaterial(id: Int) =
        safeApiCall { service.processMaterial(id.toLong()) }
}