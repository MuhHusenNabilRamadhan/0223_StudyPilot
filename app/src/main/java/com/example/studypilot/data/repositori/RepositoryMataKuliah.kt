package com.example.studypilot.data.repositori

import com.example.studypilot.data.modeldata.*
import com.example.studypilot.data.remote.service.ServiceApiMataKuliah
import com.example.studypilot.domain.repositori.MataKuliahRepository

class RepositoryMataKuliah(
    private val service: ServiceApiMataKuliah
) : BaseRepository(), MataKuliahRepository {

    override suspend fun getCourses() =
        safeApiCall { service.getCourses() }

    override suspend fun searchCourses(keyword: String) =
        safeApiCall { service.searchCourses(keyword) }

    override suspend fun getCourseDetail(id: Int) =
        safeApiCall { service.getCourseDetail(id.toLong()) }

    override suspend fun createCourse(request: CourseRequest) =
        safeApiCall { service.createCourse(request) }

    override suspend fun updateCourse(id: Int, request: CourseRequest) =
        safeApiCall { service.updateCourse(id.toLong(), request) }

    override suspend fun deleteCourse(id: Int) =
        safeUnitApiCall { service.deleteCourse(id.toLong()) }
}