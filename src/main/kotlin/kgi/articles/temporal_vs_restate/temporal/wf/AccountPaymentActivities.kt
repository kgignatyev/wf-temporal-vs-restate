package kgi.articles.temporal_vs_restate.temporal.wf

import io.temporal.activity.ActivityInterface

/**
 * Separate interface to allow implementing it in a different subsystem
 */
@ActivityInterface
interface AccountPaymentActivities {

    fun chargeRenewal(accountId:String)
}
