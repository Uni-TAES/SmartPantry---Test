package common
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

import internal.GlobalVariable

import io.cucumber.java.en.Given
import io.cucumber.java.en.When




class Common {
    @Given("I am a new user")
    def I_am_a_new_user() {
        WebUI.openBrowser('')
        WebUI.navigateToUrl(GlobalVariable.G_APP_URL)

        WebUI.executeJavaScript('localStorage.clear();', [])
        WebUI.refresh()
    }
    
    @Given("I am a returning user")
    def I_am_a_returning_user() {
        WebUI.openBrowser('')
        WebUI.navigateToUrl(GlobalVariable.G_APP_URL)

        WebUI.executeJavaScript('''
            const profile = {
                id: crypto.randomUUID(),
                name: "My Household",
                servingCount: 4,
                dietaryLifestyle: "Vegetarian",
                allergies: ["peanuts", "shellfish"],
                excludedIngredients: ["mushrooms", "olives"],
                isDefault: true,
                createdAt: new Date().toISOString(),
                updatedAt: new Date().toISOString()
            };

            localStorage.setItem("profiles", JSON.stringify({
                profiles: [profile],
                activeProfileId: profile.id
            }));
        ''', [])

        WebUI.refresh()
    }

    @Given("I am a returning user with multiple profiles")
    def I_am_a_returning_user_with_multiple_profiles() {
        WebUI.openBrowser('')
        WebUI.navigateToUrl(GlobalVariable.G_APP_URL)

        WebUI.executeJavaScript('''
            const profiles = [
                {
                    id: "profile-123",
                    name: "My Household",
                    servingCount: 4,
                    dietaryLifestyle: "Vegetarian",
                    allergies: ["peanuts", "shellfish"],
                    excludedIngredients: ["mushrooms", "olives"],
                    isDefault: true,
                    createdAt: new Date().toISOString(),
                    updatedAt: new Date().toISOString()
                },
                {
                    id: "profile-456",
                    name: "Weekend Household",
                    servingCount: 2,
                    dietaryLifestyle: "Vegan",
                    allergies: [],
                    excludedIngredients: ["onions"],
                    isDefault: false,
                    createdAt: new Date().toISOString(),
                    updatedAt: new Date().toISOString()
                }
            ];

            localStorage.setItem("profiles", JSON.stringify({
                profiles: profiles,
                activeProfileId: profiles[0].id
            }));
        ''', [])

        WebUI.refresh()
    }
    
    @When("I launch the application after onboarding")
    def launch_application_after_onboarding() {
        WebUI.refresh()
    }

    @When("I launch the application for the first time")
    def launch_application() {
        WebUI.refresh()
    }
}