## Module 6: Ingress + HTTPS (TLS)

### What is Ingress?

In Kubernetes, an **Ingress** is an API object that manages external access to services within a cluster, typically HTTP and HTTPS. It provides routing rules to expose your services to the outside world through a single external IP, load balancer, or hostname. Unlike a Service of type `NodePort` or `LoadBalancer`, Ingress offers more flexibility like SSL termination (HTTPS), name-based virtual hosting, and path-based routing.

In this module, you’ll deploy the NGINX Ingress Controller and configure HTTPS (TLS) to securely expose your Spring Boot application.

---

### Ingress Flow Diagram

```
      ┌───────────────┐
      │  User Client  │
      │ (Browser/cURL)│
      └──────┬────────┘
             │ HTTPS Request to springboot.local
             │
     ┌───────▼────────────┐
     │   Ingress (NGINX)  │  <-- Receives request, handles TLS termination, routing
     └───────┬────────────┘
             │ Routes to service based on host/path
             │
     ┌───────▼────────────┐
     │ springboot-service │  <-- NodePort Service forwarding to pods
     └───────┬────────────┘
             │
     ┌───────▼────────────┐
     │ Spring Boot Pod(s) │  <-- Your app serving the /hello endpoint
     └────────────────────┘
```

---

### 6.1 Install NGINX Ingress Controller

```bash
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/controller-v1.10.1/deploy/static/provider/cloud/deploy.yaml
kubectl patch svc ingress-nginx-controller -n ingress-nginx -p '{"spec": {"type": "NodePort"}}'
```

### 6.2 Add to `/etc/hosts`

```bash
127.0.0.1 springboot.local
```

### 6.3 Generate TLS Certificate

```bash
openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
  -keyout tls.key -out tls.crt \
  -subj "/CN=springboot.local/O=springboot.local"
kubectl create secret tls springboot-tls --cert=tls.crt --key=tls.key
```

### 6.4 Create Ingress Resource

```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: springboot-ingress
  annotations:
    nginx.ingress.kubernetes.io/rewrite-target: /
spec:
  tls:
    - hosts:
        - springboot.local
      secretName: springboot-tls
  rules:
    - host: springboot.local
      http:
        paths:
          - path: /hello
            pathType: Prefix
            backend:
              service:
                name: springboot-service
                port:
                  number: 8080
```

Apply it with:

```bash
kubectl apply -f springboot-ingress.yaml
```

### 6.5 Test the Setup

Visit:

```
https://springboot.local/hello
```

Or with curl ignoring TLS warnings:

```bash
curl -k https://springboot.local/hello
```
