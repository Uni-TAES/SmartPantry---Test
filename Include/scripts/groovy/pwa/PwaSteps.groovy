package pwa

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

import internal.GlobalVariable

import io.cucumber.java.After
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import selectors.Selectors

class PwaSteps {

    private static final int TIMEOUT = 15

    private static final String MANIFEST = "fetch(document.querySelector('link[rel=\"manifest\"]').href).then(r => r.json())"

    private String previewUrl() {
        return GlobalVariable.G_PREVIEW_URL?.toString()?.replaceAll('/+$', '')
    }

    private Object evaluate(String promise) {
        WebUI.executeJavaScript("""
            window.__pwaResult = undefined;
            (${promise}).then(
                value => { window.__pwaResult = { value: value }; },
                error => { window.__pwaResult = { error: String(error) }; }
            );
        """, [])

        for (int second = 0; second < TIMEOUT; second++) {
            String raw = WebUI.executeJavaScript(
                'return window.__pwaResult === undefined ? null : JSON.stringify(window.__pwaResult);', []) as String

            if (raw) {
                Map result = new JsonSlurper().parseText(raw) as Map
                assert !result.containsKey('error') : "The browser reported: ${result.error}"
                return result.value
            }
            WebUI.delay(1)
        }
        assert false : "The browser did not answer within ${TIMEOUT} seconds"
    }

    @After('@US94')
    void closeBrowser() {
        try {
            WebUI.closeBrowser()
        } catch (Exception ignored) {
        }
    }

    @Given('the production build is open')
    void openProductionBuild() {
        WebUI.openBrowser('')
        WebUI.navigateToUrl(previewUrl())
    }

    @Given('the household is set up')
    void householdIsSetUp() {
        String profile = JsonOutput.toJson([
            profiles: [[
                id: 'pwa-profile', name: 'My Household', servingCount: 4, dietaryLifestyle: 'None',
                allergies: [], excludedIngredients: [], isDefault: true,
                createdAt: '2026-01-01T00:00:00.000Z', updatedAt: '2026-01-01T00:00:00.000Z'
            ]],
            activeProfileId: 'pwa-profile'
        ])

        WebUI.executeJavaScript('localStorage.setItem("profiles", arguments[0]);', [profile])
        WebUI.refresh()
    }

    @When('the service worker has been activated')
    void serviceWorkerActivated() {
        assert evaluate('navigator.serviceWorker.ready.then(registration => !!registration.active)') == true :
            'Expected an active service worker'
    }

    @When('I reload the app')
    void reload() {
        WebUI.refresh()
    }

    @When('I open the installed app at {string}')
    void openInstalledApp(String path) {
        WebUI.navigateToUrl(previewUrl() + path)
    }

    @Then('the page should link a web app manifest')
    void manifestLinked() {
        String href = WebUI.executeJavaScript(
            'const link = document.querySelector(\'link[rel="manifest"]\'); return link ? link.getAttribute("href") : null;', []) as String

        assert href : 'Expected a <link rel="manifest"> in the page'
    }

    @Then('the manifest should name the app {string} and open it standalone')
    void manifestIdentity(String name) {
        Map manifest = evaluate(MANIFEST) as Map

        assert manifest.name == name : "The manifest name was '${manifest.name}'"
        assert manifest.display == 'standalone' : "The manifest display was '${manifest.display}'"
    }

    @Then('the manifest should declare a {string} icon, a {string} icon and a maskable icon')
    void manifestIcons(String small, String large) {
        List icons = (evaluate(MANIFEST) as Map).icons as List

        assert icons.any { it.sizes == small } : "No ${small} icon in the manifest"
        assert icons.any { it.sizes == large } : "No ${large} icon in the manifest"
        assert icons.any { it.purpose == 'maskable' } : 'No maskable icon in the manifest'
    }

    @Then('every icon in the manifest should be reachable')
    void iconsReachable() {
        Object ok = evaluate("""
            ${MANIFEST}.then(manifest => Promise.all(manifest.icons.map(icon =>
                fetch(new URL(icon.src, document.baseURI)).then(response =>
                    response.ok && response.headers.get('content-type').startsWith('image/')))))
            .then(results => results.every(Boolean))
        """)

        assert ok == true : 'At least one icon in the manifest could not be loaded'
    }

    @Then('the service worker should be controlling the page')
    void serviceWorkerControls() {
        Object controlled = WebUI.executeJavaScript('return !!navigator.serviceWorker.controller;', [])

        assert controlled == true : 'The service worker is not controlling the page'
    }

    @Then('the offline storage should contain the app page and the icons')
    void offlineStorageFilled() {
        Object stored = evaluate("""
            Promise.all(['/index.html', '/pwa-192x192.png', '/pwa-512x512.png'].map(path =>
                caches.match(path, { ignoreSearch: true })))
            .then(results => results.every(Boolean))
        """)

        assert stored == true : 'The app page or the icons are missing from the offline storage'
    }

    @Then('the app navigation should be shown')
    void navigationShown() {
        assert WebUI.waitForElementVisible(Selectors.byTestId('mobile-navigation'), TIMEOUT) : 'Expected the mobile navigation'
    }
}