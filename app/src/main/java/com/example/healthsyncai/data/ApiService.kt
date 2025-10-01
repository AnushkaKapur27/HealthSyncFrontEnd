package com.example.healthsyncai.data

import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST

data class SignUpRequest(
    val full_name: String,
    val email: String,
    val password: String,
    val role: String
)

data class UserResponse(
    val id: Int,
    val email: String,
    val full_name: String
)

data class SignInResponse(
    val access_token: String,
    val token_type: String
)

data class LabTestResponse(
    val test_name: String,
    val description: String,
    val id: Int
)



interface ApiService {
    @POST("auth/signup")
    suspend fun signUp(@Body request: SignUpRequest): UserResponse

    @FormUrlEncoded
    @POST("auth/signin")
    suspend fun signIn(
        @Field("username") email: String,
        @Field("password") password: String
    ): SignInResponse

    @GET("lab-tests/lab_list/")
    suspend fun getAllLabTests(): List<LabTestResponse>

    @GET("/doctors/")
    suspend fun getDoctors(): List<Doctor>
}