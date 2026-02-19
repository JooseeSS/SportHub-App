package com.example.futbolappfinal;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ApiResponse {

    // Antes se llamaba "response", ahora en TheSportsDB se llama "teams"
    @SerializedName("teams")
    private List<TeamObject> teams;

    public List<TeamObject> getTeams() {
        return teams;
    }
}