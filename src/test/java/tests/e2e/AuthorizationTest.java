package tests.e2e;

import auth.AuthSession;
import data.model.TestUser;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.Test;
import tests.base.BaseTest;
import ui.BookStorePage;
import ui.LoginPage;
import ui.ProfilePage;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Account & Authentication")
public class AuthorizationTest extends BaseTest {

    @Feature("Authentication")
    @Story("Login")
    @Test(
            description = "Authorized user sees their name and profile icon",
            groups = {"smoke", "regression", "e2e"}
    )
    @Description("""
            Precondition: a new test user is created via API, user is authorized
            (session is established). UI: Book Store page is opened.
            Verification: Login button is not visible on the page, user name on the page
            matches the one used for login.
            """)
    public void authorizedUserSeesUsernameAndProfileIcon() {

        createTestUserViaApi();
        TestUser user = testUser();

        ProfilePage profilePage = new LoginPage()
                .open()
                .loginAs(user.name(), user.password());

        profilePage
                .shouldBeOpened()
                .shouldSeeUserName(user.name())
                .shouldSeeLogoutButton();

        new BookStorePage()
                .open()
                .shouldBeOpened()
                .shouldSeeUserName(user.name())
                .shouldNotSeeLoginButton();

        String sessionToken = AuthSession.getAuthTokenFromCookie();
        assertThat(sessionToken)
                .as("After successful login, auth token should appear in browser cookie")
                .isNotBlank();

        // The UI login issues a new token, and demoqa may invalidate the previous one.
        // Cleanup in tearDown must use the token that is valid now.
        updateTestUserToken(sessionToken, user.tokenExpires());
    }
}
