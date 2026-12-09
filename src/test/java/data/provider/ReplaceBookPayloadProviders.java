package data.provider;

import data.model.Book;
import org.testng.annotations.DataProvider;

import java.util.Map;
import java.util.function.Function;

/**
 * Data providers for the PUT /BookStore/v1/Books/{ISBN} tests.
 * In every scenario the user owns only Book.GIT_POCKET_GUIDE.
 * The first column only names the case in the test report.
 */
public class ReplaceBookPayloadProviders {
    private static final String NEW_ISBN = Book.SPEAKING_JAVASCRIPT.isbn();

    // The userId is known only when the test runs, so bodies are built from it lazily.
    private static final Function<String, Map<String, Object>> EMPTY_USER_ID =
            userId -> Map.of("userId", "", "isbn", NEW_ISBN);
    private static final Function<String, Map<String, Object>> NO_USER_ID =
            userId -> Map.of("isbn", NEW_ISBN);
    private static final Function<String, Map<String, Object>> NO_ISBN =
            userId -> Map.of("userId", userId);
    private static final Function<String, Map<String, Object>> EMPTY_BODY =
            userId -> Map.of();

    /**
     * Pairs (ISBN in the path, ISBN in the body) rejected with 400 and
     * the 'ISBN supplied is not available in User's Collection!' error (code 1206).
     */
    @DataProvider(name = "replaceNotAllowedIsbns")
    public static Object[][] replaceNotAllowedIsbns() {
        return new Object[][]{
                {"book exists in the catalog, but not in the user's collection",
                        Book.DESIGNING_EVOLVABLE_WEB_APIS.isbn(), NEW_ISBN},
                {"book is replaced with itself",
                        Book.GIT_POCKET_GUIDE.isbn(), Book.GIT_POCKET_GUIDE.isbn()}
        };
    }

    /**
     * userId values rejected with 401 and the 'User Id not correct!' error (code 1207).
     */
    @DataProvider(name = "incorrectUserIdsForReplace")
    public static Object[][] incorrectUserIdsForReplace() {
        return new Object[][]{
                {"non-existent UUID", "00000000-0000-0000-0000-000000000000"},
                {"invalid UUID format", "invalid-uuid-format"}
        };
    }

    /**
     * Bodies rejected with 400 and the 'Request Body is Invalid!' error (code 1207).
     * The second column builds the body from the userId of the current test user.
     */
    @DataProvider(name = "invalidReplaceBodies")
    public static Object[][] invalidReplaceBodies() {
        return new Object[][]{
                {"empty userId", EMPTY_USER_ID},
                {"userId field is absent", NO_USER_ID},
                {"isbn field is absent", NO_ISBN},
                {"empty JSON body", EMPTY_BODY}
        };
    }
}
