
package kgi.articles.temporal_vs_restate.restate

import dev.restate.sdk.annotation.Handler
import dev.restate.sdk.annotation.VirtualObject
import dev.restate.sdk.common.DurablePromiseKey
import dev.restate.sdk.common.StateKey
import dev.restate.sdk.kotlin.ObjectContext
import dev.restate.sdk.kotlin.RetryPolicy
import dev.restate.sdk.kotlin.WorkflowContext
import dev.restate.sdk.kotlin.select
import dev.restate.serde.TypeTag
import kgi.articles.temporal_vs_restate.finance.PaymentDetails
import org.springframework.stereotype.Service
import java.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration

/**
 * Restate Virtual Object for managing account lifecycle.
 * 
 * Virtual Objects in Restate are stateful, durable entities that guarantee
 * single-threaded, distributed execution. This is analogous to Temporal workflows
 * but with a different programming model.
 */
@VirtualObject
@Service
class AccountLifecycleWF {

    /**
     * Maintains account lifecycle, handling state transitions and timeouts.
     * This is the main orchestration method equivalent to Temporal's @WorkflowMethod.
     */
    @Handler
    suspend fun maintainAccount(hctx: ObjectContext, accountId: String) {
        val ctx = hctx as WorkflowContext

        ctx.runBlock(TypeTag.of(String::class.java), "sendReminder($accountId)",
            RetryPolicy.Builder(maxAttempts = 3).build()) {
            val reminderSentId:String = someCodeInvocationToSendReminderFor(accountId)
            reminderSentId
        }
        
        // Wait for trial to be started (with 7-day timeout)
        try {
            val timerFuture = ctx.timer( 7.toDuration(DurationUnit.DAYS) )
            val startTrialSignal = ctx.promise<String>("startTrial".toDurablePromiseKey()).future()
            val trialStartStatus = select {
                timerFuture.onAwait{
                     "timeout"
                }
                startTrialSignal.onAwait {
                    "trialStarted"
                }
            }
            when (trialStartStatus) {

            }
            try {
                val timer2Future = ctx.timer(7.toDuration(DurationUnit.DAYS))
                // Still not started - disable account
                disableAccount(ctx, accountId)
                ctx.set("state".stateKey(), AccountState.AccountDisabled.name)
            } catch (e: Exception) {
                // Trial was started within the second timeout period
                handleTrialStarted(ctx, accountId)
            }
        } catch (e: Exception) {
            // Trial was started within the initial timeout period
            handleTrialStarted(ctx, accountId)
        }
    }

    private fun someCodeInvocationToSendReminderFor(accountId: String): String {
        return "implement-me"
    }

    /**
     * Handles the trial phase and verification workflow.
     */
    private suspend fun handleTrialStarted(ctx: WorkflowContext, accountId: String) {
        ctx.set("state".stateKey(), AccountState.Trial.name)
        startAccountVerification(ctx, accountId)
        
        // Wait for verification result with 7-day timeout
        try {
            ctx.timer(7.toDuration(DurationUnit.DAYS)).await()
            // Verification not received within timeout
            ctx.set("state".stateKey(), AccountState.AccountDisabled.name)
        } catch (e: Exception) {
            // Verification received - state will have been set by the signal
            val state = ctx.get("state".stateKey())?.let { AccountState.valueOf(it as String) }
            
            // Continue with account maintenance if verified
            if (state == AccountState.AccountCurrent) {
                handleAccountCurrent(ctx, accountId)
            }
        }
    }

    /**
     * Handles the active account state with renewal payments.
     */
    private suspend fun handleAccountCurrent(ctx: WorkflowContext, accountId: String) {
        ctx.set("state".stateKey(), AccountState.AccountCurrent.name)
        
        // Keep account active until cancellation or payment failure
        // This would typically involve periodic renewal checks
        // In a real system, you'd implement renewal payment scheduling
    }

    /**
     * Signal method to start the trial period.
     * Equivalent to Temporal's @SignalMethod.
     */
    @Handler
    suspend fun startTrial(ctx: WorkflowContext) {
        ctx.set("state".stateKey(), AccountState.Trial.name)
        // Cancel any pending timeouts by transitioning to Trial state
        // The maintainAccount handler will detect the state change
    }

    /**
     * Signal method to handle verification result.
     * Equivalent to Temporal's @SignalMethod.
     */
    @Handler
    suspend fun accountVerificationReceived(ctx: WorkflowContext, status: AccountVerificationStatus) {
        if (status == AccountVerificationStatus.AccountVerified) {
            ctx.set("state".stateKey(), AccountState.AccountCurrent.name)
            ctx.set("verificationResult".stateKey(), AccountVerificationStatus.AccountVerified.name)
        } else {
            ctx.set("state".stateKey(), AccountState.AccountDisabled.name)
            ctx.set("verificationResult".stateKey(), AccountVerificationStatus.AccountNotVerified.name)
        }
    }

    /**
     * Signal method to handle payment success.
     * Equivalent to Temporal's @SignalMethod.
     */
    @Handler
    suspend fun paymentSuccess(ctx: WorkflowContext, paymentDetails: PaymentDetails) {
        ctx.set("lastPaymentId".stateKey(), paymentDetails.paymentId!!)
        ctx.set("lastPaymentAmount".stateKey(), paymentDetails.amountInUnits.toString())
        // Account remains in AccountCurrent state
    }

    /**
     * Query method to get current account state.
     * Equivalent to Temporal's @QueryMethod.
     */
    @Handler
    suspend fun accountState(ctx: WorkflowContext): AccountState {
        val stateStr = ctx.get("state".stateKey())?.toString() ?: AccountState.CreateAccount.name
        return AccountState.valueOf(stateStr)
    }

    /**
     * Side-effect: Send a reminder to the user.
     * In Restate, side-effects are typically delegated to services.
     */
    private suspend fun sendReminder(ctx: WorkflowContext, accountId: String, reminderType: String) {
        // Call external service via Restate's call mechanism
        // In a real system, this would invoke another Restate service or HTTP endpoint

            println("Sending reminder to account $accountId: $reminderType")
            // External API call would go here
            null

    }

    /**
     * Side-effect: Disable an account.
     */
    private suspend fun disableAccount(ctx: WorkflowContext, accountId: String) {

            println("Disabling account $accountId")
            // External API call would go here
            null

    }

    /**
     * Side-effect: Start account verification process.
     */
    private suspend fun startAccountVerification(ctx: WorkflowContext, accountId: String) {

            println("Starting account verification for $accountId")
            // External API call would go here
            null

    }


}

fun String.stateKey(): StateKey<String> = StateKey.of(this, String::class.java)
fun String.toDurablePromiseKey(): DurablePromiseKey<String> = DurablePromiseKey.of(this, String::class.java)


/**
 * Account state enum (shared with Temporal implementation)
 */
enum class AccountState {
    CreateAccount, Trial, AccountCurrent, AccountDisabled, AccountDecommissioned
}

/**
 * Account verification status enum (shared with Temporal implementation)
 */
enum class AccountVerificationStatus {
    AccountVerified, AccountNotVerified
}
