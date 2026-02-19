package com.example.futbolappfinal;

import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface FootballApi {

    // 1. Datos principales del equipo y estadio
    @GET("searchteams.php")
    Call<JsonObject> searchTeams(@Query("t") String teamName);

    // 2. Jugadores destacados
    @GET("lookup_all_players.php")
    Call<JsonObject> getPlayers(@Query("id") String teamId);

    // 3. Últimos resultados
    @GET("eventslast.php")
    Call<JsonObject> getLastMatches(@Query("id") String teamId);

    // 4. NUEVO: Próximos partidos
    @GET("eventsnext.php")
    Call<JsonObject> getNextMatches(@Query("id") String teamId);
}