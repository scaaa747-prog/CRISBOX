package com.crisbox.app.api

import com.crisbox.app.models.Movie
import com.crisbox.app.models.SeasonData
import com.crisbox.app.models.StreamResource
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

data class ApiResponse<T>(
    @SerializedName("code") val code: Int = 0,
    @SerializedName("message") val message: String = "",
    @SerializedName("data") val data: T? = null
)

data class TabData(
    @SerializedName("tabId") val tabId: Int = 0,
    @SerializedName("items") val items: List<TabItem>? = null
)

/**
 * Real API response item structure.
 * type = SUBJECTS_MOVIE, BANNER, CUSTOM, FILTER, APPOINTMENT_LIST etc.
 * subjects = list of Movie objects (the real field name from API)
 * subject = single Movie (for BANNER type)
 */
data class TabItem(
    @SerializedName("type") val type: String = "",
    @SerializedName("title") val title: String = "",
    @SerializedName("subject") val subject: Movie? = null,
    @SerializedName("subjects") val subjects: List<Movie>? = null
)

data class SearchRequest(
    @SerializedName("keyword") val keyword: String,
    @SerializedName("page") val page: Int = 1,
    @SerializedName("perPage") val perPage: Int = 20,
    @SerializedName("subjectType") val subjectType: Int = 0
)

data class SearchData(
    @SerializedName("list") val list: List<Movie>? = null,
    @SerializedName("pager") val pager: Any? = null
)

data class SeasonInfoData(
    @SerializedName("subjectId") val subjectId: String = "",
    @SerializedName("subjectType") val subjectType: Int = 1,
    @SerializedName("seasons") val seasons: List<SeasonData>? = null
)

data class ResourceData(
    @SerializedName("list") val list: List<StreamResource>? = null
)

data class SubjectDetailData(
    @SerializedName("subject") val subject: Movie? = null
)

interface ApiService {

    @GET("wefeed-mobile-bff/tab-operating")
    suspend fun getTabOperating(
        @Query("tabId") tabId: Int,
        @Query("page") page: Int = 1,
        @Query("version") version: String = ""
    ): Response<ApiResponse<TabData>>

    @POST("wefeed-mobile-bff/subject-api/search")
    suspend fun search(
        @Body request: SearchRequest
    ): Response<ApiResponse<SearchData>>

    @GET("wefeed-mobile-bff/subject-api/search-suggest")
    suspend fun searchSuggest(
        @Query("keyword") keyword: String,
        @Query("perPage") perPage: Int = 10
    ): Response<ApiResponse<SearchData>>

    @GET("wefeed-mobile-bff/subject-api/get")
    suspend fun getSubjectDetail(
        @Query("subjectId") subjectId: String
    ): Response<ApiResponse<Movie>>

    @GET("wefeed-mobile-bff/subject-api/season-info")
    suspend fun getSeasonInfo(
        @Query("subjectId") subjectId: String
    ): Response<ApiResponse<SeasonInfoData>>

    @GET("wefeed-mobile-bff/subject-api/resource")
    suspend fun getResource(
        @Query("subjectId") subjectId: String,
        @Query("se") se: Int = 0,
        @Query("ep") ep: Int = 0
    ): Response<ApiResponse<ResourceData>>
}
