package com.example.futbolappfinal;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class TeamObject implements Serializable {

    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("crest") // El escudo (normalmente un SVG)
    private String crest;

    @SerializedName("venue") // El nombre del estadio
    private String venue;

    @SerializedName("founded")
    private Integer founded;

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCrest() { return crest; }
    public String getVenue() { return venue; }
    public Integer getFounded() { return founded; }
}