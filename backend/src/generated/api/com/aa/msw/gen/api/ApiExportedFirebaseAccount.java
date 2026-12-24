package com.aa.msw.gen.api;

import java.net.URI;
import java.util.Objects;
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
 * The data stored in Firebase Authentication. Missing if the Firebase account does not exist anymore.
 */

@Schema(name = "ApiExportedFirebaseAccount", description = "The data stored in Firebase Authentication. Missing if the Firebase account does not exist anymore.")
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-24T13:49:31.047408416+01:00[Europe/Zurich]", comments = "Generator version: 7.5.0")
public class ApiExportedFirebaseAccount {

  private String email;

  private Boolean emailVerified;

  private String name;

  private String photoUrl;

  @Valid
  private List<String> loginMethods = new ArrayList<>();

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime createdAt;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private OffsetDateTime lastLoginAt;

  public ApiExportedFirebaseAccount() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public ApiExportedFirebaseAccount(Boolean emailVerified, List<String> loginMethods) {
    this.emailVerified = emailVerified;
    this.loginMethods = loginMethods;
  }

  public ApiExportedFirebaseAccount email(String email) {
    this.email = email;
    return this;
  }

  /**
   * Get email
   * @return email
  */
  
  @Schema(name = "email", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("email")
  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public ApiExportedFirebaseAccount emailVerified(Boolean emailVerified) {
    this.emailVerified = emailVerified;
    return this;
  }

  /**
   * Get emailVerified
   * @return emailVerified
  */
  @NotNull 
  @Schema(name = "emailVerified", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("emailVerified")
  public Boolean getEmailVerified() {
    return emailVerified;
  }

  public void setEmailVerified(Boolean emailVerified) {
    this.emailVerified = emailVerified;
  }

  public ApiExportedFirebaseAccount name(String name) {
    this.name = name;
    return this;
  }

  /**
   * Get name
   * @return name
  */
  
  @Schema(name = "name", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("name")
  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public ApiExportedFirebaseAccount photoUrl(String photoUrl) {
    this.photoUrl = photoUrl;
    return this;
  }

  /**
   * Get photoUrl
   * @return photoUrl
  */
  
  @Schema(name = "photoUrl", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("photoUrl")
  public String getPhotoUrl() {
    return photoUrl;
  }

  public void setPhotoUrl(String photoUrl) {
    this.photoUrl = photoUrl;
  }

  public ApiExportedFirebaseAccount loginMethods(List<String> loginMethods) {
    this.loginMethods = loginMethods;
    return this;
  }

  public ApiExportedFirebaseAccount addLoginMethodsItem(String loginMethodsItem) {
    if (this.loginMethods == null) {
      this.loginMethods = new ArrayList<>();
    }
    this.loginMethods.add(loginMethodsItem);
    return this;
  }

  /**
   * Get loginMethods
   * @return loginMethods
  */
  @NotNull 
  @Schema(name = "loginMethods", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("loginMethods")
  public List<String> getLoginMethods() {
    return loginMethods;
  }

  public void setLoginMethods(List<String> loginMethods) {
    this.loginMethods = loginMethods;
  }

  public ApiExportedFirebaseAccount createdAt(OffsetDateTime createdAt) {
    this.createdAt = createdAt;
    return this;
  }

  /**
   * Get createdAt
   * @return createdAt
  */
  @Valid 
  @Schema(name = "createdAt", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("createdAt")
  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(OffsetDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public ApiExportedFirebaseAccount lastLoginAt(OffsetDateTime lastLoginAt) {
    this.lastLoginAt = lastLoginAt;
    return this;
  }

  /**
   * Get lastLoginAt
   * @return lastLoginAt
  */
  @Valid 
  @Schema(name = "lastLoginAt", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("lastLoginAt")
  public OffsetDateTime getLastLoginAt() {
    return lastLoginAt;
  }

  public void setLastLoginAt(OffsetDateTime lastLoginAt) {
    this.lastLoginAt = lastLoginAt;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ApiExportedFirebaseAccount apiExportedFirebaseAccount = (ApiExportedFirebaseAccount) o;
    return Objects.equals(this.email, apiExportedFirebaseAccount.email) &&
        Objects.equals(this.emailVerified, apiExportedFirebaseAccount.emailVerified) &&
        Objects.equals(this.name, apiExportedFirebaseAccount.name) &&
        Objects.equals(this.photoUrl, apiExportedFirebaseAccount.photoUrl) &&
        Objects.equals(this.loginMethods, apiExportedFirebaseAccount.loginMethods) &&
        Objects.equals(this.createdAt, apiExportedFirebaseAccount.createdAt) &&
        Objects.equals(this.lastLoginAt, apiExportedFirebaseAccount.lastLoginAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(email, emailVerified, name, photoUrl, loginMethods, createdAt, lastLoginAt);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ApiExportedFirebaseAccount {\n");
    sb.append("    email: ").append(toIndentedString(email)).append("\n");
    sb.append("    emailVerified: ").append(toIndentedString(emailVerified)).append("\n");
    sb.append("    name: ").append(toIndentedString(name)).append("\n");
    sb.append("    photoUrl: ").append(toIndentedString(photoUrl)).append("\n");
    sb.append("    loginMethods: ").append(toIndentedString(loginMethods)).append("\n");
    sb.append("    createdAt: ").append(toIndentedString(createdAt)).append("\n");
    sb.append("    lastLoginAt: ").append(toIndentedString(lastLoginAt)).append("\n");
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

