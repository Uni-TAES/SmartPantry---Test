package selectors
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject


class Selectors {

  static TestObject byTestId(String testId) {
    TestObject object = new TestObject(testId)

    object.addProperty(
            'data-testid',
            ConditionType.EQUALS,
            testId
        )

    return object
  }

}