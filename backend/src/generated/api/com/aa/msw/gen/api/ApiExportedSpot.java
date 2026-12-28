package com.aa.msw.gen.api;

import java.net.URI;
import java.util.Objects;
import com.aa.msw.gen.api.ApiMeasurementType;
import com.aa.msw.gen.api.ApiStationId;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * ApiExportedSpot
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-28T15:36:58.581878+01:00[Europe/Zurich]", comments = "Generator version: 7.5.0")
public class ApiExportedSpot {

  private String name;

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

  private ApiStationId station;

  private ApiMeasurementType measurementType;

  private Double minValue;

  private Double maxValue;

  private Boolean isPublic;

  private Integer position;

  private Boolean withNotification;

  private String notes;

  public ApiExportedSpot() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public ApiExportedSpot(String name, SpotTypeEnum spotType, ApiStationId station, ApiMeasurementType measurementType, Double minValue, Double maxValue, Boolean isPublic, Integer position, Boolean withNotification) {
    this.name = name;
    this.spotType = spotType;
    this.station = station;
    this.measurementType = measurementType;
    this.minValue = minValue;
    this.maxValue = maxValue;
    this.isPublic = isPublic;
    this.position = position;
    this.withNotification = withNotification;
  }

  public ApiExportedSpot name(String name) {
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

  public ApiExportedSpot spotType(SpotTypeEnum spotType) {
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

  public ApiExportedSpot station(ApiStationId station) {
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
  public ApiStationId getStation() {
    return station;
  }

  public void setStation(ApiStationId station) {
    this.station = station;
  }

  public ApiExportedSpot measurementType(ApiMeasurementType measurementType) {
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

  public ApiExportedSpot minValue(Double minValue) {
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

  public ApiExportedSpot maxValue(Double maxValue) {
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

  public ApiExportedSpot isPublic(Boolean isPublic) {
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

  public ApiExportedSpot position(Integer position) {
    this.position = position;
    return this;
  }

  /**
   * Get position
   * @return position
  */
  @NotNull 
  @Schema(name = "position", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("position")
  public Integer getPosition() {
    return position;
  }

  public void setPosition(Integer position) {
    this.position = position;
  }

  public ApiExportedSpot withNotification(Boolean withNotification) {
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

  public ApiExportedSpot notes(String notes) {
    this.notes = notes;
    return this;
  }

  /**
   * Get notes
   * @return notes
  */
  
  @Schema(name = "notes", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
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
    ApiExportedSpot apiExportedSpot = (ApiExportedSpot) o;
    return Objects.equals(this.name, apiExportedSpot.name) &&
        Objects.equals(this.spotType, apiExportedSpot.spotType) &&
        Objects.equals(this.station, apiExportedSpot.station) &&
        Objects.equals(this.measurementType, apiExportedSpot.measurementType) &&
        Objects.equals(this.minValue, apiExportedSpot.minValue) &&
        Objects.equals(this.maxValue, apiExportedSpot.maxValue) &&
        Objects.equals(this.isPublic, apiExportedSpot.isPublic) &&
        Objects.equals(this.position, apiExportedSpot.position) &&
        Objects.equals(this.withNotification, apiExportedSpot.withNotification) &&
        Objects.equals(this.notes, apiExportedSpot.notes);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, spotType, station, measurementType, minValue, maxValue, isPublic, position, withNotification, notes);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ApiExportedSpot {\n");
    sb.append("    name: ").append(toIndentedString(name)).append("\n");
    sb.append("    spotType: ").append(toIndentedString(spotType)).append("\n");
    sb.append("    station: ").append(toIndentedString(station)).append("\n");
    sb.append("    measurementType: ").append(toIndentedString(measurementType)).append("\n");
    sb.append("    minValue: ").append(toIndentedString(minValue)).append("\n");
    sb.append("    maxValue: ").append(toIndentedString(maxValue)).append("\n");
    sb.append("    isPublic: ").append(toIndentedString(isPublic)).append("\n");
    sb.append("    position: ").append(toIndentedString(position)).append("\n");
    sb.append("    withNotification: ").append(toIndentedString(withNotification)).append("\n");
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

