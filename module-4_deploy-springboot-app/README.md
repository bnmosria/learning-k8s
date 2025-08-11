## Module 4: Deploying a Spring Boot Application

---

### 🎯 Goal

- Create a Spring Boot REST API (`/hello`) in Kotlin  
- Build and Dockerize it with Gradle  
- Deploy it into Kubernetes using local Docker images

---

### 🔧 Part 1: Build & Package

#### 4.1 Create the Spring Boot Project (Kotlin)

Use [Spring Initializr](https://start.spring.io) or use `curl` to generate the Kotlin project:

```bash
curl https://start.spring.io/starter.zip \
  -d dependencies=web \
  -d language=kotlin \
  -d build=gradle \
  -d baseDir=springboot-app \
  -d type=gradle-project \
  -d packageName=com.example.demo \
  -o springboot-app.zip

unzip springboot-app.zip
cd springboot-app
````

Project settings:

* Language: **Kotlin**
* Build tool: **Gradle**
* Spring Boot version: Latest (e.g., 3.x)
* Dependency: **Spring Web**

---

#### 4.2 Add the `/hello` Controller

📄 `src/main/kotlin/com/example/demo/HelloController.kt`

```kotlin
package com.example.demo

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HelloController {

    @GetMapping("/hello")
    fun sayHello(): String {
        return "Hello from Kubernetes!"
    }
}
```

---

#### 4.3 Build the Application

Ensure Java, Kotlin, and Gradle are installed:

```bash
./gradlew build
```

Look for the `.jar` file in `build/libs/`.

---

#### 4.4 Create the Dockerfile

📄 `Dockerfile`

```dockerfile
FROM eclipse-temurin:21-jdk-alpine
ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

---

#### 4.5 Build Docker Image

Ensure Docker Desktop is running:

```bash
docker build -t springboot-k8s-app .
```

✅ Run it locally:

```bash
docker run -p 8080:8080 springboot-k8s-app
```

Visit [http://localhost:8080/hello](http://localhost:8080/hello)
You should see:

```
Hello from Kubernetes!
```

---

#### 4.6 Push to Docker Hub (Optional)

```bash
docker tag springboot-k8s-app your-dockerhub-username/springboot-k8s-app
docker push your-dockerhub-username/springboot-k8s-app
```

📝 If using Docker Desktop Kubernetes, you can **skip this step**. It uses local images automatically.

---

### 🚢 Part 2: Deploy to Kubernetes

#### 4.7 Confirm Docker Image

```bash
docker images | grep springboot-k8s-app
```

If not present, rebuild with:

```bash
docker build -t springboot-k8s-app .
```

---

#### 4.8 Create Kubernetes Deployment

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
```

> 💡 `imagePullPolicy: Never` allows Kubernetes to use your **locally built Docker image**.

---

#### 4.9 Create Kubernetes Service

📄 `app-service.yaml`

```yaml
apiVersion: v1
kind: Service
metadata:
  name: springboot-service
spec:
  selector:
    app: springboot-app
  type: NodePort
  ports:
    - port: 8080
      targetPort: 8080
      nodePort: 30080
```

---

#### 4.10 Apply Configs to the Cluster

```bash
kubectl apply -f app-deployment.yaml
kubectl apply -f app-service.yaml
kubectl get pods
kubectl get services
```

---

#### 4.11 Test It in the Browser

Visit:
[http://localhost:30080/hello](http://localhost:30080/hello)

✅ Expected response:

```
Hello from Kubernetes!
```

---

#### 🛠️ Troubleshooting

* If your pod shows `ImagePullBackOff`, make sure:

   * You used `imagePullPolicy: Never`
   * The image name matches exactly what’s in `docker images`
* View logs with:

  ```bash
  kubectl logs <pod-name>
  ```

---

🎉 Congrats! You’ve successfully deployed a Kotlin Spring Boot REST API in Kubernetes using a local Docker image.

---
