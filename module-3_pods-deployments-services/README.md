## 🚀 Module 3: Pods, Deployments, and Services

**🎯 Objective:**  
Understand the core Kubernetes objects you'll use daily and deploy your first app using YAML.
---

### 3.1 What is a Pod?

A **Pod** is the smallest deployable unit in Kubernetes. It typically runs **one container**, but can run multiple containers that share:
- Network
- Storage
- IP address

📄 **Example: `pod.yaml`**

```yaml
apiVersion: v1
kind: Pod
metadata:
  name: my-nginx
spec:
  containers:
    - name: nginx
      image: nginx
      ports:
        - containerPort: 80
````

🛠️ Apply the pod:

```bash
kubectl apply -f pod.yaml
kubectl get pods
```

---

### 3.2 What is a Deployment?

A **Deployment** ensures that a desired number of **Pod replicas** are running at all times. It also supports:

* Rolling updates
* Rollbacks
* Self-healing pods

📄 **Example: `deployment.yaml`**

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: nginx-deployment
spec:
  replicas: 2
  selector:
    matchLabels:
      app: nginx
  template:
    metadata:
      labels:
        app: nginx
    spec:
      containers:
        - name: nginx
          image: nginx
          ports:
            - containerPort: 80
```

🛠️ Apply the deployment:

```bash
kubectl apply -f deployment.yaml
kubectl get deployments
kubectl get pods -l app=nginx
```

---

### 3.3 What is a Service?

A **Service** exposes your Pods to the network — either internally or externally.

| Type           | Description                                                             |
| -------------- | ----------------------------------------------------------------------- |
| `ClusterIP`    | Default. Internal-only access                                           |
| `NodePort`     | Opens a port on the node for external access (used with Docker Desktop) |
| `LoadBalancer` | Used with cloud providers like AWS/GCP                                  |

📄 **Example: `service.yaml` (NodePort)**

```yaml
apiVersion: v1
kind: Service
metadata:
  name: nginx-service
spec:
  selector:
    app: nginx
  type: NodePort
  ports:
    - port: 80
      targetPort: 80
      nodePort: 30080
```

🛠️ Apply and test:

```bash
kubectl apply -f service.yaml
kubectl get services
```

🌐 Open in browser:
[http://localhost:30080](http://localhost:30080)

---

### 3.4 Clean Up

Remove the created resources when you're done:

```bash
kubectl delete service nginx-service
kubectl delete deployment nginx-deployment
```

---

### ✅ What You Learned in This Module

* The relationship between **Pods**, **Deployments**, and **Services**
* How to write and apply basic Kubernetes **YAML** files
* How to **expose an application** running inside your Kubernetes cluster

---
