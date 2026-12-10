package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CarlogRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")
    }

    fun observeSheet(userId: String, sheetId: String): Flow<CarlogSheet?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Akun pengguna berubah." }
        val docRef = db.collection("users")
            .document(userId)
            .collection("carlogSheets")
            .document(sheetId)
        val path = docRef.path
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            CarlogSheet::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeEntries(userId: String, sheetId: String): Flow<List<CarlogEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Akun pengguna berubah." }
        val colRef = db.collection("users")
            .document(userId)
            .collection("carlogEntries")
        val path = colRef.path
        emitAll(
            colRef.whereEqualTo("sheetId", sheetId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CarlogEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.rowOrder }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveSheetHeader(
        userId: String,
        sheetId: String,
        bulan: String,
        lokasiKerja: String,
        namaDriver: String,
        defaultNoKendaraan: String,
        dibuatOleh: String,
        diperiksaOleh: String,
        disetujuiOleh: String
    ): Result<Unit> {
        var docPath = "users/$userId/carlogSheets/$sheetId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Akun pengguna tidak sesuai." }
            require(sheetId.isNotBlank() && sheetId.matches(ID_REGEX)) { "ID bulan tidak valid." }

            val cleanBulan = bulan.trim().ifBlank { sheetId }.take(60)
            val cleanLokasi = lokasiKerja.trim().take(120)
            val cleanDriver = namaDriver.trim().take(100)
            val cleanPlat = defaultNoKendaraan.trim().take(30)
            val cleanDibuat = dibuatOleh.trim().take(100)
            val cleanDiperiksa = diperiksaOleh.trim().take(100)
            val cleanDisetujui = disetujuiOleh.trim().take(100)

            val docRef = db.collection("users")
                .document(uid)
                .collection("carlogSheets")
                .document(sheetId)
            docPath = docRef.path

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "bulan" to cleanBulan,
                        "lokasiKerja" to cleanLokasi,
                        "namaDriver" to cleanDriver,
                        "defaultNoKendaraan" to cleanPlat,
                        "dibuatOleh" to cleanDibuat,
                        "diperiksaOleh" to cleanDiperiksa,
                        "disetujuiOleh" to cleanDisetujui,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "bulan" to cleanBulan,
                        "bulanKey" to sheetId.take(20),
                        "lokasiKerja" to cleanLokasi,
                        "namaDriver" to cleanDriver,
                        "defaultNoKendaraan" to cleanPlat,
                        "dibuatOleh" to cleanDibuat,
                        "diperiksaOleh" to cleanDiperiksa,
                        "disetujuiOleh" to cleanDisetujui,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addEntry(userId: String, entry: CarlogEntry): Result<Unit> {
        var docPath = "users/$userId/carlogEntries"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Akun pengguna tidak sesuai." }
            validateEntryInput(entry)

            val docRef = db.collection("users")
                .document(uid)
                .collection("carlogEntries")
                .document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "sheetId" to entry.sheetId.trim(),
                "rowOrder" to entry.rowOrder.coerceAtLeast(0L),
                "hariTanggal" to entry.hariTanggal.trim().take(60),
                "noKendaraan" to entry.noKendaraan.trim().uppercase().take(30),
                "jamBerangkat" to entry.jamBerangkat.trim().take(15),
                "kmBerangkat" to entry.kmBerangkat.coerceIn(0L, MAX_KM),
                "jamTiba" to entry.jamTiba.trim().take(15),
                "kmTiba" to entry.kmTiba.coerceIn(0L, MAX_KM),
                "destinasiDari" to entry.destinasiDari.trim().take(120),
                "destinasiKe" to entry.destinasiKe.trim().take(120),
                "biayaTol" to entry.biayaTol.coerceIn(0L, MAX_COST),
                "biayaParkir" to entry.biayaParkir.coerceIn(0L, MAX_COST),
                "namaUser" to entry.namaUser.trim().take(100),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateEntry(userId: String, entry: CarlogEntry): Result<Unit> {
        var docPath = "users/$userId/carlogEntries/${entry.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Akun pengguna tidak sesuai." }
            require(entry.id.isNotBlank() && entry.id.matches(ID_REGEX)) { "ID baris tidak valid." }
            validateEntryInput(entry)

            val docRef = db.collection("users")
                .document(uid)
                .collection("carlogEntries")
                .document(entry.id)
            docPath = docRef.path

            val updates = mapOf(
                "rowOrder" to entry.rowOrder.coerceAtLeast(0L),
                "hariTanggal" to entry.hariTanggal.trim().take(60),
                "noKendaraan" to entry.noKendaraan.trim().uppercase().take(30),
                "jamBerangkat" to entry.jamBerangkat.trim().take(15),
                "kmBerangkat" to entry.kmBerangkat.coerceIn(0L, MAX_KM),
                "jamTiba" to entry.jamTiba.trim().take(15),
                "kmTiba" to entry.kmTiba.coerceIn(0L, MAX_KM),
                "destinasiDari" to entry.destinasiDari.trim().take(120),
                "destinasiKe" to entry.destinasiKe.trim().take(120),
                "biayaTol" to entry.biayaTol.coerceIn(0L, MAX_COST),
                "biayaParkir" to entry.biayaParkir.coerceIn(0L, MAX_COST),
                "namaUser" to entry.namaUser.trim().take(100),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteEntry(userId: String, entryId: String): Result<Unit> {
        var docPath = "users/$userId/carlogEntries/$entryId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Akun pengguna tidak sesuai." }
            require(entryId.isNotBlank() && entryId.matches(ID_REGEX)) { "ID baris tidak valid." }

            val docRef = db.collection("users")
                .document(uid)
                .collection("carlogEntries")
                .document(entryId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun validateEntryInput(entry: CarlogEntry) {
        require(entry.sheetId.isNotBlank() && entry.sheetId.matches(ID_REGEX)) {
            "Bulan formulir tidak valid."
        }
        require(entry.hariTanggal.trim().isNotEmpty()) {
            "Hari/Tanggal wajib diisi."
        }
        require(entry.noKendaraan.trim().isNotEmpty()) {
            "No. Kendaraan wajib diisi."
        }
        require(entry.kmBerangkat in 0L..MAX_KM && entry.kmTiba in 0L..MAX_KM) {
            "Nilai KM harus antara 0 dan $MAX_KM."
        }
        require(entry.biayaTol in 0L..MAX_COST && entry.biayaParkir in 0L..MAX_COST) {
            "Biaya tol/parkir tidak valid."
        }
    }

    private companion object {
        val ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")
        const val MAX_KM = 9_999_999L
        const val MAX_COST = 100_000_000L
    }
}
