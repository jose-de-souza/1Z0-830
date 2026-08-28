$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

Remove-Item "ecommerce*.db" -Force -ErrorAction SilentlyContinue

& "$PSScriptRoot/build.ps1"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$testSources = Get-ChildItem "test" -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
$classpath = "build/classes/app;build/libs/*;h2-2.4.240.jar"
javac --release 21 -Xlint:all -Werror --add-modules jdk.httpserver -cp $classpath -d "build/classes/test" $testSources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

java --add-modules jdk.httpserver -cp "build/classes/test;$classpath" ecommerce.ApplicationTest
$testExitCode = $LASTEXITCODE
Remove-Item "ecommerce*.db" -Force -ErrorAction SilentlyContinue
exit $testExitCode