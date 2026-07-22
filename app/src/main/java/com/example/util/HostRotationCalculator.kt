package com.example.util

import com.example.data.model.Event
import com.example.data.model.RotationItem
import com.example.data.model.User
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Statistics and host ranking details for a member in the Dourna rotation.
 */
data class MemberHostingStats(
    val user: User,
    val primaryHostCount: Int,
    val coHostCount: Int,
    val weightedHostCount: Double, // primary = 1.0, coHost = 0.5
    val lastHostedDate: String?,
    val daysSinceLastHosted: Long, // Days ago, or Long.MAX_VALUE if never hosted
    val queuePosition: Int,
    val fairnessScore: Double, // Lower value indicates higher priority to host next
    val reasoning: String
)

/**
 * Host and co-host suggestion result with explanation for fair rotation distribution.
 */
data class HostSuggestion(
    val primaryHost: User,
    val coHost: User?,
    val scoreExplanation: String,
    val rank: Int
)

/**
 * Rotation tracking logic that suggests potential next hosts based on active members,
 * rotation queue, and the full history of past events to ensure fair distribution.
 */
object HostRotationCalculator {

    private val moroccoTimeZone = java.util.TimeZone.getTimeZone("Africa/Casablanca")
    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
        timeZone = moroccoTimeZone
        isLenient = false
    }

    /**
     * Calculates detailed hosting statistics and fairness ranking for all active members.
     */
    fun calculateMemberHostingStats(
        users: List<User>,
        events: List<Event>,
        rotationQueue: List<RotationItem>
    ): List<MemberHostingStats> {
        val nowMillis = System.currentTimeMillis()
        val activeUsers = users.filter { user ->
            user.active && (user.unavailableUntil == null || user.unavailableUntil <= nowMillis)
        }
        val queueMap = rotationQueue.associateBy { it.userId }

        return activeUsers.map { user ->
            // Filter past/completed events where this user was host or co-host
            val hostedEvents = events.filter { ev ->
                val eventTime = parseDateToMillis(ev.date)
                ev.hostUserId == user.id &&
                    (ev.status == "completed" || (eventTime != null && eventTime <= nowMillis))
            }
            val coHostedEvents = events.filter { ev ->
                val eventTime = parseDateToMillis(ev.date)
                ev.coHostUserId == user.id &&
                    (ev.status == "completed" || (eventTime != null && eventTime <= nowMillis))
            }

            val primaryCount = hostedEvents.size
            val coHostCount = coHostedEvents.size
            val weightedCount = primaryCount * 1.0 + coHostCount * 0.5

            // Find the most recent date the member hosted or co-hosted
            val allHostedDates = (hostedEvents.map { it.date } + coHostedEvents.map { it.date }).mapNotNull { parseDateToMillis(it) }
            val mostRecentHostingMillis = allHostedDates.maxOrNull()

            val lastHostedDateStr = if (mostRecentHostingMillis != null) {
                sdf.format(mostRecentHostingMillis)
            } else {
                null
            }

            val daysSinceLast = if (mostRecentHostingMillis != null) {
                val diff = nowMillis - mostRecentHostingMillis
                TimeUnit.MILLISECONDS.toDays(diff).coerceAtLeast(0)
            } else {
                9999L // High number if never hosted
            }

            val queuePos = queueMap[user.id]?.position ?: 99

            // Fairness Score calculation formula:
            // Lower score = higher priority to host.
            // - Weighted host count penalty (each hosting adds 10,000 points)
            // - Recency bonus (subtract days since last hosted, capped)
            // - Queue position weight
            val hostCountPenalty = weightedCount * 10000.0
            val recencyBonus = daysSinceLast.toDouble()
            val queueBonus = queuePos * 10.0

            val fairnessScore = hostCountPenalty - recencyBonus + queueBonus

            val reasoning = when {
                primaryCount == 0 && coHostCount == 0 -> "N'a jamais été hôte (Priorité maximale 🌟)"
                daysSinceLast > 60 -> "Dernier accueil il y a $daysSinceLast jours ($primaryCount hôte, $coHostCount co-hôte)"
                else -> "$primaryCount accueil(s) principal(aux), $coHostCount en co-hôte (Dernier : $lastHostedDateStr)"
            }

            MemberHostingStats(
                user = user,
                primaryHostCount = primaryCount,
                coHostCount = coHostCount,
                weightedHostCount = weightedCount,
                lastHostedDate = lastHostedDateStr,
                daysSinceLastHosted = daysSinceLast,
                queuePosition = queuePos,
                fairnessScore = fairnessScore,
                reasoning = reasoning
            )
        }.sortedBy { it.fairnessScore }
    }

    /**
     * Generates top host suggestions (with co-host pairs) ordered by fairness score.
     */
    fun getFairHostSuggestions(
        users: List<User>,
        events: List<Event>,
        rotationQueue: List<RotationItem>
    ): List<HostSuggestion> {
        val rankedStats = calculateMemberHostingStats(users, events, rotationQueue)
        if (rankedStats.isEmpty()) return emptyList()

        return rankedStats.take(3).mapIndexed { index, primaryStats ->
            // Find best co-host candidate (different user with low co-host count)
            val potentialCoHosts = rankedStats.filter { it.user.id != primaryStats.user.id }
            val bestCoHost = potentialCoHosts.minByOrNull { it.coHostCount * 5.0 + it.primaryHostCount }?.user

            HostSuggestion(
                primaryHost = primaryStats.user,
                coHost = bestCoHost,
                scoreExplanation = primaryStats.reasoning,
                rank = index + 1
            )
        }
    }

    /**
     * Suggests new order for the rotation queue based on past event hosting history.
     */
    fun computeBalancedQueueOrder(
        users: List<User>,
        events: List<Event>,
        rotationQueue: List<RotationItem>
    ): List<Long> {
        val rankedStats = calculateMemberHostingStats(users, events, rotationQueue)
        return rankedStats.map { it.user.id }
    }

    private fun parseDateToMillis(dateStr: String): Long? {
        return try {
            sdf.parse(dateStr)?.time
        } catch (_: Exception) {
            null
        }
    }
}
