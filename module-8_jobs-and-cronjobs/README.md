## Module 8: Running Jobs and CronJobs for Batch Tasks

---

### 🧠 What Are Jobs and CronJobs in Kubernetes?

In Kubernetes:

* A **Job** is used to run a container until a task **completes successfully**. Think of it as a one-time batch process — like populating a database or generating a report.
* A **CronJob** runs Jobs **on a schedule**, similar to `cron` on Linux. Use it for repeated tasks like nightly backups, CSV generation, or periodic data imports.

Jobs and CronJobs **do not restart like Deployments**. They're ideal for background processing that should stop when done.

---

### 🎯 Goal

We’ll:

* Add logic to our Spring Boot app to populate a database and generate a CSV.
* Run this logic as a **Kubernetes Job** (once).
* Optionally schedule it with a **CronJob**.
* Mount a **Persistent Volume** to store the output.

---

### 8.1 ✅ Add a Batch Job to Spring Boot

In your app, create the following Kotlin component:

```kotlin
package com.example.demo

import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import java.io.File

@Component
class DataPopulationJob(private val repo: DemoRepository) : CommandLineRunner {

    override fun run(vararg args: String?) {
        println("Starting data population job...")

        // Insert some data
        val entities = listOf(
            DemoEntity(name = "Alice"),
            DemoEntity(name = "Bob"),
            DemoEntity(name = "Charlie")
        )
        repo.saveAll(entities)
        println("Inserted ${entities.size} records.")

        // Export to CSV
        val csv = buildString {
            append("id,name\n")
            repo.findAll().forEach {
                append("${it.id},${it.name}\n")
            }
        }

        File("/data/output.csv").writeText(csv)
        println("CSV written to /data/output.csv")

        System.exit(0) // End job cleanly
    }
}
```

---

### 8.2 🐳 Update Dockerfile

Allow writing to `/data` by declaring a volume mount:

```Dockerfile
FROM eclipse-temurin:21-jdk-alpine
ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} app.jar
VOLUME /data
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

---

### 8.3 📦 Reuse the MySQL Setup

Make sure MySQL is installed from **Module 5**. That includes:

* `mysql-deployment.yaml`
* `mysql-service.yaml`
* `mysql-secret.yaml` (for DB credentials)

Apply them if needed:

```bash
kubectl apply -f module-5_add-mysql-to-cluster/mysql-secret.yaml
kubectl apply -f module-5_add-mysql-to-cluster/mysql-deployment.yaml
kubectl apply -f module-5_add-mysql-to-cluster/mysql-service.yaml
```

---

### 8.4 🧩 Deploy Spring Boot App Once (Used for Both Job and App)

You **must deploy your app** so that the Job can use the image and environment:

```yaml
# app-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: springboot-app
spec:
  replicas: 1
  selector:
    matchLabels:
      app: springboot-app
  template:
    metadata:
      labels:
        app: springboot-app
    spec:
      containers:
        - name: springboot
          image: springboot-k8s-app
          imagePullPolicy: Never
          env:
            - name: SPRING_DATASOURCE_URL
              value: jdbc:mysql://mysql-service:3306/demo
            - name: SPRING_DATASOURCE_USERNAME
              valueFrom:
                secretKeyRef:
                  name: mysql-secret
                  key: username
            - name: SPRING_DATASOURCE_PASSWORD
              valueFrom:
                secretKeyRef:
                  name: mysql-secret
                  key: password
          ports:
            - containerPort: 8080
```

```bash
kubectl apply -f app-deployment.yaml
```

---

### 8.5 🧠 Create PVC for CSV Output

```yaml
# job-data-pvc.yaml
apiVersion: v1
kind: PersistentVolumeClaim
metadata:
  name: job-data-pvc
spec:
  accessModes:
    - ReadWriteOnce
  resources:
    requests:
      storage: 500Mi
```

```bash
kubectl apply -f job-data-pvc.yaml
```

---

### 8.6 📄 Define the Job YAML

```yaml
# data-population-job.yaml
apiVersion: batch/v1
kind: Job
metadata:
  name: data-population-job
spec:
  template:
    spec:
      containers:
        - name: data-populator
          image: springboot-k8s-app
          imagePullPolicy: Never
          volumeMounts:
            - name: data-volume
              mountPath: /data
          env:
            - name: SPRING_DATASOURCE_URL
              value: jdbc:mysql://mysql-service:3306/demo
            - name: SPRING_DATASOURCE_USERNAME
              valueFrom:
                secretKeyRef:
                  name: mysql-secret
                  key: username
            - name: SPRING_DATASOURCE_PASSWORD
              valueFrom:
                secretKeyRef:
                  name: mysql-secret
                  key: password
      restartPolicy: Never
      volumes:
        - name: data-volume
          persistentVolumeClaim:
            claimName: job-data-pvc
  backoffLimit: 3
```

```bash
kubectl apply -f data-population-job.yaml
```

---

### 8.7 ⏱ Optional: CronJob to Run Daily

```yaml
# data-population-cronjob.yaml
apiVersion: batch/v1
kind: CronJob
metadata:
  name: data-population-cronjob
spec:
  schedule: "0 0 * * *" # Midnight daily
  jobTemplate:
    spec:
      template:
        spec:
          containers:
            - name: data-populator
              image: springboot-k8s-app
              imagePullPolicy: Never
              volumeMounts:
                - name: data-volume
                  mountPath: /data
              env:
                - name: SPRING_DATASOURCE_URL
                  value: jdbc:mysql://mysql-service:3306/demo
                - name: SPRING_DATASOURCE_USERNAME
                  valueFrom:
                    secretKeyRef:
                      name: mysql-secret
                      key: username
                - name: SPRING_DATASOURCE_PASSWORD
                  valueFrom:
                    secretKeyRef:
                      name: mysql-secret
                      key: password
          restartPolicy: Never
          volumes:
            - name: data-volume
              persistentVolumeClaim:
                claimName: job-data-pvc
  successfulJobsHistoryLimit: 3
  failedJobsHistoryLimit: 1
```

```bash
kubectl apply -f data-population-cronjob.yaml
```

---

### 8.8 🔍 View the Generated CSV

Run a helper pod to access `/data/output.csv`:

```yaml
# data-inspector.yaml
apiVersion: v1
kind: Pod
metadata:
  name: data-inspector
spec:
  containers:
    - name: busybox
      image: busybox
      command: ["sleep", "3600"]
      volumeMounts:
        - name: data-volume
          mountPath: /data
  volumes:
    - name: data-volume
      persistentVolumeClaim:
        claimName: job-data-pvc
```

```bash
kubectl apply -f data-inspector.yaml
kubectl exec -it data-inspector -- sh
cat /data/output.csv
```

---

### ✅ Summary

In this module, you:

✔ Understood the difference between Jobs and CronJobs
✔ Added a batch processor to your Spring Boot app
✔ Wrote output to a PVC volume
✔ Connected securely to MySQL
✔ Learned to run and inspect Jobs on Kubernetes

> 🎉 Now your cluster supports **automated background tasks** like a real production system.
