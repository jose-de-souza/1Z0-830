$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

Remove-Item -Recurse -Force build -ErrorAction SilentlyContinue
$directories = @(
    "build/classes/jpa-mini",
    "build/classes/springboot-mini",
    "build/classes/app",
    "build/classes/test",
    "build/libs"
)
New-Item -ItemType Directory -Force $directories | Out-Null

$jpaSources = Get-ChildItem "src/jpa-mini" -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
javac --release 21 -Xlint:all -Werror -d "build/classes/jpa-mini" $jpaSources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
jar --create --file "build/libs/jpa-mini.jar" -C "build/classes/jpa-mini" .
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$springSources = Get-ChildItem "src/springboot-mini" -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
javac --release 21 -Xlint:all -Werror --add-modules jdk.httpserver -d "build/classes/springboot-mini" $springSources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
jar --create --file "build/libs/springboot-mini.jar" -C "build/classes/springboot-mini" .
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$appSources = Get-ChildItem "src/app" -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
$classpath = "build/libs/*;h2-2.4.240.jar"
javac --release 21 -Xlint:all -Werror --add-modules jdk.httpserver -cp $classpath -d "build/classes/app" $appSources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Output "Built build/libs/jpa-mini.jar, build/libs/springboot-mini.jar, and Ecommerce."