# Set-up

> Install everything once, in about an hour, so that no evening of the plan is lost to it. Do this before your first day of study.

**Contents**

- [1. Which computer?](#1-which-computer)
- [2. Install these](#2-install-these)
- [3. Check it](#3-check-it)
- [4. Your first two programs](#4-your-first-two-programs)
- [5. Practise in the same places as in the interview](#5-practise-in-the-same-places-as-in-the-interview)
- [6. If something doesn't work](#6-if-something-doesnt-work)

## 1. Which computer?

**Your own, and not the one from work.** A company can see what's on its computers. Copy the folder to your own computer, and once a week to a second place, such as a USB stick or your private cloud. Then you never lose your notes.

## 2. Install these

Open *Terminal* on Windows, and paste the lines one after the other. If a window asks for permission, say yes.

```powershell
winget install Microsoft.OpenJDK.21                  # Java, for the LLD guide
winget install BrechtSanders.WinLibs.POSIX.UCRT      # g++, for C++
winget install Microsoft.VisualStudioCode            # editor for C++, Python and the web
winget install JetBrains.IntelliJIDEA                # editor for Java. Free after the 30-day trial
winget install Python.Python.3.13                    # for the AI guide
winget install OpenJS.NodeJS.LTS                     # for JavaScript and React
winget install Git.Git
winget install Docker.DockerDesktop                  # for SQL, Redis and Kafka. Restart afterwards
```

**Close the terminal and open a new one.** Only then does it find the new programs. Then:

```powershell
python -m pip install numpy pytest
code --install-extension ms-vscode.cpptools
```

Only for guide 14, C#: `winget install Microsoft.DotNet.SDK.10`. On a Mac, install the same tools with Homebrew.

## 3. Check it

In the folder `Code`, right-click on an empty place and choose *Open in Terminal*:

```powershell
powershell -ExecutionPolicy Bypass -File check.ps1          # what works, and what's missing
powershell -ExecutionPolicy Bypass -File check.ps1 -Run     # also runs the tests of the guides
```

The first line takes a few seconds, the second a few minutes. It changes nothing on your computer.

## 4. Your first two programs

**C++.** Save this as `main.cpp`. It's the start of every solution:

```cpp
#include <bits/stdc++.h>
using namespace std;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);

    int n;
    cin >> n;
    vector<int> a(n);
    for (int& x : a) cin >> x;
    cout << accumulate(a.begin(), a.end(), 0LL) << "\n";
}
g++ -std=c++17 -Wall -Wextra -g -D_GLIBCXX_DEBUG main.cpp -o main.exe
Get-Content input.txt | .\main.exe
```

`-D_GLIBCXX_DEBUG` **is worth gold while you practise.** If you read behind the end of a vector, the program stops and says so: *out-of-bounds index 3, but container only holds 3 elements*. Without it, you just get a wrong number.

**Java.** One file runs without compiling it first:

```java
public class Main {
    public static void main(String[] args) {
        System.out.println("Java " + Runtime.version().feature() + " works");
    }
}
java Main.java
```

## 5. Practise in the same places as in the interview

| Place | What for |
| --- | --- |
| [CoderPad sandbox](https://app.coderpad.io/sandbox) | The editor that Meta, LinkedIn and many others use. Free. It forgets your code after an hour |
| [Excalidraw](https://excalidraw.com) | For system design. Draw a box and an arrow until you don't have to think about it |
| [mermaid.live](https://mermaid.live) | Drawing with text, for Meta. See the HLD guide, section 1 |
| [LeetCode](https://leetcode.com/problemset/) | The problems. Premium only in the month before Meta or LinkedIn |
| A plain text file | For Google: no colours, no completion, and you can't run it |

**Switch off the AI help in your editor,** except in the hours with an assistant. In VS Code, open the settings, look for `chat.disableAIFeatures`, and tick it.

## 6. If something doesn't work

| What you see | What to do |
| --- | --- |
| "The term 'java' is not recognized" | Open a new terminal. Still? Restart the computer |
| "Running scripts is disabled on this system" | Use the whole line from section 3, with `-ExecutionPolicy Bypass` |
| "Python was not found; run without arguments..." | That's only a link to the shop. Install Python as above |
| Docker says that it can't connect | Start *Docker Desktop* first, and wait until it's ready. The first time, it may ask for `wsl --install` and a restart |
| `node` isn't found, but nvm is there | `nvm install lts`, then `nvm use lts` |
| `bits/stdc++.h` isn't found | You're using another compiler, for example on a Mac or in Visual Studio. Write the single headers, such as `<vector>` |
| One of the tests fails | Leave it for now. You can read and practise everything without it |
