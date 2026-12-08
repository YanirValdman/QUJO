
package com.example.qujo.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

data class UserProfile(
    val fullName: String,
    val age: String,
    val city: String,
    val description: String
)

class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()

    fun saveProfile(
        userId: String,
        profile: UserProfile,
        onResult: (Boolean, String?) -> Unit
    ) {
        val profileData = hashMapOf(
            "fullName" to profile.fullName,
            "age" to profile.age,
            "city" to profile.city,
            "description" to profile.description
        )

        db.collection("profiles")
            .document(userId)
            .set(profileData)
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                onResult(false, exception.localizedMessage)
            }
    }

    fun getProfile(
        userId: String,
        onProfileLoaded: (UserProfile?) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("profiles")
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val profile = UserProfile(
                        fullName = document.getString("fullName") ?: "",
                        age = document.getString("age") ?: "",
                        city = document.getString("city") ?: "",
                        description = document.getString("description") ?: ""
                    )

                    onProfileLoaded(profile)
                } else {
                    onProfileLoaded(null)
                }
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.localizedMessage ?: "שגיאה בטעינת הפרופיל"
                )
            }
    }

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

    fun updateApplicationStatus(
        applicationId: String,
        newStatus: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        db.collection("applications")
            .document(applicationId)
            .update("status", newStatus)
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
                    onError(
                        error.localizedMessage ?: "שגיאה בטעינת עבודות"
                    )
                    return@addSnapshotListener
                }

                val jobs = snapshot?.documents?.mapNotNull { document ->

                    val id = document.getString("id")
                        ?: return@mapNotNull null

                    val ownerId = document.getString("ownerId")
                        ?: return@mapNotNull null

                    val title = document.getString("title")
                        ?: return@mapNotNull null

                    val location = document.getString("location")
                        ?: return@mapNotNull null

                    val payment = document.getString("payment")
                        ?: return@mapNotNull null

                    val description = document.getString("description")
                        ?: return@mapNotNull null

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

    fun addApplication(
        application: Application,
        onResult: (Boolean, String?) -> Unit
    ) {
        val applicationData = hashMapOf(
            "id" to application.id,
            "jobId" to application.job.id,
            "ownerId" to application.job.ownerId,
            "applicantId" to application.applicantId,
            "applicantName" to application.applicantName,
            "message" to application.message,
            "status" to application.status
        )

        db.collection("applications")
            .document(application.id)
            .set(applicationData)
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                onResult(false, exception.localizedMessage)
            }
    }

    fun listenToMyApplications(
        applicantId: String,
        onApplicationsChanged: (List<Application>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {

        return db.collection("applications")
            .whereEqualTo("applicantId", applicantId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onError(
                        error.localizedMessage ?: "שגיאה בטעינת המועמדויות"
                    )
                    return@addSnapshotListener
                }

                val documents = snapshot?.documents
                    ?: return@addSnapshotListener

                if (documents.isEmpty()) {
                    onApplicationsChanged(emptyList())
                    return@addSnapshotListener
                }

                val loadedApplications = mutableListOf<Application>()
                var remaining = documents.size

                documents.forEach { document ->

                    val id = document.getString("id")
                    val jobId = document.getString("jobId")
                    val currentApplicantId =
                        document.getString("applicantId")
                    val applicantName =
                        document.getString("applicantName")
                    val message = document.getString("message")
                    val status = document.getString("status")

                    if (
                        id == null ||
                        jobId == null ||
                        currentApplicantId == null ||
                        applicantName == null ||
                        message == null ||
                        status == null
                    ) {
                        remaining--

                        if (remaining == 0) {
                            onApplicationsChanged(loadedApplications)
                        }

                        return@forEach
                    }

                    db.collection("jobs")
                        .document(jobId)
                        .get()
                        .addOnSuccessListener { jobDocument ->

                            if (jobDocument.exists()) {
                                val job = Job(
                                    id = jobId,
                                    ownerId = jobDocument.getString("ownerId") ?: "",
                                    title = jobDocument.getString("title") ?: "",
                                    location = jobDocument.getString("location") ?: "",
                                    payment = jobDocument.getString("payment") ?: "",
                                    description = jobDocument.getString("description") ?: ""
                                )

                                loadedApplications.add(
                                    Application(
                                        id = id,
                                        job = job,
                                        applicantId = currentApplicantId,
                                        applicantName = applicantName,
                                        message = message,
                                        status = status
                                    )
                                )
                            }

                            remaining--

                            if (remaining == 0) {
                                onApplicationsChanged(loadedApplications)
                            }
                        }
                        .addOnFailureListener {
                            remaining--

                            if (remaining == 0) {
                                onApplicationsChanged(loadedApplications)
                            }
                        }
                }
            }
    }

    fun listenToApplications(
        ownerId: String,
        onApplicationsChanged: (List<Application>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {

        return db.collection("applications")
            .whereEqualTo("ownerId", ownerId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onError(
                        error.localizedMessage ?: "שגיאה בטעינת מועמדויות"
                    )
                    return@addSnapshotListener
                }

                val documents = snapshot?.documents
                    ?: return@addSnapshotListener

                if (documents.isEmpty()) {
                    onApplicationsChanged(emptyList())
                    return@addSnapshotListener
                }

                val loadedApplications = mutableListOf<Application>()
                var remaining = documents.size

                documents.forEach { document ->

                    val id = document.getString("id")
                    val jobId = document.getString("jobId")
                    val applicantId = document.getString("applicantId")
                    val applicantName = document.getString("applicantName")
                    val message = document.getString("message")
                    val status = document.getString("status")

                    if (
                        id == null ||
                        jobId == null ||
                        applicantId == null ||
                        applicantName == null ||
                        message == null ||
                        status == null
                    ) {
                        remaining--

                        if (remaining == 0) {
                            onApplicationsChanged(loadedApplications)
                        }

                        return@forEach
                    }

                    db.collection("jobs")
                        .document(jobId)
                        .get()
                        .addOnSuccessListener { jobDocument ->

                            if (jobDocument.exists()) {
                                val job = Job(
                                    id = jobId,
                                    ownerId = jobDocument.getString("ownerId") ?: "",
                                    title = jobDocument.getString("title") ?: "",
                                    location = jobDocument.getString("location") ?: "",
                                    payment = jobDocument.getString("payment") ?: "",
                                    description = jobDocument.getString("description") ?: ""
                                )

                                loadedApplications.add(
                                    Application(
                                        id = id,
                                        job = job,
                                        applicantId = applicantId,
                                        applicantName = applicantName,
                                        message = message,
                                        status = status
                                    )
                                )
                            }

                            remaining--

                            if (remaining == 0) {
                                onApplicationsChanged(loadedApplications)
                            }
                        }
                        .addOnFailureListener {
                            remaining--

                            if (remaining == 0) {
                                onApplicationsChanged(loadedApplications)
                            }
                        }
                }
            }
    }
}
