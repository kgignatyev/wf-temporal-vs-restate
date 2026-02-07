package kgi.articles.temporal_vs_restate.restate

import dev.restate.sdk.annotation.Handler
import dev.restate.sdk.annotation.Service

/**
 * Restate Service for account-related side effects.
 * Services in Restate are stateless and can be called from workflows/objects.
 * This replaces the Temporal Activities pattern.
 */
@Service
class AccountServices {

    @Handler
    suspend fun sendReminder(accountId: String, reminderType: String): String {
        // Implementation of sending reminder
        println("Sending reminder to account $accountId: $reminderType")
        // In a real system, call external email/notification service
        return "Reminder sent for account $accountId"
    }

    @Handler
    suspend fun disableAccount(accountId: String): String {
        // Implementation of disabling account
        println("Disabling account $accountId")
        // In a real system, call account management service
        return "Account $accountId has been disabled"
    }

    @Handler
    suspend fun startAccountVerification(accountId: String): String {
        // Implementation of starting verification
        println("Starting account verification for $accountId")
        // In a real system, call verification service
        return "Verification process started for account $accountId"
    }

    @Handler
    suspend fun chargeRenewal(accountId: String): String {
        // Implementation of charging renewal
        println("Charging renewal for account $accountId")
        // In a real system, call payment processing service
        return "Renewal charged for account $accountId"
    }
}
