# Code

The code from the guides. Change it, break it, and run it again.

[Guide/0-set-up](../Guide/0-set-up.md) tells you what to install. Then open a terminal in this folder:

```powershell
powershell -ExecutionPolicy Bypass -File check.ps1          # shows what works on your computer
powershell -ExecutionPolicy Bypass -File check.ps1 -Run     # also runs the C++, Java and Python tests
```

Each command below runs in the folder that stands in front of it. The first run of npm, Maven or dotnet loads packages from the internet, so it takes a few minutes.

## For the guides in Preparation

| Folder | Belongs to | Run it |
| --- | --- | --- |
| `cpp` | DSA guide, and the C++ of the quick revision | `g++ -std=c++17 test_dsa_guide.cpp -o test.exe`, then `.\test.exe`. The same way: `test_revision_core.cpp` and `test_revision_new.cpp` |
| `cpp` | Operating systems (`os_experiments.cpp`) | The same way, with `-O2` |
| `java\src` | LLD guide: one package for each design, each with a test. Needs Java 17 or newer | `javac -d out (Get-ChildItem -Recurse -Filter *.java).FullName`, then `java -cp out run.Main`. It takes a few minutes, because many threads run against each other |
| `java\code-review` | The change to review in section 8.2 of the LLD guide | It has mistakes on purpose, and it can't be compiled alone |
| `java\quick-revision` | Quick revision, part 16 | `javac -d out Narrow.java NewDesign.java`, then `java -cp out NarrowTests` and `java -cp out NewDesignTests` |
| `python` | AI guide. Needs numpy | `python test_ai_guide.py` |
| `python` | The exercise of section 4.4 in the AI guide. `garage.py` is broken on purpose | `python -m pytest test_garage.py` |

In place of g++, Visual Studio's compiler works too. Open the *x64 Native Tools Command Prompt* and use `cl /std:c++17 /EHsc test_dsa_guide.cpp`.

## For the guides in Development

| Folder | Guide | Run it |
| --- | --- | --- |
| `sql` | 2 | `shop.sql` first, then your own answers. `practice_answers.sql` has the 18 solutions |
| `java\testing` | 8 | `.\mvnw.cmd test` |
| `java\deadlock` | 9 | `java Deadlock.java`. It hangs on purpose. Find out why with `jcmd` |
| `java\security` | 10 | Two short classes to read: a safe path, and the check of a webhook |
| `web` | 13 | `npm install`, then `npm test` or `npm start` |
| `dotnet\Shop.Tests` | 14 | `dotnet test` |
| `spring` | 15 | `.\mvnw.cmd test` |
| `linux`, `docker`, `kubernetes`, `pipeline`, `terraform`, `kql` | 5 to 9, and 11 | The files printed in these guides. The Dockerfile, the Compose file and the pipeline belong into a project of yours. Alone, they can't run |

## For the quick revision

| Folder | Part | Run it |
| --- | --- | --- |
| `javascript` | 11 and 16 | `npm install`, then `node test.mjs` |
| `csharp` | 12 | `dotnet run` |
