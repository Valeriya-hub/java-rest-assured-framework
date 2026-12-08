package api.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Body of PUT /BookStore/v1/Books/{ISBN}: the book to put in place of the one named in the path.
 */
public record ReplaceBookRequest(
        @JsonProperty("userId") String userId,
        @JsonProperty("isbn") String isbn
) {
}
