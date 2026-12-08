
package com.example.qujo.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()

    fun addJob(
        job: Job,
        onResult: (Boolean, String?) -> Unit
    ) {
        val jobData = hashMapOf(
            "id" to job.id,
            "ownerId" to job.ownerId,
            "title" to job.title,
            "location" to job.location,
            "payment" to job.payment,
            "description" to job.description
        )

        db.collection("jobs")
            .document(job.id)
            .set(jobData)
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                onResult(false, exception.localizedMessage)
            }
    }

    fun listenToJobs(
        onJobsChanged: (List<Job>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {
        return db.collection("jobs")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onError(error.localizedMessage ?: "שגיאה בטעינת עבודות")
                    return@addSnapshotListener
                }

                val jobs = snapshot?.documents?.mapNotNull { document ->
                    val id = document.getString("id") ?: return@mapNotNull null
                    val ownerId = document.getString("ownerId") ?: return@mapNotNull null
                    val title = document.getString("title") ?: return@mapNotNull null
                    val location = document.getString("location") ?: return@mapNotNull null
                    val payment = document.getString("payment") ?: return@mapNotNull null
                    val description = document.getString("description") ?: return@mapNotNull null

                    Job(
                        id = id,
                        ownerId = ownerId,
                        title = title,
                        location = location,
                        payment = payment,
                        description = description
                    )
                } ?: emptyList()

                onJobsChanged(jobs)
            }
    }

    fun deleteJob(
        jobId: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        db.collection("jobs")
            .document(jobId)
            .delete()
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                onResult(false, exception.localizedMessage)
            }
    }
}
