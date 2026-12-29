import com.budget.buddy.budget_buddy_contracts.generated.api.CategoriesApi;
import com.budget.buddy.budget_buddy_contracts.generated.api.TransactionsApi;
import com.budget.buddy.budget_buddy_contracts.generated.api.UsersApi;
import com.budget.buddy.budget_buddy_contracts.generated.model.CategorySpendingSummary;
import com.budget.buddy.budget_buddy_contracts.generated.model.MonthlySummary;
import com.budget.buddy.budget_buddy_contracts.generated.model.Transaction;
import com.budget.buddy.budget_buddy_contracts.generated.model.TransactionWrite;
import com.budget.buddy.budget_buddy_contracts.generated.model.UserPreferences;
import com.budget.buddy.budget_buddy_contracts.generated.model.UserPreferencesWrite;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.lang.reflect.AnnotatedElement;
import java.util.Currency;
import java.util.List;
import org.springframework.http.ResponseEntity;

final class ContractsConsumer implements UsersApi {
  ResponseEntity<Void> clearData() {
    return clearCurrentUserData();
  }

  public static void main(String[] args) throws ReflectiveOperationException {
    var responses = List.of(
        Transaction.class, UserPreferences.class, MonthlySummary.class, CategorySpendingSummary.class);
    for (var response : responses) {
      var field = response.getDeclaredField("currency");
      checkCurrency(field, field.getType());
      var schema = field.getAnnotation(Schema.class);
      if (schema == null || schema.implementation() != String.class) {
        throw new AssertionError("MCP must see currency as a string on " + response);
      }
    }
    for (var request : List.of(TransactionWrite.class, UserPreferencesWrite.class)) {
      var field = request.getDeclaredField("currency");
      checkCurrency(field, field.getType());
    }

    checkQuery(CategoriesApi.class, "getCategoriesSummary", String.class, Currency.class);
    checkQuery(TransactionsApi.class, "getTransactionsSummary", String.class, Currency.class);
    checkQuery(TransactionsApi.class, "getTransactionsSummaryTrend",
        String.class, String.class, Currency.class);
  }

  private static void checkQuery(Class<?> api, String method, Class<?>... types)
      throws NoSuchMethodException {
    var currency = api.getMethod(method, types).getParameters()[types.length - 1];
    checkCurrency(currency, currency.getType());
  }

  private static void checkCurrency(AnnotatedElement element, Class<?> type) {
    if (type != Currency.class || element.isAnnotationPresent(Pattern.class)
        || !element.isAnnotationPresent(NotNull.class)) {
      throw new AssertionError("Invalid currency constraints on " + element);
    }
  }
}
