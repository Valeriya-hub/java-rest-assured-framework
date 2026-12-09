package tests.api;

import api.client.BookApiClient;
import api.model.BookResponse;
import api.model.ReplaceBookRequest;
import api.model.ReplaceBookResponse;
import config.constants.ApiError;
import data.model.Book;
import data.provider.ReplaceBookPayloadProviders;
import data.model.TestUser;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import tests.base.BaseApiTest;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static api.assertions.ApiAssertions.*;
import static api.assertions.BookAssertions.assertValidBooksCollection;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@Epic("Book Collection")
public class ReplaceBookApiTest extends BaseApiTest {
    private static final String SCHEMA = "schemas/replace-book-response.json";
    // BOOK_1 is the book the user owns, BOOK_2 is the book it is replaced with.
    private static final Book BOOK_1 = Book.GIT_POCKET_GUIDE;
    private static final Book BOOK_2 = Book.SPEAKING_JAVASCRIPT;

    private final BookApiClient bookApiClient = new BookApiClient();

    /**
     * Precondition: a user with a token whose collection contains only BOOK_1.
     */
    private TestUser createUserWithBook1() {
        createTestUserViaApi();
        TestUser user = testUser();
        bookApiClient.addBookToUser(user.id(), user.token(), BOOK_1.isbn());
        return user;
    }

    private void assertCollectionIsStillBook1(TestUser owner, String message) {
        assertThat(userApiClient.getUserBookIsbns(owner.id(), owner.token()))
                .as(message)
                .containsExactly(BOOK_1.isbn());
    }

    @Feature("Collection API")
    @Story("Replace book in the user collection")
    @Test(
            description = "Replace a book in the collection with another available book",
            groups = {"api", "smoke"}
    )
    @Description("""
            Precondition: a user is created via API and has BOOK_1 in the collection.
            Request: PUT /BookStore/v1/Books/{BOOK_1} with the token, the userId and the ISBN of BOOK_2.
            Verification: status 200, JSON content type, the body matches the JSON schema;
            the response contains BOOK_2 and does not contain BOOK_1;
            GET /Account/v1/User/{userId} confirms the change was saved.
            """)
    public void replaceBookInUserCollection() {
        TestUser user = createUserWithBook1();

        Response response = bookApiClient.sendReplaceBookRequest(user.token(), BOOK_1.isbn(),
                new ReplaceBookRequest(user.id(), BOOK_2.isbn()));

        // Hard checks first: the body can be mapped only for a successful response.
        assertThat(response.statusCode())
                .as("Status code of the replace book request")
                .isEqualTo(200);
        assertMatchesSchema(response, SCHEMA);

        ReplaceBookResponse body = response.as(ReplaceBookResponse.class);
        List<String> collectionIsbns = userApiClient.getUserBookIsbns(user.id(), user.token());

        assertSoftly(softly -> {
            assertJsonContentType(softly, response);
            softly.assertThat(body.userId()).as("userId").isEqualTo(user.id());
            softly.assertThat(body.username()).as("username").isEqualTo(user.name());
            softly.assertThat(body.books())
                    .extracting(BookResponse::isbn)
                    .as("ISBNs in the replace book response")
                    .containsExactly(BOOK_2.isbn())
                    .doesNotContain(BOOK_1.isbn());
            softly.assertThat(collectionIsbns)
                    .as("ISBNs in the user's collection (state verification via GET)")
                    .containsExactly(BOOK_2.isbn())
                    .doesNotContain(BOOK_1.isbn());
        });
    }

    @Feature("Collection API")
    @Story("Replace book - contract")
    @Test(
            description = "The replace book response matches the JSON schema",
            groups = {"api", "regression"}
    )
    @Description("""
            Precondition: a user is created via API and has BOOK_1 in the collection.
            Request: PUT /BookStore/v1/Books/{BOOK_1} with the ISBN of BOOK_2.
            Verification: the body matches schemas/replace-book-response.json (types of userId, username
            and of every book field: isbn, title, subTitle, author, publish_date, publisher, pages,
            description, website); the books have their details filled and unique ISBNs.
            """)
    public void replaceBookResponseMatchesSchema() {
        TestUser user = createUserWithBook1();

        Response response = bookApiClient.sendReplaceBookRequest(user.token(), BOOK_1.isbn(),
                new ReplaceBookRequest(user.id(), BOOK_2.isbn()));

        assertThat(response.statusCode())
                .as("Status code of the replace book request")
                .isEqualTo(200);
        assertMatchesSchema(response, SCHEMA);

        ReplaceBookResponse body = response.as(ReplaceBookResponse.class);
        assertSoftly(softly -> assertValidBooksCollection(softly, body.books()));
    }

    @Feature("Collection API")
    @Story("Replace book - negative scenarios")
    @Test(
            description = "Replacing a book that is not allowed for the collection is rejected",
            dataProvider = "replaceNotAllowedIsbns",
            dataProviderClass = ReplaceBookPayloadProviders.class,
            groups = {"api", "regression"}
    )
    @Description("""
            Precondition: a user is created via API and has only BOOK_1 in the collection.
            Request: PUT /BookStore/v1/Books/{ISBN in the path} with the ISBN in the body:
            a catalog book that is not in the collection; the same book replaced with itself.
            Verification: the request is rejected with status 400 and the
            'ISBN supplied is not available in User's Collection!' error (code 1206);
            GET /Account/v1/User/{userId} shows exactly one book (BOOK_1), without a duplicate.
            """)
    public void replaceBookNotAllowed(String scenario, String isbnInPath, String isbnInBody) {
        // 'scenario' is not used in the request: it only names the case in the test report.
        TestUser user = createUserWithBook1();

        Response response = bookApiClient.sendReplaceBookRequest(user.token(), isbnInPath,
                new ReplaceBookRequest(user.id(), isbnInBody));

        assertApiError(response, ApiError.ISBN_NOT_IN_COLLECTION);
        assertCollectionIsStillBook1(user, "The rejected request must leave the collection unchanged (no duplicate)");
    }

    @Feature("Collection API")
    @Story("Replace book - negative scenarios")
    @Test(
            description = "Replacing a book with an ISBN that does not exist in the system is rejected",
            groups = {"api", "regression"}
    )
    @Description("""
            Precondition: a user is created via API and has BOOK_1 in the collection.
            Request: PUT /BookStore/v1/Books/{BOOK_1} with the ISBN 0000000000000 in the body.
            Verification: the request is rejected with status 400 and the
            'ISBN supplied is not available in Books Collection!' error (code 1205);
            the collection still contains BOOK_1.
            """)
    public void replaceBookWithNonExistentIsbn() {
        TestUser user = createUserWithBook1();

        Response response = bookApiClient.sendReplaceBookRequest(user.token(), BOOK_1.isbn(),
                new ReplaceBookRequest(user.id(), "0000000000000"));

        assertApiError(response, ApiError.BOOK_ISBN_NOT_AVAILABLE);
        assertCollectionIsStillBook1(user, "The rejected request must leave the collection unchanged");
    }

    @Feature("Collection API")
    @Story("Replace book - negative scenarios")
    @Test(
            description = "Replacing a book with an incorrect userId is rejected",
            dataProvider = "incorrectUserIdsForReplace",
            dataProviderClass = ReplaceBookPayloadProviders.class,
            groups = {"api", "regression"}
    )
    @Description("""
            Precondition: a user is created via API and has BOOK_1 in the collection, so only the userId is wrong.
            Request: PUT /BookStore/v1/Books/{BOOK_1} with a non-existent UUID and with an invalid UUID format.
            Verification: the request is rejected with status 401 and the 'User Id not correct!' error (code 1207);
            the collection of the real user is unchanged.
            """)
    public void replaceBookWithIncorrectUserId(String scenario, String userId) {
        // 'scenario' is not used in the request: it only names the case in the test report.
        TestUser user = createUserWithBook1();

        Response response = bookApiClient.sendReplaceBookRequest(user.token(), BOOK_1.isbn(),
                new ReplaceBookRequest(userId, BOOK_2.isbn()));

        assertApiError(response, ApiError.USER_ID_NOT_CORRECT);
        assertCollectionIsStillBook1(user, "The rejected request must leave the collection unchanged");
    }

    @Feature("Collection API")
    @Story("Replace book - negative scenarios")
    @Test(
            description = "Replacing a book with an invalid request body is rejected",
            dataProvider = "invalidReplaceBodies",
            dataProviderClass = ReplaceBookPayloadProviders.class,
            groups = {"api", "regression"}
    )
    @Description("""
            Precondition: a user is created via API and has BOOK_1 in the collection.
            Request: PUT /BookStore/v1/Books/{BOOK_1} with an empty userId, without userId,
            without isbn, and with an empty JSON body.
            Verification: the request is rejected with status 400 and the
            'Request Body is Invalid!' error (code 1207); the collection is unchanged.
            """)
    public void replaceBookWithInvalidBody(String scenario,
                                           Function<String, Map<String, Object>> bodyFactory) {
        // 'scenario' is not used in the request: it only names the case in the test report.
        TestUser user = createUserWithBook1();

        Response response = bookApiClient.sendReplaceBookRequest(user.token(), BOOK_1.isbn(),
                bodyFactory.apply(user.id()));

        assertApiError(response, ApiError.REQUEST_BODY_INVALID);
        assertCollectionIsStillBook1(user, "The rejected request must leave the collection unchanged");
    }

    @Feature("Collection API")
    @Story("Replace book - negative scenarios")
    @Test(
            description = "A user cannot replace a book in the collection of another user",
            groups = {"api", "regression"}
    )
    @Description("""
            Precondition: user A (with Token_A) and user B are created via API; both have BOOK_1 in the collection.
            Request: PUT /BookStore/v1/Books/{BOOK_1} with Token_A, the userId of user B and the ISBN of BOOK_2.
            Verification: the request is rejected with status 401 and the 'User not authorized!' error (code 1200);
            the collection of user B still contains only BOOK_1.
            """)
    public void replaceBookInAnotherUserCollection() {
        TestUser userA = createUserWithBook1();
        TestUser userB = createExtraUser();
        bookApiClient.addBookToUser(userB.id(), userB.token(), BOOK_1.isbn());

        // The token belongs to user A, but the userId in the body belongs to user B.
        Response response = bookApiClient.sendReplaceBookRequest(userA.token(), BOOK_1.isbn(),
                new ReplaceBookRequest(userB.id(), BOOK_2.isbn()));

        assertApiError(response, ApiError.USER_NOT_AUTHORIZED);
        assertCollectionIsStillBook1(userB, "The rejected request must not change the collection of another user");
    }
}
