$ErrorActionPreference = 'Stop'
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac --add-modules jdk.httpserver -encoding UTF-8 -d out $sources
Copy-Item -Force src/main/resources/style.css out/style.css
Copy-Item -Force src/main/resources/index.html out/index.html
java --add-modules jdk.httpserver -cp out br.com.vinibarber.Main
