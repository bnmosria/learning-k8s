## Module 5: Add MySQL to the Cluster

---

### 🎯 Goal

- Deploy MySQL in Kubernetes with persistent storage  
- Connect the Spring Boot Kotlin app to MySQL  
- Use **Secrets** for sensitive data and **ConfigMaps** for configuration  

---

### 🔧 5.1 Update the Spring Boot App

#### Update `build.gradle.kts`

Add the following dependencies:

```kotlin
implementation("org.springframework.boot:spring-boot-starter-data-jpa")
implementation("com.mysql:mysql-connector-j")
````

#### Add Entity, Repository, Controller

📄 `DemoEntity.kt`

```kotlin
package com.example.demo

import jakarta.persistence.*
import java.io.Serializable

@Entity
data class DemoEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val name: String = ""
) : Serializable
```

📄 `DemoRepository.kt`

```kotlin
package com.example.demo

import org.springframework.data.jpa.repository.JpaRepository

interface DemoRepository : JpaRepository<DemoEntity, Long>
```

📄 `HelloController.kt`

```kotlin
package com.example.demo

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HelloController(private val repo: DemoRepository) {

    @GetMapping("/hello")
    fun hello(): String {
        val entity = DemoEntity(name = "K8s User")
        repo.save(entity)
        return "Saved entity with id ${entity.id}"
    }

    @GetMapping("/hello/{id}")
    fun getDemo(@PathVariable id: Long): ResponseEntity<DemoEntity> {
        val entity = repo.findById(id)
            .orElseThrow { RuntimeException("Entity not found") }

        return ResponseEntity.ok(entity)
    }
}
```

---

### 🧾 5.2 Use `application.yml` for Configuration

📄 `src/main/resources/application.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://${DB_HOST}:${DB_PORT}/${DB_NAME}
    username: ${DB_USER}
    password: ${DB_PASS}
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

---

### 🗃️ 5.3 Deploy MySQL in Kubernetes

#### Secret for Credentials

📄 `mysql-secret.yaml`

```yaml
apiVersion: v1
kind: Secret
metadata:
  name: mysql-secret
type: Opaque
stringData:
  username: "root"
  password: "rootpass"
```

#### Persistent Volume Claim

📄 `mysql-pvc.yaml`

```yaml
apiVersion: v1
kind: PersistentVolumeClaim
metadata:
  name: mysql-pvc
spec:
  accessModes:
    - ReadWriteOnce
  resources:
    requests:
      storage: 1Gi
```

#### MySQL Deployment

📄 `mysql-deployment.yaml`

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: mysql
spec:
  selector:
    matchLabels:
      app: mysql
  replicas: 1
  template:
    metadata:
      labels:
        app: mysql
    spec:
      containers:
        - name: mysql
          image: mysql:8.0
          env:
            - name: MYSQL_ROOT_PASSWORD
              valueFrom:
                secretKeyRef:
                  name: mysql-secret
                  key: password
            - name: MYSQL_DATABASE
              value: demo
          ports:
            - containerPort: 3306
          volumeMounts:
            - name: mysql-storage
              mountPath: /var/lib/mysql
      volumes:
        - name: mysql-storage
          persistentVolumeClaim:
            claimName: mysql-pvc
```

#### MySQL Service

📄 `mysql-service.yaml`

```yaml
apiVersion: v1
kind: Service
metadata:
  name: mysql
spec:
  ports:
    - port: 3306
  selector:
    app: mysql
  clusterIP: None
```

---

### 🚀 5.4 Update Spring Boot Deployment

📄 `app-deployment.yaml`

```yaml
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
        - name: springboot-app
          image: springboot-k8s-app
          imagePullPolicy: Never
          ports:
            - containerPort: 8080
          env:
            - name: DB_HOST
              valueFrom:
                configMapKeyRef:
                  name: mysql-config
                  key: DB_HOST
            - name: DB_PORT
              valueFrom:
                configMapKeyRef:
                  name: mysql-config
                  key: DB_PORT
            - name: DB_NAME
              valueFrom:
                configMapKeyRef:
                  name: mysql-config
                  key: DB_NAME
            - name: DB_USER
              valueFrom:
                secretKeyRef:
                  name: mysql-secret
                  key: username
            - name: DB_PASS
              valueFrom:
                secretKeyRef:
                  name: mysql-secret
                  key: password
```

---

### 📦 5.5 Create ConfigMap for Non-Sensitive Data

📄 `mysql-configmap.yaml`

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: mysql-config
data:
  DB_HOST: "mysql"
  DB_PORT: "3306"
  DB_NAME: "demo"
```

---

### ⚙️ 5.6 Apply All Resources

```bash
kubectl apply -f mysql-secret.yaml
kubectl apply -f mysql-pvc.yaml
kubectl apply -f mysql-deployment.yaml
kubectl apply -f mysql-service.yaml
kubectl apply -f mysql-configmap.yaml
kubectl apply -f app-deployment.yaml
kubectl apply -f app-service.yaml
```

---

### 🧪 5.7 Test the Setup

Open your browser and visit:

```
http://localhost:30080/hello
http://localhost:30080/hello/1
```

Check environment variables:

```bash
kubectl exec -it <springboot-app-pod-name> -- printenv | grep DB_
```

You should see:

```
DB_HOST=mysql
DB_PORT=3306
DB_NAME=demo
DB_USER=root
DB_PASS=rootpass
```

---

🎉 Success! You now have a working MySQL instance running inside Kubernetes and a Kotlin Spring Boot app connecting to it using clean, secure configuration via Secrets and ConfigMaps.

---

---
