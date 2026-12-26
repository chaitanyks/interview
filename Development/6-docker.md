# Docker

> Images, containers, a good Dockerfile, several services with Compose, and what to do when a container won't run. The Dockerfile and the Compose file passed two checkers (hadolint and `docker compose config`).

**Contents**

- [1. How it works](#1-how-it-works)
- [2. The commands](#2-the-commands)
  - [2.1 Images](#21-images)
  - [2.2 Containers](#22-containers)
- [3. A good Dockerfile](#3-a-good-dockerfile)
- [4. Network and storage](#4-network-and-storage)
- [5. Several services with Compose](#5-several-services-with-compose)
- [6. "What do you do when...?"](#6-what-do-you-do-when)
  - [6.1 The container stops right away](#61-the-container-stops-right-away)
  - [6.2 I can't reach my service](#62-i-cant-reach-my-service)
  - [6.3 My app can't find the database](#63-my-app-cant-find-the-database)
  - [6.4 The image has 1.5 GB](#64-the-image-has-15-gb)
  - [6.5 Every build takes ten minutes](#65-every-build-takes-ten-minutes)
  - [6.6 My data is gone](#66-my-data-is-gone)
  - [6.7 "Permission denied" in a mounted folder](#67-permission-denied-in-a-mounted-folder)
  - [6.8 It works here, but not on the server](#68-it-works-here-but-not-on-the-server)
  - [6.9 There's no shell in the container](#69-theres-no-shell-in-the-container)
  - [6.10 A secret is in the image](#610-a-secret-is-in-the-image)
  - [6.11 The disk is full](#611-the-disk-is-full)
- [7. Questions they ask](#7-questions-they-ask)
- [8. Practise: 45 minutes](#8-practise-45-minutes)

## 1. How it works

An **image** is a package: your program and everything it needs, read-only and in layers. A **container** is a running process that was started from an image. It gets a thin layer of its own to write in, and that layer is gone when you remove the container.

![A Dockerfile is built into an image. The image is pushed to a registry, and servers pull it from there. From one image you start as many containers as you like. Data that must stay goes into a volume.](images/docker-how-it-works.png)

*The same image runs on your computer, in the tests and in production. That's the whole point.*

| Word | What it is |
| --- | --- |
| Layer | The files that one `RUN`, `COPY` or `ADD` added. Unchanged layers are reused |
| Tag | A name such as `shop:1.4`. It can point to another image tomorrow, and `latest` often does |
| Digest | `sha256:...`, the fingerprint. It always means exactly this image |
| Registry | Where images are stored: Docker Hub, GitHub, Azure Container Registry |
| Volume | Storage that outlives the container |

**Why not a virtual machine?** Containers share the kernel, so they start in under a second and need little space. The price is a thinner wall between them. More in the operating systems guide, part 6.

## 2. The commands

### 2.1 Images

| Command | What it does |
| --- | --- |
| `docker build -t shop:1.4 .` | Builds the image from the Dockerfile in this folder |
| `docker images` | Lists images with their size |
| `docker history shop:1.4` | Which line made it so large? |
| `docker tag shop:1.4 ghcr.io/me/shop:1.4` | A second name, with the registry in front |
| `docker push ghcr.io/me/shop:1.4` | Sends it to the registry |
| `docker image inspect shop:1.4` | Everything about it: start command, variables, architecture |

### 2.2 Containers

| Command | What it does |
| --- | --- |
| `docker run --rm -it ubuntu:24.04 bash` | A throw-away Linux to try things |
| `docker run -d --name web -p 8080:80 nginx:1.30` | In the background. Port 8080 here leads to 80 inside |
| `docker ps -a` | All containers, also those that have ended |
| `docker logs -f --tail 100 web` | The last 100 lines, and what follows |
| `docker exec -it web sh` | A shell inside a running container |
| `docker inspect web` | Its address, mounts, variables and state |
| `docker stats` | CPU and memory, live |
| `docker stop web` | Asks politely, and kills it after 10 seconds |
| `docker rm -f web` | Kills and removes it |
| `docker cp web:/app/app.log .` | Copies a file out |
| `docker system df`, `docker system prune` | What takes up the space? Remove what isn't used |

**Options of** `docker run` **you need often:** `-e KEY=value` or `--env-file .env` for settings, `-v data:/var/lib/app` for a volume, `--memory 512m --cpus 1` for limits, `--network shop` for a network that you've made (`docker network create shop`), `--restart unless-stopped`, and `-u 10001` for a user who isn't root.

## 3. A good Dockerfile

This one is for a Java service. The first part builds, and only the result goes into the second part:

```dockerfile
FROM mcr.microsoft.com/openjdk/jdk:21-ubuntu AS build
WORKDIR /src
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw -q dependency:go-offline
COPY src src
RUN ./mvnw -q package

FROM mcr.microsoft.com/openjdk/jdk:21-distroless
WORKDIR /app
COPY --from=build /src/target/shop.jar app.jar
USER 101
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
```

| Line | Why it's there |
| --- | --- |
| Two times `FROM` | Maven and the source stay behind. The result is smaller and offers less to attack |
| First `pom.xml`, then `src` | Your code changes every hour, and the libraries don't. So their layer is reused, and the build takes seconds |
| `shop.jar` | Maven normally adds the version to the name. `<finalName>shop</finalName>` in `pom.xml` stops that |
| `21-distroless` | No shell and no package manager inside, so an attacker finds little to work with |
| `USER 101` | The user `app` of this image, and not root. If someone gets in, they have few rights. As a number, so Kubernetes can check it |
| `ENTRYPOINT` with `[ ]` | Java is process 1 and gets the stop signal. Without the brackets, a shell sits in between, and your program is killed after 10 seconds. This image has no shell, so there it wouldn't even start |
| `MaxRAMPercentage` | By default, the heap may take a quarter of the memory. Here it's three quarters, and the rest is for threads, buffers and classes |

**More rules:**

- Write a `.dockerignore` with `.git`, `node_modules`, `target` and `.env`. It makes builds faster and keeps secrets out.
- **Never put a secret into** `ENV`**,** `ARG` **or a file you delete later.** Every layer stays readable. Mount it for one line only:

```dockerfile
# build with:  docker build --secret id=npmrc,src=$HOME/.npmrc .
RUN --mount=type=secret,id=npmrc,target=/root/.npmrc npm ci
```

- Fixed versions, and in production also the digest: `nginx:1.30@sha256:...`. `latest` means that tomorrow's build is different.
- Join `apt-get update` and `apt-get install` in one `RUN`, and remove the lists in the same line.
- One job for each container. Logs go to the normal output and not into files.

| Pair | The first | The second |
| --- | --- | --- |
| `CMD`, `ENTRYPOINT` | The default command, or the arguments for an `ENTRYPOINT`. Easy to replace at start | The program itself |
| `COPY`, `ADD` | Copies files. The normal choice | Also unpacks archives and loads from the web |
| `ARG`, `ENV` | Only while building | Also in the running container |
| `EXPOSE`, `-p` | Only a note for people | Really opens the port |

## 4. Network and storage

**Who reaches whom?**

| From | To | Address |
| --- | --- | --- |
| Container | Another container, in a network that you've made | `db:5432`: the name, and the port **inside** |
| Your computer | A container | `localhost:8080`, if you've published it with `-p` |
| Container | Your computer | `host.docker.internal`. On a Linux server, add `--add-host host.docker.internal:host-gateway` |

`-p 8080:80` **opens the port to your whole network,** on Linux even past the firewall. `-p 127.0.0.1:8080:80` keeps it on this computer. In the network that Docker brings along, names don't work, so make your own. Compose does that for you.

| Storage | What it is | Good for |
| --- | --- | --- |
| Volume | Docker looks after it | Databases |
| Bind mount | A folder of your computer | Source code while you develop |
| tmpfs | Only in memory | Secrets and temporary files |

## 5. Several services with Compose

A shop with its database and a cache, for your own computer and for tests:

```yaml
services:
  web:
    build: .
    ports: ["127.0.0.1:8080:8080"]                # only this computer can reach it
    environment:
      DB_URL: jdbc:postgresql://db:5432/shop      # "db" is the name of the service below
      DB_USER: postgres
      DB_PASSWORD_FILE: /run/secrets/db_password  # your program reads the password from this file
      REDIS_HOST: cache
    secrets: [db_password]
    depends_on:
      db:
        condition: service_healthy                # until it answers, not only until it runs
  db:
    image: postgres:18
    environment:
      POSTGRES_DB: shop
      POSTGRES_PASSWORD_FILE: /run/secrets/db_password
    secrets: [db_password]
    volumes: ["data:/var/lib/postgresql"]         # up to version 17: /var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -h 127.0.0.1 -U postgres -d shop"]
      interval: 5s
      retries: 10
  cache:
    image: redis:8
volumes:
  data:
secrets:
  db_password:
    file: ./db_password.txt
```

Write a password into `db_password.txt` first, and keep that file out of Git.

| Command | What it does |
| --- | --- |
| `docker compose up -d --build` | Builds, then starts everything in the right order |
| `docker compose logs -f web` | Follows the log of one service |
| `docker compose exec db psql -U postgres shop` | Opens the database |
| `docker compose down` | Removes the containers. **With** `-v`**, the data too** |
| `docker compose config` | Shows the file with all values filled in, or tells you what's wrong |

## 6. "What do you do when...?"

### 6.1 The container stops right away

A container lives as long as its first process. `docker logs web` usually says why. If not, `docker ps -a` shows the exit code:

| Code | Meaning | Code | Meaning |
| --- | --- | --- | --- |
| 0 | The program was finished. Is it meant to keep running? | 127 | Command not found: a typo, or it isn't in the image |
| 1 | The program failed. Read the log | 137 | Killed: too little memory, or too slow to stop |
| 125 | `docker run` itself failed, for example a wrong option. Then there's no container | 139 | It touched memory that isn't its own |
| 126 | Found, but it can't be run: missing rights | 143 | Stopped politely. Fine if it was you |

Was it the memory? `docker inspect -f '{{.State.OOMKilled}}' web` says `true`.

### 6.2 I can't reach my service

1. Is the port published, and in the right order? `-p 8080:80` is **outside:inside**.
2. Does the program listen on `0.0.0.0`? On `127.0.0.1`, nobody outside the container can reach it. This is the most common mistake.
3. Does it answer inside? `docker exec web curl -s localhost:80`. If the image has no `curl`, take the helper from 6.9.

### 6.3 My app can't find the database

`localhost` is the container itself. Use the service name. Both must be in the same network, one that you've made, and with Compose they are. And the database may still be starting: wait for a health check, and let the app try again.

### 6.4 The image has 1.5 GB

`docker history` shows the largest layer. The cures: a second `FROM`, a smaller base, a `.dockerignore`, and cleaning up in the same `RUN` that made the mess. Deleting in a later line doesn't make the image smaller.

### 6.5 Every build takes ten minutes

Something at the top changes each time, so everything below is built again. Copy the list of libraries first and the source last. A cache folder helps too: `RUN --mount=type=cache,target=/root/.m2 ./mvnw package`. In a pipeline, each run starts on an empty machine, so store the cache in the registry (`--cache-to`, `--cache-from`).

### 6.6 My data is gone

It was in the container's own layer. Put it into a volume. You can still save it if the container exists: `docker cp`.

### 6.7 "Permission denied" in a mounted folder

The user inside has another number than the owner outside. Start with `-u $(id -u):$(id -g)`, or give the folder to that number.

### 6.8 It works here, but not on the server

- `exec format error`: built for another processor. New Macs are `arm64`, and most servers are `amd64`. Add this to the build: `--platform linux/amd64`. For both: `docker buildx build --platform linux/amd64,linux/arm64`.
- A script is "not found" or "permission denied", although it's there: it comes from Windows. Run `git update-index --chmod=+x mvnw`, and put `mvnw text eol=lf` into `.gitattributes`.
- The same tag, but another image. Compare the digests.
- Other settings, less memory, or no way out to the internet.

### 6.9 There's no shell in the container

Start a helper that shares its network and processes: `docker run --rm -it --network container:web --pid container:web nicolaka/netshoot`. In Docker Desktop, `docker debug web` does the same.

### 6.10 A secret is in the image

Change the secret first. Then build the image again without it, and delete the old one everywhere. Anyone who has the image can read it with `docker history` or by unpacking the layers.

### 6.11 The disk is full

`docker system df` shows what's large. `docker system prune` removes stopped containers, unused networks and images without a name. With `-a`, it takes all images that nobody uses. Volumes stay. Logs grow without a limit unless you set one: `--log-opt max-size=10m --log-opt max-file=3`.

## 7. Questions they ask

| They ask | Short answer |
| --- | --- |
| Image or container? | The package, or a running copy of it. Like a class and its objects |
| What is a container, really? | A normal process. Namespaces limit what it sees, and cgroups limit what it uses |
| Virtual machine or container? | Own kernel and a strong wall. Or a shared kernel, fast and small |
| What happens after `docker run`? | The client asks the daemon, which loads the image if it's missing. *containerd* and *runc* then create the namespaces and cgroups, stack the layers, and start your program |
| How does the layer cache work? | Each `RUN`, `COPY` and `ADD` makes a layer. If the line or its files change, that layer and all after it are built again |
| Why several stages? | The tools stay out: smaller, faster to load, safer |
| `CMD` or `ENTRYPOINT`? | What runs if you say nothing else, or the fixed program. Together: the program with arguments you can replace |
| Why does my container ignore Ctrl and C? | Your program is process 1, and there Linux drops signals that the program doesn't handle itself. Handle `SIGTERM`, or start with `--init`, which also cleans up zombies |
| Why not run as root? | A hole in the program would become a hole with full rights |
| How do you pass a secret? | At run time from a vault or a mounted file. While building, as a mounted secret |
| How does someone break out of a container? | With `--privileged`, with a mounted `docker.sock`, or through a hole in the kernel. So avoid the first two, drop rights (`--cap-drop ALL`), and don't run as root |
| How do two containers talk? | By name, in a network that you've made |
| How do you make images safer? | Small base, fixed versions, not root, read-only, scan them in the pipeline, sign them |
| Where do logs go? | To the normal output. The platform collects them |
| A database in a container? | Good for tests. In production rather a managed service, or be ready to run it well |
| Docker or Kubernetes? | Docker builds and runs containers on one machine. Kubernetes runs them on many, and repairs what fails |
| Does Kubernetes need Docker? | No. It uses containerd or CRI-O. The images are the same |

## 8. Practise: 45 minutes

1. Start PostgreSQL from the SQL guide, and load the practice shop.
2. Write a Dockerfile for any small service of yours, first with one `FROM` and then with two. Compare the sizes.
3. Change one line of code and build again. Which layers were reused? Then move `COPY src` to the top, and see what happens.
4. Break it on purpose: listen on `127.0.0.1`, use `localhost` for the database, give it 20 MB of memory. Learn what each fault looks like.
5. Write the Compose file from memory: app, database, cache, health check.
