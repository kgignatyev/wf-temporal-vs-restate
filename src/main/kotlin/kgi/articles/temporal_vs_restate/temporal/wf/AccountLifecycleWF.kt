package kgi.articles.temporal_vs_restate.temporal.wf

import io.temporal.workflow.*
import kgi.articles.temporal_vs_restate.account.AccountState
import kgi.articles.temporal_vs_restate.account.AccountVerificationStatus
import kgi.articles.temporal_vs_restate.finance.PaymentDetails


@WorkflowInterface
interface AccountLifecycleWF {

    @WorkflowMethod
    fun maintainAccount(accountId: String)

    @QueryMethod
    fun accountState(): AccountState

    @SignalMethod
    fun startTrial()

    @SignalMethod
    fun paymentSuccess(paymentDetails: PaymentDetails)

    @SignalMethod
    fun accountVerificationReceived(status: AccountVerificationStatus)

}

