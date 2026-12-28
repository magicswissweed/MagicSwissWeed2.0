package com.aa.msw.gen.api;

import java.net.URI;
import java.util.Objects;
import com.aa.msw.gen.api.ApiExportedAccount;
import com.aa.msw.gen.api.ApiExportedFirebaseAccount;
import com.aa.msw.gen.api.ApiExportedSpot;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.openapitools.jackson.nullable.JsonNullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * ApiUserDataExport
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-24T13:49:31.047408416+01:00[Europe/Zurich]", comments = "Generator version: 7.5.0")
public class ApiUserDataExport {

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime exportedAt;

  private ApiExportedAccount account;

  private ApiExportedFirebaseAccount firebaseAccount;

  @Valid
  private List<@Valid ApiExportedSpot> spots = new ArrayList<>();

  @Valid
  private List<String> pushTokens = new ArrayList<>();

  public ApiUserDataExport() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public ApiUserDataExport(OffsetDateTime exportedAt, ApiExportedAccount account, List<@Valid ApiExportedSpot> spots, List<String> pushTokens) {
    this.exportedAt = exportedAt;
    this.account = account;
    this.spots = spots;
    this.pushTokens = pushTokens;
  }

  public ApiUserDataExport exportedAt(OffsetDateTime exportedAt) {
    this.exportedAt = exportedAt;
    return this;
  }

  /**
   * Get exportedAt
   * @return exportedAt
  */
  @NotNull @Valid 
  @Schema(name = "exportedAt", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("exportedAt")
  public OffsetDateTime getExportedAt() {
    return exportedAt;
  }

  public void setExportedAt(OffsetDateTime exportedAt) {
    this.exportedAt = exportedAt;
  }

  public ApiUserDataExport account(ApiExportedAccount account) {
    this.account = account;
    return this;
  }

  /**
   * Get account
   * @return account
  */
  @NotNull @Valid 
  @Schema(name = "account", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("account")
  public ApiExportedAccount getAccount() {
    return account;
  }

  public void setAccount(ApiExportedAccount account) {
    this.account = account;
  }

  public ApiUserDataExport firebaseAccount(ApiExportedFirebaseAccount firebaseAccount) {
    this.firebaseAccount = firebaseAccount;
    return this;
  }

  /**
   * Get firebaseAccount
   * @return firebaseAccount
  */
  @Valid 
  @Schema(name = "firebaseAccount", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("firebaseAccount")
  public ApiExportedFirebaseAccount getFirebaseAccount() {
    return firebaseAccount;
  }

  public void setFirebaseAccount(ApiExportedFirebaseAccount firebaseAccount) {
    this.firebaseAccount = firebaseAccount;
  }

  public ApiUserDataExport spots(List<@Valid ApiExportedSpot> spots) {
    this.spots = spots;
    return this;
  }

  public ApiUserDataExport addSpotsItem(ApiExportedSpot spotsItem) {
    if (this.spots == null) {
      this.spots = new ArrayList<>();
    }
    this.spots.add(spotsItem);
    return this;
  }

  /**
   * Get spots
   * @return spots
  */
  @NotNull @Valid 
  @Schema(name = "spots", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("spots")
  public List<@Valid ApiExportedSpot> getSpots() {
    return spots;
  }

  public void setSpots(List<@Valid ApiExportedSpot> spots) {
    this.spots = spots;
  }

  public ApiUserDataExport pushTokens(List<String> pushTokens) {
    this.pushTokens = pushTokens;
    return this;
  }

  public ApiUserDataExport addPushTokensItem(String pushTokensItem) {
    if (this.pushTokens == null) {
      this.pushTokens = new ArrayList<>();
    }
    this.pushTokens.add(pushTokensItem);
    return this;
  }

  /**
   * Get pushTokens
   * @return pushTokens
  */
  @NotNull 
  @Schema(name = "pushTokens", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("pushTokens")
  public List<String> getPushTokens() {
    return pushTokens;
  }

  public void setPushTokens(List<String> pushTokens) {
    this.pushTokens = pushTokens;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ApiUserDataExport apiUserDataExport = (ApiUserDataExport) o;
    return Objects.equals(this.exportedAt, apiUserDataExport.exportedAt) &&
        Objects.equals(this.account, apiUserDataExport.account) &&
        Objects.equals(this.firebaseAccount, apiUserDataExport.firebaseAccount) &&
        Objects.equals(this.spots, apiUserDataExport.spots) &&
        Objects.equals(this.pushTokens, apiUserDataExport.pushTokens);
  }

  @Override
  public int hashCode() {
    return Objects.hash(exportedAt, account, firebaseAccount, spots, pushTokens);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ApiUserDataExport {\n");
    sb.append("    exportedAt: ").append(toIndentedString(exportedAt)).append("\n");
    sb.append("    account: ").append(toIndentedString(account)).append("\n");
    sb.append("    firebaseAccount: ").append(toIndentedString(firebaseAccount)).append("\n");
    sb.append("    spots: ").append(toIndentedString(spots)).append("\n");
    sb.append("    pushTokens: ").append(toIndentedString(pushTokens)).append("\n");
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

