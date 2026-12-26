# Linux and the command line

> The commands you need on a server, how to read a log in one line, what to do in the first minute of a problem, and the same things in PowerShell. All log examples were run on the sample file in `Code\linux`.

**Contents**

- [1. Commands by task](#1-commands-by-task)
  - [1.1 Files and folders](#11-files-and-folders)
  - [1.2 Rights](#12-rights)
  - [1.3 Finding things](#13-finding-things)
  - [1.4 Putting commands together](#14-putting-commands-together)
  - [1.5 Processes and services](#15-processes-and-services)
  - [1.6 Disk, memory and machine](#16-disk-memory-and-machine)
  - [1.7 Other machines](#17-other-machines)
- [2. Reading a log in one line](#2-reading-a-log-in-one-line)
- [3. Scripts that don't surprise you](#3-scripts-that-dont-surprise-you)
- [4. "The server is slow": the first minute](#4-the-server-is-slow-the-first-minute)
- [5. "What do you do when...?"](#5-what-do-you-do-when)
- [6. Regular expressions](#6-regular-expressions)
- [7. The same thing on Windows](#7-the-same-thing-on-windows)
- [8. vim, just enough](#8-vim-just-enough)
- [9. Questions they ask](#9-questions-they-ask)
- [10. Practise: 30 minutes](#10-practise-30-minutes)

## 1. Commands by task

### 1.1 Files and folders

| Command | What it does |
| --- | --- |
| `ls -lah` | Lists everything, with sizes that people can read |
| `cp -r src dst`, `mv a b`, `rm -r dir` | Copy, move or rename, delete. There's no bin to get things back from |
| `mkdir -p a/b/c` | Makes all missing folders on the way |
| `ln -s /opt/app-2.1 /opt/app` | A soft link. To switch it to another version later: `ln -sfn /opt/app-2.2 /opt/app` |
| `head -n 20 f`, `tail -n 20 f` | The first or the last lines |
| `tail -F app.log` | Follows a log, also when a new file replaces the old one |
| `less app.log` | Reads a large file. `/error` searches, `G` goes to the end, `q` leaves |
| `du -sh * \| sort -h` | What takes up the space here? |
| `tar -czf logs.tgz logs/` and `tar -xzf logs.tgz` | Pack, and unpack |

### 1.2 Rights

`ls -l` shows something like `-rwxr-x---`: **r**ead, **w**rite and e**x**ecute for the owner, the group and everybody else. As a number, read is 4, write is 2 and execute is 1.

| Command | What it does |
| --- | --- |
| `chmod 755 run.sh` | Owner may do all, others may read and run. Usual for programs |
| `chmod 644 app.conf` | Owner may write, others may read. Usual for files |
| `chmod 600 ~/.ssh/id_ed25519` | Only the owner. SSH refuses a key that others can read |
| `chown app:app /var/app -R` | New owner and group, for everything inside |
| `sudo -u app command` | Runs it as another user |

For a folder, `x` means that you may go in. If one folder on the way has no `x` for you, you get "permission denied", even if the file itself is open to all.

**Three special cases:** a program with *setuid* runs with the rights of its owner, as `passwd` does. The *sticky bit* on `/tmp` lets you delete only your own files. And `umask 022` means that new files can't be changed by the group or others.

### 1.3 Finding things

| Command | Finds |
| --- | --- |
| `find . -name '*.log' -mtime -1` | Logs changed within the last day |
| `find /var -size +500M` | Files over 500 MB |
| `find . -name '*.tmp' -delete` | Deletes what it finds. Run it without `-delete` first |
| `grep -rn 'timeout' src/` | Text in all files, with line numbers |
| `grep -v DEBUG app.log` | Lines **without** this word |
| `grep -C 3 'Exception' app.log` | Each match, with three lines before and after |
| `grep -oE '[0-9]{3}ms' app.log` | Only the matching part |
| `which python`, `type ll` | Which program does this name start? |

### 1.4 Putting commands together

| You write | It means |
| --- | --- |
| `a \| b` | What `a` prints goes into `b` |
| `a > f`, `a >> f` | Into a file: replace it, or add to the end |
| `a 2> err.txt` | Only the errors go into the file |
| `a > all.txt 2>&1` | Both go into the file. The order matters |
| `a && b`, `a \|\| b` | `b` only if `a` worked. `b` only if it failed |
| `$(date +%F)` | Puts the result of a command into the line |
| `a \| tee f` | Shows it and saves it |
| `find ... -print0 \| xargs -0 rm` | Hands the results over as arguments, also names with spaces |

### 1.5 Processes and services

| Command | What it does |
| --- | --- |
| `ps aux \| grep java` | Is it running, and with which options? |
| `top`, `htop` | Who's using CPU and memory right now? |
| `kill 4711`, then `kill -9 4711` | Asks it to stop. Then doesn't ask |
| `nohup ./job.sh > job.log 2>&1 &` | Goes on when you log out |
| `systemctl status app` | Is the service running, and its last lines |
| `systemctl restart app`, `enable app` | Starts it again. Starts it at every boot |
| `journalctl -u app --since '10 min ago' -f` | The log of a service |

A service needs a small file, for example `/etc/systemd/system/shop.service`. Then `systemctl daemon-reload` and `systemctl enable --now shop`:

```ini
[Unit]
Description=Shop API
Wants=network-online.target
After=network-online.target

[Service]
User=app
ExecStart=/opt/app/bin/shop
Restart=on-failure
LimitNOFILE=65536

[Install]
WantedBy=multi-user.target
```

### 1.6 Disk, memory and machine

| Command | Shows | Command | Shows |
| --- | --- | --- | --- |
| `df -h` | Free disk space | `uptime` | Load, and time since start |
| `df -i` | Free inodes | `nproc` | Number of cores |
| `free -h` | Memory | `uname -a` | Kernel version |
| `lsof +L1` | Deleted, but still open | `env` | Environment variables |

### 1.7 Other machines

```bash
ssh -i ~/.ssh/id_ed25519 app@10.0.1.7          # log in with a key
scp app.log app@10.0.1.7:/tmp/                 # copy one file
rsync -avzn --delete site/ app@10.0.1.7:/www/  # -n only shows what it would copy and delete there
rsync -avz --delete site/ app@10.0.1.7:/www/   # copies what has changed, deletes what isn't here
ssh -L 5433:db.internal:5432 app@10.0.1.7      # localhost:5433 now leads to the database behind it
```

The last one is a **tunnel**. You reach a database that isn't open to the internet, through a machine that may.

## 2. Reading a log in one line

Interviewers like this one: "Here's an access log. Which address sends the most requests?" Each line looks like this:

```text
203.0.113.7 - - [25/Dec/2026:10:00:01 +0530] "GET /orders/7 HTTP/1.1" 200 512 0.034
```

With spaces between them, the columns are: `$1` the address, `$7` the path, `$9` the status, `$10` the size and `$11` the seconds.

```bash
# The three addresses with the most requests
awk '{print $1}' access.log | sort | uniq -c | sort -rn | head -3

# How many answers of each kind?
awk '{n[$9]++} END {for (s in n) print s, n[s]}' access.log | sort

# Errors for each minute
awk '$9 >= 500 {print substr($4, 2, 17)}' access.log | sort | uniq -c

# The five slowest requests
sort -k11,11 -rn access.log | head -5 | awk '{print $11, $7}'

# The average time for each path
awk '{t[$7] += $11; n[$7]++} END {for (p in t) printf "%.3f %s\n", t[p] / n[p], p}' access.log \
  | sort -rn

# The time that 95% of the requests stay below
awk '{print $11}' access.log | sort -n \
  | awk '{v[NR] = $1} END {i = int(NR * 0.95); if (i < NR * 0.95) i++; print v[i]}'

# Requests between 10:01 and 10:02
awk '$4 >= "[25/Dec/2026:10:01" && $4 < "[25/Dec/2026:10:02"' access.log
```

`uniq` **only sees neighbours,** so you always sort first. That's the mistake they're waiting for.

| Tool | Use it when |
| --- | --- |
| `grep` | You want whole lines |
| `cut -d, -f2` | You want one column, with one clear sign in between |
| `awk` | You count, add up, or compare columns |
| `sed 's/old/new/g'` | You replace text. `-i` changes the file itself |
| `jq '.items[].name'` | The data is JSON |
| `tr`, `wc -l` | You swap single letters, or count lines |

## 3. Scripts that don't surprise you

```bash
#!/usr/bin/env bash
set -euo pipefail                      # stop at errors, unknown names and failures inside a pipe

target=${1:?"usage: backup.sh <folder>"}
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT             # tidy up, whatever happens

retry() {                              # three tries, with a longer wait each time
    local wait=1
    for attempt in 1 2 3; do
        "$@" && return 0
        echo "try $attempt failed" >&2
        if [ "$attempt" -lt 3 ]; then sleep "$wait"; fi
        wait=$((wait * 2))
    done
    return 1
}

name="$(basename "$target")-$(date +%F-%H%M).tgz"
tar -czf "$work/$name" -C "$target" .
retry cp "$work/$name" "${BACKUP_DIR:-/backup}/"
echo "saved $name"
```

- **Always put variables in quotes:** `"$file"`. Otherwise a name with a space becomes two names.
- `$?` is the exit code of the last command. 0 means that it worked, and everything else that it didn't.
- `if [[ -f "$f" ]]` asks for a file, `-d` for a folder, `-z` for an empty text.
- `pipefail` has a catch: in `a | head -1`, `head` leaves early, `a` is cut off, and the script can end with code 141.
- Check every script with `shellcheck`. It finds most mistakes before they hurt.
- More than about 50 lines, or real data structures? Use Python.

**At a fixed time:** `crontab -e`, then `30 2 * * 1-5 /opt/app/backup.sh /var/app >> /var/log/backup.log 2>&1`. The five fields are minute, hour, day, month and weekday, so this runs from Monday to Friday at 2:30. Cron knows almost no environment variables, so write complete paths.

## 4. "The server is slow": the first minute

Do this before you change anything:

| Command | Look at | Warning sign |
| --- | --- | --- |
| `uptime` | Load for 1, 5 and 15 minutes | Higher than the number of cores, and rising |
| `sudo dmesg -T \| tail` | Messages from the kernel | "Out of memory: Killed process" |
| `vmstat 1 5` | `r`, `si`, `so`. Ignore the first line: it's the average since the start | `r` over the number of cores. Swapping at all |
| `top` | Who's using CPU and memory? | One process, or `wa` over 20% |
| `free -h` | *available* | Close to nothing |
| `iostat -xz 1 3` | `r_await`, `w_await`, `aqu-sz`. Ignore the first report | Long waits and a long queue. `%util` near 100% alone doesn't mean much for an SSD |
| `df -h` | Full disks | 100% |
| `ss -s` | Number of connections | Many thousands more than usual |
| `journalctl -p err -n 50` | The last errors | Anything new |

Then say what you've found out: "The CPU is fine, the memory is fine, but each write waits 80 ms for the disk. So I'm looking for the process that writes so much." That's what they want to hear.

## 5. "What do you do when...?"

| It happens | Do this |
| --- | --- |
| The disk is full | `df -h` shows which one. `du -xh / \| sort -h \| tail -20` shows the largest folders. Nothing to find? `lsof +L1` |
| "Permission denied" | `ls -l` for the file, then `namei -l /path/to/file` for every folder on the way |
| "Command not found" | Is it installed, and is its folder in `$PATH`? |
| A service restarts again and again | `systemctl status app`, `journalctl -u app -n 100`, then start it by hand as the same user |
| SSH refuses your key | `ssh -v` says why. Usually the key can be read by others, or it's missing in `authorized_keys` |
| "Address already in use" | `sudo ss -ltnp \| grep 8080` shows who's there |
| It was slow at 3 at night | `journalctl --since 02:50 --until 03:20`. If *sysstat* is installed, `sar -u -1` shows yesterday's CPU, `-r` the memory and `-d` the disks |
| Logs fill the disk again and again | `logrotate`: a new file each day, pack the old ones, keep 14. Tell the program to open the new file, or it goes on writing into the old one |
| A script works by hand, but not in cron | Paths and environment. Write its output to a file and read it |
| What has changed here today? | `find /etc -mtime -1 -type f` |
| You must stop a large copy from eating the disk | `rsync --bwlimit=20M`. `ionice -c3 command` only helps with some disk schedulers |

## 6. Regular expressions

| Sign | Meaning | Sign | Meaning |
| --- | --- | --- | --- |
| `.` | Any one sign | `^`, `$` | Beginning, end of the line |
| `*`, `+`, `?` | Any number, at least one, one or none | `[a-z]`, `[^0-9]` | One of these, none of these |
| `{2,4}` | Two to four times | `(a\|b)` | a or b, and remember it |
| `\d`, `\w`, `\s` | Digit. Letter, digit or `_`. Space | `\b` | The edge of a word |

`+`, `?`, `{}` and `|` need `grep -E`. `\d` needs `grep -P`. `*` **takes as much as it can.** With `.*?` it takes as little as possible, but only in `grep -P`, Java, Python and JavaScript.

```bash
grep -oE '\b[0-9]{1,3}(\.[0-9]{1,3}){3}\b' access.log | sort -u     # all IPv4 addresses
sed -E 's/([0-9]{4})-([0-9]{2})-([0-9]{2})/\3.\2.\1/g' dates.txt    # 2026-12-25 becomes 25.12.2026
```

> [!WARNING]
> A pattern such as `(a+)+$` can take hours for 40 letters that don't match, for example in Python, because it tries every way to split them. Limit the length of the text, and never run a pattern that comes from a user.

## 7. The same thing on Windows

PowerShell passes objects along and not text, so you ask for a property by name.

| Linux | PowerShell |
| --- | --- |
| `ls -lah` | `Get-ChildItem -Force` |
| `grep -rn 'x' src/` | `Get-ChildItem src -Recurse -File \| Select-String 'x'` |
| `tail -F app.log` | `Get-Content app.log -Tail 20 -Wait`. Again after each new file |
| `ps aux --sort=-%cpu \| head` | `Get-Process \| sort CPU -Descending \| select -First 10` (time so far) |
| `kill -9 4711` | `Stop-Process -Id 4711 -Force` |
| `find . -size +500M` | `Get-ChildItem -Recurse -File \| Where-Object Length -gt 500MB` |
| `cut`, `awk` for columns | `Import-Csv a.csv \| Group-Object city` |
| `curl` for JSON | `Invoke-RestMethod https://example.com/orders/7` |
| `systemctl status app` | `Get-Service app` |
| `env`, `export A=1` | `Get-ChildItem Env:`, `$env:A = '1'` |

## 8. vim, just enough

`i` lets you type, and `Esc` ends that. `:w` saves, `:q` leaves, `:wq` does both, and `:q!` **leaves without saving.** `/word` searches, `n` goes to the next match, `dd` deletes a line, `u` undoes, `gg` and `G` jump to the beginning and the end.

## 9. Questions they ask

| They ask | Short answer |
| --- | --- |
| What does `2>&1` mean? | Errors go to the same place as normal output. It must come after the `>` |
| Hard link or soft link? | A second name for the same file, or a pointer to a path |
| What does 755 mean? | 7 = 4 + 2 + 1 for the owner, 5 = 4 + 1 for the group and all others |
| How do you find out what a process is doing? | `strace -p` shows its system calls, `lsof -p` its files, a thread dump its code |
| What does a load of 8 mean? | On average, 8 threads wanted to run or waited for the disk. Fine with 16 cores, too much with 4 |
| What's in `/proc`? | A window into the kernel: every process and its state, shown as files |
| `cron` or a queue? | At fixed times on one machine, or when there's work, on many machines |
| How do you replace a word in 500 files? | `grep -rlZw old src/ \| xargs -0 sed -i 's/\bold\b/new/g'`. Only whole words, and names with spaces work too. Commit first, then look at the diff |
| How do you handle a file of 100 GB? | Never open it in an editor. Look at a sample first, then `grep`, `awk` or `split`. `sort` can do it as well: it sorts pieces on the disk and merges them |

## 10. Practise: 30 minutes

1. Take `access.log` from `Code\linux`, and answer the seven questions of part 2 without looking.
2. Which address made the most requests with an error? Then add the number of bytes for each address.
3. Break the backup script on purpose: a folder with a space in its name, a missing target, a full disk. What does it do?
4. Write a one-liner that finds the ten largest files under your home folder.
5. Say the nine commands of the first minute aloud, and what each one tells you.
