package com.aa.msw.gen.api;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import org.openapitools.jackson.nullable.JsonNullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * ApiExportedAccount
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-24T13:49:31.047408416+01:00[Europe/Zurich]", comments = "Generator version: 7.5.0")
public class ApiExportedAccount {

  private String firebaseId;

  private String email;

  public ApiExportedAccount() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public ApiExportedAccount(String firebaseId) {
    this.firebaseId = firebaseId;
  }

  public ApiExportedAccount firebaseId(String firebaseId) {
    this.firebaseId = firebaseId;
    return this;
  }

  /**
   * Get firebaseId
   * @return firebaseId
  */
  @NotNull 
  @Schema(name = "firebaseId", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("firebaseId")
  public String getFirebaseId() {
    return firebaseId;
  }

  public void setFirebaseId(String firebaseId) {
    this.firebaseId = firebaseId;
  }

  public ApiExportedAccount email(String email) {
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

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ApiExportedAccount apiExportedAccount = (ApiExportedAccount) o;
    return Objects.equals(this.firebaseId, apiExportedAccount.firebaseId) &&
        Objects.equals(this.email, apiExportedAccount.email);
  }

  @Override
  public int hashCode() {
    return Objects.hash(firebaseId, email);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class ApiExportedAccount {\n");
    sb.append("    firebaseId: ").append(toIndentedString(firebaseId)).append("\n");
    sb.append("    email: ").append(toIndentedString(email)).append("\n");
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

