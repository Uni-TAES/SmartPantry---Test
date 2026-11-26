
package navigation

import com.kms.katalon.core.testobject.SelectorMethod
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

import internal.GlobalVariable

import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

class NavigationSteps {
    private final String baseUrl = GlobalVariable.G_APP_URL
    private String layout
    private boolean browserOpened = false
    private Map originalState

    private TestObject element(String xpath) {
        TestObject target = new TestObject('US85: ' + xpath)
        target.setSelectorMethod(SelectorMethod.XPATH)
        target.setSelectorValue(SelectorMethod.XPATH, xpath)
        target
    }

    private TestObject testId(String id) {
        element("//*[@data-testid='${id}']")
    }

    private TestObject navigation() {
        testId(layout + '-navigation')
    }

    private TestObject link(String page) {
        testId(layout + '-navigation-' + page)
    }

    private TestObject profileDropdown() {
        testId(layout + '-navigation-profile-dropdown')
    }

    private TestObject profileView() {
        testId(layout + '-navigation-profile-view')
    }

    private TestObject manageProfiles() {
        testId(layout + '-navigation-manage-profiles')
    }

    private void visible(TestObject target) {
        assert WebUI.waitForElementVisible(target, 10) :
            'Expected visible element: ' + target.getObjectId()

        WebUI.verifyElementVisible(target)
    }

    private void verifyPath(String path) {
        // Wait for Vue Router's asynchronous navigation before reading the URL.
        WebUI.waitForElementVisible(element("//main"), 10)
        WebUI.waitForPageLoad(10)
        assert WebUI.waitForElementPresent(element("//html"), 5)

        WebUI.verifyMatch(
            WebUI.getUrl(),
            java.util.regex.Pattern.quote(baseUrl + path) + '/?(?:[?#].*)?',
            true
        )
    }

    private void openBrowser(String requestedLayout) {
        assert requestedLayout in ['desktop', 'mobile']

        layout = requestedLayout

        WebUI.openBrowser('')
        browserOpened = true

        WebUI.setViewPortSize(
            layout == 'desktop' ? 1280 : 390,
            844
        )

        WebUI.navigateToUrl(baseUrl)
        WebUI.executeJavaScript('localStorage.clear();', [])
    }

    @Given('a saved household is available on the {string} layout')
    void savedHousehold(String requestedLayout) {
        openBrowser(requestedLayout)

        originalState = [
            activeProfileId: 'us85-household',
            profiles: [[
                id: 'us85-household',
                name: 'Navigation Household',
                servingCount: 4,
                dietaryLifestyle: 'Vegetarian',
                allergies: ['Peanuts'],
                noAllergies: false,
                excludedIngredients: ['Mushrooms'],
                noExcludedIngredients: false,
                isDefault: true,
                createdAt: '2026-01-01T10:00:00.000Z',
                updatedAt: '2026-01-01T10:00:00.000Z'
            ]]
        ]

        // Fixtures only; navigation itself must use real UI clicks.
        WebUI.executeJavaScript(
            "localStorage.setItem('profiles', arguments[0]);",
            [JsonOutput.toJson(originalState)]
        )

        WebUI.navigateToUrl(baseUrl + '/dashboard')

        verifyActivePage('dashboard')

        String otherLayout = layout == 'desktop' ? 'mobile' : 'desktop'

        WebUI.verifyElementNotVisible(
            testId(otherLayout + '-navigation')
        )
    }

    @Given('a new user opens the application on the {string} layout')
    void newUser(String requestedLayout) {
        openBrowser(requestedLayout)
        WebUI.navigateToUrl(baseUrl + '/')
    }

    @When('I use navigation to open {string}')
    void navigate(String page) {
        assert page in ['dashboard', 'pantry', 'profile']

        visible(navigation())

        if (page == 'profile') {
            visible(link('profile'))
            WebUI.click(link('profile'))

            visible(profileDropdown())
            visible(profileView())

            WebUI.click(profileView())
        } else {
            visible(link(page))
            WebUI.click(link(page))
        }

        assert WebUI.waitForElementAttributeValue(
            link(page),
            'aria-current',
            'page',
            10
        )
    }

    private void verifyActiveItem(String page) {
        visible(navigation())

        WebUI.verifyElementAttributeValue(
            link(page),
            'aria-current',
            'page',
            5
        )

        ['dashboard', 'pantry', 'profile']
            .findAll { it != page }
            .each { other ->
                assert WebUI.getAttribute(link(other), 'aria-current') != 'page' :
                    'Multiple navigation items are active'
            }
    }

    @Then('the {string} page and navigation item should be active')
    void verifyActivePage(String page) {
        Map selectors = [
            dashboard: "//main//h1[normalize-space(.)='SmartPantry']",
            pantry: "//main//h1[normalize-space(.)='Pantry']",
            profile: "//main//*[@data-slot='card-title' and normalize-space(.)='Navigation Household']"
        ]

        assert selectors.containsKey(page)

        visible(element(selectors[page]))

        verifyPath('/' + page)
        verifyActiveItem(page)
    }

    @When('I open household management')
    void manageHouseholds() {
        visible(link('profile'))
        WebUI.click(link('profile'))

        visible(profileDropdown())

        TestObject manageLink = manageProfiles()

        visible(manageLink)
        WebUI.click(manageLink)

        visible(element("//main//h2[normalize-space(.)='Your households']"))
    }

    @When('I open the new household page')
    void newHouseholdPage() {
        TestObject newLink = element("//a[@href='/profiles/new']")

        visible(newLink)
        WebUI.click(newLink)

        visible(testId('profile-name-input'))
    }

    @When('I visit the saved household editor')
    void visitEditor() {
        WebUI.navigateToUrl(
            baseUrl + '/profiles/us85-household/edit'
        )

        visible(element("//main//h1[normalize-space(.)='Update profile']"))
    }

    @Then('Profile navigation should stay active on {string}')
    void verifyProfileSection(String path) {
        verifyPath(path)
        verifyActiveItem('profile')
    }

    @When('I reload the navigation page')
    void reload() {
        WebUI.refresh()
    }

    @When('I click the SmartPantry brand')
    void clickBrand() {
        visible(testId('desktop-navigation-brand'))

        WebUI.click(testId('desktop-navigation-brand'))

        assert WebUI.waitForElementAttributeValue(
            link('dashboard'),
            'aria-current',
            'page',
            10
        )
    }

    @When('I visit Pantry directly without a household')
    void visitProtectedPage() {
        WebUI.navigateToUrl(baseUrl + '/pantry')
    }

    @Then('onboarding should be displayed without navigation')
    void verifyOnboarding() {
        visible(testId('profile-name-input'))
        verifyPath('/onboarding')

        // Both layouts must be absent, not merely hidden by responsive CSS.
        WebUI.verifyElementNotPresent(
            testId('desktop-navigation'),
            1
        )

        WebUI.verifyElementNotPresent(
            testId('mobile-navigation'),
            1
        )
    }

    @Then('navigation should not change saved household data')
    void verifyUnchanged() {
        String json = WebUI.executeJavaScript(
            "return localStorage.getItem('profiles');",
            []
        )

        assert json != null

        assert new JsonSlurper().parseText(json) == originalState
    }

    @After('@US85')
    void closeBrowser() {
        if (browserOpened) {
            WebUI.closeBrowser()
            browserOpened = false
        }
    }
}
