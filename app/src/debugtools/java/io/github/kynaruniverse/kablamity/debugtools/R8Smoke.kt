package io.github.kynaruniverse.kablamity.debugtools

import android.content.Context
import androidx.room.Room
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import io.github.kynaruniverse.kablamity.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

enum class SmokeStatus { RUNNING, OK, FAIL }
data class SmokeResult(val name: String, val status: SmokeStatus, val detail: String = "")

@Serializable
data class SmokeDoc(val n: Int = 1, val tag: String = "ok", val items: List<String> = listOf("a", "b"))

@EntryPoint
@InstallIn(SingletonComponent::class)
interface SmokeEntryPoint {
    fun smokeGreeting(): String
}

/** Spec 2.3 rule 2: a missing R8 keep rule must surface here on the benchmark build (EC-100). */
suspend fun runR8Smoke(context: Context): List<SmokeResult> = withContext(Dispatchers.IO) {
    val results = mutableListOf<SmokeResult>()

    results += smokeCheck(context.getString(R.string.smoke_name_serialization)) {
        val json = Json { ignoreUnknownKeys = true }
        val doc = SmokeDoc(n = 7, tag = "r8", items = listOf("x"))
        val text = json.encodeToString(SmokeDoc.serializer(), doc)
        require(json.decodeFromString(SmokeDoc.serializer(), text) == doc) { "round-trip mismatch" }
        val future = json.decodeFromString(SmokeDoc.serializer(), """{"n":2,"tag":"u","future":true}""")
        require(future.n == 2) { "unknown-field parse failed" }   // H10 precursor
    }

    results += smokeCheck(context.getString(R.string.smoke_name_hilt)) {
        val greeting = EntryPointAccessors.fromApplication(context, SmokeEntryPoint::class.java).smokeGreeting()
        require(greeting == "hilt-ok") { "unexpected injected value" }
    }

    results += smokeCheck(context.getString(R.string.smoke_name_room)) {
        val db = Room.inMemoryDatabaseBuilder(context, SmokeDb::class.java).build()
        try {
            db.smokeDao().insert(SmokeRow(1, "room-ok"))
            require(db.smokeDao().note(1) == "room-ok") { "query mismatch" }
        } finally {
            db.close()
        }
    }

    results += smokeCheck(context.getString(R.string.smoke_name_work)) {
        val request = OneTimeWorkRequestBuilder<SmokeWorker>().build()
        val wm = WorkManager.getInstance(context)
        wm.enqueue(request)
        val info = withTimeoutOrNull(20_000) {
            wm.getWorkInfoByIdFlow(request.id).filterNotNull().first { it.state.isFinished }
        }
        require(info != null && info.state == WorkInfo.State.SUCCEEDED) { "worker state=${info?.state}" }
    }

    results
}

private inline fun smokeCheck(name: String, block: () -> Unit): SmokeResult =
    try {
        block()
        SmokeResult(name, SmokeStatus.OK)
    } catch (t: Throwable) {
        SmokeResult(name, SmokeStatus.FAIL, t.javaClass.simpleName + ": " + (t.message ?: ""))
    }