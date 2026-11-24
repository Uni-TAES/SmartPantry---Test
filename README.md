# SmartPantry — Test

## Base URL Configuration

The application base URL must be accessible through the following global variable.

### 1. Import the GlobalVariable class

Add the following import at the top of your Groovy test file:

```groovy
import internal.GlobalVariable
```

### 2. Retrieve the application URL

Use the following to access the application URL:

```groovy
GlobalVariable.G_APP_URL
```

### 3. Configure the Global Variable

Before running the tests, create a global variable in the **Default** or another Katalon Execution Profile with the following configuration:

| Property | Value |
|---|---|
| Name | `G_APP_URL` |
| Value | Your SmartPantry application URL |

For example:

```text
https://localhost:5173
```

For more information, see the [Katalon documentation on Global Variables and Execution Profiles](https://docs.katalon.com/katalon-studio/data-driven-testing/global-variables-and-execution-profile).