## 🛠️ Module 2: Set Up Local Dev Environment

**🎯 Objective:**  
Install Docker Desktop, enable Kubernetes, and verify your local cluster is up and running.

---

### 2.1 Prerequisites

| Requirement         | Details                                                                 |
|---------------------|-------------------------------------------------------------------------|
| **Operating System**| macOS, Windows 10/11 Pro or Enterprise (with WSL 2), or Linux (alt. path)|
| **Docker Desktop**  | Installed and running                                                   |

📦 Download Docker Desktop:  
👉 https://www.docker.com/products/docker-desktop

---

### 2.2 Enable Kubernetes in Docker Desktop

1. **Open Docker Desktop**
2. Navigate to **Settings** (gear icon)  
   - macOS: Menu bar → **Preferences**  
   - Windows: Right-click Docker icon in system tray → **Settings**
3. Click the **Kubernetes** tab
4. ✅ Check: **Enable Kubernetes**
5. Click **Apply & Restart**

This will install a **single-node Kubernetes cluster** on your local machine.

---

### 2.3 Wait for Kubernetes to Start

- You’ll see: _“Kubernetes is starting…”_
- Once ready: _“Kubernetes is running”_
- Docker configures your `KUBECONFIG` file automatically

---

### 2.4 Verify with `kubectl`

Open a terminal and run:

```bash
kubectl version --client
kubectl cluster-info
kubectl get nodes
````

✅ Expected Output:

* Node name: `docker-desktop`
* Status: `Ready`

If you see **1 node** and no errors, your local Kubernetes cluster is working!

---

### 2.5 (Optional) Install Kubernetes Dashboard

To get a visual UI for managing your cluster:

1. Apply the dashboard YAML:

```bash
kubectl apply -f https://raw.githubusercontent.com/kubernetes/dashboard/v2.7.0/aio/deploy/recommended.yaml
```

2. Start the proxy:

```bash
kubectl proxy
```

3. Open in your browser:

```
http://localhost:8001/api/v1/namespaces/kubernetes-dashboard/services/https:kubernetes-dashboard:/proxy/
```

*(Authentication setup will come later if needed.)*

---

### ✅ Setup Checklist

| Task                            | Status |
| ------------------------------- | ------ |
| Docker Desktop Installed        | ✅      |
| Kubernetes Enabled in Docker    | ✅      |
| `kubectl` Available and Working | ✅      |
| Cluster Node Status = `Ready`   | ✅      |
| (Optional) Dashboard Installed  | ✅      |

---

> 🧠 You now have a local Kubernetes cluster running inside Docker Desktop — perfect for learning and testing deployments!
---
