package com.example.apoteksehatapp.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.serializer.KotlinXSerializer

object SupabaseClient {

    private const val SUPABASE_URL = "https://bvwuyztyjbwzltdcmncy.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImJ2d3V5enR5amJ3emx0ZGNtbmN5Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjQyMTE3MzMsImV4cCI6MjA3OTc4NzczM30.uadAn9Jl7_Ds9wERCDryE02H2lK6rNNUh1ApoylbUQE"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)

        defaultSerializer = KotlinXSerializer()
    }
}