# Kubernetes

> How it works, the objects you meet, one complete service, the commands, and what to do when a pod won't run. The files passed a check against the official schemas. Current version in December 2026: 1.38.

**Contents**

- [1. How it works](#1-how-it-works)
- [2. The objects](#2-the-objects)
- [3. One complete service](#3-one-complete-service)
  - [3.1 Requests and limits](#31-requests-and-limits)
  - [3.2 The three checks](#32-the-three-checks)
  - [3.3 A release without errors](#33-a-release-without-errors)
- [4. The commands](#4-the-commands)
- [5. How traffic gets in](#5-how-traffic-gets-in)
- [6. "What do you do when...?"](#6-what-do-you-do-when)
  - [6.1 The pods run, but the service doesn't answer](#61-the-pods-run-but-the-service-doesnt-answer)
  - [6.2 The release is stuck](#62-the-release-is-stuck)
  - [6.3 Errors during each release](#63-errors-during-each-release)
  - [6.4 A new ConfigMap changes nothing](#64-a-new-configmap-changes-nothing)
  - [6.5 More pods made it worse](#65-more-pods-made-it-worse)
  - [6.6 The program is slow, but the CPU looks fine](#66-the-program-is-slow-but-the-cpu-looks-fine)
  - [6.7 After each release, I'm back to three pods](#67-after-each-release-im-back-to-three-pods)
- [7. Settings, secrets and tools](#7-settings-secrets-and-tools)
- [8. Questions they ask](#8-questions-they-ask)
- [9. Practise: 60 minutes](#9-practise-60-minutes)

## 1. How it works

You write down what you want: "three copies of this image, reachable under this name". Kubernetes compares that with what is there, again and again, and repairs the difference. This is called **reconciling**, and it explains nearly everything it does.

![You talk to the API server, which saves everything in etcd. The scheduler picks a node for each pod, and the controllers compare what you want with what is there. On every node, the kubelet starts the containers, and kube-proxy leads the traffic to them.](images/kubernetes-how-it-works.png)

*Everything goes through the API server. The parts never talk to each other directly.*

**What happens after** `kubectl apply`**?** A favourite question:

1. The API server checks who you are and what you may do. Then rules may change or refuse your wish (*admission*). Only then it's saved in etcd.
2. The deployment controller sees it and creates a replica set. That one creates three pods, still without a place.
3. The scheduler looks for a node with enough free CPU and memory for each pod.
4. The kubelet on that node loads the image and starts the containers.
5. When the readiness check answers, the pod's address joins the service, and traffic arrives.

## 2. The objects

| Object | What it is |
| --- | --- |
| Pod | One or more containers that share an address and always run on the same node. Usually only one |
| Deployment | Keeps n equal pods alive, and replaces them step by step when you release |
| StatefulSet | Pods with a fixed name and their own disk. For databases |
| DaemonSet | One pod on every node. For collecting logs |
| Job, CronJob | Runs until it's done. Runs at fixed times |
| Service | A fixed name and address for changing pods |
| Ingress, Gateway | The way in from outside, by host name and path |
| ConfigMap, Secret | Settings, and secret settings |
| PersistentVolumeClaim | "I need 20 GB of disk" |
| HorizontalPodAutoscaler | More pods under load, and fewer afterwards |
| PodDisruptionBudget | "At least two must stay up while you maintain the nodes" |
| Namespace | A room for one team or one environment, with its own rights and limits |

## 3. One complete service

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: shop
spec:                                                   # no "replicas": the autoscaler decides
  selector:
    matchLabels: {app: shop}
  strategy:
    rollingUpdate: {maxUnavailable: 0, maxSurge: 1}     # an old pod goes when a new one is ready
  template:
    metadata:
      labels: {app: shop}                               # the service finds the pods by this
    spec:
      terminationGracePeriodSeconds: 45
      securityContext: {runAsNonRoot: true, seccompProfile: {type: RuntimeDefault}}
      containers:
        - name: shop
          image: ghcr.io/me/shop:1.4
          ports: [{containerPort: 8080}]
          envFrom: [{configMapRef: {name: shop-settings}}]
          securityContext: {allowPrivilegeEscalation: false, capabilities: {drop: [ALL]}}
          resources:
            requests: {cpu: 250m, memory: 512Mi}        # reserved. The scheduler counts with this
            limits: {memory: 512Mi}                     # more, and it's killed
          startupProbe:                                 # up to 60 seconds to start
            httpGet: {path: /health/live, port: 8080}
            periodSeconds: 2
            failureThreshold: 30
          readinessProbe:                               # may it get traffic?
            httpGet: {path: /health/ready, port: 8080}
            periodSeconds: 5
          livenessProbe:                                # does it need a restart?
            httpGet: {path: /health/live, port: 8080}
            periodSeconds: 10
          lifecycle:
            preStop: {sleep: {seconds: 5}}              # time for the others to forget this pod
---
apiVersion: v1
kind: Service
metadata:
  name: shop
spec:
  selector: {app: shop}
  ports: [{port: 80, targetPort: 8080}]
---
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: shop
spec:
  scaleTargetRef: {apiVersion: apps/v1, kind: Deployment, name: shop}
  minReplicas: 3
  maxReplicas: 20
  metrics:
    - type: Resource
      resource: {name: cpu, target: {type: Utilization, averageUtilization: 60}}
```

### 3.1 Requests and limits

- **Requests** are what the pod gets for sure. The scheduler only counts requests and not what's really used.
- **Memory over the limit** ends the container (`OOMKilled`). **CPU over the limit** only slows it down.
- For memory, set request and limit to the same value. Many teams set no limit for CPU, because it slows programs down even when the node has nothing to do.
- No requests at all? Then the pod is the first to go when the node runs out of memory.

### 3.2 The three checks

| Check | If it fails | Watch out |
| --- | --- | --- |
| Startup | Keep waiting, and restart in the end | For programs that start slowly, such as Java |
| Readiness | No traffic, but no restart | Look at what only this pod needs. If it checks the shared database, one hiccup takes all pods out at once |
| Liveness | Restart | **Must not check the database.** If the database hiccups, all pods would restart at once |

### 3.3 A release without errors

A pod that has to go is taken off the list of addresses, and at the same moment `preStop` begins. The list needs a moment to spread, so the pod goes on serving for these five seconds. Only then it gets `SIGTERM`: it takes no new work, finishes what it has begun, and goes. It's killed 45 seconds after all this began.

## 4. The commands

| Command | What it shows or does |
| --- | --- |
| `kubectl get pods -o wide` | All pods, with node and address. `-A` for all namespaces, `-w` to watch |
| `kubectl describe pod shop-7d4` | Everything about it. **Read the events at the bottom first** |
| `kubectl logs shop-7d4 --previous` | The log of the container that crashed. Without it, you see the new one |
| `kubectl logs -l app=shop -f --tail 50` | All pods with this label |
| `kubectl exec -it shop-7d4 -- sh` | A shell inside |
| `kubectl debug -it shop-7d4 --image=busybox --target=shop` | A helper next to a container without a shell |
| `kubectl port-forward svc/shop 8080:80` | The service on your own computer |
| `kubectl get events --sort-by=.lastTimestamp` | What has happened lately? |
| `kubectl top pods` | CPU and memory in use |
| `kubectl apply -f shop.yaml` | Makes it so. `kubectl diff -f` shows the changes first |
| `kubectl rollout status deploy/shop` | Waits until the release is through |
| `kubectl rollout undo deploy/shop` | Goes back to the version before, but not to an old ConfigMap |
| `kubectl rollout restart deploy/shop` | New pods, one after the other |
| `kubectl scale deploy/shop --replicas 5` | More pods, by hand |
| `kubectl config use-context prod` | Another cluster. Check twice before you change anything |

**Four catches:**

- `logs -l` follows only five pods at once. For more, add `--max-log-requests 20`.
- `top` and the autoscaler need *metrics-server*. Docker Desktop and `kind` come without it.
- The helper from `debug` runs as root. If that's forbidden, add `--custom=user.json`, a file with `{"securityContext": {"runAsUser": 101}}`.
- `kubectl diff` needs the program `diff`. On Windows, Git has one in its folder `usr\bin`.

## 5. How traffic gets in

| Kind of service | Who can reach it |
| --- | --- |
| ClusterIP | Only the inside. The normal one |
| NodePort | A port on every node. Mostly for tests |
| LoadBalancer | The cloud makes a load balancer for it |
| Headless | No shared address. DNS gives you every pod, which databases need |

- **Names inside:** `shop` in the same namespace, or `shop.team-a.svc.cluster.local` from everywhere.
- **From outside:** one entry for many services, by host name and path. The old way is `Ingress`, and the new way is the **Gateway API**.
- The widely used controller *ingress-nginx* was retired in March 2026 and gets no more security fixes. If they ask what you'd use today, name the Gateway API.

## 6. "What do you do when...?"

Always the same three steps: `get`, then `describe` with the events, then `logs`.

| You see | It means | Do this |
| --- | --- | --- |
| `Pending` | No node fits | Look at the events. Requests too high, nodes full, or no disk in this zone |
| `ImagePullBackOff` | The image doesn't load | A typo in the name or tag, or the registry needs a password |
| `CrashLoopBackOff` | It starts, dies, and waits longer each time | `logs --previous`. A missing setting, no database, or a liveness check that's too strict |
| `OOMKilled`, code 137 | Over the memory limit | More memory, a smaller heap, or a leak |
| `Running`, but 0/1 ready | The readiness check fails | Wrong path or port, or something it needs is missing |
| `CreateContainerConfigError` | A ConfigMap or Secret is missing. Or the image runs as root, and that's forbidden | Create it, or correct the name. Or take an image with a user of its own |
| No pods at all | A rule or a quota refuses them | `kubectl describe rs`, and read the events |
| `Evicted` | The node ran out of disk or memory | Set requests, and look at the logs' size |

### 6.1 The pods run, but the service doesn't answer

`kubectl describe service shop`, and look at *Endpoints*. Is it empty? Then the labels of the service and the pods don't match, or no pod is ready. Are there addresses? Then check `targetPort`, and whether the program listens on `0.0.0.0`.

### 6.2 The release is stuck

`kubectl rollout status` waits, because the new pods never become ready. The old ones are still serving, so nothing is broken yet. Run `rollout undo` first, and look for the reason afterwards. With GitOps, revert the commit, or your `undo` is undone.

### 6.3 Errors during each release

The program ends at once when it gets `SIGTERM`, or new pods get traffic too early. See 3.3. Test it: send requests all the time while you release.

### 6.4 A new ConfigMap changes nothing

Variables are only read at the start, so run `rollout restart`. Mounted files change after a minute or so (not with `subPath`), but your program must read them again.

### 6.5 More pods made it worse

Each pod opens 20 connections to the database. Forty pods are 800, and the database gives up. The limit was never the pods. Use a smaller pool, or a pooler in between.

### 6.6 The program is slow, but the CPU looks fine

It may be held back by its CPU limit. Look at the metric `container_cpu_cfs_throttled_periods_total`. Raise the limit or remove it.

### 6.7 After each release, I'm back to three pods

The file says `replicas: 3`, and each `apply` resets what the autoscaler did. Take the line out. **Careful:** on a deployment that's already running, the first `apply` without it goes down to one pod. So first run `kubectl apply edit-last-applied deploy/shop`, and remove the line there too.

## 7. Settings, secrets and tools

- **A Secret isn't encrypted.** It's only written in another alphabet (Base64). Keep real secrets in a vault, and let an operator bring them in.
- **Rights** (RBAC): a *role* says what may be done, and a *binding* says by whom. Each service gets its own account, with as few rights as possible.
- **Network policies** say who may talk to whom, if the network plugin supports them. Without them, every pod reaches every other.

| Tool | What it does |
| --- | --- |
| Helm | Packages with templates and values. For installing other people's software, and your own with many variants |
| Kustomize | Changes plain files for each environment, without templates. It's part of `kubectl` |
| Argo CD, Flux | **GitOps:** what's in Git is what runs. Nobody changes the cluster by hand, and going back means reverting a commit |

## 8. Questions they ask

| They ask | Short answer |
| --- | --- |
| Deployment or StatefulSet? | Equal pods that you can swap. Or pods with a name, an order and their own disk |
| Liveness or readiness? | Restart it, or just send no traffic |
| Requests or limits? | Reserved for sure, or the most it may use |
| How does a rolling update work? | A new pod starts. When it's ready, an old one goes. Repeat. That's with `maxUnavailable: 0`. By default, a quarter may be missing meanwhile |
| How do you try a new version on 5% of the users? | Two deployments, each with its own service, and one route with the weights 95 and 5 (Gateway API). That's 5% of the **requests**. For fixed users, use a cookie, a header or a flag |
| Why does etcd run on three or five machines? | A majority must agree. Three survive the loss of one, and five of two |
| When does the autoscaler not help? | When the limit is the database, or when starting takes longer than the peak |
| How does it scale on a queue? | By the length of the queue and not by CPU, for example with KEDA. That can also go down to zero, and so can the built-in autoscaler since 1.37 |
| What if a node dies? | After about five minutes, its pods are made again elsewhere. So spread them over nodes and zones. A StatefulSet waits until the dead node is removed |
| How do you decide where a pod runs? | *Taints* keep pods away unless they tolerate it. *Affinity* draws them to certain nodes. *Topology spread* shares them out over the zones |
| All nodes are full. What happens? | New pods stay `Pending`, until *Cluster Autoscaler* or *Karpenter* adds a node. That takes a minute or more, so keep some room |
| What's behind the address of a service? | Nothing that listens. DNS gives a virtual address, and rules on each node send the packet on to one of the pods (*kube-proxy*, or eBPF) |
| How do you upgrade a cluster? | One version at a time: first the control plane, then node after node with `kubectl drain`. A disruption budget that allows no gap blocks this. Look for old APIs before you start |
| What's an operator? | A program that looks after something difficult, such as a database, the way Kubernetes looks after pods. It brings its own kind of object (*CRD*) |
| A sidecar? | A second container next to yours, for logs, a proxy or certificates |
| Can you change a pod's memory without a restart? | Since 1.35, yes, on the pod itself: `kubectl patch pod ... --subresource resize`. A change in the deployment still makes new pods |
| When is Kubernetes the wrong choice? | For a small team with three services. A managed container platform costs less time |
| How do you keep teams apart? | A namespace for each, with rights, quotas and network rules. For strangers, a cluster of their own |
| How do you save money? | Set requests from real use, scale down at night, and use cheap spot nodes for work that can be repeated |

## 9. Practise: 60 minutes

You can switch on Kubernetes in Docker Desktop, or use `kind`.

1. Run `kubectl create configmap shop-settings --from-literal=A=1`. Then apply the file from part 3 with the image `nginxinc/nginx-unprivileged:1.30`, and with the path `/` in all three checks. Reach it with `port-forward`.
2. Break it four times: a wrong tag, a wrong port in the readiness check, 10 MB of memory as request and limit, 100 CPUs. Find each fault with `describe` and `logs`.
3. Release a broken version. What do the users notice? Then go back.
4. Delete a pod while you watch the list. Who brings it back?
5. Explain aloud what happens between `kubectl apply` and the first request.
