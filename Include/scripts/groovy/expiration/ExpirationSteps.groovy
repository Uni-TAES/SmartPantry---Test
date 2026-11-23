package expiration

import com.kms.katalon.core.webui.driver.DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.openqa.selenium.By
import org.openqa.selenium.Keys
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait
import java.time.Duration

class ExpirationSteps {
    private static final String BASE_URL = System.getProperty('smartpantry.baseUrl', 'http://localhost:5173').replaceAll('/+$', '')
    private static final int TIMEOUT = 8
    private boolean browserOpened = false
    private Map<String, String> dates
    private String editedId
    private String expectedDate
    private int originalCount

    private WebDriver driver() { DriverFactory.getWebDriver() }
    private WebDriverWait waitForUi() { new WebDriverWait(driver(), Duration.ofSeconds(TIMEOUT)) }
    private String testId(String id) { "[data-testid='${id}']" }
    private String card(String id) { testId("dashboard-product-${id}") + " [data-expiration-status]" }

    private WebElement visible(String selector) {
        waitForUi().until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(selector)))
    }

    private void click(String selector) {
        waitForUi().until(ExpectedConditions.elementToBeClickable(By.cssSelector(selector))).click()
    }

    private void fill(String selector, String value) {
        WebElement input = visible(selector)
        input.sendKeys(Keys.chord(Keys.CONTROL, 'a'))
        input.sendKeys(Keys.BACK_SPACE)
        if (value) input.sendKeys(value)
    }

    // Use the native date-input setter to avoid OS/browser date-format differences.
    // The app still processes the normal input/change events and Save action.
    private void fillDate(String value) {
        WebUI.executeJavaScript('''
            const input = arguments[0];
            Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set.call(input, arguments[1]);
            input.dispatchEvent(new Event('input', { bubbles: true }));
            input.dispatchEvent(new Event('change', { bubbles: true }));
        ''', [visible('#product-expiration'), value])
    }

    private void dashboardReady() {
        visible(testId('smart_pantry_dashboard'))
        visible(testId('expiration-alerts'))
    }

    private void prepare(boolean withProducts) {
        WebUI.openBrowser('')
        browserOpened = true
        WebUI.setViewPortSize(1280, 900)
        WebUI.navigateToUrl(BASE_URL + '/')
        // Only synthetic fixtures in this WebDriver session; never reuse a personal Chrome profile.
        dates = (Map<String, String>) WebUI.executeJavaScript('''
            const stamp = d => `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;
            const today = new Date();
            const offset = days => new Date(today.getFullYear(), today.getMonth(), today.getDate() + days);
            const dates = { expired: stamp(offset(-1)), today: stamp(offset(0)),
                tomorrow: stamp(offset(1)), later: stamp(offset(7)),
                summer: stamp(new Date(today.getFullYear()+1, 6, 15)) };
            const profile = { id: 'us30-household', name: 'US30 Household', servingCount: 2,
                dietaryLifestyle: 'None', allergies: [], noAllergies: true,
                excludedIngredients: [], noExcludedIngredients: true, isDefault: true,
                createdAt: today.toISOString(), updatedAt: today.toISOString() };
            const fixtures = [ ['us30-expired', 'US30 Expired', dates.expired],
                ['us30-today', 'US30 Today', dates.today], ['us30-tomorrow', 'US30 Tomorrow', dates.tomorrow],
                ['us30-later', 'US30 Later', dates.later], ['us30-none', 'US30 No date', null] ];
            const products = arguments[0] ? fixtures.map(([id,name,date]) => ({ id, name,
                storage: 'Fridge', quantity: '2', measurementUnit: 'liters',
                expirationDate: date ? new Date(date+'T00:00:00').toISOString() : null })) : [];
            localStorage.setItem('profiles', JSON.stringify({ profiles: [profile], activeProfileId: profile.id }));
            localStorage.setItem('pantry', JSON.stringify({ products, categories: [] }));
            return dates;
        ''', [withProducts])
        WebUI.navigateToUrl(BASE_URL + '/dashboard')
        dashboardReady()
    }

    @Given('US30 has a household with products covering each expiration state')
    void prepareMatrix() { prepare(true) }

    @Given('US30 has a household with an empty pantry')
    void prepareEmpty() { prepare(false) }

    private void assertStatus(String id, String status) {
        assert visible(card(id)).getAttribute('data-expiration-status') == status : "Unexpected expiration state for ${id}"
        assert driver().findElements(By.cssSelector(card(id) + ' ' + testId('product-expired'))).size() == (status == 'expired' ? 1 : 0)
        assert driver().findElements(By.cssSelector(card(id) + ' ' + testId('product-expiring-soon'))).size() == (status == 'expiring-soon' ? 1 : 0)
    }

    private void openDetails(String id) {
        click(card(id))
        visible(testId('product-details-dialog'))
    }

    private void closeDetails() {
        click(testId('product-details-dialog') + " button[data-slot='dialog-close']")
        waitForUi().until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(testId('product-details-dialog'))))
    }

    @Then('US30 cards and details show the appropriate expiration indicators')
    void checkMatrix() {
        ['us30-expired': 'expired', 'us30-today': 'expiring-soon',
         'us30-tomorrow': 'expiring-soon', 'us30-later': 'ok', 'us30-none': 'none'].each { id, status ->
            assertStatus(id, status)
        }
        ['us30-expired': 'expired', 'us30-tomorrow': 'expiring-soon', 'us30-none': 'none'].each { id, status ->
            openDetails(id)
            assert driver().findElements(By.cssSelector(testId('product-details-expired'))).size() == (status == 'expired' ? 1 : 0)
            assert driver().findElements(By.cssSelector(testId('product-details-expiring-soon'))).size() == (status == 'expiring-soon' ? 1 : 0)
            if (status == 'none') assert visible(testId('product-details-expiration-date')).text == 'No expiration date'
            closeDetails()
        }
    }

    private List<String> names(String itemId, String nameId) {
        driver().findElements(By.cssSelector(testId(itemId) + ' ' + testId(nameId))).collect { it.text }
    }

    @Then('US30 dashboard alerts separate expiring and expired products')
    void checkAlerts() {
        assert names('expiration-alert-item', 'expiration-alert-name') == ['US30 Today', 'US30 Tomorrow']
        assert names('expiration-expired-item', 'expiration-expired-name') == ['US30 Expired']
        assert driver().findElements(By.cssSelector(testId('expiration-alert-date'))).every { it.text.trim() }
    }

    @When('US30 reloads the dashboard')
    void reload() {
        WebUI.refresh()
        dashboardReady()
    }

    @When('US30 creates a product with a summer expiration date')
    void createProduct() {
        originalCount = ((Number) WebUI.executeJavaScript("return JSON.parse(localStorage.getItem('pantry')).products.length", [])).intValue()
        click(testId('dashboard-add-product'))
        fill('#product-name', 'US30 Editable')
        fill('#product-storage', 'Fridge')
        fill('#product-quantity', '2')
        fill('#product-unit', 'liters')
        expectedDate = dates.summer
        fillDate(expectedDate)
        click("[role='dialog'] button[type='submit']")
        visible(testId('dashboard-product-success'))
        editedId = (String) WebUI.executeJavaScript("return JSON.parse(localStorage.getItem('pantry')).products.find(p => p.name === 'US30 Editable').id", [])
        visible(card(editedId))
    }

    private void openEdit() {
        openDetails(editedId)
        click(testId('edit-product-button'))
        visible(testId('edit-product-form'))
    }

    private void saveDate() {
        click(testId('save-product-button'))
        waitForUi().until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(testId('edit-product-form'))))
        closeDetails()
    }

    @Then('US30 keeps the selected date after reloading')
    void checkDateAfterReload() {
        reload()
        Map snapshot = (Map) WebUI.executeJavaScript('''
            const products = JSON.parse(localStorage.getItem('pantry')).products;
            const product = products.find(p => p.id === arguments[0]);
            const date = product.expirationDate ? new Date(product.expirationDate) : null;
            return { count: products.length, date: date
                ? `${date.getFullYear()}-${String(date.getMonth()+1).padStart(2,'0')}-${String(date.getDate()).padStart(2,'0')}` : '' };
        ''', [editedId])
        assert snapshot.count == originalCount + 1 : 'Editing must preserve the product count and identity'
        assert snapshot.date == expectedDate : 'Persisted calendar date changed after reloading'
        openEdit()
        assert visible('#product-expiration').getAttribute('value') == expectedDate : 'Editor changed the selected calendar day'
        click(testId('cancel-edit-button'))
        closeDetails()
    }

    @When('US30 cancels an expiration date change')
    void cancelDate() {
        openEdit()
        fillDate(dates.later)
        click(testId('cancel-edit-button'))
        closeDetails()
    }

    @When('US30 saves an expired date')
    void saveExpired() {
        openEdit()
        expectedDate = dates.expired
        fillDate(expectedDate)
        saveDate()
    }

    @Then('US30 shows the edited product as expired in its card and alerts')
    void checkEditedExpired() {
        assertStatus(editedId, 'expired')
        assert names('expiration-expired-item', 'expiration-expired-name') == ['US30 Editable']
        assert names('expiration-alert-item', 'expiration-alert-name').isEmpty()
    }

    @When('US30 removes the expiration date')
    void removeDate() {
        openEdit()
        expectedDate = ''
        fillDate(expectedDate)
        saveDate()
    }

    @Then('US30 shows no expiration warning for the edited product')
    void checkNoDate() {
        assertStatus(editedId, 'none')
        assert visible(card(editedId) + ' ' + testId('product-expiration-date')).text == 'No expiration date'
        assert names('expiration-alert-item', 'expiration-alert-name').isEmpty()
        assert names('expiration-expired-item', 'expiration-expired-name').isEmpty()
    }

    @After('@US30')
    void closeBrowser() {
        if (browserOpened) {
            WebUI.closeBrowser()
            browserOpened = false
        }
    }
}
