package api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Response of PUT /BookStore/v1/Books/{ISBN}: the user with the updated collection.
 * The full structure is described by schemas/replace-book-response.json.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ReplaceBookResponse(
        @JsonProperty("userId") String userId,
        @JsonProperty("username") String username,
        @JsonProperty("books") List<BookResponse> books
) {
}
