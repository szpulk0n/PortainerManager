package com.example.portainergrafanamanager.data.api

import com.example.portainergrafanamanager.data.model.ContainerResponse
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface PortainerApi {
    @GET("api/endpoints/{endpointId}/docker/containers/json?all=1")
    suspend fun getContainers(
        @Header("X-API-Key") apiKey: String,
        @Path("endpointId") endpointId: Int
    ): List<ContainerResponse>

    @GET("api/endpoints/{endpointId}/docker/containers/{id}/logs")
    suspend fun getContainerLogs(
        @Header("X-API-Key") apiKey: String,
        @Path("endpointId") endpointId: Int,
        @Path("id") containerId: String,
        @Query("stdout") stdout: Int = 1,
        @Query("stderr") stderr: Int = 1,
        @Query("timestamps") timestamps: Int = 1,
        @Query("tail") tail: String = "1000"
    ): ResponseBody

    @POST("api/endpoints/{endpointId}/docker/containers/{id}/start")
    suspend fun startContainer(
        @Header("X-API-Key") apiKey: String,
        @Path("endpointId") endpointId: Int,
        @Path("id") containerId: String
    )

    @POST("api/endpoints/{endpointId}/docker/containers/{id}/stop")
    suspend fun stopContainer(
        @Header("X-API-Key") apiKey: String,
        @Path("endpointId") endpointId: Int,
        @Path("id") containerId: String
    )

    @POST("api/endpoints/{endpointId}/docker/containers/{id}/restart")
    suspend fun restartContainer(
        @Header("X-API-Key") apiKey: String,
        @Path("endpointId") endpointId: Int,
        @Path("id") containerId: String
    )
}