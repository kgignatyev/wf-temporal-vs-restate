package kgi.articles.temporal_vs_restate.restate

import dev.restate.sdk.testing.BindService
import dev.restate.sdk.testing.RestateClient
import dev.restate.sdk.testing.RestateTest
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test


/**
 * Unit tests for AccountLifecycleService (Restate implementation).
 * 
 * These tests demonstrate how to test Restate Virtual Objects using mocked context.
 * Unlike Temporal's TestWorkflowEnvironment, Restate testing is more focused on
 * unit testing the handler logic with mocked context state management.
 */
@RestateTest
class AccountLifecycleServiceTest {
    // Binds the workflow implementation to the test environment
    @BindService
    val myWorkflow = AccountLifecycleWF()

    @Test
    fun `test workflow resumes early when signal is received`(client: RestateClient) = runBlocking {
        val workflowKey = "test-signal-key"

        val handle = client.workflowHandle<AccountLifecycleWF>(workflowKey)

        // 1. Submit the workflow
        handle.submitSuspend("initial-input")

        // 2. Send the signal to resolve the DurablePromise
        handle.submitSignalSuspend("payment-success")

        // 3. Verify result
        val result = handle.getOutputSuspend()
        assertEquals("Received signal: payment-success", result)
    }

    @Test
    fun `test workflow times out when no signal is received`(@RestateClientInject client: RestateClient) = runBlocking {
        // NOTE: In an automated test, you might want to adjust the 30m timeout
        // to a few seconds or use virtual time if supported by your environment.
        val workflowKey = "test-timeout-key"
        val handle = client.workflowHandle<AccountLifecycleWF>(workflowKey)

        handle.submitSuspend("initial-input")

        // Wait for output without sending a signal (simulating timeout)
        val result = handle.getOutputSuspend()
        assertEquals("Workflow timed out", result)
    }


}
