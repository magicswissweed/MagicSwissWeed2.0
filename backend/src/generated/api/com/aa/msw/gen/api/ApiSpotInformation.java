package com.aa.msw.gen.api;

import java.net.URI;
import java.util.Objects;
import com.aa.msw.gen.api.ApiFlowStatusEnum;
import com.aa.msw.gen.api.ApiMeasurementType;
import com.aa.msw.gen.api.ApiSample;
import com.aa.msw.gen.api.ApiStation;
import com.aa.msw.gen.api.ApiStationId;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * ApiSpotInformation
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-30T12:02:03.125001+01:00[Europe/Zurich]", comments = "Generator version: 7.5.0")
public class ApiSpotInformation {

  private UUID id;

  private String name;

  private ApiStationId stationId;

  /**
   * Gets or Sets spotType
   */
  public enum SpotTypeEnum {
    RIVER_SURF("RIVER_SURF"),
    
    BUNGEE_SURF("BUNGEE_SURF");

    private String value;

    SpotTypeEnum(String value) {
      this.value = value;
    }

    @JsonValue
    public String getValue() {
      return value;
    }

    @Override
    public String toString() {
      return String.valueOf(value);
    }

    @JsonCreator
    public static SpotTypeEnum fromValue(String value) {
      for (SpotTypeEnum b : SpotTypeEnum.values()) {
        if (b.value.equals(value)) {
          return b;
        }
      }
      throw new IllegalArgumentException("Unexpected value '" + value + "'");
    }
  }

  private SpotTypeEnum spotType;

  private Boolean isPublic;

  private ApiMeasurementType measurementType;

  private Double minValue;

  private Double maxValue;

  private ApiStation station;

  private Boolean withNotification;

  private ApiSample currentSample;

  private ApiSample currentTemperature;

  @Valid
  private List<@Valid ApiSample> currentSamples = new ArrayList<>();

  private ApiFlowStatusEnum flowStatusEnum;

  private Boolean dataPending;

  private String notes = null;

  public ApiSpotInformation() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public ApiSpotInformation(UUID id, String name, ApiStationId stationId, SpotTypeEnum spotType, Boolean isPublic, ApiMeasurementType measurementType, Double minValue, Double maxValue, ApiStation station, Boolean withNotification, List<@Valid ApiSample> currentSamples, ApiFlowStatusEnum flowStatusEnum, Boolean dataPending) {
    this.id = id;
    this.name = name;
    this.stationId = stationId;
    this.spotType = spotType;
    this.isPublic = isPublic;
    this.measurementType = measurementType;
    this.minValue = minValue;
    this.maxValue = maxValue;
    this.station = station;
    this.withNotification = withNotification;
    this.currentSamples = currentSamples;
    this.flowStatusEnum = flowStatusEnum;
    this.dataPending = dataPending;
  }

  public ApiSpotInformation id(UUID id) {
    this.id = id;
    return this;
  }

  /**
   * Get id
   * @return id
  */
  @NotNull @Valid 
  @Schema(name = "id", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id")
  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public ApiSpotInformation name(String name) {
    this.name = name;
    return this;
  }

  /**
   * Get name
   * @return name
  */
  @NotNull 
  @Schema(name = "name", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("name")
  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public ApiSpotInformation stationId(ApiStationId stationId) {
    this.stationId = stationId;
    return this;
  }

  /**
   * Get stationId
   * @return stationId
  */
  @NotNull @Valid 
  @Schema(name = "stationId", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("stationId")
  public ApiStationId getStationId() {
    return stationId;
  }

  public void setStationId(ApiStationId stationId) {
    this.stationId = stationId;
  }

  public ApiSpotInformation spotType(SpotTypeEnum spotType) {
    this.spotType = spotType;
    return this;
  }

  /**
   * Get spotType
   * @return spotType
  */
  @NotNull 
  @Schema(name = "spotType", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("spotType")
  public SpotTypeEnum getSpotType() {
    return spotType;
  }

  public void setSpotType(SpotTypeEnum spotType) {
    this.spotType = spotType;
  }

  public ApiSpotInformation isPublic(Boolean isPublic) {
    this.isPublic = isPublic;
    return this;
  }

  /**
   * Get isPublic
   * @return isPublic
  */
  @NotNull 
  @Schema(name = "isPublic", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("isPublic")
  public Boolean getIsPublic() {
    return isPublic;
  }

  public void setIsPublic(Boolean isPublic) {
    this.isPublic = isPublic;
  }

  public ApiSpotInformation measurementType(ApiMeasurementType measurementType) {
    this.measurementType = measurementType;
    return this;
  }

  /**
   * Get measurementType
   * @return measurementType
  */
  @NotNull @Valid 
  @Schema(name = "measurementType", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("measurementType")
  public ApiMeasurementType getMeasurementType() {
    return measurementType;
  }

  public void setMeasurementType(ApiMeasurementType measurementType) {
    this.measurementType = measurementType;
  }

  public ApiSpotInformation minValue(Double minValue) {
    this.minValue = minValue;
    return this;
  }

  /**
   * Get minValue
   * @return minValue
  */
  @NotNull 
  @Schema(name = "minValue", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("minValue")
  public Double getMinValue() {
    return minValue;
  }

  public void setMinValue(Double minValue) {
    this.minValue = minValue;
  }

  public ApiSpotInformation maxValue(Double maxValue) {
    this.maxValue = maxValue;
    return this;
  }

  /**
   * Get maxValue
   * @return maxValue
  */
  @NotNull 
  @Schema(name = "maxValue", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("maxValue")
  public Double getMaxValue() {
    return maxValue;
  }

  public void setMaxValue(Double maxValue) {
    this.maxValue = maxValue;
  }

  public ApiSpotInformation station(ApiStation station) {
    this.station = station;
    return this;
  }

  /**
   * Get station
   * @return station
  */
  @NotNull @Valid 
  @Schema(name = "station", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("station")
  public ApiStation getStation() {
    return station;
  }

  public void setStation(ApiStation station) {
    this.station = station;
  }

  public ApiSpotInformation withNotification(Boolean withNotification) {
    this.withNotification = withNotification;
    return this;
  }

  /**
   * Get withNotification
   * @return withNotification
  */
  @NotNull 
  @Schema(name = "withNotification", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("withNotification")
  public Boolean getWithNotification() {
    return withNotification;
  }

  public void setWithNotification(Boolean withNotification) {
    this.withNotification = withNotification;
  }

  public ApiSpotInformation currentSample(ApiSample currentSample) {
    this.currentSample = currentSample;
    return this;
  }

  /**
   * Get currentSample
   * @return currentSample
  */
  @Valid 
  @Schema(name = "currentSample", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("currentSample")
  public ApiSample getCurrentSample() {
    return currentSample;
  }

  public void setCurrentSample(ApiSample currentSample) {
    this.currentSample = currentSample;
  }

  public ApiSpotInformation currentTemperature(ApiSample currentTemperature) {
    this.currentTemperature = currentTemperature;
    return this;
  }

  /**
   * Get currentTemperature
   * @return currentTemperature
  */
  @Valid 
  @Schema(name = "currentTemperature", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("currentTemperature")
  public ApiSample getCurrentTemperature() {
    return currentTemperature;
  }

  public void setCurrentTemperature(ApiSample currentTemperature) {
    this.currentTemperature = currentTemperature;
  }

  public ApiSpotInformation currentSamples(List<@Valid ApiSample> currentSamples) {
    this.currentSamples = currentSamples;
    return this;
  }

  public ApiSpotInformation addCurrentSamplesItem(ApiSample currentSamplesItem) {
    if (this.currentSamples == null) {
      this.currentSamples = new ArrayList<>();
    }
    this.currentSamples.add(currentSamplesItem);
    return this;
  }

  /**
   * The current sample of every measurement type available at the spot's station, including the main measurement type of the spot.
   * @return currentSamples
  */
  @NotNull @Valid 
  @Schema(name = "currentSamples", description = "The current sample of every measurement type available at the spot's station, including the main measurement type of the spot.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("currentSamples")
  public List<@Valid ApiSample> getCurrentSamples() {
    return currentSamples;
  }

  public void setCurrentSamples(List<@Valid ApiSample> currentSamples) {
    this.currentSamples = currentSamples;
  }

  public ApiSpotInformation flowStatusEnum(ApiFlowStatusEnum flowStatusEnum) {
    this.flowStatusEnum = flowStatusEnum;
    return this;
  }

  /**
   * Get flowStatusEnum
   * @return flowStatusEnum
  */
  @NotNull @Valid 
  @Schema(name = "flowStatusEnum", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("flowStatusEnum")
  public ApiFlowStatusEnum getFlowStatusEnum() {
    return flowStatusEnum;
  }

  public void setFlowStatusEnum(ApiFlowStatusEnum flowStatusEnum) {
    this.flowStatusEnum = flowStatusEnum;
  }

  public ApiSpotInformation dataPending(Boolean dataPending) {
    this.dataPending = dataPending;
    return this;
  }

  /**
   * True when no sample data has been fetched yet for this spot's station (e.g. a newly added French spot). The frontend should show a \"fetching data\" placeholder.
   * @return dataPending
  */
  @NotNull 
  @Schema(name = "dataPending", description = "True when no sample data has been fetched yet for this spot's station (e.g. a newly added French spot). The frontend should show a \"fetching data\" placeholder.", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("dataPending")
  public Boolean getDataPending() {
    return dataPending;
  }

  public void setDataPending(Boolean dataPending) {
    this.dataPending = dataPending;
  }

  public ApiSpotInformation notes(String notes) {
    this.notes = notes;
    return this;
  }

  /**
   * User-specific notes for this spot. Null when no notes have been set, or when the request is unauthenticated.
   * @return notes
  */
  @Size(max = 1000) 
  @Schema(name = "notes", description = "User-specific notes for this spot. Null when no notes have been set, or when the request is unauthenticated.", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("notes")
  public String getNotes() {
    return notes;
  }

  public void setNotes(String notes) {
    this.notes = notes;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ApiSpotInformation apiSpotInformation = (ApiSpotInformation) o;
    return Objects.equals(this.id, apiSpotInformation.id) &&
        Objects.equals(this.name, apiSpotInformation.name) &&
        Objects.equals(this.stationId, apiSpotInformation.stationId) &&
        Objects.equals(this.spotType, apiSpotInformation.spotType) &&
        Objects.equals(this.isPublic, apiSpotInformation.isPublic) &&
        Objects.equals(this.measurementType, apiSpotInformation.measurementType) &&
        Objects.equals(this.minValue, apiSpotInformation.minValue) &&
        Objects.equals(this.maxValue, apiSpotInformation.maxValue) &&
        Objects.equals(this.station, apiSpotInformation.station) &&
        Objects.equals(this.withNotification, apiSpotInformation.withNotification) &&
        Objects.equals(this.currentSample, apiSpotInformation.currentSample) &&
        Objects.equals(this.currentTemperature, apiSpotInformation.currentTemperature) &&
        Objects.equals(this.currentSamples, apiSpotInformation.currentSamples) &&
        Objects.equals(this.flowStatusEnum, apiSpotInformation.flowStatusEnum) &&
        Objects.equals(this.dataPending, apiSpotInformation.dataPending) &&
        Objects.equals(this.notes, apiSpotInformation.notes);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, name, stationId, spotType, isPublic, measurementType, minValue, maxValue, station, withNotification, currentSample, currentTemperature, currentSamples, flowStatusEnum, dataPending, notes);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ApiSpotInformation {\n");
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    name: ").append(toIndentedString(name)).append("\n");
    sb.append("    stationId: ").append(toIndentedString(stationId)).append("\n");
    sb.append("    spotType: ").append(toIndentedString(spotType)).append("\n");
    sb.append("    isPublic: ").append(toIndentedString(isPublic)).append("\n");
    sb.append("    measurementType: ").append(toIndentedString(measurementType)).append("\n");
    sb.append("    minValue: ").append(toIndentedString(minValue)).append("\n");
    sb.append("    maxValue: ").append(toIndentedString(maxValue)).append("\n");
    sb.append("    station: ").append(toIndentedString(station)).append("\n");
    sb.append("    withNotification: ").append(toIndentedString(withNotification)).append("\n");
    sb.append("    currentSample: ").append(toIndentedString(currentSample)).append("\n");
    sb.append("    currentTemperature: ").append(toIndentedString(currentTemperature)).append("\n");
    sb.append("    currentSamples: ").append(toIndentedString(currentSamples)).append("\n");
    sb.append("    flowStatusEnum: ").append(toIndentedString(flowStatusEnum)).append("\n");
    sb.append("    dataPending: ").append(toIndentedString(dataPending)).append("\n");
    sb.append("    notes: ").append(toIndentedString(notes)).append("\n");
    sb.append("}");
    return sb.toString();
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }
}

