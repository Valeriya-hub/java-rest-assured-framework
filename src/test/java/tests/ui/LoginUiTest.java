package tests.ui;

import auth.AuthSession;
import data.model.TestUser;
import data.factory.UserFactory;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.Test;
import tests.base.BaseTest;
import ui.LoginPage;
import ui.ProfilePage;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Account & Authentication")
public class LoginUiTest extends BaseTest {

    @Feature("Authentication")
    @Story("Login")
    @Test(
            description = "User cannot login with incorrect password",
            groups = {"regression", "ui"}
    )
    @Description("""
            Precondition: a new test user is created via API, user is not authorized.
            UI: attempt to authorize with incorrect password is made.
            Verification: incorrect password message appears on the page.
            User remains on login page.
            """)
    public void userCannotLoginWithWrongPassword() {
        createTestUserViaApi();
        TestUser user = testUser();

        new LoginPage()
                .open()
                .attemptLoginAs(user.name(), UserFactory.WRONG_PASSWORD)
                .shouldSeeInvalidCredentialsError()
                .verifyIsStillOnLoginPage();
    }

    @Feature("Authentication")
    @Story("Login")
    @Test(
            description = "User cannot login with empty password",
            groups = {"regression", "ui"}
    )
    @Description("""
            Precondition: a new test user is created via API, user is not authorized.
            UI: attempt to authorize with empty password is made.
            Verification: The password input is highlighted with a red border.
            User remains on login page.
            """)
    public void userCannotLoginWithEmptyPassword() {
        createTestUserViaApi();
        TestUser user = testUser();

        new LoginPage()
                .open()
                .attemptLoginAs(user.name(), "")
                .shouldSeeInvalidPasswordInput()
                .verifyIsStillOnLoginPage();
    }

    @Feature("Authentication")
    @Story("Logout")
    @Test(
            description = "Authorized user can successfully log out",
            groups = {"smoke", "regression", "ui"}
    )
    @Description("""
            Precondition: A new test user is created via API, user is authorized.
            UI: User clicks the Logout button on the Profile page.
            Verification: User is redirected to the Login page, check that the 'token'
            cookie is cleared/empty. Re-open Profile page directly via URL. Verify that
            application shows unauthenticated state (warning message with Login and Register links).
            Verify that the 'token' cookie remains empty and session was not restored.
            """)
    public void authorizedUserCanLogout() {
        createTestUserViaApi();
        TestUser user = testUser();

        AuthSession.injectAuthCookies(user.id(), user.name(), user.token(), user.tokenExpires());
        new ProfilePage()
                .open()
                .shouldBeOpened()
                .shouldSeeUserName(user.name())
                .shouldSeeLogoutButton()
                .clickLogoutButton()
                .shouldBeOpened()
                .shouldSeeLoginButton();

        assertThat(AuthSession.getAuthTokenFromCookie())
                .as("After logout, auth token cookie should be empty or deleted")
                .isBlank();

        // Try to access Profile again after logout
        new ProfilePage().open()
                .shouldBeOpened()
                .shouldSeeUnauthenticatedState();

        // Verify that the auth token cookie remains cleared
        assertThat(AuthSession.getAuthTokenFromCookie())
                .as("Accessing Profile after logout must not restore the auth token")
                .isBlank();
    }
}

