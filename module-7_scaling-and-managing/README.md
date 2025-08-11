## Module 7: Scaling and Managing the Cluster

**Goal:**
Scale your app, update it safely, debug with logs, and configure health checks.

---

### 7.1 Scale the Application

You can scale the number of pods manually or automatically.

**Manual Scaling**
Update replicas with kubectl:

```bash
kubectl scale deployment springboot-app --replicas=3
```

Verify the pods:

```bash
kubectl get pods -l app=springboot-app
```

---

### 7.2 Rolling Updates

To update the app (e.g., change the `/hello` message):

1. Modify your Kotlin controller to return:

   ```kotlin
   return "Hello from Kubernetes v2!"
   ```
2. Rebuild the Docker image:

   ```bash
   docker build -t springboot-k8s-app .
   ```
3. Restart the deployment:

   ```bash
   kubectl rollout restart deployment springboot-app
   ```
4. Check rollout status:

   ```bash
   kubectl rollout status deployment springboot-app
   ```

---

### 7.3 View Logs

See logs from your app pods:

```bash
kubectl logs -l app=springboot-app
```

To stream logs from a single pod:

```bash
kubectl logs -f <pod-name>
```

---

### 7.4 Add Health Checks

Kubernetes uses **liveness** and **readiness probes** to monitor app health.

Add these probes to your `app-deployment.yaml` under the container spec:

```yaml
livenessProbe:
  httpGet:
    path: /hello
    port: 8080
  initialDelaySeconds: 15
  periodSeconds: 20

readinessProbe:
  httpGet:
    path: /hello
    port: 8080
  initialDelaySeconds: 10
  periodSeconds: 10
```

Reapply the deployment:

```bash
kubectl apply -f app-deployment.yaml
```

Check pod status:

```bash
kubectl get pods
```

Look for **READY** as `1/1` and **STATUS** as `Running`.

---

### 7.5 Horizontal Pod Autoscaler (Optional)

You can enable auto-scaling based on CPU usage (requires metrics server).

Enable the metrics server in Docker Desktop (if available) or in your cluster.

Create an autoscaler:

```bash
kubectl autoscale deployment springboot-app --cpu-percent=50 --min=1 --max=5
```

Check autoscaler status:

```bash
kubectl get hpa
```

---

### Summary

You now know how to:

* Scale pods manually and automatically
* Perform rolling updates
* View logs for troubleshooting
* Add liveness and readiness probes

---
